package com.songguomusic.app.ui.motion

import kotlin.math.abs

internal const val RootTabTransitionMillis = 200

/** Warm every item along a dock trip before moving; keep only one neighbour afterwards. */
internal fun rootPagerPreparationRadius(currentPage: Int, targetPage: Int?): Int =
    if (targetPage == null) RootPagerBeyondViewportPageCount
    else maxOf(RootPagerBeyondViewportPageCount, abs(targetPage - currentPage))

/** Foreground fades in clipped page columns; optical material stays at its original opacity. */
internal fun rootPagerPageAlpha(offset: Float): Float =
    if (offset.isFinite()) (1f - abs(offset)).coerceIn(0f, 1f) else 1f
