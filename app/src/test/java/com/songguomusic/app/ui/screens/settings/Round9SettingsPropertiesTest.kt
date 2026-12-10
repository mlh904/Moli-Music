package com.songguomusic.app.ui.screens.settings

import com.songguomusic.app.data.model.NavidromeStreamQuality
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class Round9SettingsPropertiesTest {
    @Test fun cacheStatisticsNeverRunOnCallingUiThreadAndFailuresPropagate() = runBlocking {
        val uiThread=Thread.currentThread()
        val random=Random(9007)
        repeat(300) {
            val count=random.nextInt(10000)
            val actual=readCacheStatsOffMainThread { assertNotSame(uiThread,Thread.currentThread()); count }
            assertEquals(count,actual)
            if(random.nextBoolean()) {
                val failure=java.io.IOException("fixture")
                val observed=runCatching { readCacheStatsOffMainThread<Int> { throw failure } }.exceptionOrNull()
                // Coroutine stack recovery may copy the exception across dispatcher boundaries.
                assertTrue(observed is java.io.IOException)
                assertEquals(failure.message,observed!!.message)
            }
        }
    }
    @Test fun everyQualityHasAnUnambiguousRealRowLabelAndBitrate() {
        val random=Random(9008)
        val oracle=listOf("原品质" to null,"SQ 无损品质" to 320,"HQ 高品质" to 256,"高品质" to 192,"标准品质" to 128)
        repeat(1000) {
            val index=random.nextInt(oracle.size)
            val quality=NavidromeStreamQuality.entries[index]
            assertEquals(oracle[index].first,navidromeQualityLabel(quality))
            assertEquals(oracle[index].second,quality.maxBitRateKbps)
            assertEquals(quality,NavidromeStreamQuality.fromStored(if(random.nextBoolean())quality.name.lowercase() else quality.name))
        }
    }
}
