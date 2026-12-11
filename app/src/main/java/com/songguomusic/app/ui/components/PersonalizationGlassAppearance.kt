package com.songguomusic.app.ui.components

import com.songguomusic.app.ui.glass.GlassParameters

/** A rendering projection for Settings > Personalization > Glass; saved optics stay intact. */
internal object PersonalizationGlassAppearance {
    const val OpacityScale = .94f

    fun opacityScale(mode: PlayerMenuMaterialMode?): Float =
        if (mode == PlayerMenuMaterialMode.LIGHT_REFRACTION) OpacityScale else 1f

    fun project(parameters: GlassParameters, mode: PlayerMenuMaterialMode?): GlassParameters {
        val scale = opacityScale(mode)
        return if (scale == 1f) parameters else parameters.copy(opacity = parameters.opacity * scale)
    }
}
