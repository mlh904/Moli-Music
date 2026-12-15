package com.songguomusic.app.ui.components

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.songguomusic.app.R
import com.songguomusic.app.data.model.MusicSource
import com.songguomusic.app.data.model.Song

internal val LocalEmbySource = androidx.compose.runtime.compositionLocalOf { false }
internal val LocalServerMarks = androidx.compose.runtime.compositionLocalOf<Map<String, String>> { emptyMap() }
internal const val EMBY_MARK = "server:emby"
internal const val WEBDAV_MARK = "server:webdav"
internal const val NAVIDROME_MARK = "server:navidrome"

internal fun serverMark(protocol: String) = when (protocol) { "emby" -> EMBY_MARK; "webdav" -> WEBDAV_MARK; else -> NAVIDROME_MARK }

internal fun dockMark(selection: String?, protocols: Map<String, String>): String? {
    val id = com.songguomusic.app.data.prefs.browsingNavidromeId(selection) ?: return selection
    return protocols[id]?.let(::serverMark) ?: selection
}

@Composable
internal fun playlistMark(source: MusicSource, metadata: Map<String, String>?): String {
    if (source == MusicSource.NAVIDROME) {
        LocalServerMarks.current[metadata?.get("dataSourceId")]?.let { return serverMark(it) }
    }
    return musicSourceMarkSelection(source, metadata?.get("pluginId"))
}

internal fun playbackMark(song: Song): String = when (song.source) {
    MusicSource.NAVIDROME -> when { "webdavOwner" in song.platformData -> WEBDAV_MARK; "embyOwner" in song.platformData -> EMBY_MARK; else -> NAVIDROME_MARK }
    MusicSource.PLUGIN -> "plugin:${song.pluginId ?: song.platformData["pluginId"].orEmpty()}"
    else -> "builtin:${song.source.name}"
}

private fun builtinSource(selection: String?): MusicSource? {
    val name = selection?.takeIf { it.startsWith("builtin:") }?.substringAfter(':') ?: return null
    return MusicSource.entries.firstOrNull { it.name == name }
}

internal fun musicSourceMarkLabel(selection: String?, pluginLabel: String?): String? =
    if (selection == NAVIDROME_MARK) "Navidrome" else if (selection == EMBY_MARK) "Emby" else if (selection == WEBDAV_MARK) "WebDAV" else builtinSource(selection)?.displayName
        ?: selection?.takeIf { it.startsWith("plugin:") }?.let { pluginLabel ?: it.substringAfter(':') }

internal fun musicSourceMarkSelection(source: MusicSource, pluginId: String? = null): String =
    if (source == MusicSource.PLUGIN) "plugin:${pluginId.orEmpty()}" else "builtin:${source.name}"

internal fun transparentMusicSourceResource(selection: String?): Int? =
    if (selection == EMBY_MARK) R.drawable.emby_music_source_mark else if (selection == WEBDAV_MARK) R.drawable.webdav_music_source_mark
    else if (selection == NAVIDROME_MARK) R.drawable.navidrome_music_source_mark
    else when (builtinSource(selection) ?: MusicSource.NETEASE.takeIf { selection == "plugin:netease" }) {
        MusicSource.NETEASE -> R.drawable.netease_cloud_music_logo
        MusicSource.KUGOU -> R.drawable.kugou_music_mark
        MusicSource.QQ -> R.drawable.qq_music_mark
        MusicSource.QISHUI -> R.drawable.qishui_music_mark
        MusicSource.SPOTIFY -> R.drawable.spotify_music_logo
        MusicSource.NAVIDROME -> R.drawable.navidrome_music_source_mark
        MusicSource.LOCAL -> R.drawable.local_music_source_mark
        MusicSource.PLUGIN, null -> null
    }

@Composable
internal fun MusicSourceMark(
    selection: String?,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    tint: Color = SoftLiquidPearlWhite,
    transparentBackground: Boolean = false,
) {
    val emby = selection == EMBY_MARK || (selection == "builtin:NAVIDROME" && LocalEmbySource.current)
    val platform = builtinSource(selection)
        ?: MusicSource.NETEASE.takeIf { selection == "plugin:netease" }
    val mark = if (transparentBackground) transparentMusicSourceResource(selection)
    else null
    when {
        selection == WEBDAV_MARK -> MusicSourceResourceImage(R.drawable.webdav_music_source_mark, contentDescription, modifier, tint)
        emby -> MusicSourceResourceImage(R.drawable.emby_music_source_mark,
            contentDescription?.replace("Navidrome", "Emby"), modifier, tint)
        selection == NAVIDROME_MARK || mark == R.drawable.navidrome_music_source_mark ->
            MusicSourceResourceImage(R.drawable.navidrome_music_source_mark, contentDescription, modifier, tint, vectorTint = tint)
        mark != null -> MusicSourceResourceImage(mark, contentDescription, modifier, tint)
        platform != null -> PlatformLogo(platform, modifier, contentDescription)
        selection?.startsWith("plugin:") == true ->
            SoftLiquidIcon(SoftLiquidGlyph.LIBRARY, tint, contentDescription, modifier)
        else -> SoftLiquidIcon(SoftLiquidGlyph.USER, tint, contentDescription, modifier)
    }
}

@Composable
internal fun CatalogCollectionSourceMark(
    source: MusicSource,
    modifier: Modifier = Modifier,
    selection: String = musicSourceMarkSelection(source),
    label: String = source.displayName,
) {
    // Keep one common slot while compensating for the marks' different internal padding.
    val markSize = if (source == MusicSource.QQ) 18.dp else 16.dp
    val markOffset = if (source == MusicSource.KUGOU) (-1.3).dp else 0.dp
    Box(modifier.size(21.dp), contentAlignment = Alignment.Center) {
        MusicSourceMark(
            selection = selection,
            modifier = Modifier.absoluteOffset(x = markOffset).size(markSize),
            contentDescription = "${label}来源",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            transparentBackground = true,
        )
    }
}

@Composable
internal fun MusicSourceAccountMark(
    selection: String?,
    avatarUrl: String?,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    tint: Color = SoftLiquidPearlWhite,
    testTagPrefix: String = "source_account",
    fillsDock: Boolean = false,
) {
    val avatar = remember(avatarUrl) { avatarUrl?.takeIf(String::isNotBlank)?.let(Uri::parse) }
    val local = selection == "builtin:LOCAL"
    var avatarLoaded by remember(selection, avatar) { mutableStateOf(false) }
    Box(
        modifier.then(if (fillsDock) Modifier.fillMaxSize() else Modifier.size(44.dp)).then(
            if (contentDescription == null) Modifier
            else Modifier.semantics { this.contentDescription = contentDescription },
        ),
        contentAlignment = Alignment.Center,
    ) {
        val avatarSize = if (fillsDock) Modifier.fillMaxSize().padding(3.dp)
            else Modifier.align(Alignment.TopStart).size(39.dp)
        if (local) {
            // On API 26+ this is adaptive-icon XML, not vector XML. Use Android's
            // drawable decoder and retain the launcher's M artwork, with a safe fallback.
            MusicSourceResourceImage(R.mipmap.ic_launcher, contentDescription = null,
                modifier = avatarSize.clip(CircleShape).testTag("${testTagPrefix}_avatar"),
                fallbackTint = tint, allowAdaptiveIcon = true)
        } else if (avatar != null) key(selection, avatar) {
            ArtworkImage(
                avatar,
                avatarSize.clip(CircleShape)
                    .graphicsLayer { alpha = if (avatarLoaded) 1f else 0f }
                    .then(if (avatarLoaded) Modifier.testTag("${testTagPrefix}_avatar") else Modifier),
                cornerRadius = 20.dp,
                onLoadSuccess = { avatarLoaded = true },
            )
        }
        if (local || avatarLoaded) {
            val badgeSize = if (fillsDock) Modifier.padding(end = 7.dp, bottom = 7.dp).size(15.dp)
                else Modifier.size(19.dp)
            MusicSourceMark(
                selection, Modifier.align(Alignment.BottomEnd).then(badgeSize)
                    .testTag("${testTagPrefix}_badge"),
                tint = tint, transparentBackground = true,
            )
        } else {
            MusicSourceMark(selection, Modifier.size(34.dp), tint = tint, transparentBackground = true)
        }
    }
}

@Composable
internal fun PlaybackMusicSourceMark(song: Song, modifier: Modifier = Modifier) {
    val actualProvider = song.platformData["pluginActualSource"]?.takeIf(String::isNotBlank)
        ?.takeIf { song.source == MusicSource.PLUGIN }
    when {
        actualProvider.equals("YouTube Music", ignoreCase = true) -> MusicSourceResourceImage(
            R.drawable.youtube_music_source_mark, actualProvider, modifier,
        )
        actualProvider != null -> {
            val platform = MusicSource.entries.firstOrNull { it.displayName.equals(actualProvider, ignoreCase = true) }
            val selection = platform?.let { "builtin:${it.name}" } ?: "plugin:actual-audio-provider"
            MusicSourceMark(selection, modifier, actualProvider, transparentBackground = true)
        }
        else -> {
            val selection = playbackMark(song)
            MusicSourceMark(selection, modifier, song.sourceDisplayName, transparentBackground = true)
        }
    }
}
