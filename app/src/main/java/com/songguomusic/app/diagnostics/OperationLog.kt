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

    @Synchronized fun frame(vsyncNanos: Long, totalDurationNanos: Long, droppedReports: Int) {
        if (!enabled || vsyncNanos < startedAtNanos || totalDurationNanos < 0) return
        val index = (frameCount % frameTimes.size).toInt()
        frameTimes[index] = vsyncNanos
        frameDurations[index] = totalDurationNanos
        frameDropped[index] = droppedReports.coerceAtLeast(0)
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
                OperationFrame(id, frameTimes[index], frameDurations[index], frameDropped[index])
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

internal data class OperationFrame(val index: Long, val atNanos: Long, val durationNanos: Long, val droppedReports: Int)
internal data class OperationGesture(val index: Long, val startNanos: Long, val endNanos: Long, val cancelled: Boolean)
internal data class OperationTransition(
    val index: Long, val from: OperationPage, val to: OperationPage, val startNanos: Long,
    val endNanos: Long, val gestureIndex: Long, val cancelled: Boolean,
)
internal data class OperationFrameSummary(
    val count: Int, val averageNanos: Double, val maximumNanos: Long,
    val worstFrameIndex: Long?, val jankFrameIndices: List<Long>,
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
        val worst = samples.maxByOrNull { it.durationNanos }
        return OperationFrameSummary(samples.size, samples.map { it.durationNanos.toDouble() }.average().let {
            if (it.isNaN()) 0.0 else it
        }, worst?.durationNanos ?: 0L, worst?.index,
            samples.filter { it.durationNanos > frameBudgetNanos }.map { it.index })
    }
}

/** An explicit numeric/enum format: it cannot contain URLs, routes, titles, account or exception text. */
internal fun formatOperationLog(log: OperationLogSnapshot): String = buildString {
    fun milliseconds(nanos: Double) = String.format(Locale.ROOT, "%.3f", nanos / 1_000_000.0)
    fun relative(nanos: Long) = milliseconds((nanos - log.startedAtNanos).toDouble())
    fun summary(value: OperationFrameSummary) {
        append(" frames=").append(value.count)
        append(" avg_frame_ms=").append(milliseconds(value.averageNanos))
        append(" max_frame_ms=").append(milliseconds(value.maximumNanos.toDouble()))
        append(" worst_frame=").append(value.worstFrameIndex ?: "unmeasured")
        append(" jank_frames=").append(value.jankFrameIndices.joinToString(","))
        appendLine()
    }
    appendLine("MOLI_OPERATION_LOG_V1")
    appendLine("local_only=true page_labels=fixed_enum timestamps=UTC_epoch_and_monotonic_relative_ms")
    appendLine("frame_metric=Android_FrameMetrics_TOTAL_DURATION jank=duration_above_refresh_budget")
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
        appendLine("FRAME index=${frame.index} at_ms=${relative(frame.atNanos)} frame_ms=${milliseconds(frame.durationNanos.toDouble())} vsync_interval_ms=$interval jank=${frame.durationNanos > log.frameBudgetNanos} dropped_reports=${frame.droppedReports}")
        previousVsync = frame.atNanos
    }
}
