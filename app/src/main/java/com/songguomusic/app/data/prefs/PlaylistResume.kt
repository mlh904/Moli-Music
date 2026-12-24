package com.songguomusic.app.data.prefs

import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

internal const val MAX_PLAYLIST_RESUMES = 80

/**
 * Per-playlist restart point. The song identity is the stable key rather than a position-only
 * index so a refreshed remote playlist never resumes the wrong track when its order changes.
 */
@Serializable
data class PlaylistResume(
    val playlistKey: String,
    val songStableKey: String,
    val index: Int,
    val positionMs: Long,
    val playedAt: Long,
)

/**
 * Keep one newest entry per playlist. A playlist without a playlistKey is an ordinary queue, not
 * a playlist, and must never create a resume point for any list.
 */
internal fun updatePlaylistResumes(
    previous: List<PlaylistResume>,
    session: RecentSession,
    limit: Int = MAX_PLAYLIST_RESUMES,
): List<PlaylistResume> {
    val playlistKey = session.playlistKey?.trim().orEmpty()
    if (playlistKey.isEmpty() || limit <= 0) return previous
    val song = session.songs.getOrNull(session.index) ?: return previous
    val songKey = song.stableKey
    if (songKey.isBlank()) return previous
    val entry = PlaylistResume(
        playlistKey = playlistKey,
        songStableKey = songKey,
        index = session.index.coerceAtLeast(0),
        positionMs = session.positionMs.coerceAtLeast(0L),
        playedAt = session.playedAt,
    )
    return (listOf(entry) + previous.filterNot { it.playlistKey == playlistKey }).take(limit)
}

internal fun decodePlaylistResumes(raw: String, json: Json): List<PlaylistResume> {
    if (raw.isBlank()) return emptyList()
    return runCatching { json.decodeFromString(ListSerializer(PlaylistResume.serializer()), raw) }
        .getOrDefault(emptyList())
        .take(MAX_PLAYLIST_RESUMES)
}
