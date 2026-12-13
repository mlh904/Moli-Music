package com.songguomusic.app.ui.screens.christmas

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.text.TextPaint
import android.text.TextUtils
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

private const val GOLD = 0xffffcf79.toInt()
private const val IVORY = 0xfffff5d7.toInt()
private const val ROSE = 0xffff9187.toInt()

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
    var art: TreeArt? = null
    private val camera = TreeCamera()
    private val sky = WinterSky(motion)
    private var viewportWidth = 0f
    private var viewportHeight = 0f
    val photos = arrayOfNulls<Bitmap>(MAX_CARDS)
    private val points = createTree()
    private val order = DepthOrder(points)
    private val ink = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val destination = RectF()
    private val palette = intArrayOf(0xff40c7a8.toInt(), 0xffa2ead2.toInt(), ROSE, GOLD, IVORY)
    private val random = Random(1225)
    private val seeds = FloatArray(640) { random.nextFloat() }
    private val bursts = floatArrayOf(10f, 10f)
    private val hitOrder = IntArray(MAX_CARDS)
    private var hitCount = 0
    private var seconds = 0f
    private var spread = if (motion) 1f else 0f
    private var idle = 0f
    private val halo = haloBitmap(intArrayOf(IVORY, 0x99ffcd70.toInt(), 0x33ff9342, 0x00ff8d57))
    private val whiteHalo = haloBitmap(intArrayOf(-1, 0xd0ffffff.toInt(), 0x62ffffff, 0x00ffffff))

    private fun haloBitmap(colors: IntArray) = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888).also { bitmap ->
        val light = Paint().apply {
            shader = RadialGradient(48f, 48f, 48f,
                colors,
                floatArrayOf(0f, .13f, .38f, 1f), Shader.TileMode.CLAMP)
        }
        Canvas(bitmap).drawRect(0f, 0f, 96f, 96f, light)
    }

    fun advance(delta: Float, scattered: Boolean) {
        sky.advance(delta)
        seconds += delta
        idle += delta
        if (motion && idle > 2f) camera.yaw = (camera.yaw + delta * .105f) % TAU
        spread = (spread + delta * if (scattered) .85f else -.85f).coerceIn(0f, 1f)
        for (index in bursts.indices) bursts[index] += delta
    }

    fun transform(horizontal: Float, vertical: Float, zoom: Float, width: Int, height: Int) {
        idle = 0f
        camera.transform(horizontal, vertical, zoom, width, height)
    }

    fun tap(touchX: Float, touchY: Float, minRadius: Float): Int? {
        if (camera.unit <= 0f) return null
        if (camera.hitsStar(touchX, touchY, minRadius)) {
            bursts[if (bursts[0] > bursts[1]) 0 else 1] = 0f
            return null
        }
        for (slot in hitCount - 1 downTo 0) {
            val card = hitOrder[slot]
            if (points[PARTICLES + card].contains(touchX, touchY, tilt(card))) return card
        }
        sky.launch(touchX / viewportWidth, touchY / viewportHeight)
        return null
    }

    fun draw(canvas: Canvas, width: Float, height: Float, cards: Int) {
        camera.frame(width, height, spread)
        val unit = camera.unit
        if (unit <= 0f) return
        viewportWidth = width
        viewportHeight = height
        sky.drawBackground(canvas, width, height)
        val assets = art
        if (assets != null && camera.morph < 1f) {
            val halfWidth = unit * 4.5f
            val halfHeight = unit * 6.2f
            destination.set(camera.centerX - halfWidth, camera.centerY - halfHeight,
                camera.centerX + halfWidth, camera.centerY + halfHeight)
            canvas.save()
            canvas.translate(0f, (camera.centerY + 5.9f * unit) * 1.12f)
            canvas.scale(1f, -.12f)
            ink.alpha = (40 * (1f - camera.morph)).toInt()
            canvas.drawBitmap(assets.pine, null, destination, ink)
            canvas.restore()
            ink.alpha = (255 * (1f - camera.morph)).toInt()
            canvas.drawBitmap(assets.pine, null, destination, ink)
        }
        order.heads.fill(-1)
        hitCount = 0
        for (index in points.indices) {
            if (index in PARTICLES + cards until FIRST_ORNAMENT) continue
            if (camera.morph == 0f && index in TREE_SPARKS until GALAXY_SPARKS) continue
            val point = points[index]
            val depth = point.project(camera)
            if (point.distance < -.3f && camera.morph == 0f) continue
            order.insert(index, depth)
        }
        for (bin in order.heads) {
            var index = bin
            while (index >= 0) {
                val point = points[index]
                val visibility = ((point.distance + .3f) / .7f).coerceIn(0f, 1f)
                val opacity = visibility + (1f - visibility) * camera.morph
                when {
                    point.style == CARD -> {
                        val card = index - PARTICLES
                        if (photos[card] != null) {
                            drawHook(canvas, point, opacity)
                            drawCard(canvas, point, card, opacity)
                        }
                    }
                    point.style >= ORNAMENT -> if (assets != null) drawOrnament(canvas, point, assets, opacity)
                    index in TREE_SPARKS until PARTICLES -> {
                        if (point.style == RIBBON) drawBulb(canvas, index)
                        if (camera.morph > 0f) drawLight(canvas, point, opacity * camera.morph)
                    }
                    else -> drawLight(canvas, point, opacity)
                }
                index = point.next
            }
        }
        sky.drawManualFireworks(canvas, width, height)
        drawStar(canvas, assets)
        for (age in bursts) if (age < 3.5f) drawBurst(canvas, age)
    }

    private fun drawBulb(canvas: Canvas, index: Int) {
        val fade = (1f - camera.morph * 3).coerceAtLeast(0f)
        if (fade == 0f) return
        val bulb = points[index]
        val light = fade * ((bulb.distance + .2f) / .58f).coerceIn(0f, 1f)
        if (light <= 0f) return
        if (index > GALAXY_SPARKS) {
            val previous = points[index - 1]
            ink.color = GOLD
            ink.alpha = (235 * light).toInt()
            ink.strokeWidth = bulb.scale * .024f
            canvas.drawLine(previous.screenX, previous.screenY, bulb.screenX, bulb.screenY, ink)
        }
        if (index % 2 == 0) {
            val flash = .76f + .24f * sin(seconds * 3.4f + index * .7f)
            glow(canvas, bulb.screenX, bulb.screenY, bulb.scale * .32f, (245 * light * flash).toInt())
            ink.color = IVORY
            ink.alpha = (255 * light).toInt()
            canvas.drawCircle(bulb.screenX, bulb.screenY, bulb.scale * .067f * flash, ink)
        }
    }

    private fun drawOrnament(canvas: Canvas, point: TreePoint, assets: TreeArt, opacity: Float) {
        val ball = point.style == ORNAMENT + Ornament.BAUBLE.ordinal
        val size = ((if (ball) .34f else .23f) + .14f * point.phase) * point.scale
        val facing = (camera.centerX - point.screenX) / point.scale
        val alpha = (255 * opacity * (.8f + .1f * point.distance + .05f * facing).coerceIn(.48f, 1f)).toInt()
        ink.color = GOLD
        ink.alpha = alpha
        ink.strokeWidth = point.scale * .014f
        canvas.drawLine(point.screenX, point.screenY - size * 1.54f, point.screenX, point.screenY - size * .6f, ink)
        if (ball) {
            ink.style = Paint.Style.STROKE
            canvas.drawCircle(point.screenX, point.screenY - size, size * .17f, ink)
            ink.style = Paint.Style.FILL
        }
        canvas.save()
        canvas.translate(point.screenX, point.screenY)
        canvas.rotate((point.phase - .5f) * 30f)
        destination.set(-size, -size, size, size)
        val image = if (ball) assets.baubles[(point.phase * assets.baubles.size).toInt()]
            else assets.ornaments[point.style - ORNAMENT]
        canvas.drawBitmap(image, null, destination, ink)
        canvas.restore()
    }

    private fun drawStar(canvas: Canvas, assets: TreeArt?) {
        val pulse = .5f + .5f * sin(seconds * 2.7f)
        val radius = camera.unit * (.94f + .12f * pulse + .17f * exp(-min(bursts[0], bursts[1]) * 5))
        canvas.save()
        canvas.translate(camera.centerX, camera.starY)
        glow(canvas, 0f, 0f, radius * 2.85f, (145 + 80 * pulse).toInt(), whiteHalo)
        glow(canvas, 0f, 0f, radius * 1.43f, 255, whiteHalo)
        ink.color = -1
        for (ray in 0 until 20) {
            val angle = TAU * ray / 20 + seconds * .055f
            val flicker = .5f + .5f * sin(seconds * 3.6f + ray * 7.1f)
            val length = radius * (if (ray % 2 == 0) 1.3f + flicker * .44f else .97f + flicker * .3f)
            ink.alpha = (55 + 116 * flicker).toInt()
            ink.strokeWidth = radius * .016f
            canvas.drawLine(cos(angle) * radius * .56f, sin(angle) * radius * .56f,
                cos(angle) * length, sin(angle) * length, ink)
        }
        if (assets != null) {
            destination.set(-radius, -radius, radius, radius)
            ink.alpha = 255
            canvas.drawBitmap(assets.star, null, destination, ink)
        }
        glow(canvas, -.13f * radius, -.17f * radius, radius * .55f, (130 + 115 * pulse).toInt(), whiteHalo)
        canvas.restore()
    }

    private fun drawLight(canvas: Canvas, point: TreePoint, opacity: Float) {
        val forward = opacity * (.72f + point.distance * .115f).coerceIn(.25f, 1f)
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

    private fun glow(canvas: Canvas, left: Float, top: Float, radius: Float, alpha: Int, image: Bitmap = halo) {
        destination.set(left - radius, top - radius, left + radius, top + radius)
        ink.alpha = alpha
        canvas.drawBitmap(image, null, destination, ink)
    }

    private fun tilt(card: Int) = (if (card % 2 == 0) -1 else 1) * (4f + seeds[card] * 5f) +
        if (motion) 2f * sin(seconds * 1.7f + card) else 0f

    private fun drawHook(canvas: Canvas, point: TreePoint, opacity: Float) {
        ink.color = GOLD
        ink.alpha = (opacity * 233).toInt()
        ink.strokeWidth = .017f * point.scale
        val hook = point.screenY - 1.12f * point.scale
        canvas.drawLine(point.screenX, hook, point.screenX, point.screenY, ink)
        canvas.drawCircle(point.screenX, hook, .06f * point.scale, ink)
        glow(canvas, point.screenX, hook, .32f * point.scale, ink.alpha)
    }

    private fun drawCard(canvas: Canvas, point: TreePoint, card: Int, opacity: Float) {
        val image = photos[card] ?: return
        if (opacity > .45f) hitOrder[hitCount++] = card
        canvas.save()
        canvas.translate(point.screenX, point.screenY)
        canvas.rotate(tilt(card))
        val halfWidth = CARD_WIDTH * point.scale
        val halfHeight = CARD_HEIGHT * point.scale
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
            val top = camera.starY + (seeds[index + 468] * 12 - 3.4f) * reach + fall
            val fade = min(1f, (life - age) * 1.5f) * (.73f + .27f * sin(seed * 90 + age * 16))
            if (index % 4 == 0) glow(canvas, left, top, camera.unit * .32f, (200 * fade).toInt())
            ink.color = if (index % 3 == 0) IVORY else GOLD
            ink.alpha = (255 * fade).toInt()
            canvas.drawCircle(left, top, camera.unit * (.019f + seed * .04f), ink)
        }
    }
}
