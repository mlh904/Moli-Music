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
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

internal class TreeArt {
    val ornaments = Array(Ornament.entries.size) { ornamentBitmap(Ornament.entries[it]) }
    val star = facetedStar()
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
        ink.shader = LinearGradient(-.4f, 0f, .4f, 0f, 0xffa35b31.toInt(), 0xff411f23.toInt(), Shader.TileMode.CLAMP)
        canvas.drawRoundRect(-.4f, 4.4f, .4f, 5.73f, .1f, .1f, ink)
        ink.shader = null
        val random = Random(2512)
        for (tier in 0 until 6) {
            drawTier(canvas, ink, random, 3.94f - tier * .604f, 4.94f - tier * 1.636f, tier == 5)
        }
        val gift = ornaments[Ornament.GIFT.ordinal]
        canvas.drawBitmap(gift, null, RectF(-2.18f, 4.88f, -1.24f, 5.82f), ink)
        canvas.drawBitmap(gift, null, RectF(-1.53f, 5.23f, -.86f, 5.90f), ink)
        canvas.drawBitmap(gift, null, RectF(1.19f, 5.05f, 1.97f, 5.83f), ink)
    }
}

private fun drawTier(canvas: Canvas, ink: Paint, random: Random, width: Float, hem: Float, crown: Boolean) {
    val top = if (crown) -TREE_HEIGHT / 2 else hem - 3.38f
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
        intArrayOf(0xff052629.toInt(), 0xff073735.toInt(), 0xff12604b.toInt(), 0xff0a493e.toInt(), 0xff032f31.toInt()),
        floatArrayOf(0f, .48f, .78f, .93f, 1f), Shader.TileMode.CLAMP)
    canvas.drawPath(edge, ink)
    ink.shader = null
    ink.strokeCap = Paint.Cap.ROUND
    val needles = intArrayOf(0xff0c423d.toInt(), 0xff155942.toInt(), 0xff277e5c.toInt(), 0xff60ae83.toInt())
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

private fun facetedStar(): Bitmap {
    val bitmap = Bitmap.createBitmap(256, 256, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    canvas.translate(128f, 128f)
    val ink = Paint(Paint.ANTI_ALIAS_FLAG)
    val facet = Path()
    val shades = intArrayOf(0xfffffbd4.toInt(), 0xffffbb34.toInt(), 0xffffdc68.toInt(), 0xffe98219.toInt(),
        0xffffac22.toInt(), 0xffffde60.toInt(), 0xfff58e20.toInt(), 0xffffe789.toInt(), 0xfffffaac.toInt(), 0xffffb12c.toInt())
    for (index in shades.indices) {
        val angle = TAU * index / 10
        val next = angle + TAU / 10
        val outer = if (index % 2 == 0) 125f else 57f
        val inner = 182f - outer
        facet.rewind()
        facet.moveTo(0f, 0f)
        facet.lineTo(sin(angle) * outer, -cos(angle) * outer)
        facet.lineTo(sin(next) * inner, -cos(next) * inner)
        facet.close()
        ink.shader = LinearGradient(0f, 0f, sin(angle) * outer, -cos(angle) * outer, shades[index],
            if (index % 2 == 0) 0xfffffff1.toInt() else 0xffffc139.toInt(), Shader.TileMode.CLAMP)
        ink.style = Paint.Style.FILL_AND_STROKE
        ink.strokeWidth = 1f
        canvas.drawPath(facet, ink)
    }
    return bitmap
}
