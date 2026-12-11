package com.songguomusic.app.ui.motion

import androidx.compose.foundation.gestures.ScrollableState
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class RootPagerTransitionTest {
    @Test fun foregroundFadeStaysBoundedAndFollowsReversal() {
        for (step in 0..1000) {
            val position = step / 1000f
            val old = rootPagerPageAlpha(-position)
            val next = rootPagerPageAlpha(1f - position)
            assertEquals(1f, old + next, .00001f)
            assertTrue(maxOf(old, next) >= .5f)
            assertEquals(old, rootPagerPageAlpha(position), 0f)
        }
        assertEquals(1f, rootPagerPageAlpha(0f), 0f)
        assertEquals(0f, rootPagerPageAlpha(2f), 0f)
        assertEquals(1f, rootPagerPageAlpha(Float.NaN), 0f)
        assertEquals(200, RootTabTransitionMillis)
    }

    @Test fun warmPathWaitsForLayoutAndTrimsAfterCompletion() = runBlocking {
        val preparation = RootPagerPagePreparation()
        var frames = 0
        var moved = false
        preparation.withPreparedPages(0, 3, awaitFrame = {
            assertEquals(3, preparation.radius)
            assertFalse(moved)
            frames++
        }) {
            assertEquals(2, frames)
            moved = true
        }
        assertTrue(moved)
        assertEquals(RootPagerBeyondViewportPageCount, preparation.radius)
        assertEquals(1, rootPagerPreparationRadius(2, null))
        assertEquals(1, rootPagerPreparationRadius(2, 2))
    }

    @Test fun cancelledOlderTripCannotTrimItsReplacement() = runBlocking {
        val preparation = RootPagerPagePreparation()
        val newFrames = Channel<Unit>(Channel.UNLIMITED)
        val old = launch(start = CoroutineStart.UNDISPATCHED) {
            preparation.withPreparedPages(0, 3, awaitFrame = { }) { awaitCancellation() }
        }
        val replacement = launch(start = CoroutineStart.UNDISPATCHED) {
            preparation.withPreparedPages(0, 2, awaitFrame = { newFrames.receive() }) { }
        }
        old.cancelAndJoin()
        assertEquals(2, preparation.radius)
        newFrames.send(Unit)
        newFrames.send(Unit)
        replacement.join()
        assertEquals(RootPagerBeyondViewportPageCount, preparation.radius)
    }

    @Test fun cancellationBeforeWarmupNeverMovesAndReleasesBudget() = runBlocking {
        val preparation = RootPagerPagePreparation()
        var moved = false
        val request = launch(start = CoroutineStart.UNDISPATCHED) {
            preparation.withPreparedPages(0, 3, awaitFrame = { awaitCancellation() }) { moved = true }
        }
        request.cancelAndJoin()
        assertFalse(moved)
        assertEquals(RootPagerBeyondViewportPageCount, preparation.radius)
    }

    @Test fun aNewPointerMutationCanCancelWarmupBeforeItMoves() = runBlocking {
        val state = ScrollableState { it }
        val preparation = RootPagerPagePreparation()
        var moved = false
        val request = launch(start = CoroutineStart.UNDISPATCHED) {
            withRootPagerUserScrollOwnership(state) {
                preparation.withPreparedPages(0, 3, awaitFrame = { awaitCancellation() }) { moved = true }
            }
        }
        assertTrue(state.isScrollInProgress)
        withRootPagerUserScrollOwnership(state) { scrollBy(12f) }
        request.join()
        assertTrue(request.isCancelled)
        assertFalse(moved)
        assertEquals(RootPagerBeyondViewportPageCount, preparation.radius)
    }

}
