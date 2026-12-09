package com.songguomusic.app.ui.screens.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.songguomusic.app.data.model.MusicSource
import com.songguomusic.app.data.sources.NavidromeRecommendation
import com.songguomusic.app.ui.screens.home.RecommendationStrip
import com.songguomusic.app.ui.screens.home.RecommendationVisual
import com.songguomusic.app.ui.components.SongRow
import com.songguomusic.app.ui.components.settingsDetailSurface
import com.songguomusic.app.ui.theme.SongOutlinedTextField as OutlinedTextField
import com.songguomusic.app.ui.theme.SongText as Text
import com.songguomusic.app.update.UpdateActionButton

@Composable
internal fun NavidromeBrowserSection(
    viewModel: NavidromeBrowserViewModel,
    containerColor: Color, borderColor: Color, interactive: Boolean, onBack: () -> Unit,
    embedded: Boolean = false,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val likedKeys by viewModel.likedKeys.collectAsStateWithLifecycle()
    val page = state.page
    val keyboard = LocalSoftwareKeyboardController.current
    val submitSearch = { keyboard?.hide(); viewModel.search() }
    val listState = rememberLazyListState()
    LaunchedEffect(state.sourceId, state.folderId, page) { listState.scrollToItem(0) }
    Column(Modifier.fillMaxWidth().then(if (embedded) Modifier.fillMaxHeight() else Modifier).settingsDetailSurface(RoundedCornerShape(22.dp)).padding(18.dp)
        .testTag("navidrome_browser"), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(state.sourceName, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            UpdateActionButton("艺人", { viewModel.show(NavidromePage.Artists, remember = false) }, enabled = interactive,
                modifier = Modifier.weight(1f), containerColor = containerColor, borderColor = borderColor,
                contentColor = MaterialTheme.colorScheme.onSurface)
            UpdateActionButton("专辑", { viewModel.show(NavidromePage.Albums, remember = false) }, enabled = interactive,
                modifier = Modifier.weight(1f), containerColor = containerColor, borderColor = borderColor,
                contentColor = MaterialTheme.colorScheme.onSurface)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            UpdateActionButton("歌单", { viewModel.show(NavidromePage.Playlists) }, enabled = interactive,
                modifier = Modifier.weight(1f), containerColor = containerColor, borderColor = borderColor,
                contentColor = MaterialTheme.colorScheme.onSurface)
            UpdateActionButton("收藏", { viewModel.show(NavidromePage.Favorites) }, enabled = interactive,
                modifier = Modifier.weight(1f), containerColor = containerColor, borderColor = borderColor,
                contentColor = MaterialTheme.colorScheme.onSurface)
        }
        OutlinedTextField(state.query, viewModel::query, modifier = Modifier.fillMaxWidth(),
            label = { Text("搜索艺人 / 专辑 / 歌曲") }, singleLine = true, enabled = interactive,
            shape = RoundedCornerShape(18.dp), textStyle = MaterialTheme.typography.bodyLarge,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { submitSearch() }),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = .55f),
                unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = .24f),
                cursorColor = MaterialTheme.colorScheme.onSurface))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            UpdateActionButton("搜索", submitSearch, enabled = interactive && state.query.isNotBlank(),
                modifier = Modifier.weight(1f), containerColor = containerColor, borderColor = borderColor,
                contentColor = MaterialTheme.colorScheme.onSurface)
            UpdateActionButton("返回", onBack, enabled = interactive, modifier = Modifier.weight(1f),
                containerColor = containerColor, borderColor = borderColor, contentColor = MaterialTheme.colorScheme.onSurface)
        }
        Text(when (page) {
            NavidromePage.Playlists -> "歌单"
            NavidromePage.Favorites -> "收藏"
            is NavidromePage.Playlist -> page.title
            NavidromePage.Home -> "Navidrome 推荐"
            is NavidromePage.Recommendation -> "${page.kind.title} · Navidrome"
            NavidromePage.Artists -> "艺人"
            NavidromePage.Albums -> "专辑"
            is NavidromePage.Artist -> page.title
            is NavidromePage.Album -> page.title
            is NavidromePage.Search -> "搜索：${page.query}"
        }, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        state.error?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            UpdateActionButton("重试", viewModel::retry, enabled = interactive && !state.loading,
                containerColor = containerColor, borderColor = borderColor, contentColor = MaterialTheme.colorScheme.onSurface)
        }
        state.addTarget?.let { song ->
            Text("加入歌单：${song.title}", style = MaterialTheme.typography.bodyMedium)
            UpdateActionButton("取消", viewModel::dismissAdd, enabled = !state.adding,
                containerColor = containerColor, borderColor = borderColor, contentColor = MaterialTheme.colorScheme.onSurface)
        }
        // Fixed scroll viewport avoids unbounded nested lazy measurement in settings' scrolling detail.
        LazyColumn(Modifier.fillMaxWidth().then(if (embedded) Modifier.weight(1f) else Modifier.height(420.dp)).testTag("navidrome_library_list"), state = listState) {
            if (state.addTarget != null) {
                items(state.addChoices, key = { "add-playlist:${it.id}" }) { playlist ->
                    NavidromeEntryRow("加入《${playlist.name}》", "服务器将检查写入权限", null, interactive && !state.adding) {
                        viewModel.add(playlist)
                    }
                }
            }
            if (page == NavidromePage.Playlists) {
                items(state.playlists, key = { "playlist:${it.id}" }) { playlist ->
                    NavidromeEntryRow(playlist.name, "${playlist.count} 首", null, interactive) {
                        viewModel.show(NavidromePage.Playlist(playlist.id, playlist.name))
                    }
                }
            }
            if (page == NavidromePage.Home) {
                items(NavidromeRecommendation.entries, key = { "recommendation:${it.name}" }) { kind ->
                    val songs = state.recommendations[kind].orEmpty()
                    RecommendationStrip(RecommendationVisual(null,
                        MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer,
                        "Navidrome · ${state.sourceName}",
                        state.recommendationErrors[kind] ?: if (kind !in state.recommendations) "正在加载…" else "${songs.size} 首",
                        songs = songs, title = "${kind.title} · Navidrome", source = MusicSource.NAVIDROME,
                        returnKey = "navidrome:${state.sourceId}:${kind.name}"),
                        clickEnabled = interactive && !state.loading,
                        onClick = { viewModel.show(NavidromePage.Recommendation(kind)) },
                        modifier = Modifier.padding(bottom = 12.dp))
                }
            }
            if (page == NavidromePage.Artists && state.folders.isNotEmpty()) {
                item("folders-title") { Text("音乐文件夹", style = MaterialTheme.typography.bodySmall) }
                item("all-folders") {
                    NavidromeEntryRow(if (state.folderId == null) "全部音乐库 · 已选择" else "全部音乐库", "", null, interactive) {
                        viewModel.selectFolder(null)
                    }
                }
                items(state.folders, key = { "folder:${it.id}" }) { folder ->
                    NavidromeEntryRow(folder.name + if (state.folderId == folder.id) " · 已选择" else "", "", null, interactive) {
                        viewModel.selectFolder(folder.id)
                    }
                }
            }
            items(state.artists, key = { "artist:${it.id}" }) { artist ->
                NavidromeEntryRow(artist.name, "艺人", artist.coverUrl, interactive) {
                    viewModel.show(NavidromePage.Artist(artist.id, artist.name))
                }
            }
            items(state.albums, key = { "album:${it.id}" }) { album ->
                NavidromeEntryRow(album.name, album.artist, album.coverUrl, interactive) {
                    viewModel.show(NavidromePage.Album(album.id, album.name))
                }
            }
            itemsIndexed(state.songs, key = { _, song -> "song:${song.stableKey}" }) { index, song ->
                // Reuse song actions; server mutations go through the source-scoped adapter.
                Row {
                    AsyncImage(song.remoteArtworkUrl, null, Modifier.padding(vertical = 8.dp).size(44.dp)
                        .clip(RoundedCornerShape(8.dp)), contentScale = ContentScale.Crop)
                    SongRow(song, index + 1, isFavorite = song.stableKey in likedKeys, showFavorite = true, showMenu = true,
                        selectionMode = !interactive, onPlay = { viewModel.play(index) }, onToggleFavorite = { viewModel.toggleFavorite(song) }, onAddToPlaylist = { viewModel.choosePlaylist(song) })
                }
            }
            if (state.loading) item("loading") { Text("正在加载…", style = MaterialTheme.typography.bodyMedium) }
            if (page != NavidromePage.Home && !state.loading && state.error == null && state.artists.isEmpty() && state.albums.isEmpty() && state.songs.isEmpty() &&
                (page != NavidromePage.Playlists || state.playlists.isEmpty())) {
                item("empty") { Text("暂无内容", style = MaterialTheme.typography.bodyMedium) }
            }
            if (state.hasMore) item("more") {
                UpdateActionButton("加载更多", viewModel::more, enabled = interactive && !state.loading,
                    modifier = Modifier.fillMaxWidth(), containerColor = containerColor,
                    borderColor = borderColor, contentColor = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
private fun NavidromeEntryRow(title: String, subtitle: String, coverUrl: String?, enabled: Boolean, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(enabled = enabled, onClick = onClick).padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        if (coverUrl != null) AsyncImage(coverUrl, null, Modifier.size(48.dp).clip(RoundedCornerShape(8.dp)), contentScale = ContentScale.Crop)
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (subtitle.isNotBlank()) Text(subtitle, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
