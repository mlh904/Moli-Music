package com.songguomusic.app.data.sources

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.serialization.json.*

internal enum class NavidromeRecommendation(val title: String) {
    DAILY("每日推荐"), RADAR("私人雷达")
}

/**
 * One retry for a request that failed for a transient reason (cold start, a dropped connection,
 * a first-request timeout). Auth, permission and malformed-response failures are final: retrying
 * them only doubles the wait before the user sees the real reason.
 */
internal fun isTransientNavidromeFailure(error: Throwable): Boolean = when (error) {
    is SourceConnectionException -> when {
        error.reason.startsWith("网络不通") || error.reason.startsWith("连接或读取超时") ||
            error.reason.startsWith("TLS 连接失败") || error.reason.startsWith("HTTP 5") -> true
        else -> false
    }
    is java.io.IOException -> true
    else -> false
}

/**
 * Run [request] and retry it once after [retryDelayMs] when it fails transiently.
 * Cancellation is never retried, and a retry can never turn a failure into a fabricated result.
 */
internal suspend fun <T> withNavidromeRetry(
    retryDelayMs: Long = 600L,
    request: suspend () -> T,
): T = try {
    request()
} catch (cancelled: CancellationException) {
    throw cancelled
} catch (error: Exception) {
    if (!isTransientNavidromeFailure(error)) throw error
    delay(retryDelayMs)
    request()
}

/** Only curated reasons reach the UI; raw server bodies and addresses are never echoed. */
internal fun navidromeRecommendationFailure(error: Throwable): String = when (error) {
    is SourceConnectionException -> error.reason
    else -> "Navidrome 推荐加载失败"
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
    // At most five album reads run together; awaitAll retains server album order, regardless
    // of completion order. Failure cancels siblings before the caller retries the whole load.
    records += coroutineScope {
        albums.take(5).mapNotNull { album ->
            (album["id"] as? JsonPrimitive)?.contentOrNull?.takeIf(String::isNotBlank)
        }.map { id -> async { request("getAlbum", mapOf("id" to id)).child("album").rows("song") } }
            .awaitAll().flatten()
    }
    // Random discovery supplements recent additions / personal favorites and frequent albums.
    records += request("getRandomSongs", mapOf("size" to if (kind == NavidromeRecommendation.DAILY) "30" else "35")).child("randomSongs").rows("song")
    return records.filter { (it["id"] as? JsonPrimitive)?.contentOrNull?.isNotBlank() == true }
        .distinctBy { (it["id"] as JsonPrimitive).content }.take(if (kind == NavidromeRecommendation.DAILY) 30 else 35)
}

private fun JsonObject.child(key: String) = get(key) as? JsonObject
    ?: throw SourceConnectionException("Subsonic 响应缺少 $key 数据")
private fun JsonObject.rows(key: String) = (get(key) as? JsonArray)?.mapNotNull { it as? JsonObject }.orEmpty()
