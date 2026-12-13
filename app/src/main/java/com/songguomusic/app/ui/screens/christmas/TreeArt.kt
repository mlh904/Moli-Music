package com.songguomusic.app.ui.screens.christmas

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import kotlin.math.sin

internal class TreeArt {
    val foliage = ParticlePine()
    val ornaments = Array(Ornament.entries.size) { ornamentBitmap(Ornament.entries[it]) }
    val baubles = arrayOf(
        ornaments[Ornament.BAUBLE.ordinal],
        ball(0xffff405b.toInt(), 0xff71092f.toInt()),
        ball(0xffffca36.toInt(), 0xffb43a09.toInt()),
        ball(0xff55bcff.toInt(), 0xff24379d.toInt()),
        ball(0xffef80fd.toInt(), 0xff651475.toInt()),
    )
    private val snowPath = Path()
    private val rims = Array(TIERS) { tier -> Array(97) { SnowRim(tier, (it / 96f - .5f) * TAU * .5f) } }
    private val edge = FloatArray(rims.first().size)
    private val drift = RadialGradient(0f, 0f, 1f, intArrayOf(0xffccefff.toInt(), 0x769ee6ff, 0x008fdaff),
        floatArrayOf(0f, .48f, 1f), Shader.TileMode.CLAMP)
    private val snowPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val ground = groundArt()
    private val groundBounds = RectF(-4.5f, 3.7f, 4.5f, 6.2f)
    private val moonlight = LinearGradient(-3.7f, 0f, 3.7f, 0f,
        intArrayOf(0x709bdbff, 0xffd5fff8.toInt(), 0xaab3d6ff.toInt(), 0xfffff7e7.toInt(), 0x809acfff.toInt()),
        null, Shader.TileMode.CLAMP)

    val heartlight = Bitmap.createBitmap(450, 620, Bitmap.Config.ARGB_8888).also { bitmap ->
        val canvas = Canvas(bitmap)
        canvas.translate(225f, 310f)
        canvas.scale(50f, 50f)
        val ink = Paint(Paint.ANTI_ALIAS_FLAG)
        drawTrunk(canvas, ink)
        ink.shader = RadialGradient(0f, 0f, 1f,
            intArrayOf(0x99522337.toInt(), 0x66a94c46, 0x00ff9565), null, Shader.TileMode.CLAMP)
        for (tier in 0 until TIERS) {
            canvas.save()
            canvas.translate(0f, tierHem(tier) - .58f)
            canvas.scale(tierWidth(tier) * 1.14f, 1.73f)
            canvas.drawCircle(0f, 0f, 1f, ink)
            canvas.restore()
        }
    }

    fun drawSnow(canvas: Canvas, camera: TreeCamera, snow: TreeSnow) {
        canvas.save()
        canvas.translate(camera.centerX, camera.centerY)
        canvas.scale(camera.unit, camera.unit)
        val fade = 1f - camera.morph
        val cover = snow.branchCoverage
        if (cover > 0f) {
            snowPath.rewind()
            for ((tier, rim) in rims.withIndex()) {
                for (index in rim.indices) {
                    val sample = rim[index]
                    val turn = sample.angle - camera.yaw
                    edge[index] = sample.y - .045f + .022f * sin(turn * 7f + tier) + .009f * sin(turn * 23f)
                    val crest = edge[index] - sample.thickness(cover, camera.yaw)
                    if (index == 0) snowPath.moveTo(sample.x, crest) else snowPath.lineTo(sample.x, crest)
                }
                for (index in rim.lastIndex downTo 0) snowPath.lineTo(rim[index].x, edge[index])
                snowPath.close()
            }
            val opacity = fade * cover * (2f - cover)
            snowPaint.shader = moonlight
            snowPaint.style = Paint.Style.FILL_AND_STROKE
            snowPaint.strokeJoin = Paint.Join.ROUND
            snowPaint.strokeWidth = .068f * cover
            snowPaint.alpha = (39 * opacity).toInt()
            canvas.drawPath(snowPath, snowPaint)
            snowPaint.style = Paint.Style.FILL
            snowPaint.alpha = (197 * opacity).toInt()
            canvas.drawPath(snowPath, snowPaint)
        }
        canvas.translate(0f, snow.surface - 5.69f)
        snowPaint.shader = drift
        snowPaint.alpha = (fade * (36 + 78 * snow.groundCoverage)).toInt()
        canvas.save()
        canvas.translate(-.38f, 5.78f)
        canvas.scale(4.3f, .24f + .36f * snow.groundCoverage)
        canvas.drawRect(-1f, -1f, 1f, 1f, snowPaint)
        canvas.restore()
        canvas.save()
        canvas.translate(1.92f, 5.86f)
        canvas.rotate(-4f)
        canvas.scale(2.56f, .16f + .29f * snow.groundCoverage)
        canvas.drawRect(-1f, -1f, 1f, 1f, snowPaint)
        canvas.restore()
        snowPaint.shader = null
        snowPaint.alpha = (255 * fade).toInt()
        canvas.drawBitmap(ground, null, groundBounds, snowPaint)
        canvas.restore()
    }
}
private fun drawTrunk(canvas: Canvas, ink: Paint) {
    ink.color = 0x55324665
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
