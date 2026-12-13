package com.songguomusic.app.ui.screens.christmas

import com.songguomusic.app.data.model.LyricDocument
import com.songguomusic.app.data.model.LyricLine
import com.songguomusic.app.ui.screens.player.PlayingLyricsState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ChristmasRibbonTest {
    @Test fun damagedOrPlaceholderLinesDisappearWithoutSuppressingTheNextLine() {
        for (invalid in listOf("暂无歌词", "坏\uFFFD字", "坏\u0000字", "\uD800", "\uDC00")) {
            val state = PlayingLyricsState("song", LyricDocument(listOf(
                LyricLine(100, invalid), LyricLine(200, "雪の夜 🎄"),
            )))
            assertNull(state.ribbonLine("song", true, 99))
            assertNull(state.ribbonLine("song", true, 100))
            assertEquals("雪の夜 🎄", state.ribbonLine("song", true, 200))
        }
    }
}
