package com.songguomusic.app.util

import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import org.junit.Assert.*
import org.junit.Test

class ArtworkNetworkLimitTest {
    @Test fun resizingBoundsCompleteBodiesAcrossHostsWithoutCancellingActiveRequests() = runBlocking {
        val limit = ArtworkNetworkLimit(2)
        val entered = Channel<Int>(Channel.UNLIMITED)
        val release = Channel<Unit>(Channel.UNLIMITED)
        val jobs = (0..5).map { index -> launch(start = CoroutineStart.UNDISPATCHED) {
            limit.withPermit { entered.send(index); release.receive() }
        } }
        assertEquals(0, entered.receive()); assertEquals(1, entered.receive())
        assertTrue(entered.tryReceive().isFailure)
        limit.resize(4)
        withTimeout(2_000) { repeat(2) { entered.receive() } }
        assertTrue(entered.tryReceive().isFailure)
        limit.resize(1)
        repeat(3) { release.send(Unit) }
        repeat(4) { yield() }
        assertTrue(entered.tryReceive().isFailure)
        release.send(Unit)
        withTimeout(2_000) { entered.receive() }
        assertTrue(entered.tryReceive().isFailure)
        release.send(Unit)
        withTimeout(2_000) { entered.receive() }
        release.send(Unit)
        jobs.joinAll()
    }

    @Test fun cancellingAWaiterDoesNotLeakOrStealAPermit() = runBlocking {
        val limit = ArtworkNetworkLimit(1)
        val release = CompletableDeferred<Unit>()
        val holder = launch(start = CoroutineStart.UNDISPATCHED) { limit.withPermit { release.await() } }
        val waiter = launch(start = CoroutineStart.UNDISPATCHED) { limit.withPermit { fail("cancelled waiter admitted") } }
        waiter.cancelAndJoin()
        release.complete(Unit); holder.join()
        assertEquals(7, withTimeout(2_000) { limit.withPermit { 7 } })
    }

    @Test fun failureAndCancellationWhileReadingReleaseTheSlot() = runBlocking {
        val limit = ArtworkNetworkLimit(1)
        try { limit.withPermit<Unit> { error("body failure") }; fail() } catch (_: IllegalStateException) { }
        val holder = launch(start = CoroutineStart.UNDISPATCHED) { limit.withPermit { awaitCancellation() } }
        holder.cancelAndJoin()
        assertEquals(9, withTimeout(2_000) { limit.withPermit { 9 } })
    }
}
