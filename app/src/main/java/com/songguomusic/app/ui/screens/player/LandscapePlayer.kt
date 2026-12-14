package com.songguomusic.app.ui.screens.player

import android.content.pm.ActivityInfo
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.songguomusic.app.R
import com.songguomusic.app.data.model.Song
import com.songguomusic.app.lyrics.LyricsFlow
import com.songguomusic.app.ui.components.ArtworkImage
import com.songguomusic.app.ui.components.LocalGlassDarkInk
import com.songguomusic.app.util.loadArtworkStageTint
import com.songguomusic.app.visual.immersive.artworkBackgroundColor
import com.songguomusic.app.visual.immersive.artworkHsl
import kotlinx.coroutines.CancellationException

@Composable
internal fun LandscapeButton(onClick: () -> Unit, exit: Boolean = false) {
    IconButton(onClick, Modifier.size(48.dp).semantics {
        contentDescription = if (exit) "退出横屏播放" else "横屏播放"
    }) {
        if (exit) {
            Icon(Icons.Filled.Close, contentDescription = null, tint = Color.White)
        } else Canvas(Modifier.size(24.dp)) {
            val unit = size.width / 24
            val stroke = Stroke(1.8f * unit, cap = StrokeCap.Round)
            drawRoundRect(Color.White, Offset(2f, 10f) * unit, Size(20f, 12f) * unit,
                CornerRadius(2.4f * unit), style = stroke)
            drawLine(Color.White, Offset(19f, 14.5f) * unit, Offset(19f, 17.5f) * unit,
                stroke.width, StrokeCap.Round)
            drawArc(Color.White, 210f, 120f, false, Offset(4f, 2f) * unit,
                Size(16f, 16f) * unit, style = stroke)
            val tip = Offset(19f, 6.4f) * unit
            drawLine(Color.White, Offset(18.8f, 2.5f) * unit, tip, stroke.width, StrokeCap.Round)
            drawLine(Color.White, Offset(15.2f, 6.7f) * unit, tip, stroke.width, StrokeCap.Round)
        }
    }
}

@Composable
internal fun rememberLandscapePlayer(viewModel: NowPlayingViewModel): () -> Unit {
    var visible by rememberSaveable { mutableStateOf(false) }
    val activity = LocalActivity.current
    if (visible && activity != null) {
        DisposableEffect(activity) {
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            onDispose {
                if (!activity.isChangingConfigurations) {
                    activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                }
            }
        }
        val exit = { visible = false }
        Dialog(exit, properties = DialogProperties(
            usePlatformDefaultWidth = false, decorFitsSystemWindows = false, dismissOnClickOutside = false,
        )) {
            val window = (LocalView.current.parent as DialogWindowProvider).window
            DisposableEffect(window) {
                val bars = WindowCompat.getInsetsController(window, window.decorView)
                bars.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                bars.hide(WindowInsetsCompat.Type.systemBars())
                onDispose { bars.show(WindowInsetsCompat.Type.systemBars()) }
            }
            CompositionLocalProvider(LocalGlassDarkInk provides false) {
                LandscapeContent(viewModel, exit)
            }
        }
    }
    return remember { { visible = true } }
}

@Composable
private fun LandscapeContent(viewModel: NowPlayingViewModel, exit: () -> Unit) {
    val song by viewModel.currentSong.collectAsStateWithLifecycle()
    val playing by viewModel.isPlaying.collectAsStateWithLifecycle()
    val active = playing && LocalWindowInfo.current.isWindowFocused
    val fallback = MaterialTheme.colorScheme.primary
    val context = LocalContext.current.applicationContext
    val uri = song?.albumArtUri
    val tint by key(uri) {
        produceState(fallback, uri, fallback) {
            if (uri != null) try {
                loadArtworkStageTint(context, uri)?.let { value = Color(it) }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                value = fallback
            }
        }
    }
    val colors = remember(tint) { resinColors(tint) }
    BoxWithConstraints(Modifier.fillMaxSize().clipToBounds().background(colors.base).drawWithCache {
        val glow = Brush.radialGradient(listOf(colors.light, colors.body, colors.base),
            center = Offset(size.width * .81f, size.height * .41f), radius = size.width * .82f)
        onDrawBehind { drawRect(glow) }
    }) {
        val disc = resinGeometry(maxWidth.value, maxHeight.value)
        Vinyl(song, colors.body, active, disc.label.dp, Modifier.align(Alignment.Center)
            .absoluteOffset(x = disc.shiftX.dp, y = disc.shiftY.dp).requiredSize(disc.diameter.dp))
        BoxWithConstraints(Modifier.fillMaxSize().drawWithCache {
            val clear = colors.base.copy(alpha = 0f)
            val side = Brush.horizontalGradient(0f to colors.base, .42f to colors.base.copy(.88f), .63f to clear)
            val bottom = Brush.verticalGradient(0f to clear, .72f to clear, 1f to colors.base.copy(.96f))
            onDrawBehind { drawRect(side); drawRect(bottom) }
        }.windowInsetsPadding(WindowInsets.safeDrawing).padding(horizontal = 16.dp)) {
            val narrow = maxWidth < 520.dp
            val controlsWidth = maxOf(276.dp, maxWidth * .44f)
            val short = maxHeight < 320.dp
            Column(Modifier.fillMaxSize()) {
                Column(Modifier.weight(1f).fillMaxWidth(.5f).padding(top = if (short) 0.dp else 10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LandscapeButton(exit, exit = true)
                        Column(Modifier.weight(1f).clipToBounds()) {
                            Text(song?.title ?: "未在播放", color = Color.White, fontSize = 18.sp,
                                lineHeight = 24.sp, fontWeight = FontWeight.Bold, maxLines = 1,
                                overflow = TextOverflow.Ellipsis)
                            Text(song?.displayArtist.orEmpty(), color = Color.White.copy(.82f),
                                fontSize = 14.sp, lineHeight = 20.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Spacer(Modifier.height(if (short) 6.dp else 14.dp))
                    Box(Modifier.weight(1f).fillMaxWidth().padding(start = 12.dp).clipToBounds()) {
                        key(song?.stableKey) { LandscapeLyrics(viewModel, song, active, short, exit) }
                    }
                }
                if (narrow) {
                    LandscapeSeek(viewModel, song, Modifier.fillMaxWidth())
                    LandscapeControls(viewModel, song, Modifier.fillMaxWidth())
                } else {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        LandscapeSeek(viewModel, song, Modifier.weight(1f))
                        Spacer(Modifier.width(24.dp))
                        LandscapeControls(viewModel, song, Modifier.width(controlsWidth))
                    }
                }
            }
        }
    }
}

@Composable
private fun LandscapeSeek(viewModel: NowPlayingViewModel, song: Song?, modifier: Modifier) {
    val position by viewModel.positionMs.collectAsStateWithLifecycle()
    val duration by viewModel.durationMs.collectAsStateWithLifecycle()
    Box(modifier) {
        key(song?.stableKey) { SeekArea(position, duration, viewModel::seekTo, compact = true, showTotal = true) }
    }
}

@Composable
private fun LandscapeControls(viewModel: NowPlayingViewModel, song: Song?, modifier: Modifier) {
    val pause by viewModel.playbackControlShowsPause.collectAsStateWithLifecycle()
    val favorite by viewModel.isFavorite.collectAsStateWithLifecycle()
    val mode by viewModel.playMode.collectAsStateWithLifecycle()
    CorePlaybackControls(song != null, pause, favorite, mode, viewModel::cyclePlayMode,
        viewModel::previous, viewModel::togglePlay, viewModel::next, viewModel::toggleFavorite,
        modifier, favoriteSongKey = song?.stableKey)
}

@Composable
private fun LandscapeLyrics(viewModel: NowPlayingViewModel, song: Song?, active: Boolean, short: Boolean, exit: () -> Unit) {
    val state by viewModel.lyricsState.collectAsStateWithLifecycle()
    val songKey = song?.stableKey
    val document = state.document.takeIf { state.songKey == songKey }
    if (document == null || document.lines.isEmpty() || songKey == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(stringResource(if (state.loading || state.songKey != songKey) R.string.lyrics_loading else R.string.no_lyrics),
                color = Color.White.copy(.7f))
        }
        return
    }
    val offset by viewModel.lyricsOffsetMs.collectAsStateWithLifecycle()
    val translation by viewModel.showLyricsTranslation.collectAsStateWithLifecycle()
    val position = viewModel.positionMs.collectAsStateWithLifecycle()
    val timed = active && remember(document) { document.lines.any { it.words.isNotEmpty() } }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val frame = remember(timed) { mutableLongStateOf(position.value) }
    LaunchedEffect(timed, lifecycle, songKey) {
        if (timed) lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) withFrameNanos {
                frame.longValue = viewModel.currentLyricPlaybackPositionMs(songKey) ?: position.value
            }
        }
    }
    val clock = remember(frame, offset, position) {
        { ((if (timed) frame.longValue else position.value) + offset).coerceAtLeast(0L) }
    }
    val index by remember(document, clock) { derivedStateOf(structuralEqualityPolicy()) { document.indexAt(clock()) } }
    LyricsFlow(document, index, offset, if (short) 18f else 23f, translation, active, clock,
        viewModel::seekTo, exit, Modifier.fillMaxSize(), centered = true)
}

internal data class ResinGeometry(val diameter: Float, val label: Float, val shiftX: Float, val shiftY: Float)

internal fun resinGeometry(width: Float, height: Float) = ResinGeometry(
    diameter = maxOf(1.54f * height, .76f * width),
    label = minOf(.55f * height, .30f * width),
    shiftX = .315f * width,
    shiftY = -.055f * height,
)

internal data class ResinColors(val base: Color, val body: Color, val light: Color)

internal fun resinColors(tint: Color): ResinColors {
    val (hue, saturation) = artworkHsl(tint)
    val tone = if (saturation < .06f) 211f else hue
    val chroma = saturation.coerceIn(.46f, .78f)
    val accent = Color.hsl(tone, chroma, .59f)
    return ResinColors(lerp(artworkBackgroundColor(accent), accent, .17f), accent, Color.hsl(tone, chroma, .84f))
}

internal const val VINYL_TURN_NS = 16_000_000_000L

internal fun advanceVinyl(phase: Long, elapsed: Long): Long =
    (phase + elapsed.coerceAtLeast(0L) % VINYL_TURN_NS) % VINYL_TURN_NS

@Composable
private fun Vinyl(song: Song?, tint: Color, active: Boolean, label: androidx.compose.ui.unit.Dp, modifier: Modifier) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val phase = remember { mutableLongStateOf(0L) }
    LaunchedEffect(active, lifecycle) {
        if (active) lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            var previous = withFrameNanos { it }
            while (true) withFrameNanos { now ->
                phase.longValue = advanceVinyl(phase.longValue, now - previous)
                previous = now
            }
        }
    }
    Box(modifier.graphicsLayer {
        rotationZ = 360f * phase.longValue / VINYL_TURN_NS
    }.drawWithCache {
        val radius = size.minDimension / 2
        val pearl = Color.White
        val clear = pearl.copy(0f)
        val resin = Brush.radialGradient(0f to tint.copy(.12f), .38f to pearl.copy(.32f),
            .53f to tint.copy(.14f), .83f to pearl.copy(.18f), .97f to tint.copy(.26f),
            1f to pearl.copy(.54f), radius = radius)
        val shine = Brush.sweepGradient(0f to clear, .09f to pearl.copy(.07f), .13f to pearl.copy(.42f),
            .19f to clear, .38f to pearl.copy(.16f), .49f to clear, .61f to pearl.copy(.38f),
            .65f to pearl.copy(.06f), .73f to clear, .88f to pearl.copy(.19f), 1f to clear)
        val groove = Stroke(radius * .0022f)
        val first = label.toPx() / 2 + radius * .018f
        val spacing = (radius * .98f - first) / 104
        onDrawBehind {
            drawCircle(resin)
            repeat(104) { ring ->
                val ink = if (ring % 8 == 0) pearl.copy(.32f) else pearl.copy(.12f)
                drawCircle(ink, first + ring * spacing, style = groove)
            }
            drawCircle(shine)
            drawCircle(pearl.copy(.7f), radius * .995f, style = Stroke(radius * .006f))
        }
    }, contentAlignment = Alignment.Center) {
        Box(Modifier.size(label).background(Color.White, CircleShape), contentAlignment = Alignment.Center) {
            key(song?.stableKey, song?.albumArtUri) {
                ArtworkImage(song?.albumArtUri, Modifier.fillMaxSize(.91f).clip(CircleShape),
                    cornerRadius = 0.dp, fallbackSeed = song?.stableKey.orEmpty(), usePreparedPlayerArtwork = true)
            }
        }
    }
}
