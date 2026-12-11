package com.songguomusic.app.ui.screens.home

import com.songguomusic.app.data.model.MusicSource
import com.songguomusic.app.data.model.Song
import com.songguomusic.app.data.prefs.RecentSession
import com.songguomusic.app.data.remote.AccountScopedCatalog
import com.songguomusic.app.data.remote.PlatformPlaylist
import com.songguomusic.app.data.remote.RemotePlaylist
import org.junit.Assert.*
import org.junit.Test

class RecentPlaylistCoverSnapshotTest {
    @Test fun legacyNavidromeRecentCompositeIsReplacedFromEmbeddedFirstSongWithoutCatalogRead() {
        val first = song(1, "first-cover")
        val second = song(2, "second-cover")
        val saved = RecentSession("Fixture", listOf(1L, 2L), 1, 0, 1,
            songs = listOf(first, second), playlistKey = "NAVIDROME:server:fixture:p1",
            playlistArtworkUrl = "legacy-server-composite", accountOwner = "fixture-owner")
        val resolved = recentPlaylistSession(saved, null) { error("Navidrome recent must not load catalogue artwork") }
        assertEquals("first-cover", resolved.playlistArtworkUrl)
        assertEquals(saved.index, resolved.index)
        assertEquals(saved.songs, resolved.songs)
        val noCover = recentPlaylistSession(saved.copy(songs = listOf(first.copy(remoteArtworkUrl = null), second)),
            null) { error("no catalogue fallback for a composite") }
        assertNull(noCover.playlistArtworkUrl)
    }

    @Test fun nonNavidromeRecentArtworkKeepsTheOriginalStoredCover() {
        val saved = RecentSession("Fixture", listOf(1L), 0, 0, 1,
            songs = listOf(song(1, "song-cover").copy(source = MusicSource.QQ)),
            playlistKey = "QQ:p1", playlistArtworkUrl = "provider-cover")
        assertEquals("provider-cover", recentPlaylistSession(saved, null) { "catalogue-cover" }.playlistArtworkUrl)
    }

    @Test fun coverProjectionUsesCapturedRowsAndNeverBorrowsAnotherAccountsSamePlaylistId() {
        val netease = AccountScopedCatalog<RemotePlaylist>(null, emptyList())
        val captured = mapOf(MusicSource.QQ to AccountScopedCatalog("A", listOf(
            PlatformPlaylist(MusicSource.QQ, "same-id", "A playlist", 3, artworkUrl = "https://A/cover"),
        )))
        val replacement = mapOf(MusicSource.QQ to AccountScopedCatalog("B", listOf(
            PlatformPlaylist(MusicSource.QQ, "same-id", "B playlist", 4, artworkUrl = "https://B/cover"),
        )))
        assertEquals("https://A/cover", recentPlaylistCover("QQ:same-id", "builtin:QQ|account:A", netease, captured))
        assertNull(recentPlaylistCover("QQ:same-id", "builtin:QQ|account:B", netease, captured))
        assertNull(recentPlaylistCover("QQ:same-id", "builtin:QQ|account:A", netease, replacement))
        assertEquals("https://B/cover", recentPlaylistCover("QQ:same-id", "builtin:QQ|account:B", netease, replacement))
    }

    private fun song(id: Long, artwork: String?) = Song(id = id, title = "", artist = "", album = "",
        albumId = 0, durationMs = 0, path = null, dateAddedSec = 0, track = 0,
        source = MusicSource.NAVIDROME, remoteId = id.toString(), dataSourceId = "fixture", remoteArtworkUrl = artwork)
}
