package com.songguomusic.app.ui.screens.sources

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.songguomusic.app.data.prefs.MineLayoutRepository
import com.songguomusic.app.data.prefs.browsingNavidromeId
import com.songguomusic.app.data.sources.MusicDataSource
import com.songguomusic.app.data.sources.MusicDataSourceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.*

internal data class NavidromeSelection(val id: String, val source: MusicDataSource?)

@HiltViewModel
internal class NavidromeSourceViewModel @Inject constructor(
    layout: MineLayoutRepository, sources: MusicDataSourceRepository,
) : ViewModel() {
    val markProtocols = sources.sources.map { saved -> saved.associate { it.id to it.protocolId } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())
    val selection = combine(layout.sourceSwitcherSelection, sources.sources) { key, saved ->
        browsingNavidromeId(key)?.let { id -> NavidromeSelection(id, saved.firstOrNull { it.id == id }) }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)
}
