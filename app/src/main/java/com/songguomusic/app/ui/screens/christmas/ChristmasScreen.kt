package com.songguomusic.app.ui.screens.christmas

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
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
import com.songguomusic.app.util.ArtworkRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val cream = Color(0xffffebc1)
private enum class ChristmasMode { TREE, GALAXY, CARD, WISH }
private val wishes = listOf("愿圣诞的旋律，收藏每一个闪亮瞬间", "愿你与所爱之人，共度温暖冬夜", "让每一首歌，都成为记忆里的星光", "愿新年的每一天，都有好音乐相伴", "把此刻的欢喜，留给未来的自己")

@Composable
internal fun ChristmasScreen(
    home: HomeViewModel, player: PlayerViewModel, active: Boolean, onBack: () -> Unit,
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
    var mode by remember { mutableStateOf(ChristmasMode.TREE) }
    var cardIndex by remember { mutableIntStateOf(0) }
    var wishIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(active) {
        if (!active) session.leave()
    }

    val sky = remember { Brush.radialGradient(listOf(Color(0xff173f42), Color(0xff0b202c), Color(0xff080f1e))) }
    Column(Modifier.fillMaxSize().background(sky).safeDrawingPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "返回", tint = cream)
            }
            Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("MAGIC CHRISTMAS", color = cream, fontFamily = FontFamily.Serif, fontSize = 15.sp, letterSpacing = 2.sp)
                Text("A Little Magic, A Lot of Memories", color = Color(0xffd5b77d), fontFamily = FontFamily.Serif,
                    fontSize = 11.sp, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
            }
        }
        Box(Modifier.fillMaxWidth().weight(1f)) {
            TreeStage(Modifier.fillMaxSize(), foreground, mode == ChristmasMode.GALAXY, songs, onCover = { index ->
                cardIndex = index.coerceIn(0, (songs.size - 1).coerceAtLeast(0)); mode = ChristmasMode.CARD
            })
            if (mode == ChristmasMode.CARD && songs.isNotEmpty()) {
                val card = songs[cardIndex.coerceIn(0, songs.lastIndex)]
                Column(Modifier.align(Alignment.Center).padding(horizontal = 28.dp).fillMaxWidth()
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(18.dp)).background(Color(0xfff7edda)).padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("♪  MEMORY ALBUM  ♪", color = Color(0xff9c6c2d), fontSize = 12.sp)
                    Text(card.title, color = Color(0xff263b35), fontFamily = FontFamily.Serif, fontSize = 22.sp,
                        maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(card.artist, color = Color(0xff65736a), fontSize = 14.sp)
                    Row(Modifier.padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(28.dp)) {
                        Text("‹", Modifier.clickable { cardIndex = (cardIndex - 1 + songs.size) % songs.size }, color = Color(0xff875c2e), fontSize = 26.sp)
                        Text("${cardIndex + 1} / ${songs.size} · 点此播放", Modifier.clickable { if (foreground) session.play(card, songs) }, color = Color(0xff875c2e), fontSize = 14.sp)
                        Text("›", Modifier.clickable { cardIndex = (cardIndex + 1) % songs.size }, color = Color(0xff875c2e), fontSize = 26.sp)
                    }
                }
            } else if (mode == ChristmasMode.WISH) {
                Column(Modifier.align(Alignment.Center).padding(horizontal = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(wishes[wishIndex], color = cream, fontFamily = FontFamily.Serif, fontSize = 25.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    Text("‹     ${wishIndex + 1} / ${wishes.size}     ›", Modifier.padding(top = 20.dp)
                        .clickable { wishIndex = (wishIndex + 1) % wishes.size }, color = Color(0xffffcf79), fontSize = 15.sp)
                }
            }
        }
        val caption = when {
            playing && session.previewCards != null -> selected?.title.orEmpty()
            songs.isEmpty() -> "点星星洒金粉 · 点夜空放烟花"
            else -> "拖动旋转 · 双指缩放 · 点封面听歌 · 点夜空放烟花"
        }
        Text(caption, Modifier.padding(horizontal = 24.dp), color = Color(0xffc5d9d6),
            maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 13.sp)
        Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)) {
            listOf("聚拢" to ChristmasMode.TREE, "星系" to ChristmasMode.GALAXY,
                "大卡" to ChristmasMode.CARD, "祝福" to ChristmasMode.WISH).forEach { (label, target) ->
                Box(Modifier.clip(CircleShape).background(if (mode == target) Color(0x55d1a75c) else Color(0x17ffffff))
                    .border(1.dp, Color(0x55ffe6ba), CircleShape).clickable(role = Role.Button) {
                        mode = target
                        if (target == ChristmasMode.CARD && songs.isNotEmpty()) cardIndex %= songs.size
                    }.padding(horizontal = 15.dp, vertical = 12.dp)) { Text(label, color = cream, fontSize = 14.sp) }
            }
        }
    }
}


@Composable
private fun TreeStage(modifier: Modifier, foreground: Boolean, scattered: Boolean, songs: List<Song>, onCover: (Int) -> Unit) {
    val context = LocalContext.current
    val motion = LocalSongMotion.current.spatialMotionEnabled
    val renderer = remember(motion) { TreeRenderer(motion) }
    LaunchedEffect(renderer) {
        renderer.art = withContext(Dispatchers.Default) { TreeArt() }
    }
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
                    if (elapsed >= 15_000_000L) {
                        renderer.advance((elapsed / 1e9f).coerceAtMost(.06f), spreading)
                        last = now
                        frame.intValue++
                    }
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
                        renderer.tap(change.position.x, change.position.y, minRadius)?.let(onCover)
                        break
                    }
                }
            }
        }) {
        frame.intValue
        renderer.draw(drawContext.canvas.nativeCanvas, size.width, size.height, songs.size)
    }
}
