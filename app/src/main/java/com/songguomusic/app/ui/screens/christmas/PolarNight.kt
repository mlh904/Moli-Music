package com.songguomusic.app.ui.screens.christmas

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import kotlin.math.ceil
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

internal class AuroraMesh(val columns: Int) {
    val vertices = FloatArray((columns + 1) * 4)

    fun update(phase: Float) {
        val bottom = (columns + 1) * 2
        for (index in 0..columns) {
            val fraction = index.toFloat() / columns
            val angle = fraction * TAU
            val swell = sin(angle + phase)
            val fold = sin(angle * 2f - phase * 2f + swell)
            val edge = .34f + .078f * swell + .034f * fold + .012f * sin(angle * 4f + phase * 3f)
            val offset = index * 2
            vertices[offset] = fraction * 1.28f - .14f + .025f * fold
            vertices[offset + 1] = edge - .32f - .04f * fold
            vertices[bottom + offset] = fraction * 1.28f - .14f + .045f * swell
            vertices[bottom + offset + 1] = edge
        }
    }
}

internal class PolarNight {
    private val brush = Paint(Paint.ANTI_ALIAS_FLAG or Paint.DITHER_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val bounds = RectF()
    private lateinit var landscape: Bitmap
    private lateinit var twilight: Shader
    private val stars = Array(3) { Path() }
    private val green = curtain(0x6346ffc2, 0x25927aff)
    private val violet = curtain(0x579f72ff, 0x2047e7d6)
    private lateinit var mesh: AuroraMesh
    private var phase = 0f
    private var height = 0f

    private fun curtain(rim: Int, veil: Int): Bitmap {
        val texture = Bitmap.createBitmap(256, 128, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(texture)
        brush.shader = LinearGradient(0f, 0f, 0f, 128f,
            intArrayOf(0, veil, rim, 0), floatArrayOf(0f, .57f, .84f, 1f), Shader.TileMode.CLAMP)
        val random = Random(712)
        for (column in 0 until texture.width) {
            brush.alpha = (166 + 36 * sin(column * .17f) + random.nextInt(54)).toInt()
            canvas.drawRect(column.toFloat(), 0f, column + 1f, 128f, brush)
        }
        brush.shader = null
        brush.alpha = 255
        return texture
    }

    fun advance(delta: Float) {
        if (delta.isFinite() && delta > 0f) phase = (phase + delta * .19f) % TAU
    }

    private var sceneUnit = 0f
    private var sceneCenter = 0f

    fun drawSky(canvas: Canvas, width: Float, height: Float, center: Float, unit: Float) {
        if (bounds.right != width || this.height != height || sceneUnit != unit || sceneCenter != center) {
            sceneUnit = unit
            sceneCenter = center
            prepare(width, height)
        }
        brush.color = 0xffdeefff.toInt()
        brush.shader = twilight
        canvas.drawRect(0f, 0f, width, height, brush)
        brush.shader = null
        canvas.save()
        canvas.scale(width, height)
        mesh.update(phase)
        brush.alpha = (215 + 38 * sin(phase * 2f)).toInt()
        canvas.drawBitmapMesh(green, mesh.columns, 1, mesh.vertices, 0, null, 0, brush)
        canvas.translate(1f, .095f)
        canvas.scale(-1f, .92f)
        mesh.update(1.7f - phase)
        brush.alpha = (185 + 50 * sin(phase * 3f)).toInt()
        canvas.drawBitmapMesh(violet, mesh.columns, 1, mesh.vertices, 0, null, 0, brush)
        canvas.restore()
        for (index in stars.indices) {
            brush.alpha = (162 + 65 * sin(phase * 8f + index * 2.1f)).toInt()
            canvas.drawPath(stars[index], brush)
        }
        brush.alpha = 255
    }

    fun drawLandscape(canvas: Canvas) {
        canvas.drawBitmap(landscape, null, bounds, brush)
    }

    private fun prepare(width: Float, height: Float) {
        this.height = height
        val unit = sceneUnit
        val horizon = sceneCenter + unit * 4.55f
        mesh = AuroraMesh(if (width < 720f) 32 else 56)
        twilight = LinearGradient(0f, 0f, 0f, horizon, intArrayOf(0xff030719.toInt(),
            0xff0a1532.toInt(), 0xff142746.toInt(), 0xff31516a.toInt()),
            floatArrayOf(0f, .46f, .8f, 1f), Shader.TileMode.CLAMP)
        val random = Random(241224)
        for (path in stars) path.rewind()
        repeat(if (min(width, height) < 720f) 60 else 92) { index ->
            val stars = this.stars[index % this.stars.size]
            val left = random.nextFloat() * width
            val top = random.nextFloat() * horizon * .78f
            val size = unit * (.006f + random.nextFloat() * .011f)
            if (index % 11 == 0) {
                stars.moveTo(left, top - size * 5)
                stars.quadTo(left, top, left + size * 3, top)
                stars.quadTo(left, top, left, top + size * 5)
                stars.quadTo(left, top, left - size * 3, top)
                stars.quadTo(left, top, left, top - size * 5)
                stars.close()
            } else stars.addCircle(left, top, size, Path.Direction.CW)
        }

        bounds.set(0f, horizon - 3f * unit, width, height)
        val scale = min(1f, 1440f / maxOf(width, bounds.height()))
        landscape = Bitmap.createBitmap(ceil(width * scale).toInt(), ceil(bounds.height() * scale).toInt(),
            Bitmap.Config.ARGB_8888)
        val scene = Canvas(landscape)
        scene.scale(landscape.width / width, landscape.height / bounds.height())
        scene.translate(0f, 3f * unit)
        scene.scale(width / 1000f, unit / 100f)
        scene.iceShelf()
        scene.snowfield((height - horizon) * 100f / unit)
    }

    private fun Canvas.fill(color: Int, shape: Path.() -> Unit) {
        brush.color = color
        drawPath(Path().apply(shape), brush)
    }

    private fun Canvas.iceShelf() {
        fill(0xff263f60.toInt()) {
            moveTo(0f, -136f)
            lineTo(198f, -82f); lineTo(280f, -126f); lineTo(316f, -121f)
            lineTo(394f, -64f); lineTo(501f, -94f); lineTo(607f, -61f)
            lineTo(708f, -147f); lineTo(759f, -153f); lineTo(904f, -86f)
            lineTo(1000f, -140f); lineTo(1000f, 30f); lineTo(0f, 30f)
        }
        iceberg()
        save()
        translate(1000f, 0f)
        scale(-.78f, .76f)
        iceberg()
        restore()
    }

    private fun Canvas.iceberg() {
        fill(0xff142944.toInt()) {
            moveTo(0f, -186f); lineTo(86f, -257f); lineTo(144f, -237f)
            lineTo(183f, -166f); lineTo(237f, -153f); lineTo(249f, -86f)
            lineTo(348f, -48f); lineTo(417f, 22f); lineTo(0f, 22f)
        }
        fill(0xff305778.toInt()) {
            moveTo(86f, -257f); lineTo(144f, -237f); lineTo(183f, -166f)
            lineTo(153f, -59f); lineTo(136f, -174f); lineTo(97f, -112f)
            moveTo(183f, -166f); lineTo(237f, -153f); lineTo(249f, -86f)
            lineTo(215f, -118f); lineTo(179f, -28f)
        }
        fill(0xff507594.toInt()) {
            moveTo(0f, -186f); lineTo(86f, -257f); lineTo(144f, -237f)
            lineTo(161f, -201f); lineTo(123f, -226f); lineTo(99f, -217f)
            lineTo(86f, -247f); lineTo(37f, -191f); lineTo(51f, -216f)
            moveTo(183f, -166f); lineTo(237f, -153f); lineTo(201f, -151f)
        }
    }

    private fun Canvas.snowfield(depth: Float) {
        brush.shader = LinearGradient(0f, -50f, 0f, depth, intArrayOf(0xff426584.toInt(),
            0xff263e61.toInt(), 0xff0b162f.toInt()), floatArrayOf(0f, .31f, 1f), Shader.TileMode.CLAMP)
        val snow = Path().apply {
            moveTo(0f, -68f)
            cubicTo(270f, -88f, 356f, 15f, 650f, -32f)
            quadTo(888f, -75f, 1000f, -42f)
            lineTo(1000f, depth); lineTo(0f, depth)
        }
        brush.color = 0xffffffff.toInt()
        drawPath(snow, brush)
        brush.shader = null
        save()
        scale(1f, depth / 400f)
        fill(0x323587a3) {
            moveTo(0f, 80f); cubicTo(260f, -24f, 488f, 137f, 1000f, 8f)
            cubicTo(666f, 148f, 302f, 25f, 0f, 80f)
        }
        fill(0x65081430) {
            moveTo(0f, 116f); cubicTo(292f, 228f, 640f, 89f, 1000f, 138f)
            quadTo(800f, 123f, 481f, 203f); quadTo(190f, 272f, 0f, 190f)
        }
        fill(0x263c728f) {
            moveTo(1000f, 154f); quadTo(671f, 177f, 350f, 310f)
            quadTo(764f, 194f, 1000f, 205f)
        }
        restore()
        brush.shader = RadialGradient(500f, 0f, 660f, 0x00030a1a, 0x89030a1a.toInt(), Shader.TileMode.CLAMP)
        brush.alpha = 255
        drawPath(snow, brush)
        brush.shader = null
    }
}
