package com.songguomusic.app.diagnostics

import org.junit.Assert.*
import org.junit.Test

class OperationLogTest {
    private val epoch = 1_800_000_000_000L
    private val origin = 1_000_000_000L
    private fun nanos(ms: Long) = origin + ms * 1_000_000L
    private fun recorder(frames: Int = 100, operations: Int = 10, gestures: Int = 10) =
        OperationLog(epoch, origin, 16_000_000L, frames, operations, gestures)

    private fun frame(
        log: OperationLog,
        atMs: Long,
        totalMs: Long,
        inputMs: Long = -1L,
        animationMs: Long = -1L,
        layoutMeasureMs: Long = -1L,
        drawMs: Long = -1L,
        syncMs: Long = -1L,
        commandIssueMs: Long = -1L,
        swapBuffersMs: Long = -1L,
        gpuMs: Long = -1L,
        unknownDelayMs: Long = -1L,
        firstDrawFrame: Int = -1,
        vsyncTimestampMs: Long = -1L,
        deadlineMs: Long = -1L,
        frameTimelineVsyncId: Long = -1L,
    ) {
        fun duration(value: Long) = if (value < 0L) value else value * 1_000_000L
        fun timestamp(value: Long) = if (value < 0L) value else nanos(value)
        log.frame(
            nanos(atMs), duration(totalMs), 0,
            animationDurationNanos = duration(animationMs),
            commandIssueDurationNanos = duration(commandIssueMs),
            drawDurationNanos = duration(drawMs),
            gpuDurationNanos = duration(gpuMs),
            inputHandlingDurationNanos = duration(inputMs),
            layoutMeasureDurationNanos = duration(layoutMeasureMs),
            swapBuffersDurationNanos = duration(swapBuffersMs),
            syncDurationNanos = duration(syncMs),
            unknownDelayDurationNanos = duration(unknownDelayMs),
            firstDrawFrame = firstDrawFrame,
            vsyncTimestampNanos = timestamp(vsyncTimestampMs),
            deadlineNanos = timestamp(deadlineMs),
            frameTimelineVsyncId = frameTimelineVsyncId,
        )
    }

    private fun OperationLogSnapshot.sessionLine(): String = formatOperationLog(this).lineSequence()
        .first { it.startsWith("SESSION ") }

    private fun OperationLogSnapshot.pageLine(index: Long = 0L): String = formatOperationLog(this).lineSequence()
        .first { it.startsWith("PAGE index=$index ") }

    private fun OperationLogSnapshot.frameLine(index: Long): String = formatOperationLog(this).lineSequence()
        .first { it.startsWith("FRAME index=$index ") }

    @Test fun stoppedRecorderRejectsEveryQueuedEvent() {
        val log = recorder()
        log.stop(nanos(10))
        log.frame(nanos(11), 1_000_000, 0)
        log.fingerDown(nanos(12))
        log.fingerUp(nanos(13))
        assertEquals(-1L, log.begin(OperationPage.HOME, OperationPage.LIBRARY, nanos(14)))
        log.finish(0, OperationPage.LIBRARY, nanos(20))
        val result = log.snapshot()
        assertEquals(0L, result.totalFrames)
        assertEquals(0L, result.totalTransitions)
        assertEquals(0L, result.totalGestures)
    }

    @Test fun everyAndroidFrameStageAndAvailableExtraFieldIsRetained() {
        val log = recorder()
        frame(log, 0, 40, inputMs = 4, animationMs = 5, layoutMeasureMs = 6, drawMs = 7,
            syncMs = 3, commandIssueMs = 2, swapBuffersMs = 8, gpuMs = 11, unknownDelayMs = 1,
            firstDrawFrame = 1, vsyncTimestampMs = 0, deadlineMs = 17,
            frameTimelineVsyncId = 987_654_321L)
        log.stop(nanos(50))
        val result = log.snapshot()
        val recorded = result.frames.single()
        assertEquals(4_000_000L, recorded.stageDurationNanos(OperationFrameStage.INPUT_HANDLING_DURATION))
        assertEquals(5_000_000L, recorded.stageDurationNanos(OperationFrameStage.ANIMATION_DURATION))
        assertEquals(6_000_000L, recorded.stageDurationNanos(OperationFrameStage.LAYOUT_MEASURE_DURATION))
        assertEquals(7_000_000L, recorded.stageDurationNanos(OperationFrameStage.DRAW_DURATION))
        assertEquals(3_000_000L, recorded.stageDurationNanos(OperationFrameStage.SYNC_DURATION))
        assertEquals(2_000_000L, recorded.stageDurationNanos(OperationFrameStage.COMMAND_ISSUE_DURATION))
        assertEquals(8_000_000L, recorded.stageDurationNanos(OperationFrameStage.SWAP_BUFFERS_DURATION))
        assertEquals(11_000_000L, recorded.stageDurationNanos(OperationFrameStage.GPU_DURATION))
        assertEquals(1_000_000L, recorded.stageDurationNanos(OperationFrameStage.UNKNOWN_DELAY_DURATION))
        assertEquals(1, recorded.firstDrawFrame)
        assertEquals(nanos(0), recorded.vsyncTimestampNanos)
        assertEquals(nanos(17), recorded.deadlineNanos)
        assertEquals(987_654_321L, recorded.frameTimelineVsyncId)
        val line = result.frameLine(0)
        assertTrue(line.contains("input_handling_ms=4.000"))
        assertTrue(line.contains("animation_ms=5.000"))
        assertTrue(line.contains("layout_measure_ms=6.000"))
        assertTrue(line.contains("draw_ms=7.000"))
        assertTrue(line.contains("sync_ms=3.000"))
        assertTrue(line.contains("command_issue_ms=2.000"))
        assertTrue(line.contains("swap_buffers_ms=8.000"))
        assertTrue(line.contains("gpu_ms=11.000"))
        assertTrue(line.contains("unknown_delay_ms=1.000"))
        assertTrue(line.contains("first_draw_frame=true"))
        assertTrue(line.contains("vsync_timestamp_ms=0.000"))
        assertTrue(line.contains("deadline_timestamp_ms=17.000"))
        assertTrue(line.contains("frame_timeline_vsync_id=987654321"))
    }

    @Test fun unsetStagesAreExcludedFromMeansAndFormatAsUnmeasured() {
        val log = recorder()
        frame(log, 0, 40, drawMs = 12, swapBuffersMs = 4)
        frame(log, 100, 20, drawMs = 20)
        log.stop(nanos(200))
        val result = log.snapshot()
        val summary = result.summarize()
        val draw = summary.stages.single { it.stage == OperationFrameStage.DRAW_DURATION }
        val swap = summary.stages.single { it.stage == OperationFrameStage.SWAP_BUFFERS_DURATION }
        val input = summary.stages.single { it.stage == OperationFrameStage.INPUT_HANDLING_DURATION }
        assertEquals(2, draw.measuredFrames)
        assertEquals(16_000_000.0, draw.averageNanos!!, 0.0)
        assertEquals(20_000_000L, draw.maximumNanos)
        assertEquals(53.333333333333336, draw.averageSharePercent!!, 1e-9)
        assertEquals(1, swap.measuredFrames)
        assertEquals(13.333333333333334, swap.averageSharePercent!!, 1e-9)
        assertEquals(0, input.measuredFrames)
        assertNull(input.averageNanos)
        assertNull(input.maximumNanos)
        assertNull(input.averageSharePercent)
        assertTrue(result.frameLine(0).contains("input_handling_ms=unmeasured"))
        assertTrue(result.sessionLine().contains("avg_input_handling_ms=unmeasured max_input_handling_ms=unmeasured input_handling_share_pct=unmeasured"))
        assertTrue(formatOperationLog(result).contains("measured_frames_exclude_UNSET"))
    }

    @Test fun dominantStageUsesMeanShareAndExplicitTieOrder() {
        val log = recorder()
        frame(log, 0, 40, drawMs = 18, swapBuffersMs = 6)
        frame(log, 100, 20, drawMs = 5, swapBuffersMs = 15)
        log.stop(nanos(200))
        val summary = log.snapshot().summarize()
        assertEquals(OperationFrameStage.DRAW_DURATION, summary.dominantStage)
        assertEquals(38.333333333333336, summary.dominantStageAverageSharePercent!!, 1e-9)
        assertTrue(formatOperationLog(log.snapshot()).contains("dominant_stage=DRAW_DURATION dominant_stage_share_pct=38.33"))
        val tied = OperationLog(epoch, origin, 16_000_000L).apply {
            frame(this, 0, 40, inputMs = 8, drawMs = 8)
            stop(nanos(50))
        }.snapshot().summarize()
        assertEquals(OperationFrameStage.INPUT_HANDLING_DURATION, tied.dominantStage)
        assertTrue(formatOperationLog(log.snapshot()).contains("ties_follow_stage_metrics_order"))
    }

    @Test fun allZeroDurationsHaveDefinedZeroShareInsteadOfNan() {
        val log = recorder()
        frame(log, 0, 0, drawMs = 0)
        log.stop(nanos(10))
        val summary = log.snapshot().summarize()
        assertEquals(OperationFrameStage.DRAW_DURATION, summary.dominantStage)
        assertEquals(0.0, summary.dominantStageAverageSharePercent!!, 0.0)
        assertTrue(log.snapshot().sessionLine().contains("dominant_stage_share_pct=0.00"))
    }

    @Test fun emptySummaryDoesNotInventAStageMeasurement() {
        val log = recorder()
        log.stop(nanos(10))
        val summary = log.snapshot().summarize()
        assertNull(summary.dominantStage)
        assertNull(summary.dominantStageAverageSharePercent)
        assertTrue(summary.stages.all { it.measuredFrames == 0 && it.averageNanos == null && it.maximumNanos == null })
        assertTrue(log.snapshot().sessionLine().contains("dominant_stage=unmeasured dominant_stage_share_pct=unmeasured"))
    }

    @Test fun stageRingOverwriteDoesNotMixOldAndNewValues() {
        val log = recorder(frames = 2)
        frame(log, 0, 30, drawMs = 3, gpuMs = 9)
        frame(log, 100, 40, drawMs = 4, gpuMs = 10)
        frame(log, 200, 50, drawMs = 5)
        log.stop(nanos(300))
        val result = log.snapshot()
        assertEquals(listOf(1L, 2L), result.frames.map { it.index })
        assertEquals(4_000_000L, result.frames[0].stageDurationNanos(OperationFrameStage.DRAW_DURATION))
        assertEquals(10_000_000L, result.frames[0].stageDurationNanos(OperationFrameStage.GPU_DURATION))
        assertEquals(5_000_000L, result.frames[1].stageDurationNanos(OperationFrameStage.DRAW_DURATION))
        assertEquals(-1L, result.frames[1].stageDurationNanos(OperationFrameStage.GPU_DURATION))
        assertTrue("FRAME line: ${result.frameLine(1)}", result.frameLine(1).contains("gpu_ms=10.000"))
        assertTrue(result.frameLine(2).contains("gpu_ms=unmeasured"))
    }

    @Test fun negativeFrameMetricsArePreservedAsUnsetAndRejectedBeforeWriting() {
        val log = recorder()
        frame(log, 0, 10, drawMs = -2, swapBuffersMs = -5, gpuMs = -1, firstDrawFrame = -1)
        log.frame(nanos(10), -1L, 0, drawDurationNanos = 99L)
        log.stop(nanos(20))
        val result = log.snapshot()
        assertEquals(1, result.frames.size)
        val recorded = result.frames.single()
        assertTrue(recorded.stageDurationsNanos.all { it == -1L || it == -2L || it == -5L })
        assertEquals(-1, recorded.firstDrawFrame)
        assertTrue(result.summarize().stages.all { it.measuredFrames == 0 })
        assertTrue(result.frameLine(0).contains("draw_ms=unmeasured"))
        assertTrue(result.frameLine(0).contains("swap_buffers_ms=unmeasured"))
    }

    @Test fun frameCaptureMatchesSequentialStageReferenceUnderConcurrentDelivery() {
        val log = recorder(frames = 40)
        val threads = List(4) { worker -> Thread {
            repeat(10) { index ->
                val input = worker * 10L + index
                log.frame(
                    vsyncNanos = nanos(input),
                    totalDurationNanos = 40_000_000L,
                    droppedReports = 0,
                    inputHandlingDurationNanos = input * 1_000_000L,
                    drawDurationNanos = 40_000_000L,
                )
            }
        } }
        threads.forEach(Thread::start)
        threads.forEach(Thread::join)
        log.stop(nanos(100))
        val result = log.snapshot()
        assertEquals(40, result.totalFrames)
        assertEquals(40, result.frames.size)
        assertEquals((0L until 40L).toList(), result.frames.map { it.index })
        assertEquals(40, result.frames.count { it.stageDurationNanos(OperationFrameStage.DRAW_DURATION) == 40_000_000L })
        for (frame in result.frames) {
            val input = frame.stageDurationNanos(OperationFrameStage.INPUT_HANDLING_DURATION)
            assertTrue("Frame ${frame.index} input_ms=$input", input in 0L until 40_000_000L)
            assertEquals(40_000_000L, frame.stageDurationNanos(OperationFrameStage.DRAW_DURATION))
            assertEquals("Frame ${frame.index} timestamp/stage mismatch", nanos(input / 1_000_000L), frame.atNanos)
        }
        assertEquals((0L until 40L).toList(), result.frames.map {
            it.stageDurationNanos(OperationFrameStage.INPUT_HANDLING_DURATION) / 1_000_000L
        }.sorted())
    }

    @Test fun averageMaximumAndExactJankIndicesUseRealFrameDuration() {
        val log = recorder()
        listOf(8L, 17L, 41L).forEachIndexed { index, duration ->
            log.frame(nanos(index * 100L), duration * 1_000_000, 0)
        }
        log.stop(nanos(300))
        val summary = log.snapshot().summarize()
        assertEquals(3, summary.count)
        assertEquals(22_000_000.0, summary.averageNanos, 0.0)
        assertEquals(41_000_000L, summary.maximumNanos)
        assertEquals(2L, summary.worstFrameIndex)
        assertEquals(listOf(1L, 2L), summary.jankFrameIndices)
    }

    @Test fun refreshBudgetBoundaryIsNotJank() {
        val log = recorder()
        log.frame(nanos(0), 16_000_000, 0)
        log.frame(nanos(1000), 16_000_001, 0)
        log.stop(nanos(1100))
        assertEquals(listOf(1L), log.snapshot().summarize().jankFrameIndices)
    }

    @Test fun idleVsyncGapDoesNotCreateFalseFrameCost() {
        val log = recorder()
        log.frame(nanos(0), 3_000_000, 0)
        log.frame(nanos(10_000), 4_000_000, 0)
        log.stop(nanos(10_100))
        val result = log.snapshot()
        assertTrue(result.summarize().jankFrameIndices.isEmpty())
        assertTrue(formatOperationLog(result).contains("vsync_interval_ms=10000.000"))
    }

    @Test fun gestureStartsBeforePageChangeAndIsLinkedThroughFingerUp() {
        val log = recorder()
        log.fingerDown(nanos(20))
        log.horizontalMotion()
        log.frame(nanos(25), 17_000_000, 0)
        val transition = log.begin(OperationPage.HOME, OperationPage.LIBRARY, nanos(30))
        log.fingerUp(nanos(80))
        log.finish(transition, OperationPage.LIBRARY, nanos(110))
        log.stop(nanos(120))
        val result = log.snapshot()
        assertEquals(nanos(20), result.transitions.single().startNanos)
        assertEquals(0L, result.transitions.single().gestureIndex)
        assertEquals(60_000_000L, result.gestures.single().endNanos - result.gestures.single().startNanos)
        assertEquals(1, result.framesFor(result.transitions.single()).size)
        assertTrue(formatOperationLog(result).contains("from=HOME to=LIBRARY"))
        assertTrue(formatOperationLog(result).contains("finger_ms=60.000"))
    }

    @Test fun clickReleasedBeforeNavigationCanStillLinkItsFingerDuration() {
        val log = recorder()
        log.fingerDown(nanos(10))
        log.horizontalMotion()
        log.fingerUp(nanos(40))
        log.begin(OperationPage.HOME, OperationPage.PLAYER, nanos(50))
        log.stop(nanos(100))
        assertEquals(0L, log.snapshot().transitions.single().gestureIndex)
    }

    @Test fun tapAndVerticalTouchAreNotLoggedAsSwipeDuration() {
        val log = recorder()
        log.fingerDown(nanos(10))
        log.fingerUp(nanos(40))
        log.begin(OperationPage.HOME, OperationPage.PLAYER, nanos(50))
        log.stop(nanos(100))
        assertTrue(log.snapshot().gestures.isEmpty())
        assertTrue(formatOperationLog(log.snapshot()).contains("finger_ms=unmeasured"))
    }

    @Test fun oldTouchIsNotAttributedToProgrammaticNavigation() {
        val log = recorder()
        log.fingerDown(nanos(10))
        log.horizontalMotion()
        log.fingerUp(nanos(40))
        log.begin(OperationPage.HOME, OperationPage.PLAYER, nanos(900))
        log.stop(nanos(1000))
        assertTrue(formatOperationLog(log.snapshot()).contains("finger_ms=unmeasured"))
    }

    @Test fun transitionIncludesFrameSpanningItsStartButExcludesUnrelatedFrames() {
        val log = recorder()
        log.frame(nanos(0), 5_000_000, 0)
        log.frame(nanos(10), 20_000_000, 0)
        val transition = log.begin(OperationPage.HOME, OperationPage.LIBRARY, nanos(20))
        log.frame(nanos(40), 5_000_000, 0)
        log.finish(transition, OperationPage.LIBRARY, nanos(50))
        log.frame(nanos(60), 5_000_000, 0)
        log.stop(nanos(70))
        val result = log.snapshot()
        assertEquals(listOf(1L, 2L), result.framesFor(result.transitions.single()).map { it.index })
    }

    @Test fun abortedSwipeAndInterruptedTransitionAreExplicit() {
        val log = recorder()
        val cancelled = log.begin(OperationPage.HOME, OperationPage.LIBRARY, nanos(10))
        log.finish(cancelled, OperationPage.HOME, nanos(20))
        log.begin(OperationPage.HOME, OperationPage.PLAYER, nanos(30))
        log.stop(nanos(40))
        assertTrue(log.snapshot().transitions.all { it.cancelled })
    }

    @Test fun stoppingClosesHeldFingerWithoutNegativeTime() {
        val log = recorder()
        log.fingerDown(nanos(20))
        log.horizontalMotion()
        log.stop(nanos(10))
        val gesture = log.snapshot().gestures.single()
        assertEquals(gesture.startNanos, gesture.endNanos)
        assertTrue(gesture.cancelled)
    }

    @Test fun boundedRingsRetainRecentSamplesAndReportLostHistory() {
        val log = recorder(frames = 2, operations = 2, gestures = 2)
        repeat(4) { index ->
            log.fingerDown(nanos(index * 100L))
            log.horizontalMotion()
            log.fingerUp(nanos(index * 100L + 1))
            val transition = log.begin(OperationPage.HOME, OperationPage.LIBRARY, nanos(index * 100L + 2))
            log.frame(nanos(index * 100L + 3), 1_000_000, index)
            log.finish(transition, OperationPage.LIBRARY, nanos(index * 100L + 4))
        }
        log.stop(nanos(500))
        val result = log.snapshot()
        assertEquals(listOf(2L, 3L), result.frames.map { it.index })
        assertEquals(listOf(2L, 3L), result.transitions.map { it.index })
        assertEquals(listOf(2L, 3L), result.gestures.map { it.index })
        assertTrue(formatOperationLog(result).contains("frames_seen=4 frames_retained=2 frames_overwritten=2"))
    }

    @Test fun staleCompletionCannotOverwriteNewRingEntry() {
        val log = recorder(operations = 1)
        val stale = log.begin(OperationPage.HOME, OperationPage.LIBRARY, nanos(0))
        val current = log.begin(OperationPage.LIBRARY, OperationPage.SETTINGS, nanos(10))
        log.finish(stale, OperationPage.OTHER, nanos(20))
        log.finish(current, OperationPage.SETTINGS, nanos(30))
        log.stop(nanos(40))
        assertEquals(OperationPage.SETTINGS, log.snapshot().transitions.single().to)
    }

    @Test fun invalidFrameMetricsAreRejectedAndDroppedReportCountIsExplicit() {
        val log = recorder()
        log.frame(origin - 1, 10, 0)
        log.frame(origin, -1, 0)
        log.frame(origin, 10, 2)
        log.stop(nanos(10))
        assertEquals(1, log.snapshot().frames.size)
        assertTrue(formatOperationLog(log.snapshot()).contains("dropped_reports=2"))
    }

    @Test fun formatHasUtcTimeAndNoSensitiveFieldsEvenForUntrustedRouteInput() {
        val secrets = listOf("https://private.navidrome.example", "account-alice", "p@ssword", "u=alice&t=token", "song-secret-title")
        val log = recorder()
        for (secret in secrets) {
            val page = operationPageForRoute(secret, 0)
            assertEquals(OperationPage.OTHER, page)
            val transition = log.begin(OperationPage.HOME, page, nanos(10))
            log.finish(transition, page, nanos(20))
        }
        log.stop(nanos(30))
        val text = formatOperationLog(log.snapshot())
        assertTrue(text.contains("session_start_utc_epoch_ms=$epoch"))
        for (secret in secrets) assertFalse(text.contains(secret))
        for (field in listOf("username=", "password=", "server=", "url=", "token=", "account=", "song_title=")) {
            assertFalse(text.contains(field))
        }
    }

    @Test fun readableSessionAndPageSummariesUseTheSameStageDefinition() {
        val log = recorder()
        frame(log, 0, 30, inputMs = 3, animationMs = 2, layoutMeasureMs = 4, drawMs = 8,
            syncMs = 2, commandIssueMs = 1, swapBuffersMs = 5, gpuMs = 12, unknownDelayMs = 1,
            firstDrawFrame = 1, vsyncTimestampMs = 0, deadlineMs = 30,
            frameTimelineVsyncId = 42L)
        val transition = log.begin(OperationPage.HOME, OperationPage.LIBRARY, nanos(5))
        frame(log, 40, 50, inputMs = 7, animationMs = 5, layoutMeasureMs = 8, drawMs = 12,
            syncMs = 4, commandIssueMs = 2, swapBuffersMs = 7, gpuMs = 20, unknownDelayMs = 2,
            firstDrawFrame = 0, vsyncTimestampMs = 40, deadlineMs = 60,
            frameTimelineVsyncId = 43L)
        log.finish(transition, OperationPage.LIBRARY, nanos(60))
        log.stop(nanos(100))
        val result = log.snapshot()
        val text = formatOperationLog(result)
        assertTrue(text.startsWith("MOLI_OPERATION_LOG_V2\n"))
        assertTrue(text.contains("local_only=true"))
        assertTrue(text.contains("stage_share_definition=measured_stage_mean_ms_div_group_mean_TOTAL_DURATION_ms_x100 measured_frames_exclude_UNSET"))
        assertTrue(text.contains("stage_durations_may_overlap_not_additive=true dominant_stage=highest_mean_share ties_follow_stage_metrics_order"))
        assertTrue(text.contains("extra_frame_fields=FIRST_DRAW_FRAME,VSYNC_TIMESTAMP,DEADLINE,FRAME_TIMELINE_VSYNC_ID"))
        assertTrue(text.contains("privacy=no_addresses_accounts_passwords_tokens_titles_search_terms_media_ids_request_urls_coordinates upload=false"))
        val session = result.sessionLine()
        assertTrue(session.contains("frames=2 avg_frame_ms=40.000 max_frame_ms=50.000 worst_frame=1"))
        assertTrue(session.contains("measured_input_handling_frames=2 avg_input_handling_ms=5.000 max_input_handling_ms=7.000 input_handling_share_pct=12.50"))
        assertTrue(session.contains("measured_animation_frames=2 avg_animation_ms=3.500 max_animation_ms=5.000 animation_share_pct=8.75"))
        assertTrue(session.contains("measured_layout_measure_frames=2 avg_layout_measure_ms=6.000 max_layout_measure_ms=8.000 layout_measure_share_pct=15.00"))
        assertTrue(session.contains("measured_draw_frames=2 avg_draw_ms=10.000 max_draw_ms=12.000 draw_share_pct=25.00"))
        assertTrue(session.contains("measured_sync_frames=2 avg_sync_ms=3.000 max_sync_ms=4.000 sync_share_pct=7.50"))
        assertTrue(session.contains("measured_command_issue_frames=2 avg_command_issue_ms=1.500 max_command_issue_ms=2.000 command_issue_share_pct=3.75"))
        assertTrue(session.contains("measured_swap_buffers_frames=2 avg_swap_buffers_ms=6.000 max_swap_buffers_ms=7.000 swap_buffers_share_pct=15.00"))
        assertTrue(session.contains("measured_gpu_frames=2 avg_gpu_ms=16.000 max_gpu_ms=20.000 gpu_share_pct=40.00"))
        assertTrue(session.contains("measured_unknown_delay_frames=2 avg_unknown_delay_ms=1.500 max_unknown_delay_ms=2.000 unknown_delay_share_pct=3.75"))
        assertTrue(session.contains("dominant_stage=GPU_DURATION dominant_stage_share_pct=40.00"))
        val page = result.pageLine()
        assertTrue(page.contains("from=HOME to=LIBRARY"))
        assertTrue("PAGE line: $page", page.contains("frames=2 avg_frame_ms=40.000 max_frame_ms=50.000"))
        assertTrue(page.contains("measured_draw_frames=2 avg_draw_ms=10.000 max_draw_ms=12.000 draw_share_pct=25.00"))
        assertTrue(page.contains("dominant_stage=GPU_DURATION dominant_stage_share_pct=40.00"))
        assertTrue(result.frameLine(0).contains("first_draw_frame=true"))
        assertTrue(result.frameLine(1).contains("first_draw_frame=false"))
    }

    @Test fun routeMappingUsesOnlyKnownTemplates() {
        assertEquals(OperationPage.SETTINGS, operationPageForRoute("root", 3))
        assertEquals(OperationPage.LIBRARY, operationPageForRoute("library/detail/{localCatalogKey}", 0))
        assertEquals(OperationPage.ARTIST, operationPageForRoute("catalog_artist?ref={ref}", 0))
        assertEquals(OperationPage.PLAYLIST, operationPageForRoute("platform_playlist/{source}/{playlistId}", 0))
        assertEquals(OperationPage.OTHER, operationPageForRoute("platform_playlist/navidrome/private-playlist", 0))
        assertEquals(OperationPage.OTHER, operationPageForRoute(null, 100))
    }

    @Test fun emptyRecordingReportsUnmeasuredRatherThanFakeGoodFrames() {
        val log = recorder()
        log.stop(nanos(10))
        val result = log.snapshot()
        assertEquals(0.0, result.summarize().averageNanos, 0.0)
        assertNull(result.summarize().worstFrameIndex)
        assertTrue(formatOperationLog(result).contains("worst_frame=unmeasured"))
    }

    @Test(expected = IllegalStateException::class)
    fun liveSessionCannotBeSnapshottedOnAFrameThread() {
        recorder().snapshot()
    }

    @Test fun concurrentFrameDeliveryAndStopRemainsConsistent() {
        val log = recorder(frames = 2000)
        val threads = List(4) { worker -> Thread {
            repeat(500) { index -> log.frame(nanos(worker * 500L + index), 8_000_000, 0) }
        } }
        threads.forEach(Thread::start)
        threads.forEach(Thread::join)
        log.stop(nanos(3000))
        assertEquals(2000, log.snapshot().frames.size)
        assertEquals(2000, log.snapshot().frames.map { it.index }.distinct().size)
    }
}
