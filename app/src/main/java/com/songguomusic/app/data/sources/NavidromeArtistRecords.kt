package com.songguomusic.app.data.sources

import kotlinx.serialization.json.*

/** ID3 artist APIs deliberately stay separate from directory-based getIndexes/getMusicDirectory. */
internal suspend fun navidromeArtistRecords(
    request: suspend (String, Map<String, String>) -> JsonObject,
): List<JsonObject> {
    val artists = request("getArtists", emptyMap())["artists"] as? JsonObject
        ?: throw SourceConnectionException("Subsonic 响应缺少 artists 数据")
    return (artists["index"] as? JsonArray).orEmpty().flatMap { index ->
        ((index as? JsonObject)?.get("artist") as? JsonArray).orEmpty().mapNotNull { it as? JsonObject }
    }
}
