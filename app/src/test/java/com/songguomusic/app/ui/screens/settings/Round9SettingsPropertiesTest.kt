package com.songguomusic.app.ui.screens.settings

import com.songguomusic.app.data.model.NavidromeStreamQuality
import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class Round9SettingsPropertiesTest {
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
