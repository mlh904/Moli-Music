package com.songguomusic.app.ui.screens.mine

import com.songguomusic.app.data.db.PlaylistEntity
import com.songguomusic.app.data.model.LibraryCategory
import com.songguomusic.app.data.model.LibraryVisit
import com.songguomusic.app.data.model.MusicSource
import com.songguomusic.app.data.remote.NeteaseSession
import com.songguomusic.app.data.remote.AccountScopedCatalog
import com.songguomusic.app.data.remote.PlatformPlaylist
import com.songguomusic.app.data.remote.PlatformSession
import com.songguomusic.app.data.remote.RemotePlaylist
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

internal data class LibraryPlaylistProjectionScope(
    val selection: String?,
    val category: LibraryCategory,
    val accounts: Map<MusicSource, String>,
    val plugin: Triple<String, String, String>?,
)

internal data class LibraryPlaylistProjectionInput(
    val scope: LibraryPlaylistProjectionScope,
    val browsingSourceReady: Boolean,
    val selectedPluginId: String?,
    val effectiveSource: MusicSource?,
    val localSongCount: Int,
    val localPlaylists: List<PlaylistEntity>,
    val localPlaylistSongCounts: Map<Long, Int>,
    val favoriteCount: Int,
    val neteaseSession: NeteaseSession?,
    val neteaseCatalog: AccountScopedCatalog<RemotePlaylist>,
    val platformSessions: Map<MusicSource, PlatformSession?>,
    val platformCatalogs: Map<MusicSource, AccountScopedCatalog<PlatformPlaylist>>,
    val pluginPlaylists: List<PlatformPlaylist>,
    val playlistOrder: List<String>,
    val visits: List<LibraryVisit>,
    val collectionState: LibraryCollectionState,
    val collectionKey: String,
    val localSongs: List<com.songguomusic.app.data.model.Song> = emptyList(),
)

internal data class LibraryPlaylistProjection(
    val scope: LibraryPlaylistProjectionScope? = null,
    val all: List<UnifiedPlaylistUiModel> = emptyList(),
    val visible: List<UnifiedPlaylistUiModel> = emptyList(),
    val visibleKeys: List<String> = emptyList(),
)

/** The UI retains this finished local projection; metadata refreshes never rebuild it on Main. */
internal fun Flow<LibraryPlaylistProjectionInput>.projectLibraryPlaylists(): Flow<LibraryPlaylistProjection> =
    map(::libraryPlaylistProjection).flowOn(Dispatchers.Default)

private fun libraryPlaylistProjection(input: LibraryPlaylistProjectionInput): LibraryPlaylistProjection = with(input) {
    if (!browsingSourceReady) return LibraryPlaylistProjection()
    val baseline = if (selectedPluginId != null) pluginLibraryItems(pluginPlaylists, scope.category) else {
        buildUnifiedPlaylistModels(localSongCount, localPlaylists, localPlaylistSongCounts, favoriteCount,
            neteaseSession, neteaseCatalog.forAccount(scope.accounts[MusicSource.NETEASE]), platformSessions,
            platformCatalogs.mapValues { (source, catalog) -> catalog.forAccount(scope.accounts[source]) })
    }
    val all = applyPlaylistOrder(baseline, playlistOrder)
    val visible = if (selectedPluginId != null) all else {
        val entries = when (scope.category) {
            LibraryCategory.RECENT -> recentLibraryItems(visits, all, scope.accounts)
            LibraryCategory.CREATED -> all.filter { it.owned }
            LibraryCategory.COLLECTED -> all.filter { !it.owned && it.countsAsPlaylist }
            LibraryCategory.ALBUMS, LibraryCategory.ARTISTS -> {
                val online = collectionState.entries.takeIf { collectionState.requestKey == collectionKey }.orEmpty()
                val includesLocal = effectiveSource == null || effectiveSource == MusicSource.LOCAL
                val local = if (!includesLocal) emptyList() else if (scope.category == LibraryCategory.ALBUMS) {
                    com.songguomusic.app.ui.screens.library.localCatalogAlbums(localSongs).map { it.libraryItem() }
                } else com.songguomusic.app.ui.screens.library.localCatalogArtists(localSongs).map { it.libraryItem() }
                online + local
            }
        }
        entries.filter { effectiveSource == null || it.source == effectiveSource }
    }
    LibraryPlaylistProjection(scope, all, visible, visible.map(UnifiedPlaylistUiModel::stableKey))
}
