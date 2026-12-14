package com.songguomusic.app.ui.components

import android.content.res.Resources
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.util.TypedValue
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import com.songguomusic.app.R
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import org.xmlpull.v1.XmlPullParser
import java.util.WeakHashMap

internal sealed interface MusicSourceArtwork {
    data class Vector(val image: ImageVector) : MusicSourceArtwork
    data class Raster(val image: ImageBitmap) : MusicSourceArtwork
}

private data class MusicSourceArtworkKey(val resourceId: Int, val adaptive: Boolean, val configuration: Configuration)

internal data class MusicSourceArtworkPrewarm(
    @DrawableRes val resourceId: Int,
    val allowAdaptiveIcon: Boolean = false,
)

/** The complete synchronous-resource set used by source marks, LOCAL artwork and playback badges. */
internal fun musicSourceArtworkPrewarmPlan(): List<MusicSourceArtworkPrewarm> = listOf(
    MusicSourceArtworkPrewarm(R.drawable.netease_cloud_music_logo),
    MusicSourceArtworkPrewarm(R.drawable.kugou_music_mark),
    MusicSourceArtworkPrewarm(R.drawable.qq_music_mark),
    MusicSourceArtworkPrewarm(R.drawable.qishui_music_mark),
    MusicSourceArtworkPrewarm(R.drawable.spotify_music_logo),
    MusicSourceArtworkPrewarm(R.drawable.navidrome_music_source_mark),
    MusicSourceArtworkPrewarm(R.drawable.emby_music_source_mark),
    MusicSourceArtworkPrewarm(R.drawable.local_music_source_mark),
    MusicSourceArtworkPrewarm(R.drawable.local_music_source_logo),
    MusicSourceArtworkPrewarm(R.drawable.youtube_music_source_mark),
    MusicSourceArtworkPrewarm(R.mipmap.ic_launcher, allowAdaptiveIcon = true),
).distinctBy { it.resourceId to it.allowAdaptiveIcon }

/** Remounts reuse completed icons without retaining an Activity or its resource theme. */
private object MusicSourceArtworkCache {
    private val resources = WeakHashMap<Resources, WeakHashMap<Resources.Theme,
        LinkedHashMap<MusicSourceArtworkKey, MusicSourceArtwork>>>()

    fun load(resource: Resources, theme: Resources.Theme, key: MusicSourceArtworkKey): MusicSourceArtwork? {
        synchronized(this) { cacheFor(resource, theme)[key] }?.let { return it }
        // Decode outside the monitor: a background prewarm must not make an early drawer tap wait
        // behind unrelated XML parsing or adaptive-icon rasterization. The synchronous fallback
        // remains in place, so no destination ever swaps from a placeholder.
        val artwork = loadMusicSourceArtwork(resource, theme, key.resourceId, key.adaptive) ?: return null
        return synchronized(this) {
            val cache = cacheFor(resource, theme)
            val cached = cache.getOrPut(key) { artwork }
            while (cache.size > 32) cache.remove(cache.keys.first())
            cached
        }
    }

    private fun cacheFor(resource: Resources, theme: Resources.Theme) =
        resources.getOrPut(resource) { WeakHashMap() }.getOrPut(theme) {
            LinkedHashMap(32, .75f, true)
        }
}

/** Bounded, cancellation-aware warmup; the visible image path still performs its safe sync fallback. */
internal suspend fun prepareMusicSourceArtwork(
    resources: Resources,
    theme: Resources.Theme,
    configuration: Configuration,
) {
    val keyConfiguration = Configuration(configuration)
    for (entry in musicSourceArtworkPrewarmPlan()) {
        currentCoroutineContext().ensureActive()
        MusicSourceArtworkCache.load(resources, theme,
            MusicSourceArtworkKey(entry.resourceId, entry.allowAdaptiveIcon, keyConfiguration))
    }
}

/** Invalid IDs, unsupported drawable XML and decoding failures all select the resource-free fallback. */
internal fun <T> loadMusicSourceArtworkOrNull(resourceId: Int, load: (Int) -> T?): T? {
    if (resourceId <= 0) return null
    return try {
        load(resourceId)
    } catch (_: Exception) {
        null
    }
}

internal fun isMusicSourceVectorRoot(root: String?): Boolean = root == "vector"

internal fun loadMusicSourceArtwork(
    resources: Resources,
    theme: Resources.Theme,
    resourceId: Int,
    allowAdaptiveIcon: Boolean = false,
): MusicSourceArtwork? = loadMusicSourceArtworkOrNull(resourceId) { id ->
    val value = TypedValue()
    resources.getValue(id, value, true)
    if (value.string?.endsWith(".xml") == true) {
        val root = resources.getXml(id).use { parser ->
            var event = parser.eventType
            while (event != XmlPullParser.START_TAG && event != XmlPullParser.END_DOCUMENT) {
                event = parser.next()
            }
            parser.name
        }
        when {
            isMusicSourceVectorRoot(root) ->
                MusicSourceArtwork.Vector(ImageVector.vectorResource(theme, resources, id))
            // The launcher resolves to <adaptive-icon> on API 26+, which painterResource
            // cannot read. Android's drawable loader understands its background/foreground.
            allowAdaptiveIcon && root == "adaptive-icon" -> {
                val drawable = resources.getDrawable(id, theme)
                val width = drawable.intrinsicWidth.takeIf { it > 0 } ?: return@loadMusicSourceArtworkOrNull null
                val height = drawable.intrinsicHeight.takeIf { it > 0 } ?: return@loadMusicSourceArtworkOrNull null
                val scale = minOf(1f, 512f / maxOf(width, height))
                val bitmap = Bitmap.createBitmap(
                    (width * scale).toInt().coerceAtLeast(1),
                    (height * scale).toInt().coerceAtLeast(1),
                    Bitmap.Config.ARGB_8888,
                )
                drawable.setBounds(0, 0, bitmap.width, bitmap.height)
                drawable.draw(AndroidCanvas(bitmap))
                MusicSourceArtwork.Raster(bitmap.asImageBitmap())
            }
            else -> null
        }
    } else {
        MusicSourceArtwork.Raster(ImageBitmap.imageResource(resources, id))
    }
}

@Composable
internal fun MusicSourceResourceImage(
    resourceId: Int,
    contentDescription: String?,
    modifier: Modifier,
    fallbackTint: Color = SoftLiquidPearlWhite,
    allowAdaptiveIcon: Boolean = false,
    vectorTint: Color? = null,
) {
    val resources = LocalResources.current
    val theme = LocalContext.current.theme
    val configuration = LocalConfiguration.current
    val artwork = remember(resources, theme, configuration, resourceId, allowAdaptiveIcon) {
        MusicSourceArtworkCache.load(resources, theme,
            MusicSourceArtworkKey(resourceId, allowAdaptiveIcon, Configuration(configuration)))
    }
    when (artwork) {
        is MusicSourceArtwork.Vector -> Image(rememberVectorPainter(artwork.image), contentDescription, modifier,
            colorFilter = vectorTint?.let { androidx.compose.ui.graphics.ColorFilter.tint(it) })
        is MusicSourceArtwork.Raster -> Image(
            remember(artwork.image) { BitmapPainter(artwork.image) }, contentDescription, modifier,
        )
        null -> GenericMusicSourceIcon(modifier, contentDescription, fallbackTint)
    }
}

/** No resource lookups here: even a missing/broken fallback drawable must not crash the drawer. */
@Composable
private fun GenericMusicSourceIcon(modifier: Modifier, description: String?, tint: Color) {
    Canvas(modifier.then(if (description == null) Modifier else Modifier.semantics {
        contentDescription = description
        role = Role.Image
    })) {
        val unit = minOf(size.width, size.height) / 24f
        val origin = Offset((size.width - unit * 24) / 2, (size.height - unit * 24) / 2)
        fun point(x: Float, y: Float) = origin + Offset(x * unit, y * unit)
        drawLine(tint, point(10f, 17f), point(10f, 6f), strokeWidth = 2f * unit)
        drawLine(tint, point(10f, 6f), point(19f, 4f), strokeWidth = 2f * unit)
        drawLine(tint, point(19f, 4f), point(19f, 15f), strokeWidth = 2f * unit)
        drawOval(tint, point(4f, 15f), Size(6f * unit, 4f * unit))
        drawOval(tint, point(13f, 13f), Size(6f * unit, 4f * unit))
    }
}
