package com.songguomusic.app.ui.screens.home

import com.songguomusic.app.data.model.MusicSource
import com.songguomusic.app.data.model.Song
import com.songguomusic.app.data.prefs.PlaybackSessionRepository
import com.songguomusic.app.data.prefs.RecentSession
import com.songguomusic.app.data.prefs.recentQueueSourceKey
import org.junit.Assert.*
import org.junit.Test

class HomeRecentSourceTest {
    private fun song(source: MusicSource = MusicSource.NAVIDROME, server: String? = "server-a", id: Long = 1) =
        Song(id, "歌曲", "歌手", "专辑", 0, 1000, null, 0, 0,
            source = source, dataSourceId = server, pluginId = "example")

    private fun session(songs: List<Song> = listOf(song()), playlist: String? = null) =
        RecentSession("每日推荐", songs.map(Song::id), 0, 100, 10, songs, playlist,
            accountOwner = "server:server-a|account:user")

    @Test fun dailyQueueMatchesTheSelectedServerWithoutChangingItsStoredProvenance() {
        val saved = session()
        assertEquals("server:server-a", recentQueueSourceKey(saved.songIds, saved.songs))
        assertEquals("navidrome:server-a", recentPlaybackSourceKey(saved) { null })
        assertNull(saved.playlistKey)
        assertEquals("server:server-a", recentQueueSourceKey(saved.songIds, saved.songs))
    }

    @Test fun radarStarredAndOrdinaryPlaylistsRetainTheirServerScope() {
        for (remote in listOf("__radar__", "__starred__", "playlist-42")) {
            val key = "NAVIDROME:server:server-a:$remote"
            val saved = session(playlist = key)
            assertEquals("navidrome:server-a", recentPlaybackSourceKey(saved) { null })
            assertEquals(key, saved.playlistKey)
        }
    }

    @Test fun anotherServerMalformedPlaylistAndMixedQueuesCannotBorrowTheSelectedServer() {
        for (key in listOf("NAVIDROME:server:server-b:42", "NAVIDROME:server:server-a", "NAVIDROME:server-a:42", "QQ:42")) {
            assertNull(recentPlaybackSourceKey(session(playlist = key)) { null })
        }
        val mixed = session(listOf(song(), song(server = "server-b", id = 2)))
        val missingServer = session(listOf(song(server = "")))
        assertNull(recentPlaybackSourceKey(mixed) { null })
        assertNull(recentPlaybackSourceKey(missingServer) { null })
        assertNull(recentPlaybackSourceKey(session().copy(songIds = listOf(2))) { null })
    }

    @Test fun builtinAndPluginQueueMatchingKeepsItsExistingIdentityRules() {
        val qq = session(listOf(song(MusicSource.QQ, null)), "QQ:42")
        assertEquals("builtin:QQ", recentPlaybackSourceKey(qq) { null })
        assertNull(recentPlaybackSourceKey(qq.copy(playlistKey = "KUGOU:42")) { null })
        val plugin = session(listOf(song(MusicSource.PLUGIN, null)), "PLUGIN:encoded")
        assertEquals("plugin:example", recentPlaybackSourceKey(plugin) { "example" })
        assertNull(recentPlaybackSourceKey(plugin) { "another" })
    }

    @Test fun lastSavedNavidromeQueueAppearsOnceAndKeepsItsPlaylistAndAccount() {
        val recent = session(playlist = "NAVIDROME:server:server-a:__radar__")
        val saved = PlaybackSessionRepository.Session(recent.songIds, recent.index, recent.source,
            recent.positionMs, recent.songs, recent.playlistKey, accountOwner = recent.accountOwner)
        val restored = recentWithSavedQueue(emptyList(), saved) { null }
        assertEquals(1, restored.size)
        assertEquals(recent.playlistKey, restored.single().playlistKey)
        assertEquals(recent.accountOwner, restored.single().accountOwner)
        assertEquals("navidrome:server-a", recentPlaybackSourceKey(restored.single()) { null })
        assertEquals(listOf(recent), recentWithSavedQueue(listOf(recent), saved) { null })
    }
}
