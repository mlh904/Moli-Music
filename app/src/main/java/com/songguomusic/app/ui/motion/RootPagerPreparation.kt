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
