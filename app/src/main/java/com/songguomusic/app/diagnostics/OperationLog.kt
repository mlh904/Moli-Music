package com.songguomusic.app.diagnostics

import java.util.Locale

/** Only fixed page labels cross this boundary. Routes, arguments and account data never do. */
internal enum class OperationPage {
    HOME, LIBRARY, ARCHIVE, SETTINGS, SEARCH, PLAYER, IMMERSIVE, RECOMMENDATION,
    PLAYLIST, ARTIST, ALBUM, SONG, HISTORY, OTHER,
}

internal fun operationPageForRoute(route: String?, rootPage: Int): OperationPage = when (route) {
    "root" -> operationRootPage(rootPage)
    "library", "library/detail/{localCatalogKey}" -> OperationPage.LIBRARY
    "settings" -> OperationPage.SETTINGS
    "search" -> OperationPage.SEARCH
    "player" -> OperationPage.PLAYER
    "immersive" -> OperationPage.IMMERSIVE
    "daily/{source}", "daily/{source}/{collection}" -> OperationPage.RECOMMENDATION
    "playlist/{playlistId}", "netease_playlist/{playlistId}", "platform_playlist/{source}/{playlistId}" -> OperationPage.PLAYLIST
    "catalog_artist?ref={ref}" -> OperationPage.ARTIST
    "catalog_album?ref={ref}" -> OperationPage.ALBUM
    "catalog_song?request={request}&x={x}&y={y}" -> OperationPage.SONG
    "listening_history" -> OperationPage.HISTORY
    else -> OperationPage.OTHER
}

internal fun operationRootPage(page: Int): OperationPage = when (page) {
    0 -> OperationPage.HOME
    1 -> OperationPage.LIBRARY
    2 -> OperationPage.ARCHIVE
    3 -> OperationPage.SETTINGS
    else -> OperationPage.OTHER
}

/** Fixed names only; no route, media or account value can enter a stage field. */
internal enum class OperationFrameStage(val logField: String) {
    INPUT_HANDLING_DURATION("input_handling_ms"),
    ANIMATION_DURATION("animation_ms"),
    LAYOUT_MEASURE_DURATION("layout_measure_ms"),
    DRAW_DURATION("draw_ms"),
    SYNC_DURATION("sync_ms"),
    COMMAND_ISSUE_DURATION("command_issue_ms"),
    SWAP_BUFFERS_DURATION("swap_buffers_ms"),
    GPU_DURATION("gpu_ms"),
    UNKNOWN_DELAY_DURATION("unknown_delay_ms"),
}

/**
 * Primitive bounded rings; frame capture does O(1) writes, no formatting, file I/O or allocation.
 * The Android host is absent while disabled. Guarding here also rejects callbacks already queued.
 * All clocks are monotonic nanoseconds except the single session UTC epoch anchor.
 */
internal class OperationLog(
    val startedAtEpochMillis: Long,
    val startedAtNanos: Long,
    val frameBudgetNanos: Long,
    frameCapacity: Int = 36_000,
    operationCapacity: Int = 512,
    gestureCapacity: Int = 2_048,
) {
    init {
        require(frameBudgetNanos > 0)
        require(frameCapacity > 0 && operationCapacity > 0 && gestureCapacity > 0)
    }

    private var enabled = true
    private var endedAtNanos = 0L
    private val frameTimes = LongArray(frameCapacity)
    private val frameDurations = LongArray(frameCapacity)
    private val frameDropped = IntArray(frameCapacity)
    // Allocated once at start, not in callbacks. Negative values preserve FrameMetrics UNSET (-1).
    private val frameStages = Array(OperationFrameStage.entries.size) { LongArray(frameCapacity) }
    private val frameFirstDraw = IntArray(frameCapacity)
    private val frameVsync = LongArray(frameCapacity)
    private val frameDeadline = LongArray(frameCapacity)
    private val frameTimelineId = LongArray(frameCapacity)
    private var frameCount = 0L
    private val operationStarts = LongArray(operationCapacity)
    private val operationEnds = LongArray(operationCapacity)
    private val operationFrom = IntArray(operationCapacity)
    private val operationTo = IntArray(operationCapacity)
    private val operationCancelled = BooleanArray(operationCapacity)
    private val operationGesture = LongArray(operationCapacity) { -1L }
    private var operationCount = 0L
    private val gestureStarts = LongArray(gestureCapacity)
    private val gestureEnds = LongArray(gestureCapacity)
    private val gestureCancelled = BooleanArray(gestureCapacity)
    private var gestureCount = 0L
    private var currentGesture = -1L
    private var touchTracking = false
    private var touchStartNanos = 0L

    @Synchronized fun frame(
        vsyncNanos: Long,
        totalDurationNanos: Long,
        droppedReports: Int,
        animationDurationNanos: Long = -1L,
        commandIssueDurationNanos: Long = -1L,
        drawDurationNanos: Long = -1L,
        gpuDurationNanos: Long = -1L,
        inputHandlingDurationNanos: Long = -1L,
        layoutMeasureDurationNanos: Long = -1L,
        swapBuffersDurationNanos: Long = -1L,
        syncDurationNanos: Long = -1L,
        unknownDelayDurationNanos: Long = -1L,
        firstDrawFrame: Int = -1,
        vsyncTimestampNanos: Long = -1L,
        deadlineNanos: Long = -1L,
        frameTimelineVsyncId: Long = -1L,
    ) {
        if (!enabled || vsyncNanos < startedAtNanos || totalDurationNanos < 0) return
        val index = (frameCount % frameTimes.size).toInt()
        frameTimes[index] = vsyncNanos
        frameDurations[index] = totalDurationNanos
        frameDropped[index] = droppedReports.coerceAtLeast(0)
        frameStages[OperationFrameStage.INPUT_HANDLING_DURATION.ordinal][index] = inputHandlingDurationNanos
        frameStages[OperationFrameStage.ANIMATION_DURATION.ordinal][index] = animationDurationNanos
        frameStages[OperationFrameStage.LAYOUT_MEASURE_DURATION.ordinal][index] = layoutMeasureDurationNanos
        frameStages[OperationFrameStage.DRAW_DURATION.ordinal][index] = drawDurationNanos
        frameStages[OperationFrameStage.SYNC_DURATION.ordinal][index] = syncDurationNanos
        frameStages[OperationFrameStage.COMMAND_ISSUE_DURATION.ordinal][index] = commandIssueDurationNanos
        frameStages[OperationFrameStage.SWAP_BUFFERS_DURATION.ordinal][index] = swapBuffersDurationNanos
        frameStages[OperationFrameStage.GPU_DURATION.ordinal][index] = gpuDurationNanos
        frameStages[OperationFrameStage.UNKNOWN_DELAY_DURATION.ordinal][index] = unknownDelayDurationNanos
        frameFirstDraw[index] = firstDrawFrame
        frameVsync[index] = vsyncTimestampNanos
        frameDeadline[index] = deadlineNanos
        frameTimelineId[index] = frameTimelineVsyncId
        frameCount++
    }

    @Synchronized fun fingerDown(atNanos: Long) {
        if (!enabled) return
        if (currentGesture >= 0L) fingerUp(atNanos, cancelled = true)
        touchTracking = true
        touchStartNanos = atNanos
        currentGesture = -1L
    }

    /** Promote only a horizontal swipe candidate; ordinary taps and vertical movement are discarded. */
    @Synchronized fun horizontalMotion() {
        if (!enabled || !touchTracking || currentGesture >= 0L) return
        currentGesture = gestureCount++
        val index = (currentGesture % gestureStarts.size).toInt()
        gestureStarts[index] = touchStartNanos
        gestureEnds[index] = 0L
        gestureCancelled[index] = false
    }

    @Synchronized fun fingerUp(atNanos: Long, cancelled: Boolean = false) {
        if (!enabled) return
        if (currentGesture >= 0L) {
            val index = (currentGesture % gestureStarts.size).toInt()
            gestureEnds[index] = atNanos.coerceAtLeast(gestureStarts[index])
            gestureCancelled[index] = cancelled
        }
        currentGesture = -1L
        touchTracking = false
    }

    @Synchronized fun begin(from: OperationPage, to: OperationPage, atNanos: Long): Long {
        if (!enabled) return -1L
        val id = operationCount++
        val index = (id % operationStarts.size).toInt()
        val lastGesture = gestureCount - 1L
        val gestureIndex = if (lastGesture >= 0L) (lastGesture % gestureStarts.size).toInt() else -1
        val gestureNear = gestureIndex >= 0 &&
            (gestureEnds[gestureIndex] == 0L || atNanos - gestureEnds[gestureIndex] in 0L..500_000_000L)
        operationGesture[index] = if (gestureNear) lastGesture else -1L
        operationStarts[index] = if (gestureNear) minOf(atNanos, gestureStarts[gestureIndex]) else atNanos
        operationEnds[index] = 0L
        operationFrom[index] = from.ordinal
        operationTo[index] = to.ordinal
        operationCancelled[index] = false
        return id
    }

    @Synchronized fun finish(id: Long, to: OperationPage, atNanos: Long, cancelled: Boolean = false) {
        if (!enabled || id < maxOf(0L, operationCount - operationStarts.size) || id >= operationCount) return
        val index = (id % operationStarts.size).toInt()
        operationTo[index] = to.ordinal
        operationEnds[index] = atNanos.coerceAtLeast(operationStarts[index])
        operationCancelled[index] = cancelled || operationFrom[index] == to.ordinal
    }

    @Synchronized fun stop(atNanos: Long) {
        if (!enabled) return
        fingerUp(atNanos, cancelled = true)
        endedAtNanos = atNanos
        for (id in maxOf(0L, operationCount - operationStarts.size) until operationCount) {
            val index = (id % operationStarts.size).toInt()
            if (operationEnds[index] == 0L) {
                operationEnds[index] = atNanos.coerceAtLeast(operationStarts[index])
                operationCancelled[index] = true
            }
        }
        enabled = false
    }

    /** Call after stop, on a worker. Ring copies and object creation never run in frame callbacks. */
    @Synchronized fun snapshot(): OperationLogSnapshot {
        check(!enabled) { "Stop collection before exporting" }
        return OperationLogSnapshot(
            startedAtEpochMillis, startedAtNanos, endedAtNanos, frameBudgetNanos,
            frameCount, operationCount, gestureCount,
            (maxOf(0L, frameCount - frameTimes.size) until frameCount).map { id ->
                val index = (id % frameTimes.size).toInt()
                OperationFrame(
                    id, frameTimes[index], frameDurations[index], frameDropped[index],
                    LongArray(OperationFrameStage.entries.size) { frameStages[it][index] },
                    frameFirstDraw[index], frameVsync[index], frameDeadline[index], frameTimelineId[index],
                )
            },
            (maxOf(0L, operationCount - operationStarts.size) until operationCount).map { id ->
                val index = (id % operationStarts.size).toInt()
                OperationTransition(id, OperationPage.entries[operationFrom[index]], OperationPage.entries[operationTo[index]],
                    operationStarts[index], operationEnds[index], operationGesture[index], operationCancelled[index])
            },
            (maxOf(0L, gestureCount - gestureStarts.size) until gestureCount).map { id ->
                val index = (id % gestureStarts.size).toInt()
                OperationGesture(id, gestureStarts[index], gestureEnds[index], gestureCancelled[index])
            },
        )
    }
}

internal data class OperationFrame(
    val index: Long,
    val atNanos: Long,
    val durationNanos: Long,
    val droppedReports: Int,
    val stageDurationsNanos: LongArray = LongArray(OperationFrameStage.entries.size) { -1L },
    val firstDrawFrame: Int = -1,
    val vsyncTimestampNanos: Long = -1L,
    val deadlineNanos: Long = -1L,
    val frameTimelineVsyncId: Long = -1L,
) {
    fun stageDurationNanos(stage: OperationFrameStage): Long = stageDurationsNanos[stage.ordinal]
}
internal data class OperationGesture(val index: Long, val startNanos: Long, val endNanos: Long, val cancelled: Boolean)
internal data class OperationTransition(
    val index: Long, val from: OperationPage, val to: OperationPage, val startNanos: Long,
    val endNanos: Long, val gestureIndex: Long, val cancelled: Boolean,
)
internal data class OperationFrameSummary(
    val count: Int, val averageNanos: Double, val maximumNanos: Long,
    val worstFrameIndex: Long?, val jankFrameIndices: List<Long>,
    val stages: List<OperationStageSummary>, val dominantStage: OperationFrameStage?,
    val dominantStageAverageSharePercent: Double?,
)
internal data class OperationStageSummary(
    val stage: OperationFrameStage,
    val measuredFrames: Int,
    val averageNanos: Double?,
    val maximumNanos: Long?,
    val averageSharePercent: Double?,
)
internal data class OperationLogSnapshot(
    val startedAtEpochMillis: Long, val startedAtNanos: Long, val endedAtNanos: Long, val frameBudgetNanos: Long,
    val totalFrames: Long, val totalTransitions: Long, val totalGestures: Long,
    val frames: List<OperationFrame>, val transitions: List<OperationTransition>, val gestures: List<OperationGesture>,
) {
    fun framesFor(transition: OperationTransition): List<OperationFrame> = frames.filter {
        it.atNanos <= transition.endNanos && it.atNanos + it.durationNanos >= transition.startNanos
    }

    fun summarize(samples: List<OperationFrame> = frames): OperationFrameSummary {
        var totalDuration = 0L
        var worst: OperationFrame? = null
        val jank = ArrayList<Long>()
        for (frame in samples) {
            totalDuration += frame.durationNanos
            if (worst == null || frame.durationNanos > worst.durationNanos) worst = frame
            if (frame.durationNanos > frameBudgetNanos) jank += frame.index
        }
        val average = if (samples.isEmpty()) 0.0 else totalDuration.toDouble() / samples.size
        val stages = OperationFrameStage.entries.map { stage ->
            var measuredFrames = 0
            var stageTotal = 0L
            var maximum = -1L
            for (frame in samples) {
                val duration = frame.stageDurationNanos(stage)
                if (duration >= 0L) {
                    measuredFrames++
                    stageTotal += duration
                    if (duration > maximum) maximum = duration
                }
            }
            val stageAverage = if (measuredFrames == 0) null else stageTotal.toDouble() / measuredFrames
            OperationStageSummary(stage, measuredFrames, stageAverage,
                maximum.takeIf { it >= 0L }, stageAverage?.let { if (average > 0.0) it / average * 100.0 else 0.0 })
        }
        val dominant = stages.filter { it.averageSharePercent != null }.maxByOrNull { it.averageSharePercent!! }
        return OperationFrameSummary(samples.size, average, worst?.durationNanos ?: 0L, worst?.index, jank,
            stages, dominant?.stage, dominant?.averageSharePercent)
    }
}

/** An explicit numeric/enum format: it cannot contain URLs, routes, titles, account or exception text. */
internal fun formatOperationLog(log: OperationLogSnapshot): String = buildString {
    fun milliseconds(nanos: Double) = String.format(Locale.ROOT, "%.3f", nanos / 1_000_000.0)
    fun percent(value: Double) = String.format(Locale.ROOT, "%.2f", value)
    fun durationOrUnmeasured(nanos: Long) = if (nanos < 0L) "unmeasured" else milliseconds(nanos.toDouble())
    fun relative(nanos: Long) = milliseconds((nanos - log.startedAtNanos).toDouble())
    fun timestampOrUnmeasured(nanos: Long) = if (nanos < 0L) "unmeasured" else relative(nanos)
    fun summary(value: OperationFrameSummary) {
        append(" frames=").append(value.count)
        append(" avg_frame_ms=").append(milliseconds(value.averageNanos))
        append(" max_frame_ms=").append(milliseconds(value.maximumNanos.toDouble()))
        append(" worst_frame=").append(value.worstFrameIndex ?: "unmeasured")
        append(" jank_frames=").append(value.jankFrameIndices.joinToString(","))
        append(" dominant_stage=").append(value.dominantStage?.name ?: "unmeasured")
        append(" dominant_stage_share_pct=").append(value.dominantStageAverageSharePercent?.let(::percent) ?: "unmeasured")
        for (stage in value.stages) {
            val field = stage.stage.logField.removeSuffix("_ms")
            append(" measured_").append(field).append("_frames=").append(stage.measuredFrames)
            append(" avg_").append(field).append("_ms=").append(stage.averageNanos?.let(::milliseconds) ?: "unmeasured")
            append(" max_").append(field).append("_ms=").append(stage.maximumNanos?.let { milliseconds(it.toDouble()) } ?: "unmeasured")
            append(" ").append(field).append("_share_pct=").append(stage.averageSharePercent?.let(::percent) ?: "unmeasured")
        }
        appendLine()
    }
    appendLine("MOLI_OPERATION_LOG_V2")
    appendLine("local_only=true page_labels=fixed_enum timestamps=UTC_epoch_and_monotonic_relative_ms")
    appendLine("frame_metric=Android_FrameMetrics_TOTAL_DURATION at_ms=INTENDED_VSYNC_TIMESTAMP jank=duration_above_refresh_budget")
    appendLine("stage_metrics=${OperationFrameStage.entries.joinToString(",") { it.name }}")
    appendLine("stage_share_definition=measured_stage_mean_ms_div_group_mean_TOTAL_DURATION_ms_x100 measured_frames_exclude_UNSET")
    appendLine("stage_durations_may_overlap_not_additive=true dominant_stage=highest_mean_share ties_follow_stage_metrics_order")
    appendLine("extra_frame_fields=FIRST_DRAW_FRAME,VSYNC_TIMESTAMP,DEADLINE,FRAME_TIMELINE_VSYNC_ID")
    appendLine("unmeasured_metric=Android_FrameMetrics_UNSET_minus_1")
    appendLine("privacy=no_addresses_accounts_passwords_tokens_titles_search_terms_media_ids_request_urls_coordinates upload=false")
    appendLine("vsync_interval_may_include_idle_time=true frame_indices=zero_based_session_global")
    appendLine("session_start_utc_epoch_ms=${log.startedAtEpochMillis}")
    appendLine("session_duration_ms=${relative(log.endedAtNanos)} frame_budget_ms=${milliseconds(log.frameBudgetNanos.toDouble())}")
    appendLine("frames_seen=${log.totalFrames} frames_retained=${log.frames.size} frames_overwritten=${log.totalFrames - log.frames.size}")
    appendLine("transitions_seen=${log.totalTransitions} transitions_retained=${log.transitions.size} gestures_seen=${log.totalGestures} gestures_retained=${log.gestures.size}")
    append("SESSION")
    summary(log.summarize())
    for (transition in log.transitions) {
        val gesture = log.gestures.firstOrNull { it.index == transition.gestureIndex }
        append("PAGE index=${transition.index} utc_epoch_ms=${log.startedAtEpochMillis + (transition.startNanos - log.startedAtNanos) / 1_000_000}")
        append(" from=${transition.from.name} to=${transition.to.name} start_ms=${relative(transition.startNanos)} end_ms=${relative(transition.endNanos)}")
        append(" cancelled=${transition.cancelled} finger_ms=")
        append(gesture?.let { milliseconds((it.endNanos - it.startNanos).toDouble()) } ?: "unmeasured")
        summary(log.summarize(log.framesFor(transition)))
    }
    for (gesture in log.gestures) {
        appendLine("GESTURE index=${gesture.index} start_ms=${relative(gesture.startNanos)} end_ms=${relative(gesture.endNanos)} finger_ms=${milliseconds((gesture.endNanos - gesture.startNanos).toDouble())} cancelled=${gesture.cancelled}")
    }
    var previousVsync: Long? = null
    for (frame in log.frames) {
        val interval = previousVsync?.let { milliseconds((frame.atNanos - it).toDouble()) } ?: "unmeasured"
        append("FRAME index=${frame.index} at_ms=${relative(frame.atNanos)} frame_ms=${milliseconds(frame.durationNanos.toDouble())}")
        append(" vsync_interval_ms=$interval jank=${frame.durationNanos > log.frameBudgetNanos} dropped_reports=${frame.droppedReports}")
        for (stage in OperationFrameStage.entries) {
            append(" ").append(stage.logField).append("=").append(durationOrUnmeasured(frame.stageDurationNanos(stage)))
        }
        append(" first_draw_frame=").append(when {
            frame.firstDrawFrame < 0 -> "unmeasured"
            frame.firstDrawFrame == 0 -> "false"
            else -> "true"
        })
        append(" vsync_timestamp_ms=").append(timestampOrUnmeasured(frame.vsyncTimestampNanos))
        append(" deadline_timestamp_ms=").append(timestampOrUnmeasured(frame.deadlineNanos))
        append(" frame_timeline_vsync_id=").append(frame.frameTimelineVsyncId)
        appendLine()
        previousVsync = frame.atNanos
    }
}
