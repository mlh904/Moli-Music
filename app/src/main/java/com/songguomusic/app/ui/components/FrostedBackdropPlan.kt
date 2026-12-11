package com.songguomusic.app.ui.components

import kotlin.math.abs
import kotlin.math.ceil

internal data class FrostedBufferPlan(val width: Int, val height: Int, val inset: Int)

// Only the already-blurred scene uses fewer pixels; foreground and frame cadence stay native.
internal const val SharedFrostedRasterScale = .5f

internal fun sharedFrostedBufferPlan(width: Float, height: Float, blurRadius: Float): FrostedBufferPlan? =
    frostedBufferPlan(width * SharedFrostedRasterScale, height * SharedFrostedRasterScale,
        blurRadius * SharedFrostedRasterScale)

/** Validate before conversion/addition: even a rejected target must never reach record(). */
internal fun frostedBufferPlan(width: Float, height: Float, blurRadius: Float): FrostedBufferPlan? {
    if (!width.isFinite() || !height.isFinite() || !blurRadius.isFinite() ||
        width <= 0f || height <= 0f || blurRadius <= 0f || blurRadius > 256f) return null
    val inset = ceil(blurRadius.toDouble() * 2).coerceAtMost(512.0).toLong()
    val w = ceil(width.toDouble()) + 2 * inset
    val h = ceil(height.toDouble()) + 2 * inset
    if (w !in 1.0..4096.0 || h !in 1.0..4096.0 || w * h * 4 > 20L * 1024 * 1024) return null
    return FrostedBufferPlan(w.toInt(), h.toInt(), inset.toInt())
}

/** Blur and translation commute; scale/shear need the existing consumer-local filter. */
internal fun canShareFrostedBlur(xx: Float, xy: Float, yx: Float, yy: Float): Boolean =
    xx.isFinite() && xy.isFinite() && yx.isFinite() && yy.isFinite() &&
        abs(xx - 1f) <= .0001f && abs(yy - 1f) <= .0001f &&
        abs(xy) <= .0001f && abs(yx) <= .0001f
