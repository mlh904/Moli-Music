package com.songguomusic.app.player

internal data class EmbyTrack(val owner: String, val item: String)
internal data class EmbyEvent(val track: EmbyTrack, val path: String, val position: Long, val paused: Boolean)

internal class EmbyPlayback(private val emit: (EmbyEvent) -> Unit) {
    private var current: EmbyTrack? = null
    private var paused = false
    var position = 0L
    val running get() = current != null && !paused

    fun update(track: EmbyTrack?, playing: Boolean, at: Long, tick: Boolean = false) {
        if (current != track) {
            current?.let { emit(EmbyEvent(it, "/Stopped", position, true)) }
            current = null
        }
        if (track == null || (current == null && !playing)) return
        position = at.coerceAtLeast(0)
        if (current == null || paused == playing || (tick && playing)) {
            emit(EmbyEvent(track, if (current == null) "" else "/Progress", position, !playing))
        }
        current = track
        paused = !playing
    }
}
