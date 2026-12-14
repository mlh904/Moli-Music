package com.songguomusic.app.ui.screens.player

import android.content.pm.ActivityInfo
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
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
import kotlinx.coroutines.CancellationException

@Composable
internal fun LandscapeButton(onClick: () -> Unit, exit: Boolean = false) {
    IconButton(onClick, Modifier.size(48.dp).semantics {
        contentDescription = if (exit) "退出横屏播放" else "横屏播放"
    }) {
        Canvas(Modifier.size(24.dp)) {
            val unit = size.width / 24
            for (horizontal in listOf(-1, 1)) for (vertical in listOf(-1, 1)) {
                val corner = center + Offset(horizontal * unit * 9, vertical * unit * 7)
                val across = Offset(horizontal * unit * 5, 0f)
                val down = Offset(0f, vertical * unit * 5)
                val joint = if (exit) corner - across - down else corner
                drawLine(Color.White, joint, corner - across, 2 * unit, StrokeCap.Round)
                drawLine(Color.White, joint, corner - down, 2 * unit, StrokeCap.Round)
            }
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
    BoxWithConstraints(Modifier.fillMaxSize().background(Color(0xff0c0b14)).drawWithCache {
        val glow = Brush.radialGradient(listOf(tint.copy(alpha = .68f), tint.copy(alpha = .08f)),
            center = Offset(size.width * .78f, size.height * .35f), radius = size.width * .8f)
        val shade = Brush.verticalGradient(listOf(Color.Black.copy(.22f), Color.Black.copy(.65f)))
        onDrawBehind { drawRect(glow); drawRect(shade) }
    }.windowInsetsPadding(WindowInsets.safeDrawing).padding(horizontal = 16.dp)) {
        val narrow = maxWidth < 520.dp
        val controlsWidth = maxOf(276.dp, maxWidth * .44f)
        val short = maxHeight < 320.dp
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.weight(1f).fillMaxWidth()) {
                Column(Modifier.weight(1.04f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LandscapeButton(exit, exit = true)
                        Column(Modifier.weight(1f)) {
                            Text(song?.title ?: "未在播放", color = Color.White, fontSize = 17.sp,
                                fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(song?.displayArtist.orEmpty(), color = Color.White.copy(.68f), fontSize = 13.sp,
                                maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    key(song?.stableKey) { LandscapeLyrics(viewModel, song, active, short, exit) }
                }
                BoxWithConstraints(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                    Vinyl(song, tint, active, Modifier.size(minOf(maxWidth, maxHeight)))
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
    LyricsFlow(document, index, offset, if (short) 17f else 21f, translation, active, clock,
        viewModel::seekTo, exit, Modifier.fillMaxSize().clip(androidx.compose.ui.graphics.RectangleShape))
}

internal const val VINYL_TURN_NS = 16_000_000_000L

internal fun advanceVinyl(phase: Long, elapsed: Long): Long =
    (phase + elapsed.coerceAtLeast(0L) % VINYL_TURN_NS) % VINYL_TURN_NS

@Composable
private fun Vinyl(song: Song?, tint: Color, active: Boolean, modifier: Modifier) {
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
    Box(modifier, contentAlignment = Alignment.Center) {
        Box(Modifier.fillMaxSize(.97f).graphicsLayer {
            rotationZ = 360f * phase.longValue / VINYL_TURN_NS
        }.drawWithCache {
            val radius = size.minDimension / 2
            val pearl = Color.White
            val resin = Brush.radialGradient(0f to tint, .44f to tint.copy(.94f),
                .76f to tint.copy(.64f), .96f to tint.copy(.9f), 1f to Color.Black.copy(.58f))
            val shine = Brush.sweepGradient(0f to Color.Transparent, .07f to pearl.copy(.06f),
                .12f to pearl.copy(.4f), .17f to Color.Transparent, .36f to Color.Black.copy(.25f),
                .55f to Color.Transparent, .62f to pearl.copy(.31f), .7f to Color.Transparent,
                .88f to Color.Black.copy(.24f), 1f to Color.Transparent)
            val groove = Stroke(radius * .0028f)
            onDrawBehind {
                drawCircle(resin)
                repeat(76) { ring ->
                    drawCircle(if (ring % 9 == 0) pearl.copy(.22f) else Color.Black.copy(.16f),
                        radius * (.426f + ring * .0072f), style = groove)
                }
                drawCircle(shine)
                drawCircle(pearl.copy(.55f), radius * .991f, style = Stroke(radius * .006f))
                drawCircle(Color.Black.copy(.46f), radius * .416f)
            }
        }, contentAlignment = Alignment.Center) {
            key(song?.stableKey, song?.albumArtUri) {
                ArtworkImage(song?.albumArtUri, Modifier.fillMaxSize(.398f).clip(CircleShape),
                    cornerRadius = 0.dp, fallbackSeed = song?.stableKey.orEmpty(), usePreparedPlayerArtwork = true)
            }
        }
        Canvas(Modifier.fillMaxSize()) {
            val scale = size.width
            val pivot = Offset(.925f, .08f) * scale
            val bend = Offset(.876f, .376f) * scale
            val tip = Offset(.79f, .468f) * scale
            val shadow = Color.Black.copy(.53f)
            val silver = Color(0xffdae1eb)
            drawCircle(shadow, .069f * scale, pivot)
            drawCircle(silver, .052f * scale, pivot)
            drawCircle(Color.DarkGray, .044f * scale, pivot)
            fun arm(color: Color, width: Float, shift: Offset = Offset.Zero) {
                drawLine(color, pivot + shift, bend + shift, width * scale, StrokeCap.Round)
                drawLine(color, bend + shift, tip + shift, width * scale, StrokeCap.Round)
            }
            arm(shadow, .031f, Offset(.006f, .009f) * scale)
            arm(silver, .022f)
            arm(Color.White, .005f, Offset(-.005f, 0f) * scale)
            drawCircle(silver, .024f * scale, pivot)
            drawLine(Color(0xff23252e), bend, tip, .046f * scale, StrokeCap.Square)
            drawLine(silver, bend, tip, .022f * scale)
            drawCircle(Color.White, .009f * scale, tip)
        }
    }
}
