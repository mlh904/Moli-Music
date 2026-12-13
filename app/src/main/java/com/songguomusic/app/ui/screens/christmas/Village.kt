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

internal class Village {
    private val brush = Paint(Paint.ANTI_ALIAS_FLAG or Paint.DITHER_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val bounds = RectF()
    private lateinit var landscape: Bitmap
    private lateinit var twilight: Shader
    private lateinit var moonlight: Shader
    private lateinit var moon: Shader
    private val stars = Array(3) { Path() }
    private val windows = Array(6) { RectF() }
    private var windowCount = 0
    private var seconds = 0f
    private lateinit var vignette: Shader
    private var width = 0f
    private var height = 0f

    fun advance(delta: Float) { seconds += delta }

    fun drawSky(canvas: Canvas, width: Float, height: Float) {
        if (this.width != width || this.height != height) prepare(width, height)
        brush.color = 0xffdeefff.toInt()
        brush.shader = twilight
        canvas.drawRect(0f, 0f, width, height, brush)
        brush.shader = null
        for (index in stars.indices) {
            brush.alpha = (162 + 65 * sin(seconds * 1.5f + index * 2.1f)).toInt()
            canvas.drawPath(stars[index], brush)
        }
        brush.alpha = 255
        val radius = min(width, height) * .049f
        canvas.save()
        canvas.translate(width * .795f, height * .119f)
        canvas.scale(radius, radius)
        brush.shader = moonlight
        canvas.drawCircle(0f, 0f, 5f, brush)
        brush.shader = moon
        canvas.drawCircle(0f, 0f, 1f, brush)
        brush.shader = null
        brush.color = 0x1a849fc3
        canvas.drawCircle(-.46f, .28f, .21f, brush)
        canvas.drawCircle(-.18f, .54f, .1f, brush)
        canvas.drawCircle(.46f, -.36f, .14f, brush)
        canvas.restore()
    }

    fun drawLandscape(canvas: Canvas) {
        brush.color = 0xffffffff.toInt()
        canvas.drawBitmap(landscape, null, bounds, brush)
        brush.color = 0xffffc45f.toInt()
        for (index in 0 until windowCount) {
            val window = windows[index]
            brush.alpha = (46 + 40 * sin(seconds * .84f + index * 2.4f)).toInt()
            canvas.drawOval(window.left, window.top, window.right, window.bottom, brush)
        }
        brush.alpha = 255
        brush.shader = vignette
        canvas.drawRect(0f, 0f, width, height, brush)
        brush.shader = null
    }

    private fun prepare(width: Float, height: Float) {
        this.width = width
        this.height = height
        val unit = min(width / 9.5f, height / 13.6f)
        val horizon = height * .47f + unit * 4.55f
        vignette = RadialGradient(width * .5f, height * .42f, maxOf(width, height) * .64f,
            intArrayOf(0x0007183d, 0x0007183d, 0x4107183d), floatArrayOf(0f, .54f, 1f), Shader.TileMode.CLAMP)
        twilight = LinearGradient(0f, 0f, 0f, horizon, intArrayOf(0xff09132f.toInt(),
            0xff1d3266.toInt(), 0xff477aae.toInt(), 0xffa1e0f5.toInt(), 0xffd7f5ff.toInt()),
            floatArrayOf(0f, .32f, .64f, .91f, 1f), Shader.TileMode.CLAMP)
        moonlight = RadialGradient(0f, 0f, 5f, intArrayOf(0xeafff9de.toInt(), 0x65e0efff,
            0x246dc8ff, 0x006dc8ff), floatArrayOf(0f, .20f, .46f, 1f), Shader.TileMode.CLAMP)
        moon = LinearGradient(0f, -1f, .4f, 1f, 0xfffffef0.toInt(), 0xffe1edff.toInt(), Shader.TileMode.CLAMP)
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
        scene.ridges(random)
        val aspect = unit * 10f / width
        windowCount = 0
        scene.cottage(184f, -13f, 51f, aspect, true)
        scene.cottage(763f, -7f, 57f, aspect, false)
        scene.cottage(989f, -21f, 68f, aspect, true)
        scene.cottage(26f, -8f, 82f, aspect, false)
        scene.cottage(107f, 20f, 106f, aspect, true)
        scene.cottage(903f, 17f, 121f, aspect, false)
        scene.snowfield((height - horizon) * 100f / unit)
    }

    private fun Canvas.fill(color: Int, shape: Path.() -> Unit) {
        brush.color = color
        drawPath(Path().apply(shape), brush)
    }

    private fun Canvas.ridges(random: Random) {
        fill(0xff91bbd8.toInt()) {
            moveTo(0f, -202f)
            lineTo(87f, -249f)
            lineTo(149f, -197f)
            lineTo(216f, -215f)
            lineTo(446f, -99f)
            lineTo(662f, -167f)
            lineTo(711f, -151f)
            lineTo(894f, -271f)
            lineTo(1000f, -190f)
            lineTo(1000f, 60f)
            lineTo(0f, 60f)
        }
        fill(0xffc1e2f2.toInt()) {
            moveTo(0f, -202f)
            lineTo(87f, -249f)
            lineTo(149f, -197f)
            lineTo(90f, -228f)
            lineTo(99f, -201f)
            lineTo(62f, -222f)
            close()
            moveTo(711f, -151f)
            lineTo(894f, -271f)
            lineTo(974f, -209f)
            lineTo(892f, -246f)
            lineTo(842f, -192f)
            lineTo(849f, -222f)
        }
        for (layer in 0..1) {
            val shade = if (layer == 0) 0xff648db6.toInt() else 0xff395f8a.toInt()
            fill(shade) {
                moveTo(0f, 65f)
                for (index in 0..125) {
                    val left = index * 8f
                    val slope = kotlin.math.abs(left - 500f) / 500f
                    val base = -115f * slope + layer * 76f + 13f * sinWave(left, layer)
                    val size = (12f + 33f * random.nextFloat()) * (1f + layer * slope * 1.7f)
                    lineTo(left - 5f, base)
                    lineTo(left, base - size)
                    lineTo(left + 5f, base)
                }
                lineTo(1000f, 65f)
            }
        }
        brush.color = 0xffb1d6ee.toInt()
        drawOval(-300f, -30f, 1300f, 245f, brush)
    }

    private fun sinWave(left: Float, layer: Int) = kotlin.math.sin(left * .024f + layer * 3f)

    private fun Canvas.cottage(center: Float, base: Float, size: Float, aspect: Float, mirror: Boolean) {
        val unit = aspect * width / 1000f
        val atticX = center * width / 1000f + size * unit * if (mirror) .18f else -.18f
        val atticY = bounds.top + (300f + base - size * .545f) * unit
        val radius = size * unit * .092f
        windows[windowCount++].set(atticX - radius, atticY - radius, atticX + radius, atticY + radius)
        save()
        translate(center, base)
        scale(size * aspect * if (mirror) -1f else 1f, size)
        brush.color = 0xff334563.toInt()
        drawRect(-.47f, -.45f, .47f, .04f, brush)
        fill(0xff576988.toInt()) {
            moveTo(-.47f, .04f)
            lineTo(-.47f, -.45f)
            lineTo(-.18f, -.82f)
            lineTo(.11f, -.45f)
            lineTo(.11f, .04f)
        }
        brush.color = 0xff465575.toInt()
        drawRect(.18f, -.94f, .28f, -.65f, brush)
        brush.color = 0xffeefaff.toInt()
        drawRoundRect(.16f, -.97f, .3f, -.91f, .03f, .03f, brush)
        fill(0xff9fbedc.toInt()) {
            moveTo(-.18f, -.86f)
            lineTo(.25f, -.86f)
            lineTo(.56f, -.41f)
            lineTo(.13f, -.41f)
        }
        fill(0xffebf8ff.toInt()) {
            moveTo(-.55f, -.5f)
            quadTo(-.22f, -.98f, -.16f, -.92f)
            quadTo(.24f, -.95f, .28f, -.88f)
            lineTo(.56f, -.51f)
            quadTo(.6f, -.41f, .47f, -.46f)
            quadTo(.36f, -.41f, .29f, -.46f)
            quadTo(.14f, -.42f, .1f, -.5f)
            lineTo(-.18f, -.82f)
            lineTo(-.48f, -.44f)
            quadTo(-.59f, -.4f, -.55f, -.5f)
        }
        for (left in floatArrayOf(-.32f, -.075f, .28f)) {
            brush.shader = RadialGradient(left, -.24f, .245f, 0xcaffac48.toInt(), 0x00ff9234, Shader.TileMode.CLAMP)
            drawCircle(left, -.24f, .245f, brush)
            brush.shader = null
            brush.color = 0xffffbd5c.toInt()
            drawRect(left - .061f, -.33f, left + .061f, -.15f, brush)
            brush.color = 0xffffedb1.toInt()
            drawRect(left - .049f, -.318f, left + .049f, -.20f, brush)
            brush.color = 0xff99603e.toInt()
            drawRect(left - .009f, -.33f, left + .009f, -.15f, brush)
            drawRect(left - .061f, -.27f, left + .061f, -.254f, brush)
        }
        brush.color = 0xffffdf91.toInt()
        drawCircle(-.18f, -.545f, .047f, brush)
        restore()
    }

    private fun Canvas.snowfield(bottom: Float) {
        brush.shader = LinearGradient(0f, 0f, 0f, bottom, intArrayOf(0xffc5e1f7.toInt(),
            0xffeffbff.toInt(), 0xffb2d5ef.toInt()), floatArrayOf(0f, .47f, 1f), Shader.TileMode.CLAMP)
        fill(0xffffffff.toInt()) {
            moveTo(0f, -19f)
            cubicTo(95f, -4f, 123f, 31f, 253f, -10f)
            quadTo(500f, -51f, 767f, -15f)
            cubicTo(855f, 4f, 903f, 22f, 1000f, -28f)
            lineTo(1000f, bottom)
            lineTo(0f, bottom)
        }
        brush.shader = null
        save()
        scale(1f, bottom / 300f)
        fill(0x95ffffff.toInt()) {
            moveTo(0f, 34f)
            quadTo(115f, 15f, 312f, 93f)
            quadTo(140f, 50f, 0f, 105f)
        }
        val trail = Path().apply {
            moveTo(853f, 7f)
            cubicTo(658f, 55f, 1090f, 93f, 555f, 300f)
            lineTo(843f, 300f)
            cubicTo(1104f, 66f, 697f, 50f, 867f, 7f)
        }
        brush.color = 0xaaffffff.toInt()
        translate(0f, -6f)
        drawPath(trail, brush)
        translate(0f, 6f)
        brush.shader = LinearGradient(0f, 0f, 0f, 300f, 0xff8fb6d8.toInt(), 0xffdceffb.toInt(), Shader.TileMode.CLAMP)
        drawPath(trail, brush)
        brush.shader = null
        fill(0x8deffaff.toInt()) {
            moveTo(1000f, 120f)
            quadTo(944f, 132f, 877f, 232f)
            quadTo(963f, 166f, 1000f, 183f)
        }
        restore()
    }
}
