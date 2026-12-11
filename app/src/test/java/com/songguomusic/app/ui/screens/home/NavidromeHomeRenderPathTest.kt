package com.songguomusic.app.ui.screens.home

import java.io.File
import org.junit.Assert.*
import org.junit.Test

/** Source-level guards for work that Compose/Android JVM unit tests cannot execute directly. */
class NavidromeHomeRenderPathTest {
    private val sourceRoot = File("src").takeIf(File::isDirectory) ?: File("app/src")
    private val main = File(sourceRoot, "main/java/com/songguomusic/app")

    @Test fun navidromeStripsReuseTheOriginalMosaicInsteadOfForcingNullIdentity() {
        val source = File(main, "ui/screens/home/HomeScreen.kt").readText()
        val navidrome = source.substringAfter("if (selectedSourceKey?.startsWith(\"navidrome:\") == true)")
            .substringBefore("} else if (pluginSelected)")
        assertTrue(navidrome.contains("mosaicIdentity = mosaic?.identity"))
        assertFalse(navidrome.contains("mosaicIdentity = null"))
        assertTrue(source.contains("CompositionLocalProvider(LocalRecommendationMosaicIdentity provides visual.mosaicIdentity)"))
        assertTrue(source.contains("RecommendationCoverMosaic(visual.songs, onArtworkSettled)"))
    }

    @Test fun navidromeRecommendationDownloadsDoNotJoinTheInitialArtworkGate() {
        val source = File(main, "ui/screens/home/HomeScreen.kt").readText()
        val gate = source.substringAfter("val initialArtwork = remember(").substringBefore("val contentReady =")
        assertFalse(gate.contains("navidromeRecommendations"))
        assertFalse(gate.contains("navidromeMosaic"))
        assertTrue(source.contains("if (uri != null && uri in initialArtwork)"))
    }

    @Test fun cacheSizeIsReadOnResumeInsteadOfPollingTheDisk() {
        val source = File(main, "ui/screens/settings/SettingsCacheSection.kt").readText()
        assertTrue(source.contains("repeatOnLifecycle(Lifecycle.State.RESUMED)"))
        assertTrue(source.contains("viewModel.refresh()"))
        assertFalse(source.contains("while (true)"))
        assertFalse(source.contains("delay(2_000L)"))
        assertTrue(source.contains("viewModel.clear(true)"))
        assertTrue(source.contains("viewModel.clear(false)"))
        assertTrue(source.contains("settings_playback_cache"))
    }
}
