package com.songguomusic.app

import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class DisplayRefreshPropertiesTest {
    @Test fun systemSelectedRateIsPreservedEvenWhenFasterModesExist() {
        val random=Random(9014)
        repeat(1000) {
            val rate=listOf(60f,90f,120f).random(random)
            val current=DisplayRefreshMode(1,1080,2400,rate)
            val modes=listOf(current,DisplayRefreshMode(2,1080,2400,120f),DisplayRefreshMode(3,1440,3200,144f)).shuffled(random)
            assertEquals(current,selectDisplayRefreshMode(current,modes))
        }
    }

    @Test fun invalidCurrentRateFallsBackOnlyToAValidModeAtTheSameResolution() {
        val current = DisplayRefreshMode(1,1080,2400,Float.NaN)
        val fallback = DisplayRefreshMode(4,1080,2400,60f)
        assertEquals(fallback,selectDisplayRefreshMode(current,listOf(
            DisplayRefreshMode(2,1440,3200,120f),
            DisplayRefreshMode(3,1080,2400,Float.POSITIVE_INFINITY),
            fallback,
        )))
    }

    @Test fun appReported60HzOverridesAPhysical120HzModeForNumericVotes() {
        val physical = DisplayRefreshMode(1,1080,2400,120f)
        assertEquals(physical.copy(refreshRate = 60f),selectDisplayRefreshMode(
            physical,listOf(physical),reportedRefreshRate = 60f,
        ))
        for (invalid in listOf(0f,-1f,Float.NaN,Float.POSITIVE_INFINITY)) {
            assertEquals(physical,selectDisplayRefreshMode(
                physical,listOf(physical),reportedRefreshRate = invalid,
            ))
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
