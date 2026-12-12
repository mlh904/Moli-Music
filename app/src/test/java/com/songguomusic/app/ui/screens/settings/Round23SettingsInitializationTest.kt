package com.songguomusic.app.ui.screens.settings

import java.io.File
import org.junit.Assert.*
import org.junit.Test

/** Source guards: the Compose/Android setup is exercised by the offline full-source compile. */
class Round23SettingsInitializationTest {
    private val sourceRoot = File("src").takeIf(File::isDirectory) ?: File("app/src")
    private val source = File(sourceRoot, "main/java/com/songguomusic/app/ui/screens/settings/SettingsScreen.kt").readText()

    @Test fun musicSourcesViewModelIsCreatedOnlyInsideTheVisitedDetail() {
        assertFalse(source.contains("val musicSourcesViewModel:"))
        assertFalse(source.contains("musicSourcesState"))
        assertEquals(1, Regex("hiltViewModel\\(key = \"settings-music-data-sources\"\\)")
            .findAll(source).count())
        val detail = source.substringAfter("private fun MusicDataSourcesDetail(")
            .substringBefore("@Composable\nprivate fun SettingsTopLevelFrame(")
        assertTrue(detail.contains("hiltViewModel(key = \"settings-music-data-sources\")"))
        assertTrue(detail.contains("state.collectAsStateWithLifecycle()"))
        assertTrue(detail.contains("verticalScroll(scroll)"))
        assertTrue(detail.contains("onBackActionChanged"))
    }

    @Test fun musicSourceBackOwnershipAndResetStayWithTheOpenDetail() {
        assertTrue(source.contains("category == SettingsCategory.MUSIC_SOURCES && musicSourcesBackAction != null"))
        val detail = source.substringAfter("private fun MusicDataSourcesDetail(")
            .substringBefore("@Composable\nprivate fun SettingsTopLevelFrame(")
        assertTrue(detail.contains("backAction.takeIf { ownsBack }"))
        assertTrue(detail.contains("onDispose { onBackActionChanged(null) }"))
        assertTrue(detail.contains("viewModel.back()"))
        assertTrue(detail.contains("category != SettingsCategory.MUSIC_SOURCES || !pageActive || expansion.isClosing"))
    }
}
