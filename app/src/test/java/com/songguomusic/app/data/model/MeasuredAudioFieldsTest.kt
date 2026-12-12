package com.songguomusic.app.data.model

import org.junit.Assert.*
import org.junit.Test

class MeasuredAudioFieldsTest {
    @Test fun aContainerMimeDoesNotInventTheCodecInsideIt() {
        assertEquals("M4A", audioFormatFromMime("audio/mp4"))
        assertEquals("ALAC", audioFormatFromMime("audio/alac"))
        assertNull(audioFormatFromMime("application/octet-stream"))
    }
    @Test fun localSessionCanonicalizationKeepsRealFileMetadata() {
        val song = Song(1, "local", "artist", "album", 2, 100_000, null, 0, 0,
            platformData = mapOf("audioSizeBytes" to "27556577", "audioFormat" to "FLAC"))
        assertEquals(song.platformData, song.withoutResolvedPlaybackQuality().platformData)
        assertTrue(song.copy(source = MusicSource.NETEASE).withoutResolvedPlaybackQuality().platformData.isEmpty())
    }
    @Test fun actualStreamValuesOverrideOriginalMetadataAfterTranscoding() {
        val actual = measuredAudioFields(mapOf("audioSampleRate" to "96000", "audioFormat" to "FLAC", "audioSizeBytes" to "27556577"),
            44100, 897000, "audio/flac")
        assertEquals("44.1kHz·897kbps·FLAC·26.28M", audioFileInfo(actual))
    }
    @Test fun unavailableDecoderFieldsRetainRealServerDataButNeverNominalQuality() {
        assertEquals("48kHz", audioFileInfo(measuredAudioFields(mapOf("audioSampleRate" to "48000"), -1, -1, null)))
        assertNull(audioFileInfo(measuredAudioFields(mapOf(PLAYBACK_QUALITY_BITRATE_KEY to "320000"), -1, -1, null)))
    }
    @Test fun aNewTrackWithMissingFieldsDoesNotInheritPreviousMeasuredValues() {
        assertEquals("44.1kHz·128kbps·MP3", audioFileInfo(measuredAudioFields(emptyMap(), 44100, 128000, "audio/mpeg")))
        assertNull(audioFileInfo(measuredAudioFields(emptyMap(), -1, -1, "application/octet-stream")))
    }
}
