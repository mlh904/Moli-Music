package com.songguomusic.app

import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class DisplayRefreshPropertiesTest {
    @Test fun system60_90_120ModesNeverGetPromotedOrChangeResolution() {
        val random=Random(9014)
        repeat(1000) {
            val rate=listOf(60f,90f,120f).random(random)
            val current=DisplayRefreshMode(1,1080,2400,rate)
            val modes=listOf(current,DisplayRefreshMode(2,1080,2400,120f),DisplayRefreshMode(3,1440,3200,144f)).shuffled(random)
            assertEquals(current,selectDisplayRefreshMode(current,modes))
        }
    }
}
