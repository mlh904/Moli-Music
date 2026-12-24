package com.songguomusic.app.ui.screens.playlist

import com.songguomusic.app.data.model.MusicSource
import com.songguomusic.app.data.model.Song
import com.songguomusic.app.data.prefs.PlaylistResume
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlaylistResumeSupportTest {
    private fun song(id: Long, source: MusicSource = MusicSource.LOCAL, remoteId: String? = null) =
        Song(id, "song-$id", "artist", "album", 0, 180_000, null, 0, 1, source, remoteId = remoteId)

    @Test fun resolveMatchesStableKeyEvenAfterRemoteRefreshReordersRows() {
        val songs = listOf(song(10, MusicSource.NETEASE, "n10"), song(20, MusicSource.NETEASE, "n20"))
        val target = resolvePlaylistResume(songs, PlaylistResume("NETEASE:1", "NETEASE:n20", 1, 51_000, 1))
        assertEquals(1, target?.index)
        assertEquals("NETEASE:n20", target?.songKey)
        assertEquals(51_000L, target?.positionMs)
        assertEquals("song-20", target?.title)
    }

    @Test fun resolveReturnsNullWhenTheSavedTrackIsGone() {
        val songs = listOf(song(1))
        assertNull(resolvePlaylistResume(songs, PlaylistResume("LOCAL:1", "LOCAL:99", 0, 1, 1)))
        assertNull(resolvePlaylistResume(emptyList(), PlaylistResume("LOCAL:1", "LOCAL:1", 0, 1, 1)))
        assertNull(resolvePlaylistResume(songs, null))
    }

    @Test fun resolveClampsANegativeStoredPosition() {
        val songs = listOf(song(1))
        val target = resolvePlaylistResume(songs, PlaylistResume("LOCAL:1", "LOCAL:1", 0, -123, 1))
        assertEquals(0L, target?.positionMs)
    }
}
