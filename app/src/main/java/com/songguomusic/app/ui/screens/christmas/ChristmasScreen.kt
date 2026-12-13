package com.songguomusic.app.ui.screens.christmas

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.IntState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.currentStateAsState
import coil3.BitmapImage
import coil3.imageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import com.songguomusic.app.data.model.Song
import com.songguomusic.app.data.remote.isPlaceholderLyricLine
import com.songguomusic.app.ui.PlayerViewModel
import com.songguomusic.app.ui.motion.LocalSongMotion
import com.songguomusic.app.ui.screens.home.HomeViewModel
import com.songguomusic.app.ui.screens.player.NowPlayingViewModel
import com.songguomusic.app.ui.screens.player.PlayingLyricsState
import com.songguomusic.app.util.ArtworkRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val cream = Color(0xffffebc1)

@Composable
internal fun ChristmasScreen(
    home: HomeViewModel, player: PlayerViewModel, active: Boolean, onBack: () -> Unit,
    nowPlaying: NowPlayingViewModel,
    session: ChristmasViewModel = hiltViewModel(),
) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val state by lifecycle.currentStateAsState()
    val foreground = active && state == Lifecycle.State.RESUMED
    val liveSongs by remember(session, home, player) { session.ornaments(home, player) }
        .collectAsStateWithLifecycle(initialValue = emptyList(), minActiveState = Lifecycle.State.RESUMED)
    val songs = session.previewCards ?: liveSongs
    val selected by player.song.collectAsStateWithLifecycle()
    val playing by player.miniPlayPauseShowsPause.collectAsStateWithLifecycle()
    val currentLyric = if (foreground) {
        val audible by nowPlaying.isPlaying.collectAsStateWithLifecycle()
        val lyrics by nowPlaying.lyricsState.collectAsStateWithLifecycle()
        val position = nowPlaying.positionMs.collectAsStateWithLifecycle()
        val offset by nowPlaying.lyricsOffsetMs.collectAsStateWithLifecycle()
        val songKey = selected?.stableKey
        remember(lyrics, songKey, audible, position, offset) {
            derivedStateOf { lyrics.ribbonLine(songKey, audible, position.value + offset) }
        }.value
    } else null
    var scattered by remember { mutableStateOf(false) }

    val activity = LocalActivity.current
    DisposableEffect(session, active) {
        if (!active) session.leave()
        onDispose {
            if (active && activity?.isChangingConfigurations != true) session.leave()
        }
    }

    val header = remember { mutableIntStateOf(0) }
    val footer = remember { mutableIntStateOf(0) }
    Box(Modifier.fillMaxSize()) {
        TreeStage(Modifier.matchParentSize(), foreground, scattered, songs, currentLyric, header, footer) { song ->
            if (foreground) session.play(song, songs)
        }
        Box(Modifier.fillMaxWidth().onSizeChanged { header.intValue = it.height }
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
            .padding(horizontal = 12.dp, vertical = 4.dp)) {
            IconButton(onClick = onBack, enabled = foreground, modifier = Modifier.size(48.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "返回", tint = cream)
            }
            Text("Christmas", Modifier.align(Alignment.Center), color = cream, fontFamily = FontFamily.Serif,
                fontSize = 23.sp, letterSpacing = 1.sp)
        }
        val caption = when {
            playing && session.previewCards != null -> selected?.title.orEmpty()
            songs.isEmpty() -> "点星星洒金粉 · 点夜空放烟花"
            else -> "横滑旋转 · 双指缩放 · 点封面听歌 · 点夜空放烟花"
        }
        Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().onSizeChanged { footer.intValue = it.height }
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Text(caption, Modifier.padding(horizontal = 24.dp, vertical = 4.dp), color = cream,
                maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 13.sp)
            Box(Modifier.padding(top = 14.dp, bottom = 20.dp)) {
                GlassButton(if (scattered) "聚成圣诞树" else "散成星河", foreground) { scattered = !scattered }
            }
        }
    }
}

@Composable
private fun GlassButton(label: String, enabled: Boolean, onClick: () -> Unit) {
    Box(Modifier.clip(CircleShape).background(Color(0xff21385b)).border(1.dp, Color(0x99ffe6ba), CircleShape)
        .clickable(enabled = enabled, role = Role.Button, onClick = onClick).padding(horizontal = 21.dp, vertical = 13.dp)) {
        Text(label, color = cream, fontSize = 15.sp)
    }
}

@Composable
private fun TreeStage(modifier: Modifier, foreground: Boolean, scattered: Boolean, songs: List<Song>,
    currentLyric: String?, header: IntState, footer: IntState,
    play: (Song) -> Unit) {
    val context = LocalContext.current
    val motion = LocalSongMotion.current.spatialMotionEnabled
    val renderer = remember(motion) { TreeRenderer(motion) }
    val safe = WindowInsets.safeDrawing
    LaunchedEffect(renderer, foreground) {
        if (!foreground || renderer.art != null) return@LaunchedEffect
        renderer.art = withContext(Dispatchers.Default) { TreeArt() }
    }
    val currentPlay by rememberUpdatedState(play)
    val spreading by rememberUpdatedState(scattered)
    val frame = remember { mutableIntStateOf(0) }
    val loaded = remember(renderer, songs) { BooleanArray(songs.size) }
    LaunchedEffect(renderer, songs) { renderer.photos.fill(null) }
    LaunchedEffect(renderer, songs, foreground) {
        if (!foreground) return@LaunchedEffect
        songs.forEachIndexed { index, song ->
            if (loaded[index]) return@forEachIndexed
            launch {
                renderer.photos[index] = withContext(Dispatchers.Default) { polaroid(song.title, null) }
                if (!song.isLocal && song.remoteArtworkUrl.isNullOrBlank()) {
                    loaded[index] = true
                    return@launch
                }
                val result = context.imageLoader.execute(ImageRequest.Builder(context)
                    .data(ArtworkRequest(song.albumArtUri)).size(288, 288).allowHardware(false).build())
                val cover = ((result as? SuccessResult)?.image as? BitmapImage)?.bitmap ?: return@launch
                renderer.photos[index] = withContext(Dispatchers.Default) { polaroid(song.title, cover) }
                loaded[index] = true
            }
        }
    }
    LaunchedEffect(renderer, foreground) {
        if (foreground) {
            var last = withFrameNanos { it }
            while (true) {
                withFrameNanos { now ->
                    val elapsed = now - last
                    renderer.advance((elapsed / 1e9f).coerceAtMost(.06f), spreading)
                    last = now
                    frame.intValue++
                }
            }
        }
    }
    Canvas(modifier.testTag("christmas_tree").clip(androidx.compose.ui.graphics.RectangleShape)
        .pointerInput(renderer, songs, foreground) {
            if (!foreground) return@pointerInput
            val minRadius = 25.dp.toPx()
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Final)
                renderer.setTouching(true)
                try {
                    val tap = awaitTreeGesture(down, renderer)
                    if (tap != null) {
                        renderer.tap(tap.x, tap.y, minRadius)?.let { songs.getOrNull(it) }?.let(currentPlay)
                    }
                    while (currentEvent.changes.any { it.pressed }) awaitPointerEvent(PointerEventPass.Final)
                } finally {
                    renderer.setTouching(false)
                }
            }
        }) {
        frame.intValue
        renderer.draw(drawContext.canvas.nativeCanvas, size.width, size.height, songs.size, currentLyric,
            header.intValue.toFloat(), footer.intValue.toFloat(),
            safe.getLeft(this, layoutDirection).toFloat(), safe.getRight(this, layoutDirection).toFloat())
    }
}

private suspend fun AwaitPointerEventScope.awaitTreeGesture(down: PointerInputChange, renderer: TreeRenderer): Offset? {
    if (currentEvent.changes.any { it.isConsumed }) return null
    val gesture = TreeGesture(viewConfiguration.touchSlop)
    if (currentEvent.changes.size > 1) gesture.pinch(currentEvent.changes.pinchSpan())
    while (true) {
        val event = awaitPointerEvent()
        if (event.changes.any { it.isConsumed }) return null
        val single = event.changes.singleOrNull()
        if (single == null || gesture.multiTouch) {
            if (event.changes.none { it.pressed }) return null
            val stopRotation = gesture.rotating
            val zoom = gesture.pinch(event.changes.pinchSpan())
            if (stopRotation || zoom != 1f) renderer.transform(0f, zoom, size.width)
        } else {
            if (single.id != down.id) return null
            val delta = single.position - down.position
            if (!single.pressed) {
                if (!gesture.canTap(delta.x, delta.y, single.uptimeMillis - down.uptimeMillis)) return null
                single.consume()
                return single.position
            }
            gesture.move(delta.x, delta.y)
            val horizontal = single.position.x - single.previousPosition.x
            if (gesture.rotating && horizontal != 0f) renderer.transform(horizontal, 1f, size.width)
        }
        if (gesture.rotating || gesture.multiTouch) {
            event.changes.forEach { if (it.positionChanged()) it.consume() }
        } else if (awaitPointerEvent(PointerEventPass.Final).changes.any { it.isConsumed }) {
            return null
        }
    }
}

private fun List<PointerInputChange>.pinchSpan(): Float =
    if (size == 2 && all { it.pressed }) (first().position - last().position).getDistance() else 0f

internal fun PlayingLyricsState.ribbonLine(key: String?, playing: Boolean, timeMs: Long): String? {
    if (!playing || loading || key.isNullOrBlank() || songKey != key || document == null) return null
    val text = document.lines.getOrNull(document.indexAt(timeMs.coerceAtLeast(0L)))?.text ?: return null
    if (text.isBlank() || isPlaceholderLyricLine(text)) return null
    var index = 0
    while (index < text.length) {
        val point = text.codePointAt(index)
        if (point == 0xfffd || point in 0xd800..0xdfff || Character.isISOControl(point)) return null
        index += Character.charCount(point)
    }
    return text
}
