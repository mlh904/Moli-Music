package com.songguomusic.app.ui.theme

import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

/** Color/window invariants only. The separate instrumented test observes actual rendered pixels. */
class ModeSwitchPropertiesTest {
    @Test fun randomModeReversalsAlwaysHaveAnOpaqueMatchingNativeFallback() {
        val random=Random(9016)
        repeat(2000) {
            val dark=random.nextBoolean()
            val color=windowBackgroundArgb(dark)
            assertEquals(255,color.ushr(24))
            assertEquals(if(dark)0xff1d1711.toInt() else 0xfffaf6ee.toInt(),color)
            assertNotEquals(-1,color)
        }
    }
}
