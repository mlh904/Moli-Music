package com.songguomusic.app.ui.screens.christmas

import kotlin.math.abs
import kotlin.math.hypot

internal class TreeGesture(private val slop: Float) {
    private enum class Mode { Pending, Rotate, Vertical, Multi }

    private var mode = Mode.Pending
    private var initialSpan = 0f
    private var previousSpan = 0f
    val rotating get() = mode == Mode.Rotate
    val multiTouch get() = mode == Mode.Multi

    fun move(dx: Float, dy: Float) {
        if (mode != Mode.Pending || hypot(dx, dy) <= slop) return
        mode = if (abs(dx) > abs(dy)) Mode.Rotate else Mode.Vertical
    }

    fun canTap(dx: Float, dy: Float, durationMs: Long) =
        mode == Mode.Pending && withinTapLimits(hypot(dx, dy), slop, durationMs)

    fun pinch(span: Float): Float {
        mode = Mode.Multi
        if (span <= 0f || !span.isFinite()) {
            initialSpan = 0f
            previousSpan = 0f
            return 1f
        }
        if (initialSpan == 0f) initialSpan = span
        if (previousSpan == 0f && abs(span - initialSpan) <= 2f * slop) return 1f
        val baseline = if (previousSpan > 0f) previousSpan else initialSpan
        previousSpan = span
        return span / baseline
    }
}
