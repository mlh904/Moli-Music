package com.songguomusic.app.ui.screens.christmas

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import kotlin.math.abs

internal class TreeArt {
    val ornaments = Array(Ornament.entries.size) { ornamentBitmap(Ornament.entries[it]) }
    val baubles = arrayOf(
        ornaments[Ornament.BAUBLE.ordinal],
        ball(0xffff405b.toInt(), 0xff71092f.toInt()),
        ball(0xffffca36.toInt(), 0xffb43a09.toInt()),
        ball(0xff55bcff.toInt(), 0xff24379d.toInt()),
        ball(0xffef80fd.toInt(), 0xff651475.toInt()),
    )
    private val snowPath = Path()
    private val snowPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val ground = groundArt()
    private val groundBounds = RectF(-4.5f, 3.7f, 4.5f, 6.2f)
    private val moonlight = LinearGradient(-3.7f, 0f, 3.7f, 0f,
        0xffe1f7ff.toInt(), 0xff8bafce.toInt(), Shader.TileMode.CLAMP)

    val pine = Bitmap.createBitmap(900, 1240, Bitmap.Config.ARGB_8888).also { bitmap ->
        val canvas = Canvas(bitmap)
        canvas.translate(450f, 620f)
        canvas.scale(100f, 100f)
        val ink = Paint(Paint.ANTI_ALIAS_FLAG)
        drawTrunk(canvas, ink)
        for (tier in 0 until TIERS) drawTier(canvas, ink, tier)
    }

    fun drawSnow(canvas: Canvas, centerX: Float, centerY: Float, unit: Float, snow: TreeSnow, fade: Float) {
        canvas.save()
        canvas.translate(centerX, centerY)
        canvas.scale(unit, unit)
        val cover = snow.branchCoverage
        if (cover > 0f) {
            snowPath.rewind()
            for (tier in 0 until TIERS) {
                forEachBough(tier) { across, x, y, span ->
                    val radius = span * (.52f + .39f * cover)
                    val depth = (.065f + .23f * cover) * (.8f + .35f * abs(across))
                    val slope = across * .095f
                    snowPath.moveTo(x - radius, y + slope)
                    snowPath.cubicTo(x - radius * .58f, y + slope - depth * 1.4f,
                        x + radius * .55f, y - slope - depth, x + radius, y - slope)
                    snowPath.quadTo(x + radius * .38f, y - slope + depth * .22f, x, y + depth * .14f)
                    snowPath.quadTo(x - radius * .36f, y + depth * .36f, x - radius, y + slope)
                    snowPath.close()
                }
            }
            val opacity = fade * minOf(1f, cover * 6f)
            snowPaint.color = 0xff527d9b.toInt()
            snowPaint.alpha = (165 * opacity).toInt()
            canvas.save()
            canvas.translate(0f, .025f + .045f * cover)
            canvas.drawPath(snowPath, snowPaint)
            canvas.restore()
            snowPaint.shader = moonlight
            snowPaint.alpha = (211 * opacity).toInt()
            canvas.drawPath(snowPath, snowPaint)
            snowPaint.shader = null
        }
        snowPaint.alpha = (255 * fade).toInt()
        canvas.translate(0f, snow.surface - 5.69f)
        canvas.drawBitmap(ground, null, groundBounds, snowPaint)
        canvas.restore()
    }
}

private fun drawTrunk(canvas: Canvas, ink: Paint) {
    ink.color = 0x55324665
    canvas.drawOval(-.81f, 5.64f, .92f, 5.92f, ink)
    val trunk = Path().apply {
        moveTo(-.29f, 4.65f)
        quadTo(-.26f, 5.61f, -.58f, 5.77f)
        quadTo(-.04f, 5.87f, .53f, 5.76f)
        quadTo(.28f, 5.57f, .31f, 4.65f)
        close()
    }
    ink.shader = LinearGradient(-.4f, 5.7f, .34f, 5.35f,
        intArrayOf(0xff704338.toInt(), 0xff996040.toInt(), 0xff553138.toInt(), 0xff281e2a.toInt()),
        null, Shader.TileMode.CLAMP)
    canvas.drawPath(trunk, ink)
    ink.shader = null
    ink.color = 0x66311b23
    for (index in -1..1) {
        val root = index * .19f
        val grain = Path().apply {
            moveTo(root * .6f, 5.14f)
            quadTo(root - .07f, 5.64f, root * 1.5f, 5.78f)
            quadTo(root + .04f, 5.59f, root * .6f, 5.14f)
        }
        canvas.drawPath(grain, ink)
    }
}

private inline fun forEachBough(tier: Int, draw: (Float, Float, Float, Float) -> Unit) {
    val width = tierWidth(tier)
    val count = 3 + (width * 1.3f).toInt() * 2
    val span = width / count
    for (index in 0 until count) {
        val across = (2 * index + 1 - count).toFloat() / count
        val lift = if ((index + tier) % 2 == 0) .09f else .015f
        draw(across, across * width, branchEdge(tierHem(tier), across) - lift, span)
    }
}

private fun drawTier(canvas: Canvas, ink: Paint, tier: Int) {
    val width = tierWidth(tier)
    val hem = tierHem(tier)
    val top = tierTop(tier)
    val depth = hem - top
    val crown = Path().apply {
        moveTo(0f, top)
        cubicTo(.23f * width, top + depth * .36f, .48f * width, hem - .98f, .82f * width, hem - .69f)
        quadTo(.77f * width, hem - .64f, .68f * width, hem - .65f)
        quadTo(.83f * width, hem - .21f, width, hem - .12f)
        quadTo(.64f * width, hem + .17f, 0f, hem + .23f)
        quadTo(-.64f * width, hem + .17f, -width, hem - .12f)
        quadTo(-.83f * width, hem - .21f, -.68f * width, hem - .65f)
        quadTo(-.77f * width, hem - .64f, -.82f * width, hem - .69f)
        cubicTo(-.48f * width, hem - .98f, -.23f * width, top + depth * .36f, 0f, top)
        close()
    }
    forEachBough(tier) { across, x, y, span ->
        val lean = across * .14f
        crown.moveTo(x * .57f, y - 1.26f)
        crown.quadTo(x * .82f + span, y - .18f, x + span, y - lean - .09f)
        crown.quadTo(x + .45f * span, y + .13f, x + lean, y + .21f)
        crown.quadTo(x - .61f * span, y + .14f, x - span, y + lean - .09f)
        crown.quadTo(x * .82f - span, y - .28f, x * .57f, y - 1.26f)
        crown.close()
    }
    if (tier > 0) {
        ink.color = 0x63001220
        canvas.save()
        canvas.translate(0f, .16f)
        canvas.drawPath(crown, ink)
        canvas.restore()
    }
    ink.color = -1
    ink.shader = LinearGradient(0f, top, 0f, hem + .48f,
        intArrayOf(0xff104941.toInt(), 0xff03262b.toInt(), 0xff105342.toInt(), 0xff063330.toInt()),
        floatArrayOf(0f, .47f, .79f, 1f), Shader.TileMode.CLAMP)
    canvas.drawPath(crown, ink)
    ink.shader = LinearGradient(-width, 0f, width, 0f,
        intArrayOf(0x5968c1bb, 0x00115b48, 0x7700182a), null, Shader.TileMode.CLAMP)
    canvas.drawPath(crown, ink)
    ink.shader = null
    forEachBough(tier) { across, x, y, span ->
        val fold = Path().apply {
            moveTo(x * .57f, y - 1.26f)
            quadTo(x * .77f - span * .52f, y - .41f, x - span, y + across * .14f - .09f)
            quadTo(x - span * .46f, y + .14f, x + across * .14f, y + .21f)
            quadTo(x * .86f - span * .3f, y - .19f, x * .57f, y - 1.26f)
        }
        ink.color = if (across < 0f) 0x2459b598 else 0x35011323
        canvas.drawPath(fold, ink)
    }
}

private fun ball(color: Int, shade: Int): Bitmap {
    val bitmap = Bitmap.createBitmap(160, 160, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val ink = Paint(Paint.ANTI_ALIAS_FLAG)
    ink.color = 0xffffcd70.toInt()
    canvas.drawRoundRect(62f, 5f, 98f, 31f, 5f, 5f, ink)
    ink.shader = RadialGradient(53f, 53f, 103f, intArrayOf(-1, color, shade, color),
        floatArrayOf(0f, .29f, .87f, 1f), Shader.TileMode.CLAMP)
    canvas.drawCircle(80f, 87f, 69f, ink)
    ink.shader = null
    ink.color = -1
    canvas.drawCircle(49f, 49f, 9f, ink)
    return bitmap
}
