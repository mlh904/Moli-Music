package com.songguomusic.app.util

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.junit.Assert.*
import org.junit.Test

class ArtworkMotionGateTest {
    @Test fun newWorkWaitsForEveryActivePagerOwner() = runBlocking {
        val gate = ArtworkMotionGate()
        val first = Any()
        val second = Any()
        gate.hold(first)
        gate.hold(second)
        var started = false
        val job = launch(start = CoroutineStart.UNDISPATCHED) {
            gate.deferDuringMotion { started = true }
        }
        assertFalse(started)
        gate.release(first)
        yield()
        assertFalse(started)
        gate.release(second)
        job.join()
        assertTrue(started)
    }

    @Test fun inFlightCompletionWaitsForMotionWithoutRepeatingTheRequest() = runBlocking {
        val gate = ArtworkMotionGate()
        val response = CompletableDeferred<Int>()
        val owner = Any()
        var requests = 0
        var delivered: Int? = null
        val job = launch(start = CoroutineStart.UNDISPATCHED) {
            delivered = gate.deferDuringMotion { requests++; response.await() }
        }
        gate.hold(owner)
        response.complete(42)
        yield()
        assertEquals(1, requests)
        assertNull(delivered)
        gate.release(owner)
        job.join()
        assertEquals(42, delivered)
        assertEquals(1, requests)
    }

    @Test fun cancellationDoesNotLaunchDeferredWorkOrReleaseAnotherOwner() = runBlocking {
        val gate = ArtworkMotionGate()
        val owner = Any()
        gate.hold(owner)
        var requests = 0
        val cancelled = launch(start = CoroutineStart.UNDISPATCHED) {
            gate.deferDuringMotion { requests++ }
        }
        cancelled.cancelAndJoin()
        val next = launch(start = CoroutineStart.UNDISPATCHED) {
            gate.deferDuringMotion { requests++ }
        }
        assertEquals(0, requests)
        gate.release(owner)
        next.join()
        assertEquals(1, requests)
    }

    @Test fun cancelledCompletedImageIsNeverPublishedAfterRelease() = runBlocking {
        val gate = ArtworkMotionGate()
        val response = CompletableDeferred<Int>()
        val owner = Any()
        var delivered = false
        val job = launch(start = CoroutineStart.UNDISPATCHED) {
            gate.deferDuringMotion { response.await() }
            delivered = true
        }
        gate.hold(owner)
        response.complete(1)
        yield()
        job.cancelAndJoin()
        gate.release(owner)
        yield()
        assertFalse(delivered)
        gate.awaitIdle()
    }
}
