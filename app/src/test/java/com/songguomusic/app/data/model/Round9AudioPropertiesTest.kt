package com.songguomusic.app.data.model

import com.songguomusic.app.data.sources.navidromeAudioFields
import kotlinx.serialization.json.*
import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class Round9AudioPropertiesTest {
    @Test fun invalidPrimarySampleRateAlwaysFallsBackToPositiveHertz() {
        val random=Random(9009)
        val invalid=listOf("","0","-1","NaN","Infinity","null","not-a-number")
        repeat(1000) {
            val fallback=listOf(8000,22050,44100,48000,96000,192000).random(random)
            val primary=invalid.random(random)
            val data=navidromeAudioFields(buildJsonObject { put("sampleRate",primary);put("samplingRate",fallback) })
            assertEquals("sampleRate=$primary",fallback.toString(),data["audioSampleRate"])
            val preferred=random.nextInt(1,200000)
            assertEquals(preferred.toString(),navidromeAudioFields(buildJsonObject {
                put("sampleRate",preferred);put("samplingRate",fallback)
            })["audioSampleRate"])
        }
    }
    @Test fun audioRowsContainOnlyRealPositiveMetadataWithNoEmptySegments() {
        val random=Random(9010)
        repeat(1000) {
            val bitrate=random.nextInt(1,1500)
            val format=listOf("flac","mp3","aac","wav","opus").random(random)
            val data=mapOf("audioBitRateKbps" to "$bitrate","audioFormat" to format,
                "audioSampleRate" to listOf("-1","NaN","0","").random(random),"audioSizeBytes" to "-42")
            assertEquals("${bitrate}kbps·${format.uppercase()}",audioFileInfo(data))
            assertNull(audioFileInfo(mapOf(PLAYBACK_QUALITY_BITRATE_KEY to "$bitrate")))
            assertFalse(audioFileInfo(data)!!.split('·').any(String::isBlank))
        }
    }
}
