package com.songguomusic.app.ui.motion

import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import com.songguomusic.app.util.rootPagerArtworkGate
import kotlinx.coroutines.flow.collectLatest

/** Publish cached UI during travel; start refresh work after two settled display frames. */
@Composable
internal fun rememberRootPageDataWorkPage(pager: PagerState, enabled: Boolean = true): State<Int> {
    val page = remember(pager) { mutableIntStateOf(-1) }
    LaunchedEffect(pager, enabled) {
        page.intValue = -1
        if (!enabled) return@LaunchedEffect
        val artworkOwner = Any()
        try {
            fun state() = RootPagerWorkState(pager.isScrollInProgress, pager.exactlySettledPage())
            snapshotFlow { state() }.collectLatest { status ->
                page.intValue = -1
                page.intValue = prepareRootPagerDataWork(status, rootPagerArtworkGate, artworkOwner,
                    unchanged = { state() == status }, awaitFrame = { withFrameNanos { } })
            }
        } finally {
            rootPagerArtworkGate.release(artworkOwner)
        }
    }
    return page
}

/** Shared by page optics and persistent dock optics; never reopens work on the first idle frame. */
@Composable
internal fun rememberRootPagerVisualWorkAllowed(pager: PagerState): () -> Boolean {
    val ready = remember(pager) { androidx.compose.runtime.mutableStateOf(!pager.isScrollInProgress) }
    LaunchedEffect(pager) {
        snapshotFlow { !pager.isScrollInProgress }.collectLatest { idle ->
            ready.value = false
            if (idle && awaitRootPagerIdleFrames(
                stillIdle = { !pager.isScrollInProgress }, awaitFrame = { withFrameNanos { } },
            )) ready.value = true
        }
    }
    return remember(pager) { { ready.value && !pager.isScrollInProgress } }
}

/** A cancelled older request cannot trim the preparation budget of its replacement. */
internal class RootPagerPagePreparation {
    private var owner: Any? = null
    private val preparedRadius = mutableIntStateOf(RootPagerBeyondViewportPageCount)
    val radius: Int get() = preparedRadius.intValue

    suspend fun <T> withPreparedPages(
        currentPage: Int,
        targetPage: Int,
        awaitFrame: suspend () -> Unit,
        move: suspend () -> T,
    ): T {
        val token = Any()
        owner = token
        preparedRadius.intValue = rootPagerPreparationRadius(currentPage, targetPage)
        try {
            // Let composition and layout prepare cached UI before advancing the native viewport.
            repeat(2) { awaitFrame() }
            return move()
        } finally {
            if (owner === token) {
                owner = null
                preparedRadius.intValue = RootPagerBeyondViewportPageCount
            }
        }
    }
}
