package com.songguomusic.app.ui.motion

import com.songguomusic.app.util.ArtworkMotionGate

internal data class RootPagerWorkState(val scrolling: Boolean, val exactPage: Int?) {
    val prepareVisuals: Boolean get() = !scrolling
}

/** A cancelled drag may be idle between anchors. It must not block all images indefinitely. */
internal suspend fun prepareRootPagerDataWork(
    state: RootPagerWorkState,
    artworkGate: ArtworkMotionGate,
    owner: Any,
    unchanged: () -> Boolean,
    awaitFrame: suspend () -> Unit,
): Int {
    if (!state.prepareVisuals) {
        artworkGate.hold(owner)
        return -1
    }
    val page = state.exactPage
    if (page == null) {
        artworkGate.release(owner)
        return -1
    }
    artworkGate.hold(owner)
    if (!awaitRootPagerIdleFrames(unchanged, awaitFrame)) return -1
    artworkGate.release(owner)
    return page
}

/** Idle visual preparation is also allowed at a preserved fractional scroll position. */
internal suspend fun awaitRootPagerIdleFrames(
    stillIdle: () -> Boolean,
    awaitFrame: suspend () -> Unit,
): Boolean {
    if (!stillIdle()) return false
    repeat(2) {
        awaitFrame()
        if (!stillIdle()) return false
    }
    return true
}
