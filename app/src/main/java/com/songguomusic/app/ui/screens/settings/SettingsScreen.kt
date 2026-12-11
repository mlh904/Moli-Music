package com.songguomusic.app.ui.screens.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import com.songguomusic.app.ui.components.GlassSwitch as Switch
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.SwitchDefaults
import com.songguomusic.app.ui.theme.SongText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.songguomusic.app.BuildConfig
import com.songguomusic.app.ui.components.LiquidGlassDialogFrame
import com.songguomusic.app.ui.components.LiquidGlassDropdownMenu
import com.songguomusic.app.ui.components.LocalGlassMenuExit
import com.songguomusic.app.ui.components.LocalRootCardSlotBridge
import com.songguomusic.app.ui.components.rememberGlassDialogSiblingOverlayHost
import com.songguomusic.app.ui.components.GlassInPlaceBackGesture
import com.songguomusic.app.ui.components.LocalSettingsDetailStyle
import com.songguomusic.app.ui.components.clearLiquidGlass
import com.songguomusic.app.ui.components.settingsDetailSurface
import com.songguomusic.app.ui.components.SettingsReferenceGlassInk
import com.songguomusic.app.ui.components.SettingsReferenceGlassSecondaryInk
import com.songguomusic.app.ui.components.SettingsReferenceGlassBackground
import com.songguomusic.app.ui.components.GlassMaterialTheme
import com.songguomusic.app.ui.components.LocalGlassDarkInk
import com.songguomusic.app.ui.components.LocalGlassPanelMotion
import com.songguomusic.app.ui.components.SettingsReferenceGlassColorScheme
import com.songguomusic.app.ui.components.PageCardMetrics
import com.songguomusic.app.ui.components.LocalPlaybackGlassOptics
import com.songguomusic.app.ui.glass.rememberDemoGlassShape
import com.songguomusic.app.ui.motion.SettingsCardSourceKey
import com.songguomusic.app.ui.motion.LocalSongMotion
import com.songguomusic.app.ui.motion.LocalSurfaceSource
import com.songguomusic.app.ui.motion.armSurfaceVisualOnTouch
import com.songguomusic.app.ui.motion.rememberSurfaceVisual
import com.songguomusic.app.ui.motion.surfaceControlSource
import com.songguomusic.app.ui.motion.surfaceReturnTarget
import com.songguomusic.app.update.UpdateActionButton
import com.songguomusic.app.update.UpdateDialogSourceKey
import com.songguomusic.app.update.UpdateViewModel
import com.songguomusic.app.data.listening.ListeningRecordRepository
import com.songguomusic.app.data.model.MusicSource
import com.songguomusic.app.data.model.NavidromeStreamQuality
import com.songguomusic.app.util.ArtworkCacheStats
import com.songguomusic.app.util.artworkCacheStats
import com.songguomusic.app.util.clearArtworkCache
import com.songguomusic.app.player.AudioCacheStats
import com.songguomusic.app.player.audioCacheStats
import com.songguomusic.app.player.clearAudioCache
import com.songguomusic.app.data.plugins.MusicPluginRepository
import com.songguomusic.app.data.prefs.SettingsRepository
import com.songguomusic.app.data.prefs.AnimationSpeed
import com.songguomusic.app.data.prefs.DEFAULT_NEIGHBOR_PREFETCH_COUNT
import com.songguomusic.app.data.prefs.FontColorPreference
import com.songguomusic.app.data.prefs.MAX_NEIGHBOR_PREFETCH_COUNT
import com.songguomusic.app.data.prefs.PlaybackInterruptionSettings
import com.songguomusic.app.data.prefs.PlaybackTransition
import com.songguomusic.app.data.remote.PrivatePlaybackAccounts
import com.songguomusic.app.ui.screens.home.ListeningCardPalette
import com.songguomusic.app.ui.screens.home.animateListeningCardPalette
import com.songguomusic.app.ui.screens.home.deriveAmbientCollectionPalette
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CancellationException

internal data class ListeningCalendarSourceSettings(
    val names: Map<String, String>,
    val excludedSources: Set<String>,
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val privateAccounts: PrivatePlaybackAccounts,
    records: ListeningRecordRepository,
    plugins: MusicPluginRepository,
) : ViewModel() {
    val animationSpeed: StateFlow<AnimationSpeed?> = settingsRepository.animationSpeed
        .map<AnimationSpeed, AnimationSpeed?> { it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), null)

    fun setAnimationSpeed(speed: AnimationSpeed) {
        viewModelScope.launch { settingsRepository.setAnimationSpeed(speed) }
    }

    val framePerformanceDiagnosticsEnabled = settingsRepository.framePerformanceDiagnosticsEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), false)

    fun setFramePerformanceDiagnosticsEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setFramePerformanceDiagnosticsEnabled(enabled) }
    }

    val fontColor: StateFlow<FontColorPreference?> = settingsRepository.fontColor
        .map<FontColorPreference, FontColorPreference?> { it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), null)

    fun setFontColor(preference: FontColorPreference) {
        viewModelScope.launch { settingsRepository.setFontColor(preference) }
    }

    val privatePlaybackEnabled = settingsRepository.privatePlaybackAccountEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), false)
    val privatePlaybackSources = privateAccounts.configuredSources
    fun setPrivatePlaybackEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setPrivatePlaybackAccountEnabled(enabled && privatePlaybackSources.isNotEmpty()) }
    }
    val playbackInterruptionSettings = settingsRepository.playbackInterruptionSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), PlaybackInterruptionSettings())

    fun setResumeAfterInterruption(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setResumeAfterInterruption(enabled) }
    }

    fun setAllowConcurrentPlayback(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setAllowConcurrentPlayback(enabled) }
    }
    val playbackTransition = settingsRepository.playbackTransition.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), PlaybackTransition.SEAMLESS)
    fun setPlaybackTransition(value: PlaybackTransition) { viewModelScope.launch { settingsRepository.setPlaybackTransition(value) } }

    val neighborPrefetchCount: StateFlow<Int> = settingsRepository.neighborPrefetchCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), DEFAULT_NEIGHBOR_PREFETCH_COUNT)

    fun setNeighborPrefetchCount(value: Int) {
        viewModelScope.launch { settingsRepository.setNeighborPrefetchCount(value) }
    }

    val autoAdaptQualityByNetwork: StateFlow<Boolean> = settingsRepository.autoAdaptQualityByNetwork
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), true)

    fun setAutoAdaptQualityByNetwork(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setAutoAdaptQualityByNetwork(enabled) }
    }
    val playbackCacheEnabled = settingsRepository.playbackCacheEnabled.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), true)
    fun setPlaybackCacheEnabled(value: Boolean) { viewModelScope.launch { settingsRepository.setPlaybackCacheEnabled(value) } }
    val materialMode = settingsRepository.playerMenuMaterialMode.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), com.songguomusic.app.ui.components.PlayerMenuMaterialMode.DEFAULT)
    fun setMaterialMode(value: com.songguomusic.app.ui.components.PlayerMenuMaterialMode) { viewModelScope.launch { settingsRepository.setPlayerMenuMaterialMode(value) } }
    val imageCacheCapacityMb = settingsRepository.imageCacheCapacityMb.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), 1024)
    val audioCacheCapacityMb = settingsRepository.audioCacheCapacityMb.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), 1024)
    val imageRequestConcurrency = settingsRepository.imageRequestConcurrency.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), 4)
    fun setImageCacheCapacityMb(value: Int) { viewModelScope.launch { settingsRepository.setImageCacheCapacityMb(value) } }
    fun setAudioCacheCapacityMb(value: Int) { viewModelScope.launch { settingsRepository.setAudioCacheCapacityMb(value) } }
    fun setImageRequestConcurrency(value: Int) { viewModelScope.launch { settingsRepository.setImageRequestConcurrency(value) } }
    val navidromeWifiQuality = settingsRepository.navidromeWifiQuality
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), NavidromeStreamQuality.ORIGINAL)
    val navidromeMobileQuality = settingsRepository.navidromeMobileQuality
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), NavidromeStreamQuality.ORIGINAL)
    fun setNavidromeWifiQuality(value: NavidromeStreamQuality) { viewModelScope.launch { settingsRepository.setNavidromeWifiQuality(value) } }
    fun setNavidromeMobileQuality(value: NavidromeStreamQuality) { viewModelScope.launch { settingsRepository.setNavidromeMobileQuality(value) } }

    val onlyLoggedInSearchSources: StateFlow<Boolean> = settingsRepository.onlyLoggedInSearchSources
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), false)

    fun setOnlyLoggedInSearchSources(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setOnlyLoggedInSearchSources(enabled) }
    }

    fun resetOnboardingGuides() {
        viewModelScope.launch { settingsRepository.resetOnboardingScenes() }
    }

    val archiveIncludeShortPreviews: StateFlow<Boolean> = settingsRepository.archiveIncludeShortPreviews
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), false)

    fun setArchiveIncludeShortPreviews(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setArchiveIncludeShortPreviews(enabled) }
    }

    internal val listeningCalendarSources: Flow<ListeningCalendarSourceSettings?> = combine(
        settingsRepository.listeningCalendarExcludedSources,
        records.observeRecordedPluginSources(),
        plugins.store.plugins.onStart {
            try {
                plugins.initialize()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // The stored selection and history are still usable if the plugin registry cannot load.
            }
        },
    ) { excludedSources, recordedPluginSources, installedPlugins ->
        val installedNames = installedPlugins.associate { "PLUGIN:${it.manifest.id}" to it.manifest.name }
        val pluginSources = (recordedPluginSources + installedNames.keys + excludedSources)
            .filter { it.startsWith("PLUGIN:") }
            .sorted()
        val names = buildMap {
            MusicSource.entries.filter { it != MusicSource.PLUGIN }.forEach { put(it.name, it.displayName) }
            pluginSources.forEach { source ->
                val name = installedNames[source]?.takeIf(String::isNotBlank) ?: source.removePrefix("PLUGIN:")
                put(source, if (name.isBlank()) "插件" else "${name}（插件）")
            }
        }
        ListeningCalendarSourceSettings(names, excludedSources)
    }.flowOn(Dispatchers.Default)

    fun setListeningCalendarSourceIncluded(source: String, included: Boolean) {
        viewModelScope.launch { settingsRepository.setListeningCalendarSourceIncluded(source, included) }
    }
}

@Composable
@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
internal fun SettingsScreen(
    updateViewModel: UpdateViewModel,
    musicSourcesRequest: Int = 0,
    playbackGlassColor: Color = Color(0xFF33573E),
    viewModel: SettingsViewModel = hiltViewModel(),
    onDismiss: () -> Unit,
    onTopWindowReady: (Boolean) -> Unit = {},
    inputHandoff: com.songguomusic.app.ui.components.GlassPanelInputHandoff? = null,
    entryHandoff: com.songguomusic.app.ui.motion.SurfaceHandoff? = null,
    exitTransferTarget: com.songguomusic.app.ui.components.GlassPanelExitTransferTarget? = null,
    reopenInputAllowed: Boolean = true,
    topLevelPage: Boolean = false,
    pageActive: Boolean = true,
    pageRetained: Boolean = pageActive,
    contentBottomPadding: Dp = 176.dp,
    onScrollAtTopChanged: (Boolean) -> Unit = {},
    topLevelOverviewIdle: MutableState<State<Boolean>?>? = null,
) {
    val context = LocalContext.current
    val framePerformanceDiagnosticsEnabled by viewModel.framePerformanceDiagnosticsEnabled.collectAsStateWithLifecycle()
    val rootCardSlot = LocalRootCardSlotBridge.current.takeUnless { topLevelPage }
    val rootCardInteractive = if (topLevelPage) pageActive else rootCardSlot?.active != false
    // Reuse the live ViewRoot instead of starting a second renderer for each opening.
    val settingsOverlayHost = if (topLevelPage) null else rememberGlassDialogSiblingOverlayHost()
    val activeGlassColor = remember { mutableStateOf(playbackGlassColor) }
    if (rootCardInteractive) {
        activeGlassColor.value = playbackGlassColor
    }
    var wasInteractive by remember { mutableStateOf(rootCardInteractive) }
    val animatePalette = rootCardInteractive && wasInteractive
    SideEffect { wasInteractive = rootCardInteractive }
    val palette = animateListeningCardPalette(
        target = remember(activeGlassColor.value) { deriveAmbientCollectionPalette(activeGlassColor.value) },
        animate = animatePalette,
    )
    val glassShape = RoundedCornerShape(22.dp)
    val updateButtonContainerColor = palette.accent.copy(alpha = 0.14f)
    val updateButtonBorderColor = palette.accentMuted.copy(alpha = 0.50f)
    // These labels are captured outside the Dialog, so match its material explicitly.
    val downloadsInk = SettingsReferenceGlassInk
    val downloadsMuted = SettingsReferenceGlassSecondaryInk

    val expansion = rememberSettingsCategoryExpansion()
    var handledMusicSourcesRequest by remember { mutableStateOf(0) }
    LaunchedEffect(musicSourcesRequest, pageActive) {
        if (musicSourcesRequest > handledMusicSourcesRequest && pageActive) {
            handledMusicSourcesRequest = musicSourcesRequest
            expansion.open(SettingsCategory.MUSIC_SOURCES)
        }
    }
    val category = expansion.category
    val musicSourcesViewModel: MusicDataSourcesViewModel = hiltViewModel(key = "settings-music-data-sources")
    val musicSourcesState by musicSourcesViewModel.state.collectAsStateWithLifecycle()
    val navidromeBrowser: NavidromeBrowserViewModel = hiltViewModel(key = "settings-navidrome-browser")
    val browsingSource = musicSourcesState.browsingSource
    val musicSourcesOwnBack = category == SettingsCategory.MUSIC_SOURCES &&
        (musicSourcesState.draft != null || browsingSource != null)
    val pluginOwnsBack = musicSourcesOwnBack
    val navigateSettingsBack = {
        when {
            musicSourcesOwnBack -> {
                if (browsingSource == null || !navidromeBrowser.back()) {
                    navidromeBrowser.close()
                    musicSourcesViewModel.back()
                }
            }
            else -> expansion.close()
        }
    }
    LaunchedEffect(category, pageActive) {
        if (category != SettingsCategory.MUSIC_SOURCES || !pageActive) {
            musicSourcesViewModel.back()
            navidromeBrowser.close()
        }
    }
    LaunchedEffect(browsingSource?.id) {
        if (browsingSource != null) navidromeBrowser.open(browsingSource.id, browsingSource.name)
        else navidromeBrowser.close()
    }
    val appearancePrepared = rememberSettingsCategoryVisited(category == SettingsCategory.APPEARANCE)
    val listeningPrepared = rememberSettingsCategoryVisited(category == SettingsCategory.LISTENING)
    val backupPrepared = rememberSettingsCategoryVisited(category == SettingsCategory.BACKUP)
    val updatesPrepared = rememberSettingsCategoryVisited(category == SettingsCategory.UPDATES)
    var readyCategory by remember { mutableStateOf<SettingsCategory?>(null) }
    val categoryListScroll = remember { ScrollState(0) }
    if (topLevelPage && topLevelOverviewIdle != null) {
        val active = rememberUpdatedState(pageActive)
        val overviewIdle = remember(expansion, categoryListScroll) {
            derivedStateOf {
                active.value && expansion.category == null && expansion.progress == 0f &&
                    !expansion.isDragging && !expansion.isBackPreview && !categoryListScroll.isScrollInProgress
            }
        }
        DisposableEffect(topLevelOverviewIdle, overviewIdle) {
            topLevelOverviewIdle.value = overviewIdle
            onDispose {
                if (topLevelOverviewIdle.value === overviewIdle) topLevelOverviewIdle.value = null
            }
        }
    }
    LaunchedEffect(topLevelPage, pageRetained) {
        if (topLevelPage && !pageRetained) {
            expansion.reset()
            categoryListScroll.scrollTo(0)
        }
    }
    SettingsScrollAtTop(categoryListScroll, topLevelPage && pageActive && category == null, onScrollAtTopChanged)
    DisposableEffect(Unit) { onDispose { onTopWindowReady(false) } }
    Box(Modifier.fillMaxSize().then(if (topLevelPage) Modifier else Modifier.zIndex(100f))) {
        // Prepare a category only when first visited. Once prepared, its controllers and
        // result registrations stay at page scope even when the detail returns to the menu.
        val appearanceDialogsAllowed = rootCardInteractive && expansion.isDetailInteractive &&
            category == SettingsCategory.APPEARANCE && readyCategory == category
        val homeBackgroundContent: @Composable () -> Unit = if (appearancePrepared) rememberHomeBackgroundSectionContent(
            updateButtonContainerColor, updateButtonBorderColor,
            showDialogs = appearanceDialogsAllowed)
            else ({})
        val fontColorContent: @Composable () -> Unit = if (appearancePrepared) {
            val fontColor by viewModel.fontColor.collectAsStateWithLifecycle()
            rememberFontColorSectionContent(
                preference = fontColor,
                onChange = viewModel::setFontColor,
                glassColor = palette.accent,
                buttonContainerColor = updateButtonContainerColor,
                buttonBorderColor = updateButtonBorderColor,
                showDialogs = appearanceDialogsAllowed,
            )
        } else ({})
        val animationSpeedContent: @Composable () -> Unit = if (appearancePrepared) {
            val savedAnimationSpeed by viewModel.animationSpeed.collectAsStateWithLifecycle()
            val animationSpeed = savedAnimationSpeed ?: AnimationSpeed.entries.first {
                it.multiplier == LocalSongMotion.current.normalizedAnimationSpeed
            }
            rememberAnimationSpeedSettingContent(
                animationSpeed, viewModel::setAnimationSpeed, appearanceDialogsAllowed)
        } else ({})
        val listeningRecordContent: @Composable () -> Unit = if (listeningPrepared) rememberListeningRecordSectionContent(
            palette, updateButtonContainerColor, updateButtonBorderColor)
            else ({})
        val dataBackupContent: @Composable () -> Unit = if (backupPrepared) rememberDataBackupSectionContent(
            updateButtonContainerColor, updateButtonBorderColor,
            showDialogs = rootCardInteractive && expansion.isDetailInteractive && category == SettingsCategory.BACKUP && readyCategory == category)
            else ({})
        val windowOverlay: @Composable BoxScope.() -> Unit = {
            DisposableEffect(category, rootCardInteractive) {
                val activeCategory = category
                if (rootCardInteractive) readyCategory = activeCategory
                onTopWindowReady(rootCardInteractive)
                onDispose { if (readyCategory == activeCategory) readyCategory = null }
            }
        }
        val settingsContent: @Composable () -> Unit = {
            CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
            val outerPanel = com.songguomusic.app.ui.components.LocalGlassPanelMotion.current
            val liveCategoryInputAllowed = {
                (!topLevelPage || pageActive) && rootCardSlot?.active != false &&
                    reopenInputAllowed && inputHandoff?.returningToBrowse != true &&
                    outerPanel?.closing != true && outerPanel?.parentBackGestureActive != true
            }
            val categoryInputAllowed = liveCategoryInputAllowed()
            SideEffect { expansion.updateLiveInputAllowed(liveCategoryInputAllowed) }
            SettingsCategoryExpansion(expansion, if (topLevelPage) Modifier.fillMaxWidth()
                else Modifier.fillMaxWidth().heightIn(min = 440.dp, max = 540.dp),
                inputEnabled = categoryInputAllowed, returnDragEnabled = !pluginOwnsBack,
                wrapDetailHeight = topLevelPage, menu = {
            Column(Modifier.fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(categoryListScroll).testTag("settings_card")
                .padding(vertical = 8.dp)) {
                SettingsCategoryMenu(onRowPositioned = expansion::recordRow) {
                    if (liveCategoryInputAllowed()) expansion.open(it)
                }
                Text("Moli Music · ${BuildConfig.VERSION_NAME}",
                    Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            }, detail = { selectedCategory ->
            CompositionLocalProvider(LocalSettingsDetailStyle provides true) {
            key(selectedCategory) {
        val scroll = rememberScrollState()
        LaunchedEffect(browsingSource?.id) {
            if (selectedCategory == SettingsCategory.MUSIC_SOURCES) scroll.scrollTo(0)
        }
        SettingsScrollAtTop(scroll, topLevelPage && pageActive, onScrollAtTopChanged)
        Box(Modifier.fillMaxWidth().semantics { testTagsAsResourceId = true }) {
        Column(
            modifier = Modifier.fillMaxWidth()
                .then(if (topLevelPage) Modifier else Modifier.heightIn(max = 540.dp))
                .verticalScroll(scroll)
                .testTag("settings_scroll_${selectedCategory.name}")
                .padding(vertical = 8.dp),
        ) {
            settingsSection(selectedCategory, "glass-appearance", 12.dp) {
                val mode by viewModel.materialMode.collectAsStateWithLifecycle()
                Column(Modifier.padding(horizontal = 18.dp)) {
                    SettingsOptionSegments("界面材质", listOf("LIGHT_REFRACTION" to "玻璃", "BASIC" to "毛玻璃"),
                        if (mode == com.songguomusic.app.ui.components.PlayerMenuMaterialMode.LIGHT_REFRACTION) "LIGHT_REFRACTION" else "BASIC",
                        descriptions = listOf("实时液态玻璃折射。", "磨砂玻璃：背景模糊后透出，只在画面变化时更新，更省电。"),
                        onSelect = { viewModel.setMaterialMode(com.songguomusic.app.ui.components.PlayerMenuMaterialMode.valueOf(it)) },
                        tag = "settings_glass_appearance")
                }
            }
            settingsSection(selectedCategory, "home-background", 12.dp) {
                homeBackgroundContent()
            }
            settingsSection(selectedCategory, "font-color", 12.dp) {
                fontColorContent()
            }
            settingsSection(selectedCategory, "animation-speed", 12.dp) {
                animationSpeedContent()
            }
            settingsSection(selectedCategory, "private-playback", 12.dp) {
                val privatePlaybackEnabled by viewModel.privatePlaybackEnabled.collectAsStateWithLifecycle()
                PlaybackSettingSwitch(
                    title = "神奇的 Moli Music 之力",
                    checked = privatePlaybackEnabled && viewModel.privatePlaybackSources.isNotEmpty(),
                    tag = "settings_private_playback_account",
                    palette = palette,
                    onChange = viewModel::setPrivatePlaybackEnabled,
                    enabled = viewModel.privatePlaybackSources.isNotEmpty(),
                )
            }
            settingsSection(selectedCategory, "cache-settings", 12.dp) {
                CacheSettingsContent(viewModel, palette, rootCardInteractive && expansion.isDetailInteractive && readyCategory == category)
            }
            if (selectedCategory == SettingsCategory.PLAYBACK) {
                val playbackSettings by viewModel.playbackInterruptionSettings.collectAsStateWithLifecycle()
                settingsSection(selectedCategory, "auto-adapt-quality", 12.dp) {
                    val autoAdaptQuality by viewModel.autoAdaptQualityByNetwork.collectAsStateWithLifecycle()
                    PlaybackSettingSwitch(
                        title = "根据网络自动调节音质",
                        description = "弱网或移动网络波动时自动降低在线音质，优先保证流畅",
                        checked = autoAdaptQuality,
                        tag = "settings_auto_adapt_quality_by_network",
                        palette = palette,
                        onChange = viewModel::setAutoAdaptQualityByNetwork,
                    )
                }
                settingsSection(selectedCategory, "navidrome-wifi-quality", 12.dp) {
                    val quality by viewModel.navidromeWifiQuality.collectAsStateWithLifecycle()
                    NavidromeQualitySetting("Wi-Fi 音质", quality, viewModel::setNavidromeWifiQuality,
                        rootCardInteractive && expansion.isDetailInteractive && readyCategory == category)
                }
                settingsSection(selectedCategory, "navidrome-mobile-quality", 12.dp) {
                    val quality by viewModel.navidromeMobileQuality.collectAsStateWithLifecycle()
                    NavidromeQualitySetting("移动网络音质", quality, viewModel::setNavidromeMobileQuality,
                        rootCardInteractive && expansion.isDetailInteractive && readyCategory == category)
                }
                settingsSection(selectedCategory, "resume-after-interruption", 12.dp) {
                    PlaybackSettingSwitch(
                        title = "打断后自动续播",
                        checked = playbackSettings.resumeAfterInterruption,
                        tag = "settings_resume_after_interruption",
                        palette = palette,
                        onChange = viewModel::setResumeAfterInterruption,
                    )
                }
                settingsSection(selectedCategory, "concurrent-playback", 12.dp) {
                    PlaybackSettingSwitch(
                        title = "允许与其他应用同时播放",
                        checked = playbackSettings.allowConcurrentPlayback,
                        tag = "settings_concurrent_playback",
                        palette = palette,
                        onChange = viewModel::setAllowConcurrentPlayback,
                    )
                }
                settingsSection(selectedCategory, "neighbor-prefetch", 12.dp) {
                    val count by viewModel.neighborPrefetchCount.collectAsStateWithLifecycle()
                    NeighborPrefetchSetting(
                        count = count,
                        onSelect = viewModel::setNeighborPrefetchCount,
                        enabled = rootCardInteractive && expansion.isDetailInteractive && readyCategory == category,
                    )
                }
                settingsSection(selectedCategory, "playback-transition", 12.dp) {
                    val transition by viewModel.playbackTransition.collectAsStateWithLifecycle()
                    PlaybackTransitionSetting(transition, viewModel::setPlaybackTransition,
                        rootCardInteractive && expansion.isDetailInteractive && readyCategory == category)
                }
            }
            settingsSection(selectedCategory, "background-playback", 24.dp) {
                Box(
                    Modifier.fillMaxWidth().settingsDetailSurface(glassShape)
                        .testTag("settings_background_playback")
                        .clickable(role = Role.Button) {
                            context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.parse("package:${context.packageName}")))
                        }
                        .padding(horizontal = 18.dp, vertical = 13.dp),
                ) {
                    Text("后台运行设置 ›", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                }
            }
            settingsSection(selectedCategory, "logged-in-sources", 24.dp) {
                val onlyLoggedInSearchSources by viewModel.onlyLoggedInSearchSources.collectAsStateWithLifecycle()
                PlaybackSettingSwitch(
                    title = "仅显示已登录搜索源",
                    description = "本地音乐始终显示",
                    checked = onlyLoggedInSearchSources,
                    tag = "settings_only_logged_in_search_sources",
                    palette = palette,
                    onChange = viewModel::setOnlyLoggedInSearchSources,
                )
            }
            settingsSection(selectedCategory, "listening-record", 12.dp) {
                listeningRecordContent()
            }
            settingsSection(selectedCategory, "archive-short-previews", 24.dp) {
                val archiveIncludeShortPreviews by viewModel.archiveIncludeShortPreviews.collectAsStateWithLifecycle()
                PlaybackSettingSwitch(
                    title = "藏馆计入短试听",
                    description = "含不足 45 秒的聆听",
                    checked = archiveIncludeShortPreviews,
                    tag = "settings_archive_include_short_previews",
                    palette = palette,
                    onChange = viewModel::setArchiveIncludeShortPreviews,
                )
            }
            settingsSection(selectedCategory, "listening-calendar-sources", 0.dp) {
                val sources by viewModel.listeningCalendarSources.collectAsStateWithLifecycle(initialValue = null)
                ListeningCalendarSourceSection(sources, palette, viewModel::setListeningCalendarSourceIncluded)
            }
            settingsSection(selectedCategory, "data-backup", 24.dp) {
                dataBackupContent()
            }
            settingsSection(selectedCategory, "version-update", 12.dp) {
                val updateState by updateViewModel.state.collectAsStateWithLifecycle()
                val updateSource = LocalSurfaceSource.current
                Column(
                    Modifier.fillMaxWidth().settingsDetailSurface(glassShape)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("当前版本", style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(BuildConfig.VERSION_NAME, style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold)
                        }
                        UpdateActionButton(
                            label = "检查更新",
                            onClick = {
                                updateSource.returnAnchor(UpdateDialogSourceKey)?.let { anchor ->
                                    updateSource.recordAnchor(anchor) { updateSource.returnAnchor(UpdateDialogSourceKey) }
                                }
                                updateViewModel.check(manual = true)
                            },
                            enabled = rootCardInteractive && !updateState.dialogVisible,
                            modifier = Modifier.weight(1f).testTag(UpdateDialogSourceKey)
                                .surfaceReturnTarget(UpdateDialogSourceKey, enabled = rootCardInteractive, cornerRadius = 14.dp),
                            containerColor = updateButtonContainerColor,
                            borderColor = updateButtonBorderColor,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
            settingsSection(selectedCategory, "frame-performance", 12.dp) {
                FrameDiagnosticsSection(
                    enabled = framePerformanceDiagnosticsEnabled,
                    onEnabledChange = viewModel::setFramePerformanceDiagnosticsEnabled,
                    palette = palette,
                    settingEnabled = rootCardInteractive && expansion.isDetailInteractive && readyCategory == category,
                )
            }
            settingsSection(selectedCategory, "music-data-sources", 0.dp) {
                if (browsingSource != null) {
                    NavidromeBrowserSection(navidromeBrowser, updateButtonContainerColor, updateButtonBorderColor,
                        interactive = rootCardInteractive && expansion.isDetailInteractive && readyCategory == category,
                        onBack = navigateSettingsBack)
                } else MusicDataSourcesSection(musicSourcesViewModel, updateButtonContainerColor, updateButtonBorderColor,
                    interactive = rootCardInteractive && expansion.isDetailInteractive && readyCategory == category)
            }
            settingsSection(selectedCategory, "app-statement", 0.dp) {
                AppStatementSettingsContent(
                    glassShape = glassShape,
                    onResetOnboarding = viewModel::resetOnboardingGuides,
                )
            }
        }
        }
        }
        }
            })
            }
        }
        if (topLevelPage) {
            SettingsTopLevelFrame(expansion, pluginOwnsBack, pageActive, contentBottomPadding,
                navigateSettingsBack, onDismiss, windowOverlay, settingsContent)
        } else {
            LiquidGlassDialogFrame(
                title = category?.title ?: "设置", song = null, glassColor = playbackGlassColor,
                onDismiss = onDismiss, showBackdropReplay = false,
                dismissEnabled = true,
                inputHandoff = inputHandoff,
                entryHandoff = entryHandoff,
                exitTransferTarget = exitTransferTarget,
                reopenInputAllowed = reopenInputAllowed,
                buttonGlassExpansion = true,
                overlayHost = settingsOverlayHost,
                inlineInHostWindow = true,
                overlayTag = "settings_same_window_overlay",
                motionSourceKey = SettingsCardSourceKey,
                dimBackdrop = false,
                onNavigateBack = navigateSettingsBack,
                childOwnsNextBack = { expansion.ownsBack },
                inPlaceBackGesture = if (pluginOwnsBack) null else GlassInPlaceBackGesture(
                    expansion::beginBackPreview, expansion::previewBack, expansion::cancelBackPreview,
                    onCommitted = expansion::commitBackPreview),
                headerContent = { close, enabled ->
                    SettingsNavigationHeader(category, { expansion.headingProgress }, close, enabled)
                },
                windowOverlay = windowOverlay,
            ) { settingsContent() }
        }
    }
}

@Composable
private fun SettingsTopLevelFrame(
    expansion: SettingsCategoryExpansionState,
    pluginOwnsBack: Boolean,
    pageActive: Boolean,
    contentBottomPadding: Dp,
    onNavigateBack: () -> Unit,
    onDismiss: () -> Unit,
    windowOverlay: @Composable BoxScope.() -> Unit,
    content: @Composable () -> Unit,
) {
    BackHandler(enabled = pageActive && !expansion.ownsBack, onBack = onDismiss)
    BackHandler(enabled = pageActive && expansion.ownsBack && pluginOwnsBack, onBack = onNavigateBack)
    PredictiveBackHandler(enabled = pageActive && expansion.ownsBack && !pluginOwnsBack) { events ->
        expansion.beginBackPreview()
        try {
            events.collect { expansion.previewBack(it.progress) }
            expansion.commitBackPreview()
        } catch (_: CancellationException) {
            expansion.cancelBackPreview()
        }
    }
    CompositionLocalProvider(LocalRootCardSlotBridge provides null, LocalGlassPanelMotion provides null,
        LocalPlaybackGlassOptics provides false) {
        GlassMaterialTheme(colorScheme = SettingsReferenceGlassColorScheme) {
            val cardShape = rememberDemoGlassShape(26f, .8125f)
            Box(Modifier.fillMaxSize().testTag("settings_page")) {
                Column(Modifier.fillMaxSize().statusBarsPadding()
                    .padding(start = PageCardMetrics.HorizontalPadding, end = PageCardMetrics.HorizontalPadding,
                        bottom = contentBottomPadding)) {
                    SettingsNavigationHeader(expansion.category, { expansion.headingProgress },
                        onDismiss = {}, enabled = pageActive, showDismiss = false, pageHeader = true)
                    Box(Modifier.weight(1f, fill = false).fillMaxWidth().testTag("settings_liquid_card")) {
                        SettingsReferenceGlassBackground(
                            cardShape, Modifier.matchParentSize().settingsCategoryGlassRebound(expansion),
                            preferOpticalOutline = true,
                        )
                        Box(Modifier.fillMaxWidth().clip(cardShape)) { content() }
                    }
                }
                windowOverlay()
            }
        }
    }
}

@Composable
private fun SettingsScrollAtTop(
    scroll: androidx.compose.foundation.ScrollState,
    enabled: Boolean,
    onChanged: (Boolean) -> Unit,
) {
    val currentOnChanged by rememberUpdatedState(onChanged)
    LaunchedEffect(scroll, enabled) {
        if (enabled) snapshotFlow { scroll.value == 0 }.collect { currentOnChanged(it) }
    }
}

/** First access is synchronous; later returns retain launchers until this settings owner is disposed. */
@Composable
private fun rememberSettingsCategoryVisited(selected: Boolean): Boolean {
    var visited by rememberSaveable { mutableStateOf(false) }
    SideEffect { if (selected && !visited) visited = true }
    return selected || visited
}

/** Group rows by breathing room within the shared surface. */
@Composable
private fun ColumnScope.settingsSection(category: SettingsCategory, key: String, gapAfter: Dp, content: @Composable () -> Unit) {
    if (key !in category.sectionKeys) return
    content()
    if (gapAfter > 0.dp) Spacer(Modifier.height(if (LocalSettingsDetailStyle.current) minOf(gapAfter, 6.dp) else gapAfter))
}

@Composable
private fun NeighborPrefetchSetting(count: Int, onSelect: (Int) -> Unit, enabled: Boolean) {
    var expanded by remember { mutableStateOf(false) }
    val sourceKey = remember { "settings-neighbor-prefetch:${java.util.UUID.randomUUID()}" }
    val visual = rememberSurfaceVisual(recordOnDemand = true)
    val choice = neighborPrefetchLabel(count)
    val ink = MaterialTheme.colorScheme.onSurface
    val valueStyle = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum")
    val menuWidth = 120.dp * LocalDensity.current.fontScale.coerceIn(1f, 1.5f)
    SideEffect { visual.foreground = visual }
    LaunchedEffect(enabled) { if (!enabled) expanded = false }

    Box(Modifier.fillMaxWidth().settingsDetailSurface(RoundedCornerShape(22.dp))) {
        Row(
            Modifier.fillMaxWidth().armSurfaceVisualOnTouch(visual).testTag("settings_player_artwork_prefetch")
                .semantics { stateDescription = if (count == 0) choice else "前后各 $choice" }
                .clickable(enabled = enabled, role = Role.Button) { expanded = true }
                .heightIn(min = 52.dp)
                .padding(start = 18.dp, end = 10.dp, top = 7.dp, bottom = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("相邻歌曲预加载", Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Spacer(Modifier.width(10.dp))
            Text(choice, Modifier.testTag("settings_player_artwork_prefetch_value"),
                style = valueStyle, color = ink, maxLines = 1, softWrap = false)
            Box(Modifier.size(36.dp).surfaceControlSource(visual, listOf(sourceKey), 18.dp, embeddedIcon = true),
                contentAlignment = Alignment.Center) {
                SettingsChoiceChevrons(visual, ink.copy(alpha = .64f))
            }
        }
        LiquidGlassDropdownMenu(
            expanded = enabled && expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.width(menuWidth).testTag("settings_player_artwork_prefetch_menu")
                .semantics { testTagsAsResourceId = true },
            returnTargetKey = sourceKey,
            ownerInline = true,
            songRowFluidMorph = true,
            paneTitle = "相邻歌曲预加载",
            alignToAnchorEnd = true,
            anchorToReturnTarget = true,
            anchorOpensDown = true,
            verticalContentPadding = SettingsChoiceMenuVerticalPadding,
        ) {
            val requestExit = LocalGlassMenuExit.current
            Column(Modifier.fillMaxWidth().padding(horizontal = 6.dp).selectableGroup()) {
                for (option in 0..MAX_NEIGHBOR_PREFETCH_COUNT) {
                    val selected = count == option
                    Row(
                        Modifier.fillMaxWidth().height(SettingsChoiceHeight).clip(RoundedCornerShape(11.dp))
                            .testTag("settings_player_artwork_prefetch_option_$option")
                            .selectable(selected = selected, role = Role.RadioButton, onClick = {
                                val select = {
                                    onSelect(option)
                                    expanded = false
                                }
                                if (requestExit == null) select() else requestExit(select)
                            })
                            .padding(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(neighborPrefetchLabel(option), Modifier.weight(1f),
                            style = valueStyle, color = ink, maxLines = 1, softWrap = false)
                        Box(Modifier.size(16.dp), contentAlignment = Alignment.Center) {
                            if (selected) Icon(Icons.Filled.Check, contentDescription = null, tint = ink)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NavidromeQualitySetting(
    title: String,
    quality: NavidromeStreamQuality,
    onSelect: (NavidromeStreamQuality) -> Unit,
    enabled: Boolean,
) {
    var expanded by remember { mutableStateOf(false) }
    val visual = rememberSurfaceVisual(recordOnDemand = true)
    val sourceKey = remember { "settings-navidrome-quality:${java.util.UUID.randomUUID()}" }
    SideEffect { visual.foreground = visual }
    LaunchedEffect(enabled) { if (!enabled) expanded = false }
    Box(Modifier.fillMaxWidth().settingsDetailSurface(RoundedCornerShape(22.dp))) {
        Row(Modifier.fillMaxWidth().armSurfaceVisualOnTouch(visual)
            .clickable(enabled = enabled, role = Role.Button) { expanded = true }
            .padding(start = 18.dp, end = 10.dp, top = 13.dp, bottom = 13.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Text(title, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text(navidromeQualityLabel(quality),
                Modifier.testTag("settings_navidrome_quality_value_${title.hashCode()}"),
                style = MaterialTheme.typography.bodyMedium)
            Box(Modifier.size(36.dp).surfaceControlSource(visual, listOf(sourceKey), 18.dp, embeddedIcon = true),
                contentAlignment = Alignment.Center) {
                SettingsChoiceChevrons(visual, MaterialTheme.colorScheme.onSurface.copy(alpha = .64f))
            }
        }
        LiquidGlassDropdownMenu(expanded = enabled && expanded, onDismissRequest = { expanded = false },
            modifier = Modifier.width(170.dp), returnTargetKey = sourceKey, ownerInline = true,
            songRowFluidMorph = true, anchorToReturnTarget = true,
            paneTitle = title, alignToAnchorEnd = true, anchorOpensDown = true) {
            val requestExit = LocalGlassMenuExit.current
            Column(Modifier.fillMaxWidth().padding(horizontal = 6.dp).selectableGroup()) {
                NavidromeStreamQuality.entries.forEach { option ->
                    Row(Modifier.fillMaxWidth().height(SettingsChoiceHeight).selectable(
                        selected = option == quality, role = Role.RadioButton, onClick = {
                            val select = { onSelect(option); expanded = false }
                            if (requestExit == null) select() else requestExit(select)
                        }).padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(navidromeQualityLabel(option), Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                        if (option == quality) Icon(Icons.Filled.Check, contentDescription = null)
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaybackTransitionSetting(value: PlaybackTransition, onSelect: (PlaybackTransition) -> Unit, enabled: Boolean) {
    SettingsOptionSegments(
        title = "播放过渡",
        choices = listOf("FADE" to "淡入淡出", "SEAMLESS" to "无缝切换"),
        selected = value.name,
        descriptions = listOf("歌曲结尾渐弱，下一首开头渐强。", "跳过曲目中的无声片段，连续播放。"),
        enabled = enabled,
        onSelect = { selected -> onSelect(PlaybackTransition.valueOf(selected)) },
        tag = "settings_playback_transition",
    )
}

@Composable
private fun CacheSettingsContent(viewModel: SettingsViewModel, palette: ListeningCardPalette, enabled: Boolean) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    // Both figures walk the disk (Coil's directory tree and the audio cache index), so they
    // are read off the UI thread; an empty cache reports after the first background read.
    var stats by remember { mutableStateOf<ArtworkCacheStats?>(null) }
    var audio by remember { mutableStateOf<AudioCacheStats?>(null) }
    val imageCapacity by viewModel.imageCacheCapacityMb.collectAsStateWithLifecycle()
    val audioCapacity by viewModel.audioCacheCapacityMb.collectAsStateWithLifecycle()
    val concurrency by viewModel.imageRequestConcurrency.collectAsStateWithLifecycle()
    val cacheEnabled by viewModel.playbackCacheEnabled.collectAsStateWithLifecycle()
    LaunchedEffect(context) {
        while (true) {
            val (nextStats, nextAudio) = readCacheStats(context)
            stats = nextStats
            audio = nextAudio
            kotlinx.coroutines.delay(CacheStatsPollIntervalMs)
        }
    }
    val refresh = {
        scope.launch {
            val (nextStats, nextAudio) = readCacheStats(context)
            stats = nextStats
            audio = nextAudio
        }
    }
    val cacheOptions = listOf("512" to "512MB", "1024" to "1GB", "2048" to "2GB", "4096" to "4GB")
    Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.fillMaxWidth().clearLiquidGlass(RoundedCornerShape(22.dp)).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("图片缓存", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(stats?.let { "${it.count} 张 · ${formatCacheBytes(it.bytes)} 已缓存" } ?: "正在统计…",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            SettingsOptionSegments("最大容量", cacheOptions, imageCapacity.toString(), enabled = enabled,
                onSelect = { viewModel.setImageCacheCapacityMb(it.toInt()) }, tag = "settings_image_cache_capacity")
            SettingsOptionSegments("最大并发请求", listOf("2" to "2", "4" to "4", "8" to "8", "12" to "12"),
                concurrency.toString(), enabled = enabled,
                onSelect = { viewModel.setImageRequestConcurrency(it.toInt()) }, tag = "settings_image_cache_concurrency")
            Text("手动设置的封面单独保存，不受清除图片缓存影响。",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            SettingsCacheAction("清除图片缓存", enabled) {
                scope.launch { withContext(Dispatchers.IO) { clearArtworkCache(context) }; refresh() }
            }
        }
        Column(Modifier.fillMaxWidth().clearLiquidGlass(RoundedCornerShape(22.dp)).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("音频缓存", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(audio?.let { "${formatCacheBytes(it.bytes)} 已缓存" } ?: "正在统计…",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            SettingsOptionSegments("最大容量", cacheOptions, audioCapacity.toString(), enabled = enabled,
                onSelect = { viewModel.setAudioCacheCapacityMb(it.toInt()) }, tag = "settings_audio_cache_capacity")
            PlaybackSettingSwitch("关闭播放缓存", "关闭后不读取或写入音频缓存。", !cacheEnabled,
                "settings_disable_playback_cache", palette, { viewModel.setPlaybackCacheEnabled(!it) }, enabled)
            SettingsCacheAction("清除音频缓存", enabled) {
                scope.launch { withContext(Dispatchers.IO) { clearAudioCache(context) }; refresh() }
            }
        }
    }
}

/** Both readings touch the file system; callers keep them off the UI thread. */
private suspend fun readCacheStats(context: Context): Pair<ArtworkCacheStats, AudioCacheStats> =
    readCacheStatsOffMainThread { artworkCacheStats(context) to audioCacheStats(context) }

private const val CacheStatsPollIntervalMs = 5_000L

@Composable
private fun SettingsOptionSegments(
    title: String,
    choices: List<Pair<String, String>>,
    selected: String,
    descriptions: List<String> = emptyList(),
    enabled: Boolean = true,
    onSelect: (String) -> Unit,
    tag: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .45f))
            .selectableGroup().testTag(tag), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            choices.forEach { (key, label) ->
                val chosen = key == selected
                Box(Modifier.weight(1f).padding(3.dp).clip(RoundedCornerShape(11.dp))
                    .then(if (chosen) Modifier.clearLiquidGlass(RoundedCornerShape(11.dp)) else Modifier)
                    .selectable(selected = chosen, enabled = enabled, role = Role.RadioButton,
                        onClick = { onSelect(key) }).heightIn(min = 38.dp).padding(horizontal = 3.dp),
                    contentAlignment = Alignment.Center) {
                    Text(label, maxLines = 1, style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (chosen) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (chosen) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        if (descriptions.isNotEmpty()) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                descriptions.forEachIndexed { index, description ->
                    Text(description, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun SettingsCacheAction(title: String, enabled: Boolean, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
        .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
        .heightIn(min = 46.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium,
            color = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun formatCacheBytes(bytes: Long): String = when {
    bytes >= 1024L * 1024L -> "%.2f MB".format(bytes / 1024.0 / 1024.0)
    bytes >= 1024L -> "%.1f KB".format(bytes / 1024.0)
    else -> "$bytes B"
}

private fun neighborPrefetchLabel(count: Int): String = if (count == 0) "关闭" else "$count 首"

@Composable
private fun ListeningCalendarSourceSection(
    settings: ListeningCalendarSourceSettings?,
    palette: ListeningCardPalette,
    onChange: (String, Boolean) -> Unit,
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("聆听日历计入音源", Modifier.semantics { heading() },
            style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
        Text("日历、趋势和当天明细只统计已选音源。",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    if (settings == null) return
    settings.names.forEach { (source, name) ->
        key(source) {
            PlaybackSettingSwitch(
                title = name,
                checked = source !in settings.excludedSources,
                tag = "settings_listening_calendar_source_${source.replace(':', '_')}",
                palette = palette,
                onChange = { included -> onChange(source, included) },
            )
        }
    }
}

@Composable
internal fun PlaybackSettingSwitch(
    title: String,
    description: String? = null,
    checked: Boolean,
    tag: String,
    palette: ListeningCardPalette,
    onChange: (Boolean) -> Unit,
    enabled: Boolean = true,
) {
    val shape = RoundedCornerShape(22.dp)
    val interaction = remember { MutableInteractionSource() }
    Row(
        Modifier.fillMaxWidth().settingsDetailSurface(shape)
            .testTag(tag).toggleable(value = checked, interactionSource = interaction,
                indication = null, enabled = enabled, role = Role.Switch, onValueChange = onChange)
            .padding(horizontal = 18.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            if (!description.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(description, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.width(10.dp))
        Switch(checked = checked, enabled = enabled, onCheckedChange = null, interactionSource = interaction,
            settingsStyle = true,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFFFFFCF7), checkedTrackColor = palette.accent,
                checkedBorderColor = palette.todayOutline,
                uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = .74f),
                uncheckedTrackColor = palette.comparisonTrack,
                uncheckedBorderColor = palette.accentMuted.copy(alpha = .72f),
            ))
    }
}
