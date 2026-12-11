package com.songguomusic.app.data.sources

import com.songguomusic.app.data.model.Song
import com.songguomusic.app.data.model.MusicSource
import com.songguomusic.app.data.remote.PlatformPlaylist
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

private const val SINGLE_PLAYLIST_ARTWORK = "navidromeSingleArtwork"
private const val FIRST_SONG_ARTWORK = "first-song-v1"

/**
 * Subsonic playlist coverArt may be a server-generated four-cover image. Keep the original
 * single-cover presentation without fetching songs just to decorate a catalogue. The marker
 * distinguishes a previously resolved first-song cover from pre-upgrade catalogue metadata.
 * [cached] must already belong to the same account and playlist.
 */
internal fun navidromePlaylistArtwork(
    playlist: PlatformPlaylist,
    songs: List<Song>? = null,
    cached: PlatformPlaylist? = null,
): PlatformPlaylist {
    if (playlist.source != MusicSource.NAVIDROME) return playlist
    val artwork = when {
        songs != null -> songs.firstOrNull()?.remoteArtworkUrl.orEmpty()
        playlist.platformData[SINGLE_PLAYLIST_ARTWORK] == FIRST_SONG_ARTWORK -> playlist.artworkUrl
        cached?.source == MusicSource.NAVIDROME && cached.id == playlist.id &&
            cached.platformData[SINGLE_PLAYLIST_ARTWORK] == FIRST_SONG_ARTWORK -> cached.artworkUrl
        else -> ""
    }
    return playlist.copy(artworkUrl = artwork,
        platformData = playlist.platformData + (SINGLE_PLAYLIST_ARTWORK to FIRST_SONG_ARTWORK))
}

/** Catalog reads never fetch full playlist contents for artwork. Detail owns those requests. */
internal suspend fun navidromePlaylistRecords(
    request: suspend (String, Map<String, String>) -> JsonObject,
): List<JsonObject> {
    val catalog = request("getPlaylists", emptyMap())["playlists"] as? JsonObject
        ?: throw SourceConnectionException("Subsonic 响应缺少 playlists 数据")
    return (catalog["playlist"] as? JsonArray)?.mapNotNull { it as? JsonObject }.orEmpty()
}

/** Prepare a complete response before emitting one favorite change, instead of N set copies. */
internal fun projectNavidromeSongs(
    values: List<JsonObject>,
    convert: (JsonObject) -> Song,
    publishLiked: (Set<String>) -> Unit,
): List<Song> {
    val liked = linkedSetOf<String>()
    val songs = values.map { record ->
        convert(record).also { song ->
            if ((record["starred"] as? JsonPrimitive)?.contentOrNull != null) liked += song.stableKey
        }
    }
    if (liked.isNotEmpty()) publishLiked(liked)
    return songs
}
