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
import kotlin.math.sin
import kotlin.random.Random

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
    private val snowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val snowRect = RectF()
    val pine = Bitmap.createBitmap(900, 1240, Bitmap.Config.ARGB_8888).also { bitmap ->
        val canvas = Canvas(bitmap)
        canvas.translate(450f, 620f)
        canvas.scale(100f, 100f)
        val ink = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        ink.shader = RadialGradient(0f, 0f, 4.5f, intArrayOf(0xffdcffff.toInt(), 0x7586cec9, 0x0027768a),
            null, Shader.TileMode.CLAMP)
        canvas.save()
        canvas.translate(0f, 5.58f)
        canvas.scale(1f, .135f)
        canvas.drawCircle(0f, 0f, 4.5f, ink)
        canvas.restore()
        ink.shader = RadialGradient(0f, 0f, 3.6f, 0xe0000b17.toInt(), 0x00000b17, Shader.TileMode.CLAMP)
        canvas.save()
        canvas.translate(.24f, 5.79f)
        canvas.scale(1f, .11f)
        canvas.drawCircle(0f, 0f, 3.6f, ink)
        canvas.restore()
        ink.shader = LinearGradient(-.4f, 0f, .4f, 0f, 0xffa35b31.toInt(), 0xff411f23.toInt(), Shader.TileMode.CLAMP)
        canvas.drawRoundRect(-.4f, 4.4f, .4f, 5.73f, .1f, .1f, ink)
        ink.shader = LinearGradient(-.83f, 0f, .83f, 0f, intArrayOf(0xff69212a.toInt(),
            0xffdb4541.toInt(), 0xff511328.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(-.78f, 5.55f, .78f, 5.93f, .12f, .12f, ink)
        ink.shader = null
        ink.color = 0xffffcc74.toInt()
        canvas.drawRoundRect(-.82f, 5.55f, .82f, 5.63f, .04f, .04f, ink)
        val random = Random(2512)
        for (tier in 0 until TIERS) {
            drawTier(canvas, ink, random, tier)
        }
    }

    private val gifts = arrayOf(RectF(-2.18f, 4.88f, -1.24f, 5.82f),
        RectF(-1.53f, 5.23f, -.86f, 5.90f), RectF(1.19f, 5.05f, 1.97f, 5.83f))

    fun drawSnow(canvas: Canvas, centerX: Float, centerY: Float, unit: Float, snow: TreeSnow, fade: Float) {
        canvas.save()
        canvas.translate(centerX, centerY)
        canvas.scale(unit, unit)
        val ground = snow.surface
        snowPaint.color = 0xffaaceda.toInt()
        snowPaint.alpha = (238 * fade).toInt()
        canvas.drawOval(-4.36f, ground, 4.36f, 6.22f + snow.groundCoverage * .24f, snowPaint)
        snowPaint.color = 0xfff3fcff.toInt()
        snowPaint.alpha = (255 * fade).toInt()
        canvas.drawOval(-4.27f, ground - .035f, 4.27f, 6.17f + snow.groundCoverage * .15f, snowPaint)
        for (hill in -3..3) {
            val center = hill * 1.03f
            canvas.drawOval(center - 1.05f, ground - .12f + .025f * hill * hill,
                center + 1.05f, 6.05f, snowPaint)
        }
        val cover = snow.branchCoverage
        if (cover > 0f) for (tier in 0 until TIERS) {
            val width = tierWidth(tier)
            val hem = tierHem(tier)
            val lobes = (width * 4).toInt() + 3
            val step = width * 2f / lobes
            val thickness = cover * .43f
            snowPath.rewind()
            snowPath.moveTo(-width, hem)
            for (part in 1..lobes) {
                val right = part * step - width
                val edge = branchEdge(hem, right / width)
                snowPath.quadTo(right - step * .54f, edge - thickness * 1.5f, right, edge - thickness * .68f)
            }
            for (part in 1..lobes) {
                val left = width - part * step
                val edge = branchEdge(hem, left / width)
                snowPath.quadTo(left + step * .62f, edge + cover * .23f, left, edge - .045f)
            }
            snowPath.close()
            snowPaint.color = 0xffacd5e6.toInt()
            snowPaint.alpha = (210 * fade * minOf(1f, cover * 5)).toInt()
            canvas.save()
            canvas.translate(0f, .065f * cover)
            canvas.drawPath(snowPath, snowPaint)
            canvas.restore()
            snowPaint.color = 0xfff7fdff.toInt()
            snowPaint.alpha = (255 * fade * minOf(1f, cover * 5)).toInt()
            canvas.drawPath(snowPath, snowPaint)
        }
        for (box in gifts) {
            snowPaint.color = -1
            snowPaint.alpha = (255 * fade).toInt()
            canvas.drawBitmap(ornaments[Ornament.GIFT.ordinal], null, box, snowPaint)
            val lid = box.top + box.height() * .25f
            val cap = (.05f + .14f * snow.groundCoverage) * box.height()
            snowRect.set(box.left, lid - cap, box.right, lid + .035f)
            canvas.drawRoundRect(snowRect, cap, cap, snowPaint)
            canvas.drawOval(box.left + .07f, lid - cap * 1.4f, box.centerX(), lid, snowPaint)
        }
        canvas.restore()
    }
}

private fun drawTier(canvas: Canvas, ink: Paint, random: Random, tier: Int) {
    val width = tierWidth(tier)
    val hem = tierHem(tier)
    val top = tierTop(tier)
    val depth = hem - top
    val edge = Path().apply {
        moveTo(0f, top)
        cubicTo(width * .42f, top + depth * .17f, width * .63f, hem - .5f, width, hem)
        val lobes = (width * 4).toInt() + 3
        val step = width * 2f / lobes
        for (index in 0 until lobes) {
            val right = width - step * index
            val left = right - step
            val sag = .33f * (1f - left * left / (width * width))
            quadTo(right - step * .38f, hem + sag + .28f, left, hem + sag - .065f)
        }
        cubicTo(-width * .63f, hem - .5f, -width * .42f, top + depth * .17f, 0f, top)
        close()
    }
    if (hem < 4f) {
        canvas.save()
        for (shadow in 1..4) {
            canvas.translate(0f, .095f)
            ink.color = 0x57001920
            canvas.drawPath(edge, ink)
        }
        canvas.restore()
        ink.color = 0xffffffff.toInt()
    }
    ink.shader = LinearGradient(0f, top, 0f, hem + .42f,
        intArrayOf(0xff042e28.toInt(), 0xff095837.toInt(), 0xff18954c.toInt(), 0xff096338.toInt(), 0xff023b2b.toInt()),
        floatArrayOf(0f, .48f, .78f, .93f, 1f), Shader.TileMode.CLAMP)
    canvas.drawPath(edge, ink)
    ink.shader = LinearGradient(-width, 0f, width, 0f,
        intArrayOf(0x55002126, 0x44aaff87, 0x00004424, 0x99001b25.toInt()), null, Shader.TileMode.CLAMP)
    canvas.drawPath(edge, ink)
    ink.shader = null
    ink.strokeCap = Paint.Cap.ROUND
    val needles = intArrayOf(0xff06462e.toInt(), 0xff106e39.toInt(), 0xff28a653.toInt(), 0xff81d77e.toInt())
    val sprays = (width * 11).toInt()
    for (row in 0..3) {
        val reach = .59f + row * .137f
        for (index in 0..sprays) {
            val across = (index + random.nextFloat() * .55f) * 2f / sprays - 1f
            val tipX = across * reach * width
            val tipY = hem + .32f * (1f - across * across) - (3 - row) * depth * .12f +
                random.nextFloat() * .16f - .09f * sin(across * width * 11f)
            val span = .48f + random.nextFloat() * .32f
            val spread = across * span * .94f + (random.nextFloat() - .5f) * .24f
            ink.color = 0x85002526.toInt()
            ink.strokeWidth = .067f
            canvas.drawLine(tipX - spread, tipY - span, tipX, tipY, ink)
            val shade = random.nextInt(if (row == 0) 2 else 3)
            for (pair in 0..7) {
                val offset = 1f - pair / 8f
                val baseX = tipX - spread * offset
                val baseY = tipY - span * offset
                val length = .05f + offset * .105f
                ink.strokeWidth = .014f + .017f * offset
                ink.color = needles[shade]
                canvas.drawLine(baseX, baseY, baseX + length * (across + 1f), baseY + length, ink)
                ink.color = needles[shade + 1]
                canvas.drawLine(baseX, baseY, baseX + length * (across - 1f), baseY + length * .83f, ink)
            }
            if (abs(across) > .75f || random.nextFloat() < .2f) {
                ink.color = 0xb8a1e5bc.toInt()
                canvas.drawLine(tipX, tipY, tipX - spread * .17f, tipY - span * .17f, ink)
            }
        }
    }
    ink.color = 0xffffffff.toInt()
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
