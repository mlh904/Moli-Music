package com.songguomusic.app.ui.screens.christmas

import kotlin.math.min
import kotlin.math.cos
import kotlin.math.sin

internal class SnowRim(tier: Int, val angle: Float) {
    val x: Float
    val y: Float
    private val phase = tier * 2.37f
    private val taper = (1f - tier * .068f) * (cos(angle) * 3f).coerceIn(0f, 1f)

    init {
        val height = tier.toFloat() / TIERS
        val radius = skirt(height)
        val point = TreePoint(sin(angle) * radius, (height - .5f) * TREE_HEIGHT, cos(angle) * radius,
            0f, 0f, 0f, 0, 0f)
        point.project(TreeCamera().apply { unit = 1f })
        x = point.screenX
        y = point.screenY
    }

    fun thickness(cover: Float, yaw: Float): Float {
        val turn = angle - yaw
        val drift = .52f + .38f * sin(turn * 5f + phase) + .23f * sin(turn * 13f - phase) +
            .14f * sin(turn * 31f + phase)
        return taper * cover * .135f * (drift + .26f * cover).coerceIn(0f, 1f)
    }
}

internal const val MAX_SHED_SNOW_CLUMPS = 18
internal const val SHED_SNOW_DURATION = 1.25f

internal class TreeSnow {
    var branchCoverage = .3f
        private set
    var groundCoverage = .34f
        private set
    var shedAge = SHED_SNOW_DURATION
        private set
    var shedAmount = 0f
        private set

    val surface get() = 5.77f - .24f * groundCoverage
    val shakeOffset get() = sin(shedAge * 48f) * .11f * (1f - shedAge * 2f).coerceAtLeast(0f)

    fun progress(index: Int): Float {
        val delay = (index * 7 % 11) * .026f
        val duration = .36f + (index % TIERS) * .125f
        return ((shedAge - delay) / duration).coerceIn(0f, 1f)
    }

    fun advance(delta: Float) {
        if (!delta.isFinite() || delta <= 0f) return
        val step = delta.coerceAtMost(.1f)
        if (shedAge < SHED_SNOW_DURATION) {
            var landed = 0
            for (index in 0 until MAX_SHED_SNOW_CLUMPS) if (progress(index) == 1f) landed--
            shedAge = (shedAge + step).coerceAtMost(SHED_SNOW_DURATION)
            for (index in 0 until MAX_SHED_SNOW_CLUMPS) if (progress(index) == 1f) landed++
            groundCoverage = min(1f, groundCoverage + shedAmount * .48f * landed / MAX_SHED_SNOW_CLUMPS)
        } else {
            branchCoverage = min(1f, branchCoverage + step * .018f)
            groundCoverage = min(1f, groundCoverage + step * .004f)
        }
    }

    fun shake(): Boolean {
        if (shedAge < SHED_SNOW_DURATION || branchCoverage <= .08f) return false
        shedAmount = branchCoverage
        branchCoverage = 0f
        shedAge = 0f
        return true
    }
}
