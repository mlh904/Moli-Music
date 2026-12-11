package com.songguomusic.app.data.local

import com.songguomusic.app.data.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal data class RestoredPlaybackQueue(val songs: List<Song>, val index: Int)

internal fun canResolveLocalSongIds(playlistKey: String?, embedded: List<Song> = emptyList()): Boolean =
    (playlistKey == null || playlistKey.startsWith("LOCAL:")) && embedded.all(Song::isLocal)

/** Restore the selected occurrence, even if earlier files disappeared. Scan and map off Main. */
internal suspend fun resolveSavedPlaybackQueue(
    embedded: List<Song>, ids: List<Long>, index: Int, playlistKey: String?, loadLocalSongs: suspend () -> List<Song>,
): RestoredPlaybackQueue? = withContext(Dispatchers.Default) {
    if (ids.isEmpty()) return@withContext embedded.takeIf { index in it.indices }?.let { RestoredPlaybackQueue(it, index) }
    if (index !in ids.indices) return@withContext null
    if (embedded.size == ids.size && embedded.indices.all { embedded[it].id == ids[it] }) {
        return@withContext RestoredPlaybackQueue(embedded, index)
    }
    if (!canResolveLocalSongIds(playlistKey, embedded)) return@withContext null
    val byId = loadLocalSongs().associateBy(Song::id)
    if (ids[index] !in byId) return@withContext null
    val songs = ArrayList<Song>(ids.size)
    var restoredIndex = 0
    ids.forEachIndexed { originalIndex, id ->
        val song = byId[id] ?: return@forEachIndexed
        if (originalIndex == index) restoredIndex = songs.size
        songs.add(song)
    }
    RestoredPlaybackQueue(songs, restoredIndex)
}
