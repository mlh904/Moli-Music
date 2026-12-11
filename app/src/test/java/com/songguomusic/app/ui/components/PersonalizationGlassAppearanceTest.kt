package com.songguomusic.app.ui.components

import androidx.compose.ui.graphics.Color
import com.songguomusic.app.ui.components.chrome.navigationSelectionGlassTint
import com.songguomusic.app.ui.components.chrome.rootNavigationUsesDarkGlassSelection
import com.songguomusic.app.ui.glass.GlassAppearance
import com.songguomusic.app.ui.glass.GlassMaterial
import com.songguomusic.app.ui.glass.GlassParameters
import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class PersonalizationGlassAppearanceTest {
    @Test fun glassProjectionOnlyReducesOpacityAndPreservesEveryConfiguredOpticalProperty() {
        val random = Random(13001)
        repeat(2_000) {
            val saved = GlassParameters(
                material = GlassMaterial.entries.random(random),
                appearance = GlassAppearance.entries.random(random),
                opacity = random.nextFloat(), blurDp = random.nextFloat() * 40f,
                extraBlurDp = random.nextFloat() * 40f, extraBlurMix = random.nextFloat(),
                refractionDp = random.nextFloat() * 60f, tintArgb = random.nextLong(0, 0xFFFFFFFFL),
                tintAmount = random.nextFloat(), edgeDepthDp = random.nextFloat() * 30f,
            )
            val glass = PersonalizationGlassAppearance.project(saved, PlayerMenuMaterialMode.LIGHT_REFRACTION)
            assertEquals("No blur/refraction/tint/motion property may change", saved.copy(opacity = glass.opacity), glass)
            assertTrue(glass.opacity >= 0f && glass.opacity <= saved.opacity)
            assertEquals(saved.opacity * .94f, glass.opacity, .00001f)
            for (mode in listOf(null, PlayerMenuMaterialMode.OFF, PlayerMenuMaterialMode.BASIC)) {
                assertSame("Other modes retain their original parameters", saved,
                    PersonalizationGlassAppearance.project(saved, mode))
            }
        }
    }

    @Test fun rootGlassSelectionKeepsADarkTranslucentInnerBodyAcrossBothThemePaths() {
        val darkThemeTint = navigationSelectionGlassTint(true, PlayerMenuMaterialMode.LIGHT_REFRACTION, true)
        val lightThemeTint = navigationSelectionGlassTint(true, PlayerMenuMaterialMode.LIGHT_REFRACTION, false)
        assertEquals(darkThemeTint, lightThemeTint)
        assertTrue(darkThemeTint.alpha in .15f.. .20f)
        assertTrue(darkThemeTint.red < .25f && darkThemeTint.green < .25f && darkThemeTint.blue < .30f)
        for (dark in listOf(false, true)) {
            assertTrue(rootNavigationUsesDarkGlassSelection(true, PlayerMenuMaterialMode.LIGHT_REFRACTION))
            assertFalse(rootNavigationUsesDarkGlassSelection(false, PlayerMenuMaterialMode.LIGHT_REFRACTION))
            val legacy = Color.White.copy(alpha = if (dark) .14f else .65f)
            assertEquals("Local filters retain their existing selection", legacy,
                navigationSelectionGlassTint(false, PlayerMenuMaterialMode.LIGHT_REFRACTION, dark))
            for (mode in listOf(null, PlayerMenuMaterialMode.OFF, PlayerMenuMaterialMode.BASIC)) {
                assertFalse(rootNavigationUsesDarkGlassSelection(true, mode))
                assertEquals("Frosted and legacy modes retain their selection", legacy,
                    navigationSelectionGlassTint(true, mode, dark))
            }
        }
        // This projection cannot alter the separately selected Frosted appearance.
        assertEquals(.26f, frostedTint(true).alpha, .005f)
        assertEquals(.32f, frostedTint(false).alpha, .005f)
        assertEquals(20f, FrostedGlassOptics.BlurDp, 0f)
    }
}
