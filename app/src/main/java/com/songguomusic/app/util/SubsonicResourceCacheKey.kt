package com.songguomusic.app.util

import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okio.ByteString.Companion.encodeUtf8

/** Authenticated resource identity, never a transport URL. Account/quality remain isolated. */
internal fun subsonicResourceCacheKey(value: String): String? {
    return stableSubsonicResourceKey(value, artworkOnly = false)
}

/** Only cover authentication rotates without changing the displayed artwork. */
internal fun subsonicArtworkIdentity(value: String): String? {
    // Ordinary artwork and opaque Coil keys need no extra URL parse. Encoded paths still parse.
    if (!value.contains("getCoverArt.view") && '%' !in value) return null
    return stableSubsonicResourceKey(value, artworkOnly = true)
}

private fun stableSubsonicResourceKey(value: String, artworkOnly: Boolean): String? {
    val url = value.toHttpUrlOrNull() ?: return null
    val endpoint = url.pathSegments.lastOrNull()
    if ((endpoint != "getCoverArt.view" && (artworkOnly || endpoint != "stream.view")) ||
        url.queryParameter("id").isNullOrBlank() || url.queryParameter("u") == null ||
        url.queryParameter("t") == null || url.queryParameter("s") == null) return null
    val stable = url.newBuilder().removeAllQueryParameters("t").removeAllQueryParameters("s").build()
    return "moli-subsonic:" + stable.toString().encodeUtf8().sha256().hex()
}
