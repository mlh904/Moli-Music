package com.songguomusic.app.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize

internal val LocalSharedFrostedBackdrop = staticCompositionLocalOf<SharedFrostedBackdrop?> { null }

/** One filtered background RenderNode shared by this scene's cards at half raster scale. */
internal class SharedFrostedBackdrop(
    val source: CoverBackdrop,
    val layer: GraphicsLayer,
    private val radius: Float,
) {
    private var recordedPlan: FrostedBufferPlan? = null

    fun prepare(scope: DrawScope): FrostedBufferPlan? {
        if (source.layer.isReleased || layer.isReleased) return null
        val plan = sharedFrostedBufferPlan(source.layer.size.width.toFloat(), source.layer.size.height.toFloat(), radius)
            ?: return null
        if (recordedPlan != plan || layer.size != IntSize(plan.width, plan.height)) {
            layer.renderEffect = BackdropBlurEffects.effect(radius * SharedFrostedRasterScale)
            with(scope) {
                layer.record(size = IntSize(plan.width, plan.height)) {
                    translate(plan.inset.toFloat(), plan.inset.toFloat()) {
                        scale(SharedFrostedRasterScale, SharedFrostedRasterScale, Offset.Zero) { drawLayer(source.layer) }
                    }
                }
            }
            recordedPlan = plan
        }
        return plan
    }
}

@Composable
internal fun rememberSharedFrostedBackdrop(source: CoverBackdrop): SharedFrostedBackdrop? {
    if (android.os.Build.VERSION.SDK_INT < 31 ||
        LocalLiquidGlassMaterialMode.current != PlayerMenuMaterialMode.BASIC || !source.backgroundOnly) return null
    val layer = rememberGraphicsLayer()
    val radius = FrostedGlassOptics.BlurDp * LocalDensity.current.density
    return remember(source, layer, radius) { SharedFrostedBackdrop(source, layer, radius) }
}
