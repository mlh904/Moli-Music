package com.songguomusic.app.ui.motion

import com.songguomusic.app.util.ArtworkMotionGate
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.junit.Assert.*
import org.junit.Test

class RootPagerWorkPolicyTest {
    @Test fun idleFractionalPageReleasesArtworkAndAllowsVisualPreparationWithoutRefreshingData() = runBlocking {
        val gate = ArtworkMotionGate()
        val owner = Any()
        gate.hold(owner)
        var imagesResumed = false
        val image = launch(start = CoroutineStart.UNDISPATCHED) { gate.awaitIdle(); imagesResumed = true }
        val partial = RootPagerWorkState(scrolling = false, exactPage = null)
        assertTrue(partial.prepareVisuals)
        val dataPage = prepareRootPagerDataWork(partial, gate, owner,
            unchanged = { true }, awaitFrame = { fail("Idle unaligned pages must release artwork immediately") })
        image.join()
        assertTrue(imagesResumed)
        assertEquals(-1, dataPage)
        var frames = 0
        assertTrue(awaitRootPagerIdleFrames({ partial.prepareVisuals }) { frames++ })
        assertEquals(2, frames)
    }

    @Test fun actualScrollingBlocksNewArtworkAndVisualPreparation() = runBlocking {
        val gate = ArtworkMotionGate()
        val owner = Any()
        val moving = RootPagerWorkState(scrolling = true, exactPage = null)
        assertFalse(moving.prepareVisuals)
        assertEquals(-1, prepareRootPagerDataWork(moving, gate, owner,
            unchanged = { true }, awaitFrame = { fail("Moving pages must not start a settling timer") }))
        var resumed = false
        val image = launch(start = CoroutineStart.UNDISPATCHED) { gate.awaitIdle(); resumed = true }
        assertFalse(resumed)
        gate.release(owner)
        image.join()
    }

    @Test fun exactPageWaitsTwoDisplayFramesBeforeDataAndArtworkResume() = runBlocking {
        val gate = ArtworkMotionGate()
        val owner = Any()
        val frames = Channel<Unit>(Channel.UNLIMITED)
        var dataPage = -1
        val prepare = launch(start = CoroutineStart.UNDISPATCHED) {
            dataPage = prepareRootPagerDataWork(RootPagerWorkState(false, 2), gate, owner,
                unchanged = { true }, awaitFrame = { frames.receive() })
        }
        var artworkReady = false
        val image = launch(start = CoroutineStart.UNDISPATCHED) { gate.awaitIdle(); artworkReady = true }
        frames.send(Unit)
        yield()
        assertEquals(-1, dataPage)
        assertFalse(artworkReady)
        frames.send(Unit)
        prepare.join()
        image.join()
        assertEquals(2, dataPage)
        assertTrue(artworkReady)
    }

    @Test fun resumedMotionAbortsSettlingWithoutPublishingThePreviousPage() = runBlocking {
        val gate = ArtworkMotionGate()
        val owner = Any()
        var unchanged = true
        var frames = 0
        val page = prepareRootPagerDataWork(RootPagerWorkState(false, 1), gate, owner,
            unchanged = { unchanged }, awaitFrame = { frames++; unchanged = false })
        assertEquals(-1, page)
        assertEquals(1, frames)
        var resumed = false
        val image = launch(start = CoroutineStart.UNDISPATCHED) { gate.awaitIdle(); resumed = true }
        assertFalse(resumed)
        prepareRootPagerDataWork(RootPagerWorkState(false, null), gate, owner,
            unchanged = { true }, awaitFrame = { fail("Idle recovery must release the hold") })
        image.join()
        assertTrue(resumed)
    }
}
