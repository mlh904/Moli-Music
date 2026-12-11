package com.songguomusic.app.ui.screens.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewModelScope
import com.songguomusic.app.data.cache.CacheManagementRepository
import com.songguomusic.app.data.cache.ManagedCacheSize
import com.songguomusic.app.data.prefs.SettingsRepository
import com.songguomusic.app.ui.components.settingsDetailSurface
import com.songguomusic.app.ui.screens.home.ListeningCardPalette
import com.songguomusic.app.ui.theme.SongText as Text
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
internal class CacheSettingsViewModel @Inject constructor(
    private val cache: CacheManagementRepository,
    private val settings: SettingsRepository,
) : ViewModel() {
    val size = MutableStateFlow<ManagedCacheSize?>(null)
    val busy = MutableStateFlow(false)
    val message = MutableStateFlow<String?>(null)
    val playbackCacheEnabled = settings.playbackCacheEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), true)

    suspend fun refresh() {
        try { size.value = cache.size() }
        catch (cancel: CancellationException) { throw cancel }
        catch (_: Exception) { message.value = "缓存大小暂时读取失败，请重试" }
    }

    fun setPlaybackCacheEnabled(enabled: Boolean) {
        viewModelScope.launch { settings.setPlaybackCacheEnabled(enabled) }
    }

    fun clear(artwork: Boolean) {
        if (busy.value) return
        busy.value = true
        viewModelScope.launch {
            try {
                if (artwork) cache.clearArtwork() else cache.clearAudio()
                refresh()
                message.value = "${if (artwork) "图片" else "音频"}缓存已清理，后续加载会重新缓存"
            } catch (cancel: CancellationException) { throw cancel }
            catch (_: Exception) { message.value = "缓存未完全清理，请稍后重试" }
            finally { busy.value = false }
        }
    }
}

/** Uses the original settings surfaces and switch; all traversal and journal work runs on IO. */
@Composable
internal fun CacheSettingsSection(
    palette: ListeningCardPalette,
    enabled: Boolean = true,
    viewModel: CacheSettingsViewModel = hiltViewModel(),
) {
    val size by viewModel.size.collectAsStateWithLifecycle()
    val busy by viewModel.busy.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val cacheEnabled by viewModel.playbackCacheEnabled.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(enabled, lifecycleOwner) {
        // The size is a snapshot, not live telemetry. Read on entry/resume and after clear;
        // never traverse the disk caches again behind a running animation.
        if (enabled) lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            viewModel.refresh()
        }
    }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Column(Modifier.fillMaxWidth().settingsDetailSurface(RoundedCornerShape(22.dp)).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("缓存设置", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            CacheClearRow("图片缓存", size?.artworkBytes, "settings_clear_artwork_cache", enabled && !busy) { viewModel.clear(true) }
            CacheClearRow("音频缓存", size?.audioBytes, "settings_clear_audio_cache", enabled && !busy) { viewModel.clear(false) }
            Text("点按对应行清理。下载音乐、手动封面、账号和歌单保留。",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            message?.let { Text(it, style = MaterialTheme.typography.bodySmall, modifier = Modifier.testTag("settings_cache_result")) }
        }
        PlaybackSettingSwitch("播放缓存", "开启后边播放边缓存，后续播放可复用本地音频。",
            cacheEnabled, "settings_playback_cache", palette, viewModel::setPlaybackCacheEnabled, enabled && !busy)
    }
}

@Composable
private fun CacheClearRow(title: String, bytes: Long?, tag: String, enabled: Boolean, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().testTag(tag).clickable(enabled = enabled, role = Role.Button, onClick = onClick)
        .heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Text(if (bytes == null) "读取中…" else "${formatManagedCacheBytes(bytes)} · 清理 ›",
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

internal fun formatManagedCacheBytes(bytes: Long): String = when {
    bytes >= 1024L * 1024 -> String.format(Locale.ROOT, "%.2f MB", bytes / 1024.0 / 1024.0)
    bytes >= 1024 -> String.format(Locale.ROOT, "%.1f KB", bytes / 1024.0)
    else -> "$bytes B"
}
