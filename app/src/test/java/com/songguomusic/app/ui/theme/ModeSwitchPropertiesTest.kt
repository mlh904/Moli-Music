package com.songguomusic.app.ui.theme

import com.songguomusic.app.ui.components.frostedTint
import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

/** Color/window invariants only. The separate instrumented test observes actual rendered pixels. */
class ModeSwitchPropertiesTest {
    @Test fun randomModeReversalsAlwaysHaveAnOpaqueMatchingNativeFallbackAndPreservedGlassTint() {
        val random=Random(9016)
        repeat(2000) {
            val dark=random.nextBoolean()
            val color=windowBackgroundArgb(dark)
            assertEquals(255,color.ushr(24))
            assertEquals(if(dark)0xff1d1711.toInt() else 0xfffaf6ee.toInt(),color)
            assertNotEquals(-1,color)
            val tint=frostedTint(!dark)
            assertEquals(if(dark).32f else .26f,tint.alpha,.005f)
            if(!dark) {assertEquals(224f/255,tint.red,.005f);assertEquals(228f/255,tint.green,.005f);assertEquals(232f/255,tint.blue,.005f)}
        }
    }
}
