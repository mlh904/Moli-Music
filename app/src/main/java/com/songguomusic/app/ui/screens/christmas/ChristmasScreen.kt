package com.songguomusic.app.ui.screens.christmas

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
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
    val liveSongs by remember(session, home) { session.ornaments(home, player) }
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val songs = session.previewCards ?: liveSongs
    val selected by player.song.collectAsStateWithLifecycle()
    val playing by player.miniPlayPauseShowsPause.collectAsStateWithLifecycle()
    val audible by nowPlaying.isPlaying.collectAsStateWithLifecycle()
    val lyrics by nowPlaying.lyricsState.collectAsStateWithLifecycle()
    val position = nowPlaying.positionMs.collectAsStateWithLifecycle()
    val offset by nowPlaying.lyricsOffsetMs.collectAsStateWithLifecycle()
    val songKey = selected?.stableKey
    val currentLyric by remember(lyrics, songKey, foreground, audible, position, offset) {
        derivedStateOf { lyrics.ribbonLine(songKey, foreground && audible, position.value + offset) }
    }
    var scattered by remember { mutableStateOf(false) }

    LaunchedEffect(active) {
        if (!active) session.leave()
    }

    val sky = remember { Brush.radialGradient(listOf(Color(0xff173f42), Color(0xff0b202c), Color(0xff080f1e))) }
    Column(Modifier.fillMaxSize().background(sky).safeDrawingPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "返回", tint = cream)
            }
            Text("Christmas", Modifier.align(Alignment.Center), color = cream, fontFamily = FontFamily.Serif,
                fontSize = 23.sp, letterSpacing = 1.sp)
        }
        TreeStage(Modifier.fillMaxWidth().weight(1f), foreground, scattered, songs, currentLyric) { song ->
            if (foreground) session.play(song, songs)
        }
        val caption = when {
            playing && session.previewCards != null -> selected?.title.orEmpty()
            songs.isEmpty() -> "点星星洒金粉 · 点夜空放烟花"
            else -> "拖动旋转 · 双指缩放 · 点封面听歌 · 点夜空放烟花"
        }
        Text(caption, Modifier.padding(horizontal = 24.dp), color = Color(0xffc5d9d6),
            maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 13.sp)
        Box(Modifier.padding(top = 14.dp, bottom = 20.dp)) {
            GlassButton(if (scattered) "聚成圣诞树" else "散成星河") { scattered = !scattered }
        }
    }
}

@Composable
private fun GlassButton(label: String, onClick: () -> Unit) {
    Box(Modifier.clip(CircleShape).background(Color(0x17ffffff)).border(1.dp, Color(0x35ffe6ba), CircleShape)
        .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 21.dp, vertical = 13.dp)) {
        Text(label, color = cream, fontSize = 15.sp)
    }
}

@Composable
private fun TreeStage(modifier: Modifier, foreground: Boolean, scattered: Boolean, songs: List<Song>,
    currentLyric: String?, play: (Song) -> Unit) {
    val context = LocalContext.current
    val motion = LocalSongMotion.current.spatialMotionEnabled
    val renderer = remember(motion) { TreeRenderer(motion) }
    LaunchedEffect(renderer) {
        renderer.art = withContext(Dispatchers.Default) { TreeArt() }
    }
    val currentPlay by rememberUpdatedState(play)
    val spreading by rememberUpdatedState(scattered)
    val frame = remember { mutableIntStateOf(0) }
    LaunchedEffect(renderer, songs) {
        renderer.photos.fill(null)
        songs.forEachIndexed { index, song ->
            launch {
                renderer.photos[index] = withContext(Dispatchers.Default) { polaroid(song.title, null) }
                if (!song.isLocal && song.remoteArtworkUrl.isNullOrBlank()) return@launch
                val result = context.imageLoader.execute(ImageRequest.Builder(context)
                    .data(ArtworkRequest(song.albumArtUri)).size(288, 288).allowHardware(false).build())
                val cover = ((result as? SuccessResult)?.image as? BitmapImage)?.bitmap ?: return@launch
                renderer.photos[index] = withContext(Dispatchers.Default) { polaroid(song.title, cover) }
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
        .pointerInput(renderer) {
            detectTransformGestures { _, pan, zoom, _ -> renderer.transform(pan.x, pan.y, zoom, size.width, size.height) }
        }.pointerInput(renderer, songs) {
            val minRadius = 25.dp.toPx()
            awaitEachGesture {
                val down = awaitFirstDown()
                if (currentEvent.changes.size != 1) return@awaitEachGesture
                while (true) {
                    val change = awaitPointerEvent().changes.singleOrNull() ?: return@awaitEachGesture
                    if (change.id != down.id || change.isConsumed ||
                        !withinTapLimits((change.position - down.position).getDistance(), viewConfiguration.touchSlop,
                            change.uptimeMillis - down.uptimeMillis)) return@awaitEachGesture
                    if (!change.pressed) {
                        change.consume()
                        renderer.tap(change.position.x, change.position.y, minRadius)
                            ?.let { songs.getOrNull(it) }?.let(currentPlay)
                        break
                    }
                }
            }
        }) {
        frame.intValue
        renderer.draw(drawContext.canvas.nativeCanvas, size.width, size.height, songs.size, currentLyric)
    }
}

internal fun PlayingLyricsState.ribbonLine(key: String?, playing: Boolean, timeMs: Long): String? {
    if (!playing || loading || key == null || songKey != key || document == null) return null
    return document.lines.getOrNull(document.indexAt(timeMs.coerceAtLeast(0L)))?.text?.takeIf(String::isNotBlank)
}
