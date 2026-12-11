package com.songguomusic.app.ui.components

import android.os.Build
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import com.kyant.backdrop.Backdrop
import com.songguomusic.app.ui.motion.LocalPagerForegroundAlpha
import com.songguomusic.app.ui.motion.drawPagerForeground

/**
 * 毛玻璃（BASIC 材质）的光学参数。
 *
 * 与玻璃模式相比只保留"把底下背景模糊后透出来"这一层：模糊更强、更磨砂，
 * 不做折射、不做边缘透镜、不做 GPU 历史分析，也不挂任何帧监听。
 */
internal object FrostedGlassOptics {
    /** 模糊半径（dp）。比玻璃模式的 7.33dp 更强，读起来是磨砂而不是透明。 */
    const val BlurDp = 20f

    /** 半透明底色：只压一点对比度，绝不盖成不透明黑。 */
    // 唯一从 15eb4c7 抄下的第八轮白度：#E0E4E8 @ 0.26；不使用默认白底。
    const val LightTintAlpha = .26f
    const val DarkTintAlpha = .32f
    const val RimAlpha = .22f

    /** 磨砂颗粒：一张 64×64 的白噪点贴图平铺，整块表面只多一次 drawRect。 */
    private const val GrainSize = 64
    const val GrainAlpha = .045f
    internal val grain: ShaderBrush by lazy {
        val pixels = IntArray(GrainSize * GrainSize)
        // 固定种子，每次启动颗粒一致；透明度很低，只负责打散平滑的模糊色块。
        val random = kotlin.random.Random(0)
        for (index in pixels.indices) {
            pixels[index] = if (random.nextFloat() < .5f) android.graphics.Color.argb(255, 255, 255, 255)
                else android.graphics.Color.argb(0, 255, 255, 255)
        }
        val bitmap = android.graphics.Bitmap.createBitmap(
            pixels, GrainSize, GrainSize, android.graphics.Bitmap.Config.ARGB_8888)
        ShaderBrush(ImageShader(bitmap.asImageBitmap(), TileMode.Repeated, TileMode.Repeated))
    }
}

/**
 * 真正的毛玻璃：把卡片/播放栏底下的背景按当前映射取样、模糊后透出来。
 *
 * 省电做法：
 * - 只有一张 [androidx.compose.ui.graphics.layer.GraphicsLayer]，内容是"背景源的显示列表 + 模糊滤镜"；
 *   几何不变时这张层不重录。
 * - 只有位置/尺寸/映射真的变了才重新录制，没有每帧监听、没有 AGSL 折射着色器、没有像素回读。
 * - 没有可取样背景或系统不支持模糊时退回半透明底色 + 细边，仍然不是不透明黑。
 */
internal fun Modifier.frostedGlass(
    shape: Shape,
    backdrop: CoverBackdrop? = null,
    darkInk: Boolean? = null,
    retainPageMapping: Boolean = true,
): Modifier = composed {
    val source = backdrop ?: LocalGlassBackgroundBackdrop.current ?: LocalCoverBackdrop.current
    // A surface with fixed white foreground can retain dark glass independently
    // of the theme. Unspecified callers keep their existing theme appearance.
    val surfaceDarkInk = darkInk ?: LocalGlassDarkInk.current
    if (source == null || Build.VERSION.SDK_INT < 31 ||
        com.songguomusic.app.diagnostics.RenderAblation.omits(
            com.songguomusic.app.diagnostics.RenderAblation.Factor.BLUR)) {
        return@composed Modifier.frostedTintOnly(shape, surfaceDarkInk)
    }
    val density = LocalDensity.current.density
    val mappingCache = remember { MenuBackdropMappingCache() }
    val retainedMapping = remember { RetainedGlassMapping() }
    val visualWorkAllowed = com.songguomusic.app.ui.motion.LocalPagerVisualWorkAllowed.current
    val foregroundAlpha = LocalPagerForegroundAlpha.current
    val geometry = remember { GlassGeometryObservation() }
    val blurRadiusPx = FrostedGlassOptics.BlurDp * density
    val shared = LocalSharedFrostedBackdrop.current?.takeIf { it.source === source }
    val reveal = LocalGlassReveal.current
    val transformObserver = LocalGlassTransformObserver.current
    Modifier.observeGlassGeometry(geometry).clip(shape).drawWithCache {
        val plan = frostedBufferPlan(size.width, size.height, blurRadiusPx)
        val inset = plan?.inset ?: 0
        val buffer = plan?.let { IntSize(it.width, it.height) }
        val outline = shape.createOutline(size, layoutDirection, this)
        // Most scrolling cards share the scene blur. Allocate a local RenderNode only
        // for the scale/shear fallback, and let drawWithCache release it with its cache.
        var localLayer: GraphicsLayer? = null
        val commands = DemoGlassCommands()
        val foregroundPaint = Paint()
        onDrawWithContent {
            val mapping = if (buffer != null && !source.layer.isReleased) retainedMapping.resolve(
                source.layer, source.layer.size, IntSize(size.width.toInt(), size.height.toInt()),
                visualWorkAllowed(), padding = inset, preferRetained = retainPageMapping,
            ) {
                // Read live geometry only when recording is allowed, or when this lens has no
                // prepared map yet. Paused page glass keeps its material through placement gaps.
                reveal?.invoke()
                transformObserver?.invoke()
                if (source.contentSignal > 0L && source.geometrySignal != null && geometry.basis != null)
                    mappingCache.read(source.coordinates, geometry.coordinates, inset.toFloat())
                else null
            } else null
            val sharedPlan = if (mapping != null &&
                canShareFrostedBlur(mapping.xx, mapping.xy, mapping.yx, mapping.yy)) shared?.prepare(this) else null
            if (mapping != null && sharedPlan != null && shared != null) {
                if (commands.forget()) {
                    localLayer?.apply {
                        renderEffect = null
                        record(size = IntSize(1, 1)) { }
                    }
                }
                // The filter belongs to the scene. Scrolling a card now changes only
                // its sample translation, without recording/filtering another texture.
                withTransform({
                    translate(-inset.toFloat(), -inset.toFloat())
                    transform(mapping.cachedMatrix())
                    scale(1f / SharedFrostedRasterScale, 1f / SharedFrostedRasterScale, Offset.Zero)
                    translate(-sharedPlan.inset.toFloat(), -sharedPlan.inset.toFloat())
                }) { drawLayer(shared.layer) }
            } else if (mapping != null && buffer != null) {
                val layer = localLayer ?: obtainGraphicsLayer().also { localLayer = it }
                val localEffect = BackdropBlurEffects.effect(blurRadiusPx)
                if (layer.renderEffect !== localEffect) layer.renderEffect = localEffect
                val sourceLayer = source.layer
                val sourceBackdrop: Backdrop = source
                // 缓存的父节点可能还在、只有子节点的显示列表被丢弃；空裁剪重放一次即可补回来。
                clipRect(0f, 0f, 0f, 0f) {
                    with(sourceBackdrop) { drawBackdrop(density = this@clipRect, coordinates = null, layerBlock = null) }
                }
                if (layer.size != buffer ||
                    commands.needsRecording(sourceLayer, buffer, inset, mapping, Color.Transparent)) {
                    layer.record(size = buffer) {
                        withTransform({ transform(mapping.cachedMatrix()) }) {
                            with(sourceBackdrop) {
                                drawBackdrop(density = this@withTransform, coordinates = null, layerBlock = null)
                            }
                        }
                    }
                    commands.recorded(sourceLayer, buffer, inset, mapping, Color.Transparent)
                }
                withTransform({ translate(-inset.toFloat(), -inset.toFloat()) }) { drawLayer(layer) }
            } else {
                // 背景还没就绪：只放一层半透明底色，绝不画成不透明黑。
                // Clear dependencies with a legal tiny target, including oversized,
                // zero and invalid transitional geometry.
                if (commands.forget()) {
                    localLayer?.apply {
                        renderEffect = null
                        record(size = IntSize(1, 1)) { }
                    }
                }
            }
            drawOutline(outline, frostedTint(surfaceDarkInk))
            drawRect(FrostedGlassOptics.grain, alpha = FrostedGlassOptics.GrainAlpha)
            drawOutline(outline, Color.White.copy(alpha = FrostedGlassOptics.RimAlpha), style = Stroke(1f))
            drawPagerForeground(foregroundAlpha, foregroundPaint)
        }
    }
}

/** 没有可取样背景、或系统不支持模糊时的毛玻璃：半透明底色 + 细边。 */
internal fun Modifier.frostedTintOnly(shape: Shape, darkInk: Boolean): Modifier = composed {
    val foregroundAlpha = LocalPagerForegroundAlpha.current
    clip(shape).drawWithCache {
        val outline = shape.createOutline(size, layoutDirection, this)
        val foregroundPaint = Paint()
        onDrawWithContent {
            drawOutline(outline, frostedTint(darkInk))
            drawRect(FrostedGlassOptics.grain, alpha = FrostedGlassOptics.GrainAlpha)
            drawOutline(outline, Color.White.copy(alpha = FrostedGlassOptics.RimAlpha), style = Stroke(1f))
            drawPagerForeground(foregroundAlpha, foregroundPaint)
        }
    }
}

internal fun frostedTint(darkInk: Boolean): Color =
    if (darkInk) Color(0xFFE0E4E8).copy(alpha = FrostedGlassOptics.LightTintAlpha)
    else Color(0xFF303640).copy(alpha = FrostedGlassOptics.DarkTintAlpha)
