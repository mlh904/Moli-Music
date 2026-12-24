package com.songguomusic.app.ui.screens.settings

import com.songguomusic.app.BuildConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReleaseNotesTest {
    @Test fun releaseNotesMatchTheCurrentVersionAndStayMoliBranded() {
        assertEquals(BuildConfig.VERSION_NAME, ReleaseNotes.CURRENT_VERSION)
        assertEquals(ReleaseNotes.CURRENT_VERSION, ReleaseNotes.current.version)
        val text = ReleaseNotes.current.plainText
        assertTrue(text.startsWith("Moli Music "))
        assertTrue(text.contains("继续上次播放"))
        assertTrue(text.contains("启动自动播放"))
        assertFalse(text.contains("松果"))
    }
}
