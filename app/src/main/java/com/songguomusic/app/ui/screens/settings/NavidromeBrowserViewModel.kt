package com.songguomusic.app.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.songguomusic.app.data.model.Song
import com.songguomusic.app.data.sources.*
import com.songguomusic.app.player.PlayerController
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal sealed interface NavidromePage {
    data object Playlists : NavidromePage
    data object Favorites : NavidromePage
    data class Playlist(val id: String, val title: String) : NavidromePage
    data object Home : NavidromePage
    data class Recommendation(val kind: NavidromeRecommendation) : NavidromePage
    data object Artists : NavidromePage
    data object Albums : NavidromePage
    data class Artist(val id: String, val title: String) : NavidromePage
    data class Album(val id: String, val title: String) : NavidromePage
    data class Search(val query: String) : NavidromePage
}
internal data class NavidromeBrowserState(
    val sourceId: String? = null,
    val sourceName: String = "",
    val addTarget: Song? = null,
    val addChoices: List<NavidromePlaylist> = emptyList(),
    val adding: Boolean = false,
    val playlists: List<NavidromePlaylist> = emptyList(),
    val folders: List<NavidromeFolder> = emptyList(),
    val folderId: String? = null,
    val page: NavidromePage = NavidromePage.Artists,
    val artists: List<NavidromeArtist> = emptyList(),
    val albums: List<NavidromeAlbum> = emptyList(),
    val songs: List<Song> = emptyList(),
    val recommendations: Map<NavidromeRecommendation, List<Song>> = emptyMap(),
    val recommendationErrors: Map<NavidromeRecommendation, String> = emptyMap(),
    val query: String = "",
    val loading: Boolean = false,
    val error: String? = null,
    val offset: Int = 0,
    val hasMore: Boolean = false,
)

@HiltViewModel
internal class NavidromeBrowserViewModel @Inject constructor(
    private val repository: NavidromeRepository,
    private val player: PlayerController,
) : ViewModel() {
    private val mutableState = MutableStateFlow(NavidromeBrowserState())
    val state = mutableState.asStateFlow()
    private val history = mutableListOf<NavidromePage>()
    private var job: Job? = null
    private var generation = 0L

    fun open(id: String, name: String, page: NavidromePage = NavidromePage.Artists) {
        if (state.value.sourceId == id) return
        close()
        mutableState.value = NavidromeBrowserState(sourceId = id, sourceName = name, page = page)
        load(folders = true)
    }
    fun close() {
        generation++
        job?.cancel()
        history.clear()
        mutableState.value = NavidromeBrowserState()
    }
    fun back(): Boolean {
        val page = history.removeLastOrNull() ?: return false
        mutableState.update { it.copy(page = page) }
        load()
        return true
    }
    fun show(page: NavidromePage, remember: Boolean = true) {
        dismissAdd()
        if (remember) history.add(state.value.page) else history.clear()
        mutableState.update { it.copy(page = page) }
        load()
    }
    fun selectFolder(id: String?) {
        history.clear()
        mutableState.update { it.copy(folderId = id, page = NavidromePage.Artists) }
        load()
    }
    fun query(value: String) { mutableState.update { it.copy(query = value) } }
    fun search() {
        val query = state.value.query.trim()
        if (query.isNotEmpty()) show(NavidromePage.Search(query))
    }
    fun retry() {
        val page = state.value.page
        if (page is NavidromePage.Recommendation) mutableState.update {
            it.copy(recommendations = it.recommendations - page.kind)
        }
        load(folders = state.value.folders.isEmpty())
    }
    fun more() { if (state.value.hasMore && !state.value.loading) load(append = true) }

    private fun load(append: Boolean = false, folders: Boolean = false) {
        val current = state.value
        val id = current.sourceId ?: return
        val page = current.page
        val offset = if (append) current.offset + 50 else 0
        val ticket = ++generation
        job?.cancel()
        mutableState.update { it.copy(loading = true, error = null,
            artists = if (append) it.artists else emptyList(), albums = if (append) it.albums else emptyList(),
            songs = if (append) it.songs else emptyList(), hasMore = false) }
        job = viewModelScope.launch {
            try {
                if (folders) {
                    val loaded = repository.getMusicFolders(id)
                    if (ticket != generation) return@launch
                    mutableState.update { it.copy(folders = loaded) }
                }
                var artists = emptyList<NavidromeArtist>()
                var albums = emptyList<NavidromeAlbum>()
                var songs = emptyList<Song>()
                var hasMore = false
                when (page) {
                    NavidromePage.Playlists -> {
                        val playlists = repository.playlists(id)
                        if (ticket != generation) return@launch
                        mutableState.update { it.copy(playlists = playlists) }
                    }
                    NavidromePage.Favorites -> songs = repository.starred(id)
                    is NavidromePage.Playlist -> songs = repository.playlist(id, page.id)
                    NavidromePage.Home -> {
                        for (kind in NavidromeRecommendation.entries) {
                            try {
                                val tracks = current.recommendations[kind] ?: repository.recommendations(id, kind)
                                if (ticket != generation) return@launch
                                mutableState.update { it.copy(recommendations = it.recommendations + (kind to tracks),
                                    recommendationErrors = it.recommendationErrors - kind) }
                            } catch (e: Exception) {
                                if (e is CancellationException) throw e
                                if (ticket != generation) return@launch
                                mutableState.update { it.copy(recommendationErrors = it.recommendationErrors +
                                    (kind to ((e as? SourceConnectionException)?.reason ?: "推荐读取失败，请重试"))) }
                            }
                        }
                    }
                    is NavidromePage.Recommendation -> {
                        songs = current.recommendations[page.kind] ?: repository.recommendations(id, page.kind)
                        if (ticket != generation) return@launch
                        mutableState.update { it.copy(recommendations = it.recommendations + (page.kind to songs),
                            recommendationErrors = it.recommendationErrors - page.kind) }
                    }
                    NavidromePage.Artists -> artists = repository.getArtists(id, current.folderId)
                    NavidromePage.Albums -> {
                        albums = repository.getAlbumList2(id, current.folderId, offset)
                        hasMore = albums.size == 50
                    }
                    is NavidromePage.Artist -> albums = repository.getArtist(id, page.id).albums
                    is NavidromePage.Album -> songs = repository.getAlbum(id, page.id).songs
                    is NavidromePage.Search -> {
                        val result = repository.search3(id, current.folderId, page.query, offset)
                        artists = result.artists; albums = result.albums; songs = result.songs
                        hasMore = maxOf(artists.size, albums.size, songs.size) == 50
                    }
                }
                if (ticket != generation) return@launch
                mutableState.update { it.copy(artists = ((if (append) it.artists else emptyList()) + artists).distinctBy { a -> a.id },
                    albums = ((if (append) it.albums else emptyList()) + albums).distinctBy { a -> a.id },
                    songs = ((if (append) it.songs else emptyList()) + songs).distinctBy(Song::stableKey),
                    offset = offset, hasMore = hasMore, loading = false) }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                if (ticket == generation) mutableState.update { it.copy(loading = false,
                    error = (e as? SourceConnectionException)?.reason ?: "音乐库读取失败，请检查连接与音乐源配置") }
            }
        }
    }
    fun dismissAdd() { mutableState.update { it.copy(addTarget = null, addChoices = emptyList()) } }
    fun choosePlaylist(song: Song) {
        mutableState.update { it.copy(addTarget = song, addChoices = emptyList()) }
        val ticket = generation
        viewModelScope.launch {
            try {
                val choices = repository.playlists(checkNotNull(song.dataSourceId))
                if (ticket == generation && state.value.addTarget?.stableKey == song.stableKey)
                    mutableState.update { it.copy(addChoices = choices) }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                if (ticket == generation) mutableState.update { it.copy(error = "歌单读取失败，请检查连接与权限") }
            }
        }
    }
    fun add(playlist: NavidromePlaylist) {
        val song = state.value.addTarget ?: return
        if (state.value.adding) return
        val ticket = generation
        mutableState.update { it.copy(adding = true) }
        viewModelScope.launch {
            try {
                repository.addToPlaylist(checkNotNull(song.dataSourceId), playlist.id, song)
                if (ticket == generation) {
                    dismissAdd()
                    com.songguomusic.app.ui.components.AppNoticeCenter.post("已加入《${playlist.name}》")
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                if (ticket == generation) mutableState.update { it.copy(error = "加入歌单失败，请检查歌单写入权限") }
            } finally {
                mutableState.update { it.copy(adding = false) }
            }
        }
    }
    val likedKeys = repository.likedKeys
    fun toggleFavorite(song: Song) {
        viewModelScope.launch {
            try {
                repository.setLiked(song, song.stableKey !in repository.likedKeys.value)
                if (state.value.page == NavidromePage.Favorites) load()
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                mutableState.update { it.copy(error = (e as? SourceConnectionException)?.reason ?: "收藏操作未完成，请检查账号权限") }
            }
        }
    }
    fun play(index: Int) {
        val current = state.value
        if (index !in current.songs.indices) return
        player.playQueue(current.songs, index, source = current.sourceName)
    }
}
