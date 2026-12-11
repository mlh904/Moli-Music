package com.songguomusic.app.ui.motion

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.ContentDrawScope

/** The page owns this clock; glass materials never apply it to their optical body. */
internal val LocalPagerForegroundAlpha = staticCompositionLocalOf<() -> Float> { { 1f } }

/** One synchronous draw tree receives the page fade once, including nested glass modifiers. */
internal class PagerForegroundDrawNesting {
    private var depth = 0

    fun draw(alpha: Float, draw: (Float) -> Unit) {
        val amount = if (alpha.isFinite()) alpha.coerceIn(0f, 1f) else 1f
        if (depth > 0 || amount >= 1f) {
            draw(1f)
            return
        }
        depth++
        try {
            draw(amount)
        } finally {
            depth--
        }
    }
}

// Draws run synchronously, but different rendering threads must not share the nesting depth.
private val foregroundDrawNesting = ThreadLocal.withInitial { PagerForegroundDrawNesting() }

/** Call after drawing a glass body's material. Only its business foreground enters the layer. */
internal fun ContentDrawScope.drawPagerForeground(alpha: () -> Float, paint: Paint) {
    checkNotNull(foregroundDrawNesting.get()).draw(alpha()) { amount ->
        when {
            amount >= 1f -> drawContent()
            amount > 0f -> {
                paint.alpha = amount
                val canvas = drawContext.canvas
                canvas.saveLayer(Rect(Offset.Zero, size), paint)
                try { drawContent() } finally { canvas.restore() }
            }
        }
    }
}

/** Use on bare headings/list foreground, outside any material that must keep its colour. */
internal fun Modifier.rootPagerForeground(): Modifier = composed {
    val alpha = LocalPagerForegroundAlpha.current
    drawWithCache {
        val paint = Paint()
        onDrawWithContent { drawPagerForeground(alpha, paint) }
    }
}
