package com.songguomusic.app

import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class DisplayRefreshPropertiesTest {
    @Test fun windowRequestsHighestSupportedRateAtItsCurrentResolution() {
        val random=Random(9014)
        repeat(1000) {
            val rate=listOf(60f,90f,120f).random(random)
            val current=DisplayRefreshMode(1,1080,2400,rate)
            val modes=listOf(current,DisplayRefreshMode(2,1080,2400,120f),DisplayRefreshMode(3,1440,3200,144f)).shuffled(random)
            assertEquals(120f,selectDisplayRefreshMode(current,modes).refreshRate)
            assertEquals(1080,selectDisplayRefreshMode(current,modes).width)
            assertEquals(2400,selectDisplayRefreshMode(current,modes).height)
        }
    }

    @Test fun singleRateAndSystemRestrictedModesNeverInventHigherRates() {
        for (rate in listOf(60f, 90f, 120f)) {
            val current=DisplayRefreshMode(1,1080,2400,rate)
            assertEquals(current,selectDisplayRefreshMode(current,listOf(current)))
        }
        val restricted=DisplayRefreshMode(1,1080,2400,60f)
        assertEquals(restricted,selectDisplayRefreshMode(restricted,
            listOf(restricted,DisplayRefreshMode(2,1440,3200,120f))))
    }

    @Test fun invalidRatesAreIgnoredAndAValidCurrentModeIsTheFallback() {
        val current=DisplayRefreshMode(3,1080,2400,60f)
        assertEquals(current,selectDisplayRefreshMode(current,listOf(
            DisplayRefreshMode(4,1080,2400,Float.NaN),
            DisplayRefreshMode(5,1080,2400,Float.POSITIVE_INFINITY),
            DisplayRefreshMode(6,1440,3200,144f),
        )))
    }

    @Test fun equalRateModesKeepTheCurrentIdToAvoidDisplayChangeLoops() {
        val current = DisplayRefreshMode(3,1080,2400,120f)
        assertEquals(current,selectDisplayRefreshMode(current,listOf(
            DisplayRefreshMode(1,1080,2400,60f),DisplayRefreshMode(2,1080,2400,120f),current,
        )))
    }
}
