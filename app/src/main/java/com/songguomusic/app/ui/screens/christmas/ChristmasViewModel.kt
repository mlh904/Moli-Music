package com.songguomusic.app.ui.screens.christmas

import android.annotation.SuppressLint
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.songguomusic.app.data.model.Song
import com.songguomusic.app.data.prefs.recentSourceKey
import com.songguomusic.app.data.repository.MusicRepository
import com.songguomusic.app.data.repository.PlaylistRepository
import com.songguomusic.app.player.PlayerController
import com.songguomusic.app.ui.PlayerViewModel
import com.songguomusic.app.ui.screens.home.HomeRecentPlayback
import com.songguomusic.app.ui.screens.home.HomeViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

internal const val MAX_CARDS = 12
private const val PREVIEW_SOURCE = "Christmas"

internal fun christmasSongs(
    source: String?, recent: List<HomeRecentPlayback>, favorites: List<Song>,
    queue: List<Song>, recommendations: List<Song>,
): List<Song> {
    val sessions = recent.asSequence().filter { source == null || it.sourceKey == source }
        .map { it.session }.filterNot { it.source == PREVIEW_SOURCE }
    val candidates = sequence {
        for (session in sessions) session.songs.getOrNull(session.index)?.let { yield(it) }
        yieldAll(favorites)
        yieldAll(queue)
        for (session in sessions) yieldAll(session.songs)
        yieldAll(recommendations)
    }
    return candidates.filter { song ->
        val key = song.recentSourceKey()?.replaceFirst("server:", "navidrome:")
        key != null && (source == null || key == source)
    }.distinctBy(Song::stableKey).take(MAX_CARDS).toList()
}

@HiltViewModel
@SuppressLint("UnsafeOptInUsageError")
internal class ChristmasViewModel @Inject constructor(
    private val controller: PlayerController,
    private val library: MusicRepository,
    private val playlists: PlaylistRepository,
) : ViewModel() {
    private var restore: ((Boolean) -> Unit)? = null
    var previewCards: List<Song>? by mutableStateOf(null)
        private set
    var boxEnabled by mutableStateOf(true)
        private set

    fun ornaments(home: HomeViewModel, player: PlayerViewModel) = combine(
        home.browsingSource, home.recentPlayback,
        combine(player.queue, player.favoriteKeys) { queue, keys ->
            queue to queue.asSequence().filter { it.stableKey in keys }.take(MAX_CARDS).toList()
        },
        playlists.favoriteIdsForUi.map { ids ->
            if (ids.isEmpty()) emptyList() else library.loadSongs().asSequence()
                .filter { it.id in ids }.take(MAX_CARDS).toList()
        }.catch { emit(emptyList()) },
        combine(home.neteaseDailySongs, home.qqDailySongs, home.kugouDailySongs, home.neteaseRadarSongs,
            home.navidromeRecommendations) { netease, qq, kugou, radar, navidrome ->
            netease.take(MAX_CARDS) + qq.take(MAX_CARDS) + kugou.take(MAX_CARDS) + radar.take(MAX_CARDS) +
                navidrome.values.flatMap { it.songs.take(MAX_CARDS) }
        },
    ) { source, recents, current, local, daily ->
        if (source == null) emptyList() else christmasSongs(source.key, recents,
            current.second + local, current.first, daily)
    }.distinctUntilChanged().flowOn(Dispatchers.IO)

    fun enter() {
        if (restore == null) restore = controller.pauseForPreview()
    }

    fun play(song: Song, cards: List<Song>) {
        boxEnabled = false
        previewCards = cards
        controller.playQueue(listOf(song), source = PREVIEW_SOURCE)
    }

    fun toggleBox() {
        if (!boxEnabled) controller.pausePlayback()
        boxEnabled = !boxEnabled
    }

    fun yieldToPlayer() { boxEnabled = false }

    fun leave() {
        val action = restore ?: return
        restore = null
        val previewed = previewCards != null
        if (!previewed || controller.queueSource.value == PREVIEW_SOURCE) action(previewed)
    }

    override fun onCleared() = leave()
}
