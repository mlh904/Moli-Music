package com.songguomusic.app.ui.screens.christmas

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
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
    private val starShape = Path()
    private val lyricPath = Path()
    private val lyricPathMeasure = PathMeasure()
    private val ribbonInk = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
    }
    private val lyricInk = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
        color = IVORY
        textAlign = Paint.Align.LEFT
        typeface = android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL)
    }
    private val snow = TreeSnow()
    private val shedX = FloatArray(MAX_SHED_SNOW_CLUMPS)
    private val shedY = FloatArray(MAX_SHED_SNOW_CLUMPS)
    private val shedSize = FloatArray(MAX_SHED_SNOW_CLUMPS)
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

    init {
        repeat(MAX_SHED_SNOW_CLUMPS) { index ->
            val tier = index % TIERS
            val tierWidth = tierWidth(tier)
            shedX[index] = (random.nextFloat() * 2f - 1f) * tierWidth * .88f
            shedY[index] = branchEdge(tierHem(tier), shedX[index] / tierWidth) - .06f
            shedSize[index] = .09f + random.nextFloat() * .085f
        }
    }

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
        snow.advance(delta)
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
        if (camera.hitsTree(touchX, touchY)) {
            snow.shake()
            return null
        }
        sky.launch(touchX / viewportWidth, touchY / viewportHeight)
        return null
    }

    fun draw(canvas: Canvas, width: Float, height: Float, cards: Int, currentLyric: String?) {
        camera.frame(width, height, spread)
        camera.centerX += camera.unit * snow.shakeOffset * (1f - camera.morph)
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
            assets.drawSnow(canvas, camera.centerX, camera.centerY, unit, snow, 1f - camera.morph)
        }
        order.heads.fill(-1)
        hitCount = 0
        for (index in points.indices) {
            if (index in PARTICLES + cards until FIRST_ORNAMENT) continue
            if (camera.morph == 0f && index in TREE_SPARKS until GALAXY_SPARKS) continue
            val point = points[index]
            val depth = point.project(camera)
            if (camera.morph == 0f && (point.distance <= 0f || point.style == RIBBON)) continue
            order.insert(index, depth)
        }
        drawRibbon(canvas, currentLyric)
        for (bin in order.heads) {
            var index = bin
            while (index >= 0) {
                val point = points[index]
                val visibility = (point.distance / .4f).coerceIn(0f, 1f)
                val opacity = visibility + (1f - visibility) * camera.morph
                when {
                    point.style == CARD -> {
                        val card = index - PARTICLES
                        if (photos[card] != null) {
                            drawHook(canvas, points[point.anchor], point, opacity)
                            drawCard(canvas, point, card, opacity)
                        }
                    }
                    point.style >= ORNAMENT -> if (assets != null) {
                        drawOrnament(canvas, points[point.anchor], point, assets, opacity)
                    }
                    index in TREE_SPARKS until PARTICLES -> {
                        if (camera.morph > 0f) drawLight(canvas, point, opacity * camera.morph)
                    }
                    else -> drawLight(canvas, point, opacity)
                }
                index = point.next
            }
        }
        drawSheddingSnow(canvas)
        sky.drawManualFireworks(canvas, width, height)
        sky.drawForeground(canvas, width, height)
        drawStar(canvas)
        for (age in bursts) if (age < 3.5f) drawBurst(canvas, age)
    }

    private fun drawRibbon(canvas: Canvas, text: String?) {
        val fade = (1f - camera.morph * 3f).coerceAtLeast(0f)
        if (fade <= 0f) return
        val unit = camera.unit
        var start = GALAXY_SPARKS
        var printed = false
        while (start < PARTICLES) {
            if (points[start].distance <= 0f) {
                start++
                continue
            }
            var end = start
            lyricPath.rewind()
            lyricPath.moveTo(points[start].screenX, points[start].screenY)
            while (end + 1 < PARTICLES && points[end + 1].distance > 0f) {
                val node = points[++end]
                lyricPath.lineTo(node.screenX, node.screenY)
            }
            val middle = points[(start + end) / 2]
            val scale = middle.scale
            stripe(canvas, scale * .52f, 0xff68152b.toInt(), fade)
            stripe(canvas, scale * .48f, GOLD, fade)
            stripe(canvas, scale * .39f, 0xffb21132.toInt(), fade)
            canvas.save()
            canvas.translate(0f, -.135f * scale)
            stripe(canvas, scale * .07f, 0xffff8590.toInt(), fade * .58f)
            canvas.translate(0f, -.075f * scale)
            stripe(canvas, scale * .026f, IVORY, fade)
            canvas.restore()
            if (!printed && text != null && end - start >= 19) {
                drawRibbonLyric(canvas, text, start, end, unit, fade)
                printed = true
            }
            start = end + 1
        }
    }

    private fun stripe(canvas: Canvas, width: Float, color: Int, fade: Float) {
        ribbonInk.color = color
        ribbonInk.alpha = (255 * fade).toInt()
        ribbonInk.strokeWidth = width
        canvas.drawPath(lyricPath, ribbonInk)
    }

    private fun drawRibbonLyric(canvas: Canvas, text: String, start: Int, end: Int, unit: Float, fade: Float) {
        val margin = 3
        val first = start + margin
        val last = end - margin
        lyricPath.rewind()
        lyricPath.moveTo(points[first].screenX, points[first].screenY)
        for (index in first + 1..last) {
            val point = points[index]
            lyricPath.lineTo(point.screenX, point.screenY)
        }
        lyricPathMeasure.setPath(lyricPath, false)
        val length = lyricPathMeasure.length
        if (length < unit) return
        lyricInk.textSize = unit * .34f
        lyricInk.alpha = (255 * fade).toInt()
        val width = lyricInk.measureText(text)
        if (width <= 0f) return
        val fit = (length / width).coerceIn(.8f, 1f)
        lyricInk.textSize *= fit
        val room = length - width * fit
        val offset = if (room >= 0f) room * (.5f + .45f * camera.sine)
            else room * (.5f - .5f * cos(seconds * 1.4f))
        canvas.drawTextOnPath(text, lyricPath, offset, -.5f * (lyricInk.ascent() + lyricInk.descent()), lyricInk)
    }

    private fun drawOrnament(canvas: Canvas, anchor: TreePoint, point: TreePoint,
        assets: TreeArt, opacity: Float) {
        val ball = point.style == ORNAMENT + Ornament.BAUBLE.ordinal
        val size = ((if (ball) .34f else .23f) + .14f * point.phase) * point.scale
        val facing = (camera.centerX - point.screenX) / point.scale
        val alpha = (255 * opacity * (.8f + .1f * point.distance + .05f * facing).coerceIn(.48f, 1f)).toInt()
        val objectY = point.screenY + size * .72f
        ink.color = GOLD
        ink.alpha = alpha
        ink.strokeWidth = point.scale * .014f
        val pin = anchor.screenY + .20f * point.scale
        if (camera.morph == 0f) {
            canvas.drawLine(anchor.screenX, pin, point.screenX, objectY - size * .62f, ink)
            canvas.drawCircle(anchor.screenX, pin, size * .12f, ink)
        }
        if (ball) {
            ink.style = Paint.Style.STROKE
            canvas.drawCircle(point.screenX, objectY - size * .78f, size * .17f, ink)
            ink.style = Paint.Style.FILL
        }
        canvas.save()
        canvas.translate(point.screenX, objectY)
        canvas.rotate((point.phase - .5f) * 30f)
        destination.set(-size, -size, size, size)
        val image = if (ball) assets.baubles[(point.phase * assets.baubles.size).toInt()]
            else assets.ornaments[point.style - ORNAMENT]
        canvas.drawBitmap(image, null, destination, ink)
        canvas.restore()
    }

    private fun drawStar(canvas: Canvas) {
        val pulse = .5f + .5f * sin(seconds * 2.7f)
        val radius = camera.unit * (.94f + .12f * pulse + .17f * exp(-min(bursts[0], bursts[1]) * 5))
        canvas.save()
        canvas.translate(camera.centerX, camera.starY)
        glow(canvas, 0f, 0f, radius * 2.85f, (145 + 80 * pulse).toInt(), whiteHalo)
        glow(canvas, 0f, 0f, radius * 1.43f, 255, whiteHalo)
        starShape.rewind()
        for (point in 0 until 10) {
            val angle = -Math.PI / 2 + TAU * point / 10 + seconds * .025f
            val reach = radius * if (point % 2 == 0) 1f else .43f
            val x = cos(angle).toFloat() * reach
            val y = sin(angle).toFloat() * reach
            if (point == 0) starShape.moveTo(x, y) else starShape.lineTo(x, y)
        }
        starShape.close()
        ink.style = Paint.Style.STROKE
        ink.color = -1
        ink.alpha = (205 + 50 * pulse).toInt()
        ink.strokeCap = Paint.Cap.ROUND
        ink.strokeJoin = Paint.Join.ROUND
        ink.strokeWidth = radius * .075f
        canvas.drawPath(starShape, ink)
        ink.alpha = (110 + 100 * pulse).toInt()
        ink.strokeWidth = radius * .024f
        canvas.drawPath(starShape, ink)
        ink.strokeWidth = radius * .018f
        for (ray in 0 until 10 step 2) {
            val angle = -Math.PI / 2 + TAU * ray / 10 + seconds * .025f
            ink.alpha = (70 + 100 * (.5f + .5f * sin(seconds * 3.6f + ray * 7.1f))).toInt()
            canvas.drawLine(0f, 0f, cos(angle).toFloat() * radius * 1.38f,
                sin(angle).toFloat() * radius * 1.38f, ink)
        }
        ink.style = Paint.Style.FILL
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

    private fun drawHook(canvas: Canvas, anchor: TreePoint, point: TreePoint, opacity: Float) {
        ink.color = GOLD
        ink.alpha = (opacity * 233).toInt()
        ink.strokeWidth = .021f * point.scale
        val hookY = point.screenY - CARD_HEIGHT * point.scale
        val pin = if (camera.morph == 0f) anchor.screenY + .20f * point.scale else hookY - .25f * point.scale
        canvas.drawLine(point.screenX, pin, point.screenX, point.screenY, ink)
        canvas.drawCircle(point.screenX, pin, .055f * point.scale, ink)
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

    private fun drawSheddingSnow(canvas: Canvas) {
        if (snow.shedAge >= SHED_SNOW_DURATION) return
        if (camera.morph >= 1f) return
        for (index in 0 until MAX_SHED_SNOW_CLUMPS) {
            val progress = snow.progress(index)
            if (progress <= 0f || progress >= 1f) continue
            val eased = progress * progress
            val x = camera.centerX + (shedX[index] + sin(seconds * 5f + index) * .13f) * camera.unit
            val y = camera.centerY + (shedY[index] + (snow.surface - shedY[index]) * eased) * camera.unit
            val radius = camera.unit * shedSize[index] * (.6f + snow.shedAmount * .6f) * (1f - .35f * progress)
            ink.color = 0xfff9fdff.toInt()
            ink.alpha = (255 * (1f - camera.morph)).toInt()
            canvas.drawCircle(x, y, radius, ink)
            canvas.drawCircle(x - radius * .72f, y + radius * .12f, radius * .58f, ink)
            canvas.drawCircle(x + radius * .67f, y + radius * .2f, radius * .52f, ink)
        }
    }
}
