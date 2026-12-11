package com.songguomusic.app.data.sources

import com.songguomusic.app.data.model.Song
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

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
