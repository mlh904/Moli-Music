package com.songguomusic.app.util

import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okio.ByteString.Companion.encodeUtf8

/** Authenticated resource identity, never a transport URL. Account/quality remain isolated. */
internal fun subsonicResourceCacheKey(value: String): String? {
    val url = value.toHttpUrlOrNull() ?: return null
    if (url.pathSegments.lastOrNull() !in setOf("getCoverArt.view", "stream.view") ||
        url.queryParameter("id").isNullOrBlank() || url.queryParameter("u") == null ||
        url.queryParameter("t") == null || url.queryParameter("s") == null) return null
    val stable = url.newBuilder().removeAllQueryParameters("t").removeAllQueryParameters("s").build()
    return "moli-subsonic:" + stable.toString().encodeUtf8().sha256().hex()
}
