package com.songguomusic.app.ui.screens.christmas

import kotlin.math.min
import kotlin.math.sin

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
