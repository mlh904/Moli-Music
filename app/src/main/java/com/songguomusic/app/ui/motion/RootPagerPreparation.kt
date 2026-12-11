package com.songguomusic.app.ui.motion

import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import kotlinx.coroutines.flow.collectLatest

/** Publish cached UI during travel; start refresh work after two settled display frames. */
@Composable
internal fun rememberRootPageDataWorkPage(pager: PagerState): State<Int> {
    val page = remember(pager) { mutableIntStateOf(-1) }
    LaunchedEffect(pager) {
        snapshotFlow { pager.exactlySettledPage() ?: -1 }.collectLatest { settled ->
            page.intValue = -1
            if (settled < 0) return@collectLatest
            repeat(2) { withFrameNanos { } }
            if (pager.exactlySettledPage() == settled) page.intValue = settled
        }
    }
    return page
}

/**
 * Prepare the four fixed Root bodies while idle, one extra neighbour at a time. This work never
 * runs inside a tab command: an early tap can still show its destination without a warmup wait.
 * Callers keep page activity false for hidden bodies, so their HTTP/replay/decoration stays idle.
 */
@Composable
internal fun rememberRootPagerPreparedRadius(
    pager: PagerState,
    enabled: Boolean,
    hasHorizontalTouch: () -> Boolean,
    sceneRevision: () -> Long,
): State<Int> {
    val radius = remember(pager) { mutableIntStateOf(RootPagerBeyondViewportPageCount) }
    val currentEnabled = rememberUpdatedState(enabled)
    val currentTouch = rememberUpdatedState(hasHorizontalTouch)
    val currentSceneRevision = rememberUpdatedState(sceneRevision)
    LaunchedEffect(pager) {
        snapshotFlow {
            val idle = currentEnabled.value && !currentTouch.value() &&
                !pager.isScrollInProgress && pager.currentPageOffsetFraction == 0f
            Triple(idle, pager.pageCount, currentSceneRevision.value())
        }.collectLatest { (idle, pageCount, _) ->
            if (!idle) return@collectLatest
            val maximumRadius = (pageCount - 1).coerceAtLeast(0)
            while (radius.intValue < maximumRadius) {
                // A scroll, touch, cover or lifecycle change cancels this pending preparation.
                // Two quiet frames also separate the first layout of each newly admitted body.
                repeat(2) { withFrameNanos { } }
                if (!currentEnabled.value || currentTouch.value() || pager.isScrollInProgress ||
                    pager.currentPageOffsetFraction != 0f) return@collectLatest
                radius.intValue++
            }
        }
    }
    return radius
}
