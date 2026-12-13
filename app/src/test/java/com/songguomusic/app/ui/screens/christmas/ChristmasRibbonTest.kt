package com.songguomusic.app.ui.screens.christmas

import com.songguomusic.app.data.model.LyricDocument
import com.songguomusic.app.data.model.LyricLine
import com.songguomusic.app.ui.screens.player.PlayingLyricsState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChristmasRibbonTest {
    @Test fun satinFitsTheLyricAndTapersTowardsTheStar() {
        val widths = createTree().filter { it.style == RIBBON }.map { satinWidth(it.vertical) }
        assertTrue(widths.first() > .205f)
        assertTrue(widths.last() < widths.first())
        assertTrue(widths.zipWithNext().all { (lower, upper) -> lower >= upper })
        assertTrue(widths.all { it in .16f.. .28f })
    }

    @Test fun bothParticleBudgetsCoverAllTiersAndDisperseWithoutCollapsing() {
        val random = kotlin.random.Random(71125)
        val dust = List(PINE_COUNT) { PineDust(random, it) }
        for (count in listOf(PINE_COUNT * 2 / 3, PINE_COUNT)) {
            val particles = dust.take(count)
            assertEquals((0 until TIERS).toSet(), particles.map { (it.height * TIERS).toInt() }.toSet())
            assertEquals((0..4).toSet(), particles.map { it.tint }.toSet())
            for (mote in particles) {
                val point = mote.point
                assertTrue(kotlin.math.hypot(point.horizontal, point.depth) <= skirt(mote.height) * 1.041f)
                assertTrue(kotlin.math.hypot(point.galaxyX, point.galaxyZ) in .999f..7.31f)
            }
        }
    }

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
