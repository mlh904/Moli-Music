package com.songguomusic.app.data.model

import com.songguomusic.app.data.sources.navidromeAudioFields
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.*
import org.junit.Test

class AudioFileInfoTest {
    @Test fun formatsRealSubsonicFieldsWithoutInventingQuality() {
        val data = navidromeAudioFields(Json.parseToJsonElement(
            """{"bitRate":192,"sampleRate":44100,"suffix":"mp3","size":3103785}""").jsonObject)
        assertEquals("44.1kHz·192kbps·MP3·2.96M", audioFileInfo(data))
    }
    @Test fun missingSampleRateAndSizeLeaveNoPlaceholderOrEmptySegments() {
        val data = navidromeAudioFields(Json.parseToJsonElement("""{"bitRate":192,"suffix":"mp3"}""").jsonObject)
        assertEquals("192kbps·MP3", audioFileInfo(data))
        assertNull(audioFileInfo(emptyMap()))
        assertEquals("2KB", audioFileInfo(mapOf("audioSizeBytes" to "2048")))
    }
    @Test fun ignoresInvalidNumbersAndNominalPlaybackBitrate() {
        assertNull(audioFileInfo(mapOf("audioBitRateKbps" to "NaN", "audioSampleRate" to "-1",
            "audioSizeBytes" to "0", PLAYBACK_QUALITY_BITRATE_KEY to "320000")))
        assertEquals("SQ·FLAC", audioFileInfo(mapOf("audioQuality" to "SQ", "audioFormat" to "flac")))
    }
}
