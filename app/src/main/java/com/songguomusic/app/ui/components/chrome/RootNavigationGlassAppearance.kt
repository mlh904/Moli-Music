package com.songguomusic.app.ui.components.chrome

import androidx.compose.ui.graphics.Color
import com.songguomusic.app.ui.components.PersonalizationGlassAppearance
import com.songguomusic.app.ui.components.PlayerMenuMaterialMode

/** The root dock's selected body has white foreground in either app theme. */
internal fun rootNavigationUsesDarkGlassSelection(root: Boolean, mode: PlayerMenuMaterialMode?): Boolean =
    root && mode == PlayerMenuMaterialMode.LIGHT_REFRACTION

/** Shared by the recorded inner body and every no-optics/no-source selection fallback. */
internal fun navigationSelectionGlassTint(root: Boolean, mode: PlayerMenuMaterialMode?, dark: Boolean): Color =
    if (rootNavigationUsesDarkGlassSelection(root, mode)) {
        Color(0xFF303640).copy(alpha = .20f * PersonalizationGlassAppearance.OpacityScale)
    } else {
        Color.White.copy(alpha = if (dark) .14f else .65f)
    }
