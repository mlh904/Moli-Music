package com.songguomusic.app.data.sources

import kotlinx.serialization.json.*

/** ID3 artist APIs deliberately stay separate from directory-based getIndexes/getMusicDirectory. */
internal suspend fun navidromeArtistRecords(
    folderId: String?,
    request: suspend (String, Map<String, String>) -> JsonObject,
): List<JsonObject> {
    val params = folderId?.takeIf(String::isNotBlank)?.let { mapOf("musicFolderId" to it) }.orEmpty()
    val artists = request("getArtists", params)["artists"] as? JsonObject
        ?: throw SourceConnectionException("Subsonic 响应缺少 artists 数据")
    return (artists["index"] as? JsonArray).orEmpty().flatMap { index ->
        ((index as? JsonObject)?.get("artist") as? JsonArray).orEmpty().mapNotNull { it as? JsonObject }
    }
}
