package com.songguomusic.app.ui.screens.settings

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
import com.songguomusic.app.data.prefs.cacheCapacityChoicesMb
import com.songguomusic.app.data.prefs.artworkConcurrencyChoices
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
    val imageCapacity = settings.artworkCacheCapacityMb
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), 512)
    val audioCapacity = settings.audioCacheCapacityMb
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), 1024)
    val imageConcurrency = settings.artworkRequestConcurrency
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), 12)

    suspend fun refresh() {
        try { size.value = cache.size() }
        catch (cancel: CancellationException) { throw cancel }
        catch (_: Exception) { message.value = "缓存大小暂时读取失败，请重试" }
    }

    fun refreshSize() { viewModelScope.launch { refresh() } }
    fun setPlaybackCacheEnabled(enabled: Boolean) {
        viewModelScope.launch { settings.setPlaybackCacheEnabled(enabled) }
    }

    private fun change(action: suspend () -> Unit, success: String) {
        if (busy.value) return
        busy.value = true
        viewModelScope.launch {
            try { action(); refresh(); message.value = success }
            catch (cancel: CancellationException) { throw cancel }
            catch (_: Exception) { message.value = "操作未完成，请稍后重试" }
            finally { busy.value = false }
        }
    }
    fun setImageCapacity(mb: Int) = change({
        settings.setArtworkCacheCapacityMb(mb); cache.setArtworkCapacity(mb)
    }, "图片缓存容量已更新")
    fun setAudioCapacity(mb: Int) = change({
        settings.setAudioCacheCapacityMb(mb); cache.setAudioCapacity(mb)
    }, "音频缓存容量已更新")
    fun setImageConcurrency(value: Int) = change({
        settings.setArtworkRequestConcurrency(value); cache.setArtworkConcurrency(value)
    }, "图片请求并发上限已更新")
    fun clear(artwork: Boolean) = change({
        if (artwork) cache.clearArtwork() else cache.clearAudio()
    }, "${if (artwork) "图片" else "音频"}缓存已清理，后续加载会重新缓存")
}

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
    val imageCapacity by viewModel.imageCapacity.collectAsStateWithLifecycle()
    val audioCapacity by viewModel.audioCapacity.collectAsStateWithLifecycle()
    val concurrency by viewModel.imageConcurrency.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(enabled, lifecycleOwner) {
        // Disk snapshots only on entry/resume and explicit actions, never during frame updates.
        if (enabled) lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) { viewModel.refresh() }
    }
    val interactive = enabled && !busy
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("缓存设置", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = Color.White)
        CacheSectionLabel("图片缓存")
        CacheGlassCard {
            CacheRow(size?.let { "${it.artworkCount} 项 / ${formatManagedCacheBytes(it.artworkBytes)}" } ?: "读取中…",
                "settings_artwork_cache_size", interactive, "folder", "刷新图片缓存统计", viewModel::refreshSize)
            CacheDivider()
            CacheRow("清除图片缓存", "settings_clear_artwork_cache", interactive, "delete") { viewModel.clear(true) }
        }
        CacheLimitCard("最大图片缓存容量", "设置存储图片在硬盘的最大占用空间", cacheCapacityChoicesMb,
            imageCapacity, "settings_artwork_capacity", interactive, ::capacityLabel, viewModel::setImageCapacity)
        CacheLimitCard("最大并发请求图片数量", "限制同时向服务器请求图片的数量", artworkConcurrencyChoices,
            concurrency, "settings_artwork_concurrency", interactive, Int::toString, viewModel::setImageConcurrency)
        CacheGlassCard {
            CacheSectionLabel("手动封面")
            CacheRow(size?.let { "${it.manualCoverCount} 张 / ${formatManagedCacheBytes(it.manualCoverBytes)}" } ?: "读取中…",
                "settings_manual_cover_size", interactive, "folder", "刷新手动封面统计", viewModel::refreshSize)
            CacheDescription("你为音乐库手动设置的封面，不受清除图片缓存影响")
        }
        CacheSectionLabel("音频缓存")
        CacheGlassCard {
            CacheRow(size?.let { formatManagedCacheBytes(it.audioBytes) } ?: "读取中…",
                "settings_audio_cache_size", interactive, "list", "刷新音频缓存统计", viewModel::refreshSize)
            CacheDivider()
            CacheRow("清除全部音频缓存", "settings_clear_audio_cache", interactive, "delete") { viewModel.clear(false) }
        }
        CacheLimitCard("最大音频缓存大小", "音频缓存占用的最大磁盘空间", cacheCapacityChoicesMb,
            audioCapacity, "settings_audio_capacity", interactive, ::capacityLabel, viewModel::setAudioCapacity)
        PlaybackSettingSwitch("播放缓存", "开启后边播放边缓存，后续播放可复用本地音频。",
            cacheEnabled, "settings_playback_cache", palette, viewModel::setPlaybackCacheEnabled, interactive)
        message?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = .7f),
            modifier = Modifier.testTag("settings_cache_result")) }
    }
}

@Composable
private fun CacheGlassCard(content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(22.dp)
    Column(Modifier.fillMaxWidth().settingsDetailSurface(shape).clip(shape)
        .background(Color.White.copy(alpha = .045f)).border(1.dp, Color.White.copy(alpha = .07f), shape)
        .padding(horizontal = 16.dp, vertical = 10.dp), content = content)
}

@Composable
private fun CacheSectionLabel(label: String) {
    Text(label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = Color.White)
}

@Composable
private fun CacheDescription(text: String) {
    Text(text, Modifier.padding(top = 4.dp, bottom = 8.dp), style = MaterialTheme.typography.bodySmall,
        color = Color.White.copy(alpha = .56f))
}

@Composable
private fun CacheDivider() { Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = .07f))) }

@Composable
private fun CacheRow(title: String, tag: String, enabled: Boolean, glyph: String,
    description: String = title, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().testTag(tag).semantics { contentDescription = description }
        .clickable(enabled = enabled, role = Role.Button, onClick = onClick).heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        if (glyph == "delete") Icon(Icons.Filled.DeleteOutline, null, Modifier.size(20.dp), tint = Color.White.copy(alpha = .8f))
        else Canvas(Modifier.size(20.dp)) {
            val ink = Color.White.copy(alpha = .8f)
            if (glyph == "folder") {
                val path = Path().apply {
                    moveTo(size.width * .08f, size.height * .27f)
                    lineTo(size.width * .39f, size.height * .27f)
                    lineTo(size.width * .49f, size.height * .4f)
                    lineTo(size.width * .92f, size.height * .4f)
                    lineTo(size.width * .92f, size.height * .83f)
                    lineTo(size.width * .08f, size.height * .83f); close()
                }
                drawPath(path, ink, style = Stroke(1.5.dp.toPx()))
            } else repeat(3) { index ->
                val y = size.height * (.25f + index * .25f)
                drawLine(ink, Offset(size.width * .1f, y), Offset(size.width * .9f, y), 1.5.dp.toPx())
            }
        }
        Text(title, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = Color.White)
        Icon(Icons.Filled.ChevronRight, null, Modifier.size(18.dp), tint = Color.White.copy(alpha = .5f))
    }
}

@Composable
private fun CacheLimitCard(title: String, description: String, options: List<Int>, selected: Int,
    tag: String, enabled: Boolean, label: (Int) -> String, onSelect: (Int) -> Unit) {
    CacheGlassCard {
        CacheSectionLabel(title)
        CacheDescription(description)
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = .16f))
            .padding(4.dp).selectableGroup().testTag(tag), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            options.forEach { value ->
                Box(Modifier.weight(1f).clip(RoundedCornerShape(50))
                    .background(if (value == selected) Color.White.copy(alpha = .2f) else Color.Transparent)
                    .selectable(selected = value == selected, enabled = enabled, role = Role.RadioButton) { onSelect(value) }
                    .heightIn(min = 40.dp).testTag("${tag}_$value"), contentAlignment = Alignment.Center) {
                    Text(label(value), style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (value == selected) FontWeight.SemiBold else FontWeight.Normal,
                        color = Color.White.copy(alpha = if (value == selected) 1f else .6f))
                }
            }
        }
    }
}

private fun capacityLabel(mb: Int): String = if (mb == 512) "512MB" else "${mb / 1024}GB"

internal fun formatManagedCacheBytes(bytes: Long): String = when {
    bytes >= 1024L * 1024 -> String.format(Locale.ROOT, "%.2f MB", bytes / 1024.0 / 1024.0)
    bytes >= 1024 -> String.format(Locale.ROOT, "%.1f KB", bytes / 1024.0)
    else -> "$bytes B"
}
