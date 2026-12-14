package com.songguomusic.app.ui.screens.player

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import com.songguomusic.app.data.model.LyricDocument
import com.songguomusic.app.data.model.LyricLine
import com.songguomusic.app.visual.immersive.ArtworkSwatch
import com.songguomusic.app.visual.immersive.artworkHsl
import com.songguomusic.app.visual.immersive.representativeArtworkColor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.roundToInt

class LandscapePlayerTest {
    @Test fun largerDiscMovesUpAndRightWithoutClippingCoverOrControls() {
        for ((width, height) in listOf(480f to 280f, 519f to 320f, 520f to 320f,
            800f to 360f, 1024f to 768f, 960f to 360f, 841f to 393f, 1568f to 800f)) {
            val disc = resinGeometry(width, height)
            val available = height - if (width < 520f) 106 else 58
            val radius = disc.diameter / 2
            val screenWidth = width + 32f
            val inset = radius - disc.overflow
            val centerX = screenWidth - inset
            val gap = available - inset - radius
            val oldDiameter = minOf(.90f * available, .47f * width)
            val oldInset = oldDiameter * .38f
            assertTrue(disc.diameter >= oldDiameter * 1.18f)
            assertEquals(oldDiameter * 1.2f, disc.diameter, .001f)
            assertEquals(disc.diameter * .25f, disc.overflow, .001f)
            assertTrue(disc.overflow > oldDiameter * .12f)
            assertTrue(centerX > screenWidth - oldInset && inset < oldInset)
            assertTrue(inset > disc.label / 2 && inset < radius)
            assertTrue(centerX - radius > screenWidth / 2 && gap > 0)
            assertTrue(inset + radius <= oldDiameter * .91f)
            assertEquals(.48f, disc.label / disc.diameter, .0001f)
            val size = disc.diameter.roundToInt()
            val label = disc.label.roundToInt()
            val offset = VinylLabelAlignment.align(IntSize(label, label), IntSize(size, size), LayoutDirection.Ltr)
            assertEquals(size / 2f, offset.x + label / 2f, .5f)
            assertEquals(size / 2f, offset.y + label / 2f, .5f)
            println("screen=${screenWidth}x$height old=$oldDiameter diameter=${disc.diameter} " +
                "center=($centerX,$inset) topRightOverflow=${disc.overflow} bottom=${inset + radius} " +
                "label=${disc.label} gap=$gap")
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
            assertTrue(palette.light.luminance() > palette.body.luminance())
        }
        for (palette in listOf(blue, pink, resinColors(Color.Yellow), resinColors(Color.Blue),
            resinColors(Color(0xffc4d9ee)))) assertTrue(artworkHsl(palette.body)[1] > .74f)
    }

    private fun coverPalette(argb: Long): ResinColors {
        val swatches = listOf(ArtworkSwatch(argb.toInt(), 96), ArtworkSwatch(0xffff0011.toInt(), 4))
        return resinColors(Color(representativeArtworkColor(swatches)))
    }

    @Test fun grayAndMutedCoversStayNeutralDespiteSmallColoredLogo() {
        for (cover in listOf(0xff888888, 0xff81898a, 0xff030609, 0xffffffff, 0xff000000)) {
            val palette = coverPalette(cover)
            for (tone in listOf(palette.base, palette.body, palette.light, palette.vinyl)) {
                assertEquals(0f, artworkHsl(tone)[1], .001f)
            }
            assertTrue(palette.vinyl.luminance() in .40f.. .44f)
        }
    }

    @Test fun greenAndBlueCoversKeepHueAboveDarkerBackground() {
        for (cover in listOf(0xff238b54, 0xff248bdf)) {
            val palette = coverPalette(cover)
            for (tone in listOf(palette.base, palette.body, palette.light, palette.vinyl)) {
                assertEquals(artworkHsl(Color(cover))[0], artworkHsl(tone)[0], 2f)
                assertTrue(artworkHsl(tone)[1] in .74f.. .99f)
            }
            assertTrue(palette.vinyl.luminance() in .22f.. .24f)
            assertTrue(palette.light.luminance() < palette.vinyl.luminance())
        }
    }

    @Test fun missingCoverUsesThemeFallback() {
        assertEquals(resinColors(Color.Magenta), resinColors(null, Color.Magenta))
    }

    @Test fun glowTurnsWithVinylAndStopsAtPausedPhase() {
        val quarter = advanceVinyl(0L, VINYL_TURN_NS / 4)
        assertEquals(90f, vinylRotationDegrees(quarter), .001f)
        assertEquals(90f, vinylRotationDegrees(advanceVinyl(quarter, 0)), .001f)
        assertEquals(180f, vinylRotationDegrees(advanceVinyl(quarter, quarter)), .001f)
        assertEquals(0f, vinylRotationDegrees(advanceVinyl(quarter, 3 * quarter)), .001f)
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
