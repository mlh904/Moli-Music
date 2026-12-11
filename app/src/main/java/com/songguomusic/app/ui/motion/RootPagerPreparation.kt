package com.songguomusic.app.ui.motion

import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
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
