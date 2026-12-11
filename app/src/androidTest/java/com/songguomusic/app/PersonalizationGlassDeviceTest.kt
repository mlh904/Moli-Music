package com.songguomusic.app

import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.songguomusic.app.ui.components.CoverBackdrop
import com.songguomusic.app.ui.components.LocalGlassDarkInk
import com.songguomusic.app.ui.components.LocalLiquidGlassMaterialMode
import com.songguomusic.app.ui.components.PlayerMenuMaterialMode
import com.songguomusic.app.ui.components.SoftLiquidGlyph
import com.songguomusic.app.ui.components.captureGlassBackdrop
import com.songguomusic.app.ui.components.chrome.ProvideSongChromePlaybackMaterial
import com.songguomusic.app.ui.components.chrome.SongChromeNavigationLens
import com.songguomusic.app.ui.components.chrome.SongChromeQuality
import com.songguomusic.app.ui.glass.GlassTabItem
import java.util.concurrent.atomic.AtomicReference
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Actual backdrop/replica/lens pixels; execution on a device is still required. */
@RunWith(AndroidJUnit4::class)
class PersonalizationGlassDeviceTest {
    @Test fun rootGlassSelectionStaysDarkInBothThemesWithOpticsEfficientAndMissingSource() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val rootBounds = AtomicReference(Rect.Zero)
        val localBounds = AtomicReference(Rect.Zero)
        val items = List(4) { GlassTabItem("tab-$it", SoftLiquidGlyph.HOME) }
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            for (dark in listOf(false, true)) {
                for ((quality, hasSource) in listOf(
                    SongChromeQuality.Balanced to true,
                    SongChromeQuality.Efficient to true,
                    SongChromeQuality.Balanced to false,
                )) {
                    scenario.onActivity { activity ->
                        activity.setContent {
                            MaterialTheme {
                                val layer = rememberGraphicsLayer()
                                val source = remember(layer) { CoverBackdrop(layer) }
                                CompositionLocalProvider(
                                    LocalLiquidGlassMaterialMode provides PlayerMenuMaterialMode.LIGHT_REFRACTION,
                                    LocalGlassDarkInk provides !dark,
                                ) {
                                    Box(Modifier.fillMaxSize()) {
                                        Box(Modifier.fillMaxSize().captureGlassBackdrop(source)
                                            .background(Color(0xFF20242A)))
                                        ProvideSongChromePlaybackMaterial(
                                            source = source.takeIf { hasSource }, quality = quality,
                                            dark = dark, reducedMotion = true,
                                        ) {
                                            Column(Modifier.fillMaxSize(),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically)) {
                                                for (root in listOf(true, false)) {
                                                    SongChromeNavigationLens(
                                                        selectedIndex = 1, items = items, onSelect = {},
                                                        onReveal = {}, collapse = { 0f }, verticalCollapse = { 0f },
                                                        enabled = false, rootGlassSelection = root,
                                                        itemContent = { _, _ -> },
                                                        modifier = Modifier.width(320.dp).height(60.dp)
                                                            .onGloballyPositioned {
                                                                (if (root) rootBounds else localBounds).set(it.boundsInWindow())
                                                            },
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    instrumentation.waitForIdleSync()
                    // Force completed platform draws so this checks the optical input,
                    // rather than the initial no-layout/missing-source frame alone.
                    repeat(3) { instrumentation.uiAutomation.takeScreenshot()?.recycle() }
                    val image = checkNotNull(instrumentation.uiAutomation.takeScreenshot())
                    try {
                        fun redAtSelection(bounds: Rect): Int {
                            assertTrue("The production selection must have a real layout", bounds.width > 0f)
                            val x = (bounds.left + bounds.width * .375f).toInt()
                            val y = bounds.center.y.toInt()
                            return (image.getPixel(x, y) ushr 16) and 255
                        }
                        val rootRed = redAtSelection(rootBounds.get())
                        val localRed = redAtSelection(localBounds.get())
                        assertTrue("Root selection must transmit the dark source: dark=$dark quality=$quality source=$hasSource red=$rootRed",
                            rootRed < 100)
                        assertTrue("The root must not reuse the local white selection: dark=$dark quality=$quality source=$hasSource root=$rootRed local=$localRed",
                            localRed > rootRed + 10)
                    } finally { image.recycle() }
                }
            }
        }
    }
}
