package com.songguomusic.app.ui.screens.player

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.songguomusic.app.data.model.LyricDocument
import com.songguomusic.app.data.model.LyricLine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LandscapePlayerTest {
    @Test fun unchangedDiscCropsAtTopRightWithoutClippingCoverOrControls() {
        for ((width, height) in listOf(480f to 280f, 519f to 320f, 520f to 320f,
            800f to 360f, 1024f to 768f, 960f to 360f)) {
            val disc = resinGeometry(width, height)
            val available = height - if (width < 520f) 106 else 58
            val radius = disc.diameter / 2
            val screenWidth = width + 32f
            val inset = radius - disc.overflow
            val centerX = screenWidth - inset
            val gap = available - inset - radius
            assertEquals(minOf(.90f * available, .47f * width), disc.diameter, .001f)
            assertTrue(inset > disc.label / 2 && inset < radius)
            assertTrue(centerX - radius > screenWidth / 2 && gap > 0)
            val ratio = (inset / radius).toDouble()
            assertTrue(2 * ratio * ratio > 1)
            val cap = Math.acos(ratio) - ratio * Math.sqrt(1 - ratio * ratio)
            val visible = 1 - 2 * cap / Math.PI
            assertTrue(visible in .85.. .95)
            assertEquals(.48f, disc.label / disc.diameter, .0001f)
            println("screen=${screenWidth}x$height diameter=${disc.diameter} center=($centerX,$inset) " +
                "topRightOverflow=${disc.overflow} visible=$visible gap=$gap")
        }
    }

    @Test fun resinPreservesBlueAndPinkAndKeepsTextBaseReadable() {
        val blue = resinColors(Color(0xff3289ee))
        val pink = resinColors(Color(0xffff8abb))
        for (tone in listOf(blue.base, blue.body, blue.light)) assertTrue(tone.blue > tone.red)
        for (tone in listOf(pink.base, pink.body, pink.light)) assertTrue(tone.red > tone.blue)
        for (palette in listOf(blue, pink, resinColors(Color.Black), resinColors(Color.White),
            resinColors(Color.Yellow), resinColors(Color.Blue), resinColors(Color(0xffc4d9ee)))) {
            assertTrue(palette.base.luminance() in .020f.. .032f)
            assertTrue(palette.body.luminance() in .065f.. .085f)
            assertTrue(palette.light.luminance() < .17f)
            assertTrue(com.songguomusic.app.visual.immersive.artworkHsl(palette.body)[1] > .74f)
            assertTrue(palette.light.luminance() > palette.body.luminance())
        }
    }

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
