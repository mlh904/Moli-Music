package com.songguomusic.app.player

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StartupAutoplayTest {
    @Test fun defaultOffRestoresWithoutPlaying() {
        assertFalse(shouldAutoplayRestoredSession(false, false, false, true))
        assertFalse(shouldAutoplayRestoredSession(false, false, false, false))
    }

    @Test fun enabledPlaysOnlyAnUnhandledUnsuppressedRestoredSong() {
        assertTrue(shouldAutoplayRestoredSession(true, false, false, true))
        assertFalse(shouldAutoplayRestoredSession(true, true, false, true))
        assertFalse(shouldAutoplayRestoredSession(true, false, true, true))
        assertFalse(shouldAutoplayRestoredSession(true, false, false, false))
    }
}
