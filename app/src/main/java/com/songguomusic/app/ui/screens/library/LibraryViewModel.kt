package com.songguomusic.app.ui.screens.library

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.songguomusic.app.data.db.PlaylistEntity
import com.songguomusic.app.data.model.MusicSource
import com.songguomusic.app.data.model.Song
import com.songguomusic.app.data.prefs.LibraryHistoryRepository
import com.songguomusic.app.data.repository.MusicRepository
import com.songguomusic.app.data.repository.PlaylistRepository
import com.songguomusic.app.player.collectionPlaybackStartIndex
import kotlinx.coroutines.CancellationException
import com.songguomusic.app.player.PlayerController
import com.songguomusic.app.util.hasAudioPermission
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.IOException
import javax.inject.Inject

internal const val LOCAL_CATALOG_KEY = "localCatalogKey"

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val musicRepository: MusicRepository,
    private val playlistRepository: PlaylistRepository,
    private val libraryHistory: LibraryHistoryRepository,
    private val playerController: PlayerController,
    @ApplicationContext private val context: Context,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    internal val catalogKey = savedStateHandle.get<String>(LOCAL_CATALOG_KEY)

    /** null = 尚未加载（等待权限） */
    private val _songs = MutableStateFlow(musicRepository.cachedSongs())
    val songs: StateFlow<List<Song>?> = _songs

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading
    private val _readFailed = MutableStateFlow(false)
    val readFailed: StateFlow<Boolean> = _readFailed

    internal val content = _songs.map { localLibraryContent(it.orEmpty(), catalogKey) }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), LocalLibraryContent(emptyList()))

    val favoriteIds: StateFlow<Set<Long>> = playlistRepository.favoriteIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptySet())

    val playlists: StateFlow<List<PlaylistEntity>> = playlistRepository.playlists
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

    init {
        if (catalogKey == null) viewModelScope.launch { recordVisit(null) }
        else viewModelScope.launch {
            content.collect { if (hasAudioPermission(context)) recordVisit(it) }
        }
        if (hasAudioPermission(context)) loadInitial()
    }

    private suspend fun recordVisit(content: LocalLibraryContent?) {
        if (savedStateHandle.get<Boolean>("localVisitRecorded") == true) return
        try {
            when {
                catalogKey == null -> libraryHistory.recordPlaylist(MusicSource.LOCAL, "library")
                content?.album != null -> libraryHistory.recordAlbum(content.album)
                content?.artist != null -> libraryHistory.recordArtist(content.artist)
                else -> return
            }
            savedStateHandle["localVisitRecorded"] = true
        } catch (_: IOException) {
            // An unavailable history store must not hide a readable MediaStore page.
        }
    }

    private fun loadInitial() {
        viewModelScope.launch {
            _loading.value = _songs.value == null
            try { _songs.value = musicRepository.loadSongs(); _readFailed.value = false }
            catch (cancelled: CancellationException) { throw cancelled }
            catch (_: Exception) { _readFailed.value = true }
            finally { _loading.value = false }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _loading.value = true
            try { _songs.value = musicRepository.loadSongs(forceRefresh = true); _readFailed.value = false }
            catch (cancelled: CancellationException) { throw cancelled }
            catch (_: Exception) { _readFailed.value = true }
            finally { _loading.value = false }
        }
    }

    fun onPermissionResult(granted: Boolean) {
        if (granted) { if (_songs.value == null || _readFailed.value) refresh() } else _songs.value = null
    }

    fun play(songs: List<Song>, startIndex: Int, source: String = "音乐库") {
        playerController.playQueue(songs, startIndex, source = source)
    }

    fun playAll(songs: List<Song>, source: String) {
        val index = collectionPlaybackStartIndex(songs.size, playerController.playMode.value) ?: return
        play(songs, index, source)
    }

    fun playNext(song: Song) = playerController.playNext(song)

    fun toggleFavorite(songId: Long) {
        viewModelScope.launch { playlistRepository.toggleFavorite(songId) }
    }

    fun addToPlaylist(playlistId: Long, songId: Long) {
        viewModelScope.launch { playlistRepository.addSongToPlaylist(playlistId, songId) }
    }

    fun createAndAdd(name: String, songId: Long) {
        viewModelScope.launch {
            val id = playlistRepository.createPlaylist(name)
            playlistRepository.addSongToPlaylist(id, songId)
        }
    }
}
