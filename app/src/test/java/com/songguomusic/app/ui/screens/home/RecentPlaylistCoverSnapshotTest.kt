package com.songguomusic.app.ui.screens.home

import com.songguomusic.app.data.model.MusicSource
import com.songguomusic.app.data.remote.AccountScopedCatalog
import com.songguomusic.app.data.remote.PlatformPlaylist
import com.songguomusic.app.data.remote.RemotePlaylist
import org.junit.Assert.*
import org.junit.Test

class RecentPlaylistCoverSnapshotTest {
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
}
