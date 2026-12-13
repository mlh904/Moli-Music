package com.songguomusic.app.ui.screens.home

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp

@Composable
internal fun ChristmasEntryCard(enabled: Boolean, onClick: () -> Unit) {
    HomeEntryCard(
        title = "Christmas",
        tag = "home_christmas_entry",
        enabled = enabled,
        onClick = onClick,
        modifier = Modifier.cacheHomeCardRaster(),
    ) {
        Box(Modifier.matchParentSize().drawWithCache {
            val center = Offset(size.width * .77f, size.height * .5f)
            val unit = minOf(1.dp.toPx(), size.width / 200f)
            fun point(x: Float, y: Float) = center + Offset(x * unit, y * unit)

            val halo = Brush.radialGradient(
                listOf(Color(0x3867E5BC), Color.Transparent), center, 64f * unit,
            )
            val pine = Path().apply {
                moveTo(center.x, point(0f, -14f).y)
                for (side in listOf(1f, -1f)) {
                    val branch = listOf(
                        point(9f * side, -2f), point(5f * side, -2f),
                        point(14f * side, 9f), point(9f * side, 9f),
                        point(19f * side, 21f),
                    )
                    for (tip in if (side > 0) branch else branch.asReversed()) lineTo(tip.x, tip.y)
                }
                close()
            }
            val frost = Brush.linearGradient(
                listOf(Color(0xFFF3FFF8), Color(0xCBADF5D4), Color(0x7760D7B0)),
                point(-8f, -12f), point(9f, 22f),
            )
            val gold = Color(0xFFFFE4A3)
            val star = Path().apply {
                val top = point(0f, -19f)
                moveTo(top.x, top.y - 6f * unit)
                quadraticTo(top.x, top.y, top.x + 5f * unit, top.y)
                quadraticTo(top.x, top.y, top.x, top.y + 6f * unit)
                quadraticTo(top.x, top.y, top.x - 5f * unit, top.y)
                quadraticTo(top.x, top.y, top.x, top.y - 6f * unit)
                close()
            }
            val snow = listOf(point(-45f, 7f), point(-33f, -17f), point(-26f, 21f),
                point(23f, -9f), point(34f, 12f), point(44f, -21f))
            onDrawBehind {
                drawRect(halo)
                drawPath(pine, frost)
                drawPath(star, gold)
                drawCircle(Color(0xFFFF837A), 2f * unit, point(-3f, 3f))
                drawCircle(gold, 2f * unit, point(6f, 8f))
                drawCircle(gold, 1.6f * unit, point(-8f, 15f))
                snow.forEachIndexed { index, flake ->
                    drawCircle(Color.White, (.7f + index % 3 * .3f) * unit, flake, alpha = .65f)
                }
            }
        })
    }
}
