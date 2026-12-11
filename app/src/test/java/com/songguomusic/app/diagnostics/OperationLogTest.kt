package com.songguomusic.app.diagnostics

import org.junit.Assert.*
import org.junit.Test

class OperationLogTest {
    private val epoch = 1_800_000_000_000L
    private val origin = 1_000_000_000L
    private fun nanos(ms: Long) = origin + ms * 1_000_000L
    private fun recorder(frames: Int = 100, operations: Int = 10, gestures: Int = 10) =
        OperationLog(epoch, origin, 16_000_000L, frames, operations, gestures)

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
