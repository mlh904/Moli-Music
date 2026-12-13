package com.songguomusic.app.ui.screens.christmas

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import kotlin.math.abs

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

    val sky = remember { Brush.radialGradient(listOf(Color(0xff174b43), Color(0xff0c302e), Color(0xff061922))) }
    Column(Modifier.fillMaxSize().background(sky).safeDrawingPadding(), horizontalAlignment = Alignment.CenterHorizontally) columnContent@ {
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
            TreeStage(
                Modifier.fillMaxSize(), foreground, mode == ChristmasMode.GALAXY, mode, songs,
                onCover = { index ->
                    cardIndex = index.coerceIn(0, (songs.size - 1).coerceAtLeast(0))
                    mode = ChristmasMode.CARD
                },
                onPinch = { spread -> mode = if (spread) ChristmasMode.GALAXY else ChristmasMode.TREE },
                onSwipe = { direction ->
                    when (mode) {
                        ChristmasMode.CARD -> if (songs.isNotEmpty()) cardIndex = (cardIndex + direction + songs.size) % songs.size
                        ChristmasMode.WISH -> wishIndex = (wishIndex + direction + wishes.size) % wishes.size
                        else -> Unit
                    }
                },
            )
            this@columnContent.AnimatedVisibility(
                visible = mode == ChristmasMode.CARD,
                modifier = Modifier.align(Alignment.Center),
                enter = fadeIn(tween(420)) + scaleIn(initialScale = .82f, animationSpec = tween(420)) +
                    slideInVertically(initialOffsetY = { it / 7 }, animationSpec = tween(420)),
                exit = fadeOut(tween(340)) + scaleOut(targetScale = .88f, animationSpec = tween(340)) +
                    slideOutVertically(targetOffsetY = { it / 8 }, animationSpec = tween(340)),
            ) {
                if (songs.isNotEmpty()) {
                    val card = songs[cardIndex.coerceIn(0, songs.lastIndex)]
                    Column(Modifier.padding(horizontal = 24.dp).fillMaxWidth()
                        .clip(androidx.compose.foundation.shape.RoundedCornerShape(22.dp))
                        .background(Color(0xfff7edda)).border(1.dp, Color(0xffddbd83), androidx.compose.foundation.shape.RoundedCornerShape(22.dp))
                        .padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("♪  MEMORY ALBUM  ♪", color = Color(0xff9c6c2d), fontSize = 12.sp, letterSpacing = 1.sp)
                        coil3.compose.AsyncImage(
                            model = ArtworkRequest(card.albumArtUri), contentDescription = card.title,
                            modifier = Modifier.padding(top = 10.dp).size(176.dp)
                                .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp)),
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                        )
                        Text(card.title, Modifier.padding(top = 10.dp), color = Color(0xff263b35),
                            fontFamily = FontFamily.Serif, fontSize = 21.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(card.artist, color = Color(0xff65736a), fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically) {
                            Text("‹", Modifier.clickable { cardIndex = (cardIndex - 1 + songs.size) % songs.size }.padding(10.dp),
                                color = Color(0xff875c2e), fontSize = 28.sp)
                            Text("${cardIndex + 1} / ${songs.size} · ▶ 播放",
                                Modifier.clickable { if (foreground) session.play(card, songs) }.padding(10.dp),
                                color = Color(0xff875c2e), fontSize = 14.sp)
                            Text("›", Modifier.clickable { cardIndex = (cardIndex + 1) % songs.size }.padding(10.dp),
                                color = Color(0xff875c2e), fontSize = 28.sp)
                        }
                    }
                } else {
                    Column(Modifier.padding(28.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(20.dp))
                        .background(Color(0xfff7edda)).padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("记忆封面正在收集", color = Color(0xff263b35), fontFamily = FontFamily.Serif, fontSize = 21.sp)
                        Text("稍后再来，或先欣赏圣诞树", color = Color(0xff65736a), fontSize = 14.sp)
                    }
                }
            }
            this@columnContent.AnimatedVisibility(
                visible = mode == ChristmasMode.WISH,
                modifier = Modifier.fillMaxSize(),
                enter = fadeIn(tween(460)) + scaleIn(initialScale = .9f, animationSpec = tween(460)) +
                    slideInVertically(initialOffsetY = { it / 10 }, animationSpec = tween(460)),
                exit = fadeOut(tween(360)) + scaleOut(targetScale = .92f, animationSpec = tween(360)) +
                    slideOutVertically(targetOffsetY = { it / 12 }, animationSpec = tween(360)),
            ) {
                Box(Modifier.fillMaxSize().padding(12.dp)) {
                    WishMiniCard(wishes[(wishIndex + 1) % wishes.size], Modifier.align(Alignment.TopStart))
                    WishMiniCard(wishes[(wishIndex + 2) % wishes.size], Modifier.align(Alignment.TopEnd))
                    WishMiniCard(wishes[(wishIndex + wishes.size - 1) % wishes.size], Modifier.align(Alignment.BottomStart))
                    WishMiniCard(wishes[(wishIndex + 3) % wishes.size], Modifier.align(Alignment.BottomEnd))
                    Column(Modifier.align(Alignment.Center).padding(horizontal = 32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("A CHRISTMAS WISH", color = Color(0xffffcf79), fontSize = 12.sp, letterSpacing = 2.sp)
                        Text(wishes[wishIndex], Modifier.padding(top = 10.dp), color = cream, fontFamily = FontFamily.Serif,
                            fontSize = 25.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        Text("‹     ${wishIndex + 1} / ${wishes.size}     ›", Modifier.padding(top = 16.dp),
                            color = Color(0xffffcf79), fontSize = 14.sp)
                    }
                }
            }
        }
        val caption = when {
            playing && session.previewCards != null -> selected?.title.orEmpty()
            songs.isEmpty() -> "点封面挂件查看 · 点星星触发烟花"
            else -> "拖动旋转 · 双指张合切换 · 点封面看回忆 · 左右滑动翻阅"
        }
        Text(caption, Modifier.padding(horizontal = 20.dp), color = Color(0xffc5d9d6),
            maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 12.sp)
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
private fun WishMiniCard(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier.padding(horizontal = 10.dp, vertical = 8.dp)
        .clip(androidx.compose.foundation.shape.RoundedCornerShape(10.dp)).background(Color(0x55242627))
        .border(1.dp, Color(0x66e5c58a), androidx.compose.foundation.shape.RoundedCornerShape(10.dp))
        .padding(horizontal = 9.dp, vertical = 7.dp), color = Color(0xfff0d79f), fontSize = 10.sp,
        maxLines = 2, overflow = TextOverflow.Ellipsis)
}

@Composable
private fun TreeStage(
    modifier: Modifier,
    foreground: Boolean,
    scattered: Boolean,
    mode: ChristmasMode,
    songs: List<Song>,
    onCover: (Int) -> Unit,
    onPinch: (Boolean) -> Unit,
    onSwipe: (Int) -> Unit,
) {
    val context = LocalContext.current
    val motion = LocalSongMotion.current.spatialMotionEnabled
    val renderer = remember(motion) { TreeRenderer(motion) }
    LaunchedEffect(renderer) {
        renderer.art = withContext(Dispatchers.Default) { TreeArt() }
    }
    val spreading by rememberUpdatedState(scattered)
    val currentMode by rememberUpdatedState(mode)
    val currentPinch by rememberUpdatedState(onPinch)
    val currentSwipe by rememberUpdatedState(onSwipe)
    val currentCover by rememberUpdatedState(onCover)
    val frame = remember { mutableIntStateOf(0) }
    LaunchedEffect(renderer, songs) {
        renderer.photos.fill(null)
        songs.take(MAX_CARDS).forEachIndexed { index, song ->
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
        .pointerInput(renderer, songs, foreground) {
            val slop = viewConfiguration.touchSlop
            val minRadius = 25.dp.toPx()
            val swipeThreshold = maxOf(56.dp.toPx(), size.width * .12f)
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                val startedAt = down.uptimeMillis
                var previous = down.position
                var totalX = 0f
                var totalY = 0f
                var pinchStart = 0f
                var pinchHandled = false
                var wasPinching = false
                var cancelled = false
                while (true) {
                    val changes = awaitPointerEvent().changes
                    val pressed = changes.filter { it.pressed }
                    if (pressed.size >= 2) {
                        val first = pressed[0].position
                        val second = pressed[1].position
                        val distance = (first - second).getDistance()
                        if (!wasPinching) {
                            wasPinching = true
                            pinchStart = distance
                        } else if (!pinchHandled && pinchStart > 0f) {
                            val ratio = distance / pinchStart
                            if (ratio >= 1.14f) {
                                currentPinch(true)
                                pinchHandled = true
                            } else if (ratio <= .86f) {
                                currentPinch(false)
                                pinchHandled = true
                            }
                        }
                        changes.forEach { it.consume() }
                        continue
                    }
                    if (wasPinching) {
                        changes.forEach { it.consume() }
                        return@awaitEachGesture
                    }
                    val change = changes.firstOrNull { it.id == down.id } ?: return@awaitEachGesture
                    if (change.isConsumed && !change.pressed) cancelled = true
                    if (change.pressed) {
                        val delta = change.position - previous
                        totalX += delta.x
                        totalY += delta.y
                        val horizontalSwipe = currentMode in setOf(ChristmasMode.CARD, ChristmasMode.WISH) &&
                            abs(totalX) > slop && abs(totalX) > abs(totalY) * 1.3f
                        if (!horizontalSwipe) renderer.transform(delta.x, delta.y, 1f, size.width, size.height)
                        previous = change.position
                        change.consume()
                    } else {
                        val travel = (change.position - down.position).getDistance()
                        if (!cancelled && abs(totalX) >= swipeThreshold && abs(totalX) > abs(totalY) * 1.3f) {
                            currentSwipe(if (totalX < 0f) 1 else -1)
                        } else if (!cancelled && withinTapLimits(travel, slop, change.uptimeMillis - startedAt)) {
                            renderer.tap(change.position.x, change.position.y, minRadius)?.let(currentCover)
                        }
                        change.consume()
                        return@awaitEachGesture
                    }
                }
            }
        }) {
        frame.intValue
        renderer.draw(drawContext.canvas.nativeCanvas, size.width, size.height, songs.size.coerceAtMost(MAX_CARDS))
    }
}
