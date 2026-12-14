package com.songguomusic.app.ui.screens.player

import com.songguomusic.app.data.model.LyricDocument
import com.songguomusic.app.data.model.LyricLine
import org.junit.Assert.assertEquals
import org.junit.Test

class LandscapePlayerTest {
    @Test fun sixteenSecondsPerTurnIndependentOfFrameRate() {
        assertEquals(16_000_000_000L, VINYL_TURN_NS)
        val quarter = (1..400).fold(0L) { phase, _ -> advanceVinyl(phase, 10_000_000L) }
        assertEquals(VINYL_TURN_NS / 4, quarter)
        assertEquals(0L, advanceVinyl(quarter, 3 * quarter))
    }

    @Test fun pauseAndClockResetPreservePhase() {
        val phase = advanceVinyl(0, 123_456_789)
        assertEquals(phase, advanceVinyl(phase, 0))
        assertEquals(phase, advanceVinyl(phase, -1))
        assertEquals(phase + 1, advanceVinyl(phase, 1))
    }

    @Test fun longElapsedTimeIsReducedBeforeAddition() {
        assertEquals(Long.MAX_VALUE % VINYL_TURN_NS - 1, advanceVinyl(VINYL_TURN_NS - 1, Long.MAX_VALUE))
    }

    @Test fun lyricClockSupportsSeekAndEmptyDocuments() {
        val lyrics = LyricDocument(listOf(LyricLine(500, "A"), LyricLine(2200, "B", "乙")))
        assertEquals(-1, lyrics.indexAt(499))
        assertEquals(1, lyrics.indexAt(2200))
        assertEquals(0, lyrics.indexAt(500))
        assertEquals(-1, LyricDocument(emptyList()).indexAt(500))
    }
}
