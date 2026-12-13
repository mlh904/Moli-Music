package com.songguomusic.app.ui.screens.christmas

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.text.TextPaint
import android.text.TextUtils
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

private const val GOLD = 0xffffcf79.toInt()
private const val IVORY = 0xfffff5d7.toInt()
private const val ROSE = 0xffff9187.toInt()
private const val MINT = 0xff88efce.toInt()

internal fun polaroid(title: String, cover: Bitmap?): Bitmap {
    val photo = Bitmap.createBitmap(288, 344, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(photo)
    val ink = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    ink.color = 0xfffffaf0.toInt()
    canvas.drawRoundRect(0f, 0f, 288f, 344f, 9f, 9f, ink)
    val frame = Rect(14, 14, 274, 274)
    if (cover != null) {
        val side = min(cover.width, cover.height)
        val left = (cover.width - side) / 2
        val top = (cover.height - side) / 2
        canvas.drawBitmap(cover, Rect(left, top, left + side, top + side), frame, ink)
    } else {
        ink.shader = LinearGradient(14f, 14f, 274f, 274f, 0xff20716a.toInt(), 0xff15243c.toInt(), Shader.TileMode.CLAMP)
        canvas.drawRect(frame, ink)
        ink.shader = null
        ink.color = GOLD
        canvas.drawOval(90f, 162f, 158f, 212f, ink)
        canvas.drawRect(148f, 79f, 158f, 187f, ink)
        ink.strokeWidth = 17f
        canvas.drawLine(150f, 85f, 201f, 106f, ink)
        canvas.drawCircle(76f, 97f, 6f, ink)
        canvas.drawCircle(213f, 190f, 4f, ink)
    }
    ink.color = 0xff292031.toInt()
    ink.textSize = 37f
    ink.textAlign = Paint.Align.CENTER
    val label = title.replace('\n', ' ').ifBlank { "未命名曲目" }
    canvas.drawText(TextUtils.ellipsize(label, ink, 266f, TextUtils.TruncateAt.END).toString(), 144f, 321f, ink)
    return photo
}

internal class TreeRenderer(private val motion: Boolean) {
    val camera = TreeCamera()
    val photos = arrayOfNulls<Bitmap>(MAX_CARDS)
    private val points = createTree()
    private val bins = IntArray(DEPTH_BINS)
    private val ink = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val destination = RectF()
    private val palette = intArrayOf(0xff40c7a8.toInt(), 0xffa2ead2.toInt(), 0xff278e80.toInt(), GOLD, IVORY, ROSE)
    private val random = Random(1225)
    private val seeds = FloatArray(640) { random.nextFloat() }
    private val bursts = floatArrayOf(10f, 10f)
    private val hitOrder = IntArray(MAX_CARDS)
    private var hitCount = 0
    private var seconds = 0f
    private var spread = if (motion) 1f else 0f
    private var starY = 0f
    private var idle = 0f
    private val star = Path().apply {
        for (index in 0 until 10) {
            val radius = if (index % 2 == 0) .51f else .233f
            val angle = TAU * index / 10
            if (index == 0) moveTo(0f, -radius) else lineTo(sin(angle) * radius, -cos(angle) * radius)
        }
        close()
    }
    private val halo = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888).also { bitmap ->
        val light = Paint().apply {
            shader = RadialGradient(48f, 48f, 48f,
                intArrayOf(IVORY, 0x99ffcd70.toInt(), 0x33ff9342, 0x00ff8d57),
                floatArrayOf(0f, .13f, .38f, 1f), Shader.TileMode.CLAMP)
        }
        Canvas(bitmap).drawRect(0f, 0f, 96f, 96f, light)
    }

    fun advance(delta: Float, scattered: Boolean) {
        seconds += delta
        idle += delta
        if (motion && idle > 2f) camera.yaw = (camera.yaw + delta * .105f) % TAU
        spread = (spread + delta * if (scattered) .85f else -.85f).coerceIn(0f, 1f)
        for (index in bursts.indices) bursts[index] += delta
    }

    fun transform(horizontal: Float, vertical: Float, zoom: Float, width: Int, height: Int) {
        idle = 0f
        camera.yaw += horizontal / width.coerceAtLeast(1) * TAU
        camera.zoom = (camera.zoom * zoom).coerceIn(.68f, 2.15f)
        camera.pitchOffset = (camera.pitchOffset + vertical / height.coerceAtLeast(1)).coerceIn(-.56f, .56f)
    }

    fun tap(touchX: Float, touchY: Float, minRadius: Float): Int? {
        val radius = maxOf(minRadius, .68f * camera.unit)
        if (abs(touchX - camera.centerX) < radius && abs(touchY - starY) < radius) {
            bursts[if (bursts[0] > bursts[1]) 0 else 1] = 0f
        } else {
            for (slot in hitCount - 1 downTo 0) {
                val card = hitOrder[slot]
                if (points[PARTICLES + card].contains(touchX, touchY, tilt(card))) return card
            }
        }
        return null
    }

    fun draw(canvas: Canvas, width: Float, height: Float, cards: Int) {
        camera.frame(width, height, spread)
        val unit = camera.unit
        if (unit <= 0f) return
        starY = camera.centerY - STAR_TOP * unit
        val floor = camera.centerY + 5.89f * unit
        for (index in 0 until 84) {
            ink.color = IVORY
            ink.alpha = 50 + (140 * seeds[index + 168]).toInt()
            canvas.drawCircle(width * seeds[index], height * ((seeds[index + 84] + seconds * (.018f + seeds[index] * .019f)) % 1),
                unit * (.012f + seeds[index + 168] * .026f), ink)
        }
        for (index in 0 until 140) {
            val angle = TAU * index / 140 + seconds * .12f
            val radius = (3.5f + seeds[index] * .78f) * unit
            ink.color = if (index % 3 == 0) MINT else GOLD
            ink.alpha = (seeds[index + 140] * 196).toInt()
            canvas.drawCircle(camera.centerX + cos(angle) * radius, floor + .145f * sin(angle) * radius,
                unit * .024f, ink)
        }
        bins.fill(-1)
        hitCount = 0
        for (index in 0 until PARTICLES + cards) {
            val point = points[index]
            val depth = point.project(camera)
            point.next = bins[depth]
            bins[depth] = index
        }
        for (bin in bins) {
            var index = bin
            while (index >= 0) {
                val point = points[index]
                if (point.style == CARD) drawCard(canvas, point, index - PARTICLES)
                else drawLight(canvas, point)
                index = point.next
            }
        }
        val pulse = 1f + .06f * sin(seconds * 3) + .48f * exp(-min(bursts[0], bursts[1]) * 5)
        glow(canvas, camera.centerX, starY, unit * 1.72f * pulse, 208)
        canvas.save()
        canvas.translate(camera.centerX, starY)
        canvas.scale(unit * pulse, unit * pulse)
        ink.color = GOLD
        canvas.drawPath(star, ink)
        canvas.scale(.7f, .7f)
        ink.color = IVORY
        canvas.drawPath(star, ink)
        canvas.restore()
        for (age in bursts) if (age < 3.5f) drawBurst(canvas, age)
    }

    private fun drawLight(canvas: Canvas, point: TreePoint) {
        val forward = (.72f + point.distance * .115f).coerceIn(.25f, 1f)
        val flash = .5f + .5f * sin(seconds * 2.3f + point.phase * TAU + camera.yaw * 5f)
        val bright = point.style >= RIBBON
        val radius = point.scale * (if (bright) .028f + .021f * flash else .017f + .027f * point.phase)
        if (bright && flash > .62f) glow(canvas, point.screenX, point.screenY, radius * 6f, (150 * forward * flash).toInt())
        ink.color = palette[point.style]
        ink.alpha = ((if (bright) 176 + 79 * flash else 98 + 145 * flash) * forward).toInt()
        canvas.drawCircle(point.screenX, point.screenY, radius, ink)
        if (point.style == GLINT && flash > .8f) {
            ink.strokeWidth = radius * .5f
            val ray = (flash - .8f) * radius * 24
            canvas.drawLine(point.screenX - ray, point.screenY, point.screenX + ray, point.screenY, ink)
            canvas.drawLine(point.screenX, point.screenY - ray, point.screenX, point.screenY + ray, ink)
        }
    }

    private fun glow(canvas: Canvas, left: Float, top: Float, radius: Float, alpha: Int) {
        destination.set(left - radius, top - radius, left + radius, top + radius)
        ink.alpha = alpha
        canvas.drawBitmap(halo, null, destination, ink)
    }

    private fun tilt(card: Int) = (if (card % 2 == 0) -1 else 1) * (4f + seeds[card] * 5f)

    private fun drawCard(canvas: Canvas, point: TreePoint, card: Int) {
        val image = photos[card] ?: return
        val opacity = ((point.distance + 1.45f) / 1.9f).coerceIn(.19f, 1f)
        if (opacity > .45f) hitOrder[hitCount++] = card
        ink.color = GOLD
        ink.alpha = (opacity * 233).toInt()
        ink.strokeWidth = .017f * point.scale
        val hook = point.screenY - 1.29f * point.scale
        canvas.drawLine(point.screenX, hook, point.screenX, point.screenY, ink)
        canvas.drawCircle(point.screenX, hook, .06f * point.scale, ink)
        glow(canvas, point.screenX, hook, .32f * point.scale, ink.alpha)
        canvas.save()
        canvas.translate(point.screenX, point.screenY)
        canvas.rotate(tilt(card))
        val halfWidth = .78f * point.scale
        val halfHeight = .93f * point.scale
        destination.set(-halfWidth, -halfHeight, halfWidth, halfHeight)
        ink.alpha = (255 * opacity).toInt()
        canvas.drawBitmap(image, null, destination, ink)
        canvas.restore()
    }

    private fun drawBurst(canvas: Canvas, age: Float) {
        val reach = camera.unit * (1 - exp(-2f * age)) / 2
        val fall = camera.unit * .22f * age * age
        for (index in 0 until 156) {
            val seed = seeds[index]
            val life = 2f + 1.5f * seeds[index + 156]
            if (age >= life) continue
            val curl = age * (.8f + seed * 1.2f)
            val left = camera.centerX + cos(seed * TAU + curl) * (1 + seeds[index + 312] * 9) * reach
            val top = starY + (seeds[index + 468] * 12 - 3.4f) * reach + fall
            val fade = min(1f, (life - age) * 1.5f) * (.73f + .27f * sin(seed * 90 + age * 16))
            if (index % 4 == 0) glow(canvas, left, top, camera.unit * .32f, (200 * fade).toInt())
            ink.color = if (index % 3 == 0) IVORY else GOLD
            ink.alpha = (255 * fade).toInt()
            canvas.drawCircle(left, top, camera.unit * (.019f + seed * .04f), ink)
        }
    }
}
