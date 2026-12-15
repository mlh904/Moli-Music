package com.songguomusic.app.ui.screens.player

import android.content.pm.ActivityInfo
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.LayoutDirection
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
import com.songguomusic.app.visual.immersive.artworkHsl
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

@Composable
internal fun LandscapeButton(onClick: () -> Unit, exit: Boolean = false, alignEnd: Boolean = false) {
    IconButton(onClick, Modifier.size(48.dp).semantics {
        contentDescription = if (exit) "退出横屏播放" else "横屏播放"
    }) {
        if (exit) {
            Icon(Icons.Filled.Close, contentDescription = null, tint = Color.White)
        } else Canvas(Modifier.size(24.dp).then(if (alignEnd) Modifier.alignToPlayerEndEdge() else Modifier)) {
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
    val tint by produceState<Color?>(null, uri) {
        value = try {
            uri?.let { loadArtworkStageTint(context, it) }?.let { Color(it) }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            null
        }
    }
    val target = remember(tint, fallback) { resinColors(tint, fallback) }
    val base by animateColorAsState(target.base, tween(650))
    val body by animateColorAsState(target.body, tween(650))
    val light by animateColorAsState(target.light, tween(650))
    val vinyl by animateColorAsState(target.vinyl, tween(650))
    val colors = ResinColors(base, body, light, vinyl)
    BoxWithConstraints(Modifier.fillMaxSize().clipToBounds().background(colors.base).drawWithCache {
        val glow = Brush.radialGradient(listOf(colors.light, colors.body, colors.base),
            center = Offset(size.width * .84f, size.height * .36f), radius = size.width * .67f)
        onDrawBehind { drawRect(glow) }
    }) {
        BoxWithConstraints(Modifier.fillMaxSize().drawWithCache {
            val clear = colors.base.copy(alpha = 0f)
            val side = Brush.horizontalGradient(0f to colors.base, .42f to colors.base.copy(.88f), .63f to clear)
            val bottom = Brush.verticalGradient(0f to clear, .70f to clear, .91f to colors.base.copy(.88f), 1f to colors.base)
            onDrawBehind { drawRect(side); drawRect(bottom) }
        }.windowInsetsPadding(WindowInsets.safeDrawing).padding(horizontal = 16.dp)) {
            val narrow = maxWidth < 520.dp
            val controlsWidth = maxOf(276.dp, maxWidth * .44f)
            val short = maxHeight < 320.dp
            val disc = resinGeometry(maxWidth.value, maxHeight.value)
            val insets = WindowInsets.safeDrawing.asPaddingValues()
            Vinyl(song, colors.vinyl, active, disc.label.dp, Modifier.align(AbsoluteAlignment.TopRight)
                .absoluteOffset(x = 16.dp + insets.calculateRightPadding(LayoutDirection.Ltr) + disc.overflow.dp,
                    y = -insets.calculateTopPadding() - disc.overflow.dp)
                .wrapContentSize(AbsoluteAlignment.TopRight, unbounded = true)
                .size(disc.diameter.dp))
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

internal data class ResinGeometry(val diameter: Float) {
    val overflow get() = diameter * OVERFLOW_RATIO
    val label get() = diameter * .48f

    companion object {
        const val OVERFLOW_RATIO = .27f
    }
}

internal fun resinGeometry(width: Float, height: Float): ResinGeometry {
    val controls = PLAYER_TRANSPORT_ACTION_SLOT_DP + if (width < 520f) 48f else 0f
    val available = (height - controls).coerceAtLeast(0f)
    val controlLimit = (available - 12f).coerceAtLeast(0f) / (1f - ResinGeometry.OVERFLOW_RATIO)
    return ResinGeometry(minOf(1.30f * available, .67f * width, controlLimit))
}

internal data class ResinColors(val base: Color, val body: Color, val light: Color, val vinyl: Color)

internal fun resinColors(tint: Color?, fallback: Color = Color(0xff5991ab)): ResinColors {
    val source = tint ?: fallback
    val (tone, saturation) = artworkHsl(source)
    val spread = maxOf(source.red, source.green, source.blue) - minOf(source.red, source.green, source.blue)
    val neutral = saturation < .12f || spread < .045f
    val chroma = if (neutral) 0f else (saturation * 1.22f).coerceIn(.78f, .96f)
    fun shade(target: Float): Color {
        var low = .08f
        var high = .90f
        repeat(12) {
            val middle = (low + high) / 2
            if (Color.hsl(tone, chroma, middle).luminance() < target) low = middle else high = middle
        }
        return Color.hsl(tone, chroma, low)
    }
    return ResinColors(shade(.026f), shade(.074f), shade(.155f), shade(if (neutral) .42f else .23f))
}

private val resinClouds by lazy {
    val side = 512
    val noise = kotlin.random.Random(318).let { random -> FloatArray(256 * 256) { random.nextFloat() } }
    fun sample(horizontal: Float, vertical: Float): Float {
        val left = horizontal.toInt()
        val top = vertical.toInt()
        fun smooth(value: Float) = value * value * (3f - 2f * value)
        val fraction = smooth(horizontal - left)
        fun row(index: Int): Float {
            val start = (index and 255) * 256
            return noise[start + (left and 255)] * (1 - fraction) + noise[start + ((left + 1) and 255)] * fraction
        }
        val blend = smooth(vertical - top)
        return row(top) * (1 - blend) + row(top + 1) * blend
    }
    val pixels = IntArray(side * side) { index ->
        val horizontal = (index % side + .5f) * 2 / side - 1
        val vertical = (index / side + .5f) * 2 / side - 1
        val radius = sqrt(horizontal * horizontal + vertical * vertical)
        if (radius >= 1f) return@IntArray 0
        val warp = sample(4f + horizontal * 3, 4f + vertical * 3)
        val along = 12f + horizontal * 7 + warp * 2
        val across = 12f + vertical * 7 + sample(along, 5f + vertical * 4) * 2
        val cloud = .55f * sample(along, across) + .28f * sample(along * 2, across * 2) +
            .12f * sample(along * 5, across * 5) + .05f * sample(along * 13, across * 13)
        val vein = (1f - abs(cloud - .53f) * 32).coerceAtLeast(0f)
        val mist = (cloud - .36f).coerceAtLeast(0f)
        val glint = (cloud - .68f).coerceAtLeast(0f) * 3f
        val fade = ((1f - radius) * 8).coerceIn(0f, 1f)
        val opacity = (mist * mist * 1.4f + vein * warp * .11f + glint) * fade
        ((opacity.coerceIn(0f, .84f) * 255).toInt() shl 24) or 0xffffff
    }
    android.graphics.Bitmap.createBitmap(pixels, side, side, android.graphics.Bitmap.Config.ARGB_8888).asImageBitmap()
}

internal const val VINYL_TURN_NS = 16_000_000_000L

internal fun vinylRotationDegrees(phase: Long) = 360f * phase / VINYL_TURN_NS

internal fun advanceVinyl(phase: Long, elapsed: Long): Long =
    (phase + elapsed.coerceAtLeast(0L) % VINYL_TURN_NS) % VINYL_TURN_NS

internal val VinylLabelAlignment = Alignment.Center

internal fun vinylClipRadius(size: Size) = size.minDimension / 2

internal data class MistLobe(val offset: Offset, val width: Float, val height: Float, val tilt: Float, val weight: Float)
internal data class MistFrame(val center: Offset, val radius: Float, val alpha: Float, val tilt: Float, val stretch: Float)
internal data class MistCloud(
    val center: Offset, val radius: Float, val alpha: Float, val tilt: Float,
    val period: Long, val phase: Float, val lobes: List<MistLobe>
) {
    fun at(elapsed: Long): MistFrame {
        val angle = phase + 2 * PI * (elapsed % period) / period
        val drift = sin(angle).toFloat()
        val swell = cos(angle).toFloat()
        return MistFrame(center + Offset(.034f * drift, .028f * swell), radius * (1f + .13f * swell),
            alpha + .04f * drift, tilt + 14f * swell, 1f + .18f * drift)
    }
}

internal fun mistField(): List<MistCloud> {
    val random = kotlin.random.Random(7318)
    fun range(low: Float, high: Float) = low + random.nextFloat() * (high - low)
    return List(26) {
        val angle = range(0f, 6.283185f)
        val center = Offset(cos(angle), sin(angle)) * range(.54f, .94f)
        MistCloud(center, range(.14f, .36f), range(.40f, .61f), range(0f, 360f),
            random.nextLong(6_000_000_000L, 14_000_000_000L), range(0f, 6.283185f),
            listOf(MistLobe(Offset.Zero, 1f, range(.45f, .76f), 0f, 1f)) +
                List(random.nextInt(3, 6)) {
                    MistLobe(Offset(range(-.78f, .78f), range(-.38f, .38f)),
                        range(.46f, .92f), range(.22f, .52f), range(-55f, 55f), range(.32f, .74f))
                })
    }
}

internal fun mistColor(tint: Color) = Color(.82f + .18f * tint.red, .82f + .18f * tint.green, .82f + .18f * tint.blue)

@Composable
private fun VinylMist(tint: Color, label: androidx.compose.ui.unit.Dp, phase: LongState, elapsed: LongState) {
    val field = remember { mistField() }
    Spacer(Modifier.fillMaxSize().graphicsLayer {
        rotationZ = vinylRotationDegrees(phase.longValue)
        alpha = .76f
    }.drawWithCache {
        val radius = vinylClipRadius(size)
        val center = Offset(size.width / 2, size.height / 2)
        val band = Path().apply {
            fillType = PathFillType.EvenOdd
            addOval(Rect(center, radius))
            addOval(Rect(center, label.toPx() / 2))
        }
        val light = mistColor(tint)
        val feather = Brush.radialGradient(0f to light, .22f to light.copy(.84f),
            .52f to light.copy(.36f), .82f to light.copy(.06f), 1f to light.copy(0f),
            center = Offset.Zero, radius = 1f)
        onDrawBehind {
            val time = elapsed.longValue
            clipPath(band) {
                for (cloud in field) {
                    val frame = cloud.at(time)
                    val origin = center + frame.center * radius
                    val spread = frame.radius * radius
                    withTransform({
                        translate(origin.x, origin.y)
                        rotate(frame.tilt, Offset.Zero)
                        scale(spread, spread * frame.stretch, Offset.Zero)
                    }) {
                        for (lobe in cloud.lobes) withTransform({
                            translate(lobe.offset.x * frame.stretch, lobe.offset.y)
                            rotate(lobe.tilt * frame.stretch, Offset.Zero)
                            scale(lobe.width, lobe.height, Offset.Zero)
                        }) { drawCircle(feather, 1f, Offset.Zero, alpha = frame.alpha * lobe.weight) }
                    }
                }
            }
        }
    })
}

internal const val FLOW_CORE_RADIUS = .72f
internal const val FLOW_HALO_RADIUS = 1.18f
internal fun flowHaloAlpha(coreAlpha: Float) = coreAlpha * .42f

internal class FlowCloud(val index: Int, val lobes: List<MistLobe>) {
    private val bearing = 35.0 + 85.0 * index
    private val axis = Offset(cos(Math.toRadians(bearing)).toFloat(), sin(Math.toRadians(bearing)).toFloat())
    private val across = Offset(-axis.y, axis.x)
    private val seed = 1.3 + index * 2.37

    fun at(timeMs: Long): MistFrame {
        val seconds = timeMs / 1000.0
        val curl = sin(seed + seconds * (.63 + index * .11))
        val fold = cos(seed * 2 + seconds * (.87 - index * .09))
        val depth = sin(seed + seconds * (1.93 + index * .13) + .71 * fold)
        val sway = sin(seed * 3 + seconds * (1.39 - index * .12) + .83 * curl)
        val center = axis * (.72f + .19f * depth.toFloat()) + across * (.32f * sway.toFloat())
        val period = 3_600 + index * 700
        val breath = sin(index * 2.4 + 2 * PI * (timeMs % period) / period).toFloat()
        return MistFrame(center, .43f * (1f + .08f * breath), .78f + .16f * breath,
            bearing.toFloat() + 75f + 21f * curl.toFloat(), 1f + .12f * fold.toFloat())
    }

    fun lobeOffset(part: Int, timeMs: Long): Offset {
        val seconds = timeMs / 1000.0
        val phase = seed + part * 2.1
        val bend = sin(phase + seconds * (.71 + index * .13))
        return lobes[part].offset + Offset(
            .13f * sin(phase + seconds * (1.08 + part * .12) + .6 * bend).toFloat(),
            .17f * cos(phase * 2 + seconds * (1.47 - part * .14) - .7 * bend).toFloat())
    }
}

internal fun flowingMistField(): List<FlowCloud> {
    val random = kotlin.random.Random(8129)
    return List(3) { index ->
        FlowCloud(index, List(5) { part ->
            MistLobe(Offset((part - 2) * .38f, random.nextFloat() * .55f - .275f),
                .58f + random.nextFloat() * .38f, .34f + random.nextFloat() * .32f,
                random.nextFloat() * 100f - 50f, if (part == 2) 1f else .55f + random.nextFloat() * .35f)
        })
    }
}

internal fun flowColor(tint: Color) = Color(.92f + .08f * tint.red, .92f + .08f * tint.green, .92f + .08f * tint.blue)

internal fun flowBand(size: Size, labelDiameter: Float) = labelDiameter / 2..vinylClipRadius(size)

@Composable
private fun FlowingVinylMist(tint: Color, label: androidx.compose.ui.unit.Dp) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val time = remember { mutableLongStateOf(0L) }
    LaunchedEffect(lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            val start = withFrameNanos { it }
            val offset = time.longValue
            while (true) withFrameNanos { time.longValue = offset + (it - start) / 1_000_000 }
        }
    }
    Spacer(Modifier.fillMaxSize().graphicsLayer {}.drawWithCache {
        val field = flowingMistField()
        val radii = flowBand(size, label.toPx())
        val radius = radii.endInclusive
        val origin = Offset(size.width / 2, size.height / 2)
        val band = Path().apply {
            fillType = PathFillType.EvenOdd
            addOval(Rect(origin, radius))
            addOval(Rect(origin, radii.start))
        }
        val light = flowColor(tint)
        val halo = Brush.radialGradient(0f to light, .42f to light.copy(.56f),
            .8f to light.copy(.08f), 1f to light.copy(0f), center = Offset.Zero, radius = FLOW_HALO_RADIUS)
        val core = Brush.radialGradient(0f to Color.White, .35f to light.copy(.76f),
            .78f to light.copy(.12f), 1f to light.copy(0f), center = Offset.Zero, radius = FLOW_CORE_RADIUS)
        onDrawBehind {
            val now = time.longValue
            clipPath(band) {
                for (cloud in field) {
                    val frame = cloud.at(now)
                    val position = origin + frame.center * radius
                    val spread = frame.radius * radius
                    withTransform({
                        translate(position.x, position.y)
                        rotate(frame.tilt, Offset.Zero)
                        scale(spread, spread * frame.stretch, Offset.Zero)
                    }) {
                        for ((part, lobe) in cloud.lobes.withIndex()) withTransform({
                            val offset = cloud.lobeOffset(part, now)
                            translate(offset.x, offset.y)
                            rotate(lobe.tilt, Offset.Zero)
                            scale(lobe.width, lobe.height, Offset.Zero)
                        }) {
                            val alpha = frame.alpha * lobe.weight
                            drawCircle(halo, FLOW_HALO_RADIUS, Offset.Zero, alpha = flowHaloAlpha(alpha))
                            drawCircle(core, FLOW_CORE_RADIUS, Offset.Zero, alpha = alpha)
                        }
                    }
                }
            }
        }
    })
}

@Composable
private fun Vinyl(song: Song?, tint: Color, active: Boolean, label: androidx.compose.ui.unit.Dp, modifier: Modifier) {
    val clouds by produceState<ImageBitmap?>(null) {
        value = withContext(Dispatchers.Default) { resinClouds }
    }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val phase = remember { mutableLongStateOf(0L) }
    val elapsed = remember { mutableLongStateOf(0L) }
    LaunchedEffect(active, lifecycle) {
        if (active) lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            var previous = withFrameNanos { it }
            while (true) withFrameNanos { now ->
                phase.longValue = advanceVinyl(phase.longValue, now - previous)
                elapsed.longValue += (now - previous).coerceAtLeast(0L)
                previous = now
            }
        }
    }
    Box(modifier, contentAlignment = VinylLabelAlignment) {
        VinylSurface(tint, clouds, label, phase)
        VinylMist(tint, label, phase, elapsed)
        FlowingVinylMist(tint, label)
        Box(Modifier.size(label).graphicsLayer { rotationZ = vinylRotationDegrees(phase.longValue) }
            .background(Color.White, CircleShape), contentAlignment = Alignment.Center) {
            key(song?.stableKey, song?.albumArtUri) {
                ArtworkImage(song?.albumArtUri, Modifier.fillMaxSize(.94f).clip(CircleShape),
                    cornerRadius = 0.dp, fallbackSeed = song?.stableKey.orEmpty(), usePreparedPlayerArtwork = true)
            }
        }
    }
}

@Composable
private fun VinylSurface(tint: Color, clouds: ImageBitmap?, label: androidx.compose.ui.unit.Dp, phase: LongState) {
    Spacer(Modifier.fillMaxSize().graphicsLayer {
        rotationZ = vinylRotationDegrees(phase.longValue)
        shape = CircleShape
        clip = true
    }.drawWithCache {
        val radius = size.minDimension / 2
        val pearl = Color.White
        val clear = pearl.copy(0f)
        val resin = Brush.radialGradient(0f to clear, .48f to tint.copy(.64f), .66f to pearl.copy(.13f),
            .86f to tint.copy(.52f), .975f to pearl.copy(.19f), 1f to pearl.copy(.46f), radius = radius)
        val shine = Brush.sweepGradient(0f to clear, .10f to clear, .14f to pearl.copy(.15f),
            .17f to clear, .41f to clear, .456f to pearl.copy(.32f), .49f to clear,
            .56f to clear, .59f to pearl.copy(.12f), .69f to clear, .84f to pearl.copy(.18f), 1f to clear)
        val rings = (radius * .48f / 2.6.dp.toPx()).toInt().coerceIn(12, 36)
        val groove = Stroke(maxOf(1f, .55.dp.toPx()))
        val rim = Stroke(maxOf(1f, 1.dp.toPx()))
        val first = label.toPx() / 2
        val texture = clouds
        val extent = androidx.compose.ui.unit.IntSize(size.width.toInt(), size.height.toInt())
        onDrawBehind {
            drawCircle(resin)
            if (texture != null) drawImage(texture, dstSize = extent, filterQuality = FilterQuality.Low)
            repeat(rings) { ring ->
                val distance = first + (radius * .98f - first) * (ring + 1) / (rings + 1)
                drawCircle(pearl.copy(if (ring % 5 == 0) .48f else .26f), distance, style = groove)
                drawCircle(shine, distance, style = groove)
            }
            drawCircle(shine, alpha = .68f)
            drawCircle(pearl.copy(.55f), radius - rim.width / 2, style = rim)
        }
    })
}
