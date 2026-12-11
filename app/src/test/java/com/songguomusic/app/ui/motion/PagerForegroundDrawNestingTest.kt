package com.songguomusic.app.ui.motion

import org.junit.Assert.*
import org.junit.Test

class PagerForegroundDrawNestingTest {
    @Test fun nestedForegroundReceivesPageFadeOnlyOnce() {
        val nesting = PagerForegroundDrawNesting()
        nesting.draw(.4f) { parent ->
            assertEquals(.4f, parent, 0f)
            nesting.draw(.4f) { child -> assertEquals(1f, child, 0f) }
        }
        nesting.draw(.7f) { sibling -> assertEquals(.7f, sibling, 0f) }
        nesting.draw(1f) {
            nesting.draw(.2f) { child -> assertEquals(.2f, child, 0f) }
        }
    }

    @Test fun failedDrawDoesNotLeaveFollowingFramesInsideAnOldFade() {
        val nesting = PagerForegroundDrawNesting()
        try { nesting.draw(.3f) { error("Draw failed") } } catch (_: IllegalStateException) { }
        nesting.draw(.8f) { assertEquals(.8f, it, 0f) }
    }

    @Test fun alphaRemainsFiniteAndClamped() {
        val nesting = PagerForegroundDrawNesting()
        nesting.draw(Float.NaN) { assertEquals(1f, it, 0f) }
        nesting.draw(-1f) { assertEquals(0f, it, 0f) }
        nesting.draw(2f) { assertEquals(1f, it, 0f) }
    }
}
