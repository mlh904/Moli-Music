package com.songguomusic.app.ui.screens.playlist

import com.songguomusic.app.data.model.Song
import com.songguomusic.app.data.prefs.PlaylistResume

/** A real, still-present playlist row that can be resumed from its previous playback position. */
data class PlaylistResumeTarget(
    val songKey: String,
    val index: Int,
    val positionMs: Long,
    val title: String,
) {
    val displayIndex: Int get() = index + 1
}

/**
 * Resolve a stored restart point against the currently loaded playlist.
 *
 * Matching by stable key is deliberate: a remote playlist refresh can reorder rows or remove the
 * previously played track. An index-only match could silently continue with an unrelated song.
 */
internal fun resolvePlaylistResume(
    songs: List<Song>,
    resume: PlaylistResume?,
): PlaylistResumeTarget? {
    if (resume == null || songs.isEmpty()) return null
    val index = songs.indexOfFirst { it.stableKey == resume.songStableKey }
    if (index < 0) return null
    val song = songs[index]
    return PlaylistResumeTarget(
        songKey = song.stableKey,
        index = index,
        positionMs = resume.positionMs.coerceAtLeast(0L),
        title = song.title,
    )
}
