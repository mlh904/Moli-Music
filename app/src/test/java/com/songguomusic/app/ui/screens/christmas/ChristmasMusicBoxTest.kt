package com.songguomusic.app.ui.screens.christmas

import java.util.concurrent.CancellationException
import kotlin.math.abs
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class ChristmasMusicBoxTest {
    @Test
    fun loopHasSilentEndpointsAndHeadroomThroughoutTheSong() {
        val pcm = JingleBells.render()
        assertEquals(JingleBells.SAMPLE_RATE * 192 / 10, pcm.size)
        assertEquals(0, pcm.first().toInt())
        assertEquals(0, pcm.last().toInt())
        val bar = pcm.size / 8
        for (start in pcm.indices step bar) {
            val peak = (start until start + bar).maxOf { abs(pcm[it].toInt()) }
            assertTrue("Unexpected peak $peak at frame $start", peak in 5_000..30_000)
        }
    }

    @Test
    fun interruptedRenderDoesNotAffectRestart() {
        val expected = JingleBells.render()
        var checks = 0
        assertThrows(CancellationException::class.java) {
            JingleBells.render {
                if (++checks == 10) throw CancellationException()
            }
        }
        assertArrayEquals(expected, JingleBells.render())
    }
}
