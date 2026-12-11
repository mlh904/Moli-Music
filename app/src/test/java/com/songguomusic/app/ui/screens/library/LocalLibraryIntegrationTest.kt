package com.songguomusic.app.ui.screens.library

import com.songguomusic.app.data.model.Song
import com.songguomusic.app.ui.screens.playlist.playlistVisibleSongs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalLibraryIntegrationTest {
    private fun song(id: Long, title: String, album: Long, artist: String = "歌手", track: Int = 1) =
        Song(id, title, artist, "同名专辑", album, 180_000, null, 0, track)

    @Test fun sameNamedAlbumsOpenOnlyTheSelectedMediaStoreIdentityInTrackOrder() {
        val songs = listOf(song(1, "另一张的歌", 11), song(3, "第二首", 22, track = 2), song(2, "第一首", 22))
        val selected = localCatalogAlbums(songs).single { it.id == "22" }
        val detail = localLibraryContent(songs, selected.stableKey)
        assertEquals(listOf(2L, 3L), detail.songs.map(Song::id))
        assertEquals(selected.stableKey, detail.album?.stableKey)
        assertNull(detail.artist)
        assertTrue(localLibraryContent(songs, "album:LOCAL:999").songs.isEmpty())
    }

    @Test fun artistRouteKeepsItsWholeNameIncludingColonAndDoesNotBorrowAnotherArtist() {
        val artist = "茉莉: Guest / 乐队"
        val songs = listOf(song(1, "Z", 11, artist), song(2, "A", 22, artist), song(3, "A", 22, "茉莉"))
        val selected = localCatalogArtists(songs).single { it.name == artist }
        val detail = localLibraryContent(songs, selected.stableKey)
        assertEquals(listOf(2L, 1L), detail.songs.map(Song::id))
        assertEquals(artist, detail.artist?.name)
        assertEquals(selected.stableKey, detail.artist?.stableKey)
        assertNull(detail.album)
    }

    @Test fun searchingAnAlbumKeepsTheQueueIndexAfterSortingAndOtherAlbumsAreExcluded() {
        val songs = listOf(song(99, "命中但属于别的专辑", 99), song(3, "命中歌曲", 22, track = 3),
            song(1, "开场", 22, track = 1), song(2, "间奏", 22, track = 2))
        val tracks = localLibraryContent(songs, "album:LOCAL:22").songs
        val (queueIndex, tapped) = playlistVisibleSongs(tracks, "命中").single()
        assertEquals(2, queueIndex)
        assertEquals(3L, tapped.id)
        assertEquals(tapped, tracks[queueIndex])
        assertEquals(listOf(1L, 2L, 3L), tracks.map(Song::id))
    }
}
