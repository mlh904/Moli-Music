package com.songguomusic.app.ui.screens.sources

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.songguomusic.app.data.prefs.MineLayoutRepository
import com.songguomusic.app.data.prefs.browsingNavidromeId
import com.songguomusic.app.data.sources.MusicDataSource
import com.songguomusic.app.data.sources.MusicDataSourceRepository
import com.songguomusic.app.ui.screens.settings.NavidromeBrowserSection
import com.songguomusic.app.ui.screens.settings.NavidromeBrowserViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.*
import com.songguomusic.app.ui.theme.SongText as Text

internal enum class NavidromeRootTab { HOME, SEARCH, LIBRARY }
internal data class NavidromeSelection(val id: String, val source: MusicDataSource?)

@HiltViewModel
internal class NavidromeSourceViewModel @Inject constructor(
    layout: MineLayoutRepository, sources: MusicDataSourceRepository,
) : ViewModel() {
    val selection = combine(layout.sourceSwitcherSelection, sources.sources) { key, saved ->
        browsingNavidromeId(key)?.let { id -> NavidromeSelection(id, saved.firstOrNull { it.id == id }) }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)
}

/** Root pages share the server adapter and existing rows; selection never touches the player. */
@Composable
internal fun SelectedNavidromePage(tab: NavidromeRootTab, onBack: () -> Unit): Boolean {
    val sourceModel: NavidromeSourceViewModel = hiltViewModel(key = "root-navidrome-source")
    val selection by sourceModel.selection.collectAsStateWithLifecycle()
    val selected = selection ?: return false
    val source = selected.source
    if (source == null) {
        Text("音乐源已删除，请通过右下角音源按钮重新选择", Modifier.padding(24.dp))
        return true
    }
    val browser: NavidromeBrowserViewModel = hiltViewModel(key = "root-navidrome-${tab.name}")
    LaunchedEffect(source.id, source.name, source.credentialCiphertext, source.address) {
        browser.close()
        browser.open(source.id, source.name, if (tab == NavidromeRootTab.HOME)
            com.songguomusic.app.ui.screens.settings.NavidromePage.Home else
            com.songguomusic.app.ui.screens.settings.NavidromePage.Artists)
    }
    BackHandler { if (!browser.back()) onBack() }
    Column(Modifier.fillMaxSize().padding(top = 48.dp, start = 18.dp, end = 18.dp, bottom = 144.dp)) {
        Text(when (tab) {
            NavidromeRootTab.HOME -> "${source.name} · Navidrome"
            NavidromeRootTab.SEARCH -> "搜索 · ${source.name}"
            NavidromeRootTab.LIBRARY -> "音乐库 · ${source.name}"
        }, style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(12.dp))
        NavidromeBrowserSection(browser, MaterialTheme.colorScheme.primary.copy(alpha = .14f),
            MaterialTheme.colorScheme.outline.copy(alpha = .5f), true,
            onBack = { if (!browser.back()) onBack() }, embedded = true)
    }
    return true
}
