package com.songguomusic.app.data.prefs

import com.songguomusic.app.data.model.MusicSource
import com.songguomusic.app.data.model.Song
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaylistResumeTest {
    private fun song(id: Long, title: String = "song-$id") =
        Song(id, title, "artist", "album", 0, 180_000, null, 0, 1, MusicSource.LOCAL)

    private fun session(
        playlistKey: String?,
        songs: List<Song>,
        index: Int,
        positionMs: Long = 42_000,
        playedAt: Long = 100,
    ) = RecentSession(
        source = "LOCAL",
        songIds = songs.map(Song::id),
        index = index,
        positionMs = positionMs,
        playedAt = playedAt,
        songs = songs,
        playlistKey = playlistKey,
    )

    @Test fun updateKeepsOnlyTheNewestResumeForEachPlaylist() {
        val songs = listOf(song(1), song(2))
        val first = updatePlaylistResumes(emptyList(), session("LOCAL:7", songs, 0, playedAt = 10))
        assertEquals(1, first.size)
        assertEquals("LOCAL:7", first.single().playlistKey)
        assertEquals("LOCAL:1", first.single().songStableKey)

        val second = updatePlaylistResumes(
            updatePlaylistResumes(first, session("LOCAL:8", songs, 1, playedAt = 20)),
            session("LOCAL:7", songs, 1, positionMs = 99_000, playedAt = 30),
        )
        assertEquals(listOf("LOCAL:7", "LOCAL:8"), second.map { it.playlistKey })
        assertEquals("LOCAL:2", second.first().songStableKey)
        assertEquals(99_000L, second.first().positionMs)
    }

    @Test fun updateIgnoresQueuesWithoutPlaylistKeyOrResolvableSong() {
        val songs = listOf(song(1))
        val existing = updatePlaylistResumes(emptyList(), session("LOCAL:7", songs, 0))
        assertEquals(existing, updatePlaylistResumes(existing, session(null, songs, 0)))
        assertEquals(existing, updatePlaylistResumes(existing, session("  ", songs, 0)))
        assertEquals(existing, updatePlaylistResumes(existing, session("LOCAL:9", emptyList(), 0)))
        assertEquals(existing, updatePlaylistResumes(existing, session("LOCAL:9", songs, 5)))
    }

    @Test fun updateRespectsItsLimitAndClampsNegativeValues() {
        val songs = listOf(song(1))
        var list = emptyList<PlaylistResume>()
        repeat(5) { list = updatePlaylistResumes(list, session("LOCAL:$it", songs, 0, positionMs = -5, playedAt = it.toLong()), limit = 3) }
        assertEquals(3, list.size)
        assertEquals(listOf("LOCAL:4", "LOCAL:3", "LOCAL:2"), list.map { it.playlistKey })
        assertTrue(list.all { it.index == 0 && it.positionMs == 0L })
        assertEquals(list, updatePlaylistResumes(list, session("LOCAL:9", songs, 0), limit = 0))
    }

    @Test fun decodeRejectsMalformedJsonAndCapsLargeStoredLists() {
        val json = Json { ignoreUnknownKeys = true }
        assertEquals(emptyList<PlaylistResume>(), decodePlaylistResumes("", json))
        assertEquals(emptyList<PlaylistResume>(), decodePlaylistResumes("not-json", json))
        val stored = (0 until MAX_PLAYLIST_RESUMES + 4).map { PlaylistResume("LOCAL:$it", "LOCAL:1", 0, 100, it.toLong()) }
        val raw = json.encodeToString(ListSerializer(PlaylistResume.serializer()), stored)
        val decoded = decodePlaylistResumes(raw, json)
        assertEquals(MAX_PLAYLIST_RESUMES, decoded.size)
        assertEquals(stored.take(MAX_PLAYLIST_RESUMES), decoded)
    }
}
