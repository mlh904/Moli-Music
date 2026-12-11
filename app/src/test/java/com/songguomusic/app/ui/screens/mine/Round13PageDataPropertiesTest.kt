package com.songguomusic.app.ui.screens.mine

import com.songguomusic.app.data.db.PlaylistEntity
import com.songguomusic.app.data.model.LibraryCategory
import com.songguomusic.app.data.model.LibraryVisit
import com.songguomusic.app.data.model.MusicSource
import com.songguomusic.app.data.model.Song
import com.songguomusic.app.data.remote.AccountScopedCatalog
import com.songguomusic.app.data.remote.PlatformPlaylist
import com.songguomusic.app.data.remote.PlatformSession
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class Round13PageDataPropertiesTest {
    private fun input(category: LibraryCategory = LibraryCategory.CREATED) = LibraryPlaylistProjectionInput(
        scope = LibraryPlaylistProjectionScope("builtin:LOCAL", category, mapOf(MusicSource.LOCAL to "local"), null),
        browsingSourceReady = true, selectedPluginId = null, effectiveSource = MusicSource.LOCAL,
        localSongCount = 81, localPlaylists = listOf(PlaylistEntity(7, "本地歌单", 1)),
        localPlaylistSongCounts = mapOf(7L to 17), favoriteCount = 9, neteaseSession = null,
        neteaseCatalog = AccountScopedCatalog(null, emptyList()), platformSessions = emptyMap(), platformCatalogs = emptyMap(),
        pluginPlaylists = emptyList(), playlistOrder = listOf("LOCAL:7"), visits = emptyList(),
        collectionState = LibraryCollectionState(), collectionKey = "",
    )

    @Test fun largeCachedCatalogIsMappedOffTheCollectorThreadAndKeepsSavedOrder() = runBlocking {
        val collector = Thread.currentThread()
        val touchedCollector = AtomicBoolean(false)
        val rows = object : AbstractList<PlaylistEntity>() {
            override val size = 20_000
            override fun get(index: Int): PlaylistEntity {
                if (Thread.currentThread() === collector) touchedCollector.set(true)
                return PlaylistEntity(index.toLong() + 7, "歌单 $index", index.toLong())
            }
        }
        val source = input().copy(localPlaylists = rows, playlistOrder = listOf("LOCAL:20006", "LOCAL:7"))
        val result = flowOf(source).projectLibraryPlaylists().first()
        assertFalse("Directory traversal must not run on the UI/collector thread", touchedCollector.get())
        assertEquals(listOf("LOCAL:20006", "LOCAL:7"), result.visibleKeys.take(2))
        assertEquals(20_002, result.visible.size)
        assertEquals(17, result.visible.first { it.stableKey == "LOCAL:7" }.songCount)
    }

    @Test fun recentProjectionNeverReusesVisitsFromThePreviousAccount() = runBlocking {
        val source = input(LibraryCategory.RECENT).copy(visits = listOf(
            LibraryVisit("LOCAL:7", MusicSource.LOCAL, "local", 40),
            LibraryVisit("LOCAL:library", MusicSource.LOCAL, "previous", 60),
        ))
        val original = flowOf(source).projectLibraryPlaylists().first()
        assertEquals(listOf("LOCAL:7"), original.visibleKeys)
        val switched = source.copy(scope = source.scope.copy(accounts = mapOf(MusicSource.LOCAL to "new-account")))
        val next = flowOf(switched).projectLibraryPlaylists().first()
        assertNotEquals(original.scope, next.scope)
        assertTrue(next.visible.isEmpty())
    }

    @Test fun aPendingCollectionForAnotherAccountCannotSeedTheCurrentCategory() = runBlocking {
        val initial = flowOf(input()).projectLibraryPlaylists().first()
        val source = input(LibraryCategory.ALBUMS).copy(
            collectionKey = "new-account-albums",
            collectionState = LibraryCollectionState("previous-account-albums", initial.visible),
        )
        val next = flowOf(source).projectLibraryPlaylists().first()
        assertTrue(next.visibleKeys.isEmpty())
        assertEquals(LibraryCategory.ALBUMS, next.scope?.category)
    }

    @Test fun newAccountSessionCannotRelabelThePreviousAccountsCachedDirectory() = runBlocking {
        val source = input().copy(
            scope = LibraryPlaylistProjectionScope("builtin:QQ", LibraryCategory.CREATED, mapOf(MusicSource.QQ to "B"), null),
            effectiveSource = MusicSource.QQ,
            platformSessions = mapOf(MusicSource.QQ to PlatformSession(MusicSource.QQ, true, true, userId = "B")),
            platformCatalogs = mapOf(MusicSource.QQ to AccountScopedCatalog("A", listOf(
                PlatformPlaylist(MusicSource.QQ, "shared-id", "A private playlist", 3, owned = true),
            ))),
        )
        val result = flowOf(source).projectLibraryPlaylists().first()
        assertTrue(result.visible.isEmpty())
        val current = source.copy(platformCatalogs = mapOf(MusicSource.QQ to AccountScopedCatalog("B", listOf(
            PlatformPlaylist(MusicSource.QQ, "shared-id", "B private playlist", 4, owned = true),
        ))))
        assertEquals(listOf("B private playlist"), flowOf(current).projectLibraryPlaylists().first().visible.map { it.name })
    }

    @Test fun selectedOnlineAlbumAndArtistCatalogsNeverReadTheLocalSongLibrary() = runBlocking {
        val unreadLocalSongs = object : AbstractList<Song>() {
            override val size: Int get() = error("An online source must not inspect local songs")
            override fun get(index: Int): Song = error("An online source must not traverse local songs")
        }
        for (selected in listOf(MusicSource.NAVIDROME, MusicSource.QQ)) {
            for (category in listOf(LibraryCategory.ALBUMS, LibraryCategory.ARTISTS)) {
                val online = if (category == LibraryCategory.ALBUMS) {
                    com.songguomusic.app.data.model.CatalogAlbum(selected, "remote", "Online album").libraryItem()
                } else com.songguomusic.app.data.model.CatalogArtist(selected, "remote", "Online artist").libraryItem()
                val source = input(category).copy(
                    scope = LibraryPlaylistProjectionScope("builtin:${selected.name}", category, mapOf(selected to "account"), null),
                    effectiveSource = selected, localSongs = unreadLocalSongs,
                    collectionKey = "online-$category",
                    collectionState = LibraryCollectionState("online-$category", listOf(online)),
                )
                assertEquals(listOf(online.stableKey), flowOf(source).projectLibraryPlaylists().first().visibleKeys)
            }
        }
    }

    @Test fun localAndCombinedAlbumAndArtistCatalogsStillIncludeLocalSongs() = runBlocking {
        val local = Song(1, "Track", "Artist", "Album", 9, 180_000, null, 1, 1)
        for (selected in listOf(MusicSource.LOCAL, null)) {
            for (category in listOf(LibraryCategory.ALBUMS, LibraryCategory.ARTISTS)) {
                val source = input(category).copy(effectiveSource = selected, localSongs = listOf(local))
                val result = flowOf(source).projectLibraryPlaylists().first()
                assertEquals(listOf(if (category == LibraryCategory.ALBUMS) "Album" else "Artist"), result.visible.map { it.name })
                assertTrue(result.visible.all { it.source == MusicSource.LOCAL })
            }
        }
    }
}
