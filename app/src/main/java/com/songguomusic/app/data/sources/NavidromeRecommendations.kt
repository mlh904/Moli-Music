package com.songguomusic.app.data.sources

import kotlinx.serialization.json.*

internal enum class NavidromeRecommendation(val title: String) {
    DAILY("每日推荐"), RADAR("私人雷达")
}

/** Real server records only. The injectable request function also supports offline fixture tests. */
internal suspend fun navidromeRecommendationRecords(
    kind: NavidromeRecommendation,
    request: suspend (String, Map<String, String>) -> JsonObject,
): List<JsonObject> {
    val records = mutableListOf<JsonObject>()
    if (kind == NavidromeRecommendation.RADAR) {
        records += request("getStarred2", emptyMap()).child("starred2").rows("song")
    }
    val albums = request("getAlbumList2", mapOf("type" to
        if (kind == NavidromeRecommendation.DAILY) "newest" else "frequent", "size" to "5"))
        .child("albumList2").rows("album")
    for (album in albums) {
        val id = (album["id"] as? JsonPrimitive)?.contentOrNull ?: continue
        records += request("getAlbum", mapOf("id" to id)).child("album").rows("song")
    }
    // Random discovery supplements recent additions / personal favorites and frequent albums.
    records += request("getRandomSongs", mapOf("size" to if (kind == NavidromeRecommendation.DAILY) "30" else "35")).child("randomSongs").rows("song")
    return records.filter { (it["id"] as? JsonPrimitive)?.contentOrNull?.isNotBlank() == true }
        .distinctBy { (it["id"] as JsonPrimitive).content }.take(if (kind == NavidromeRecommendation.DAILY) 30 else 35)
}

private fun JsonObject.child(key: String) = get(key) as? JsonObject
    ?: throw SourceConnectionException("Subsonic 响应缺少 $key 数据")
private fun JsonObject.rows(key: String) = (get(key) as? JsonArray)?.mapNotNull { it as? JsonObject }.orEmpty()
