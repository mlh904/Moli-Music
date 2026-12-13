package com.songguomusic.app.ui.screens.christmas

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.text.TextPaint
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

private const val RISE = .62f
private const val BLOOM = 1.65f
private const val RAYS = 20
private const val INNER = 12
private const val CORE = 8
private const val SPARKS = RAYS + INNER + CORE
private const val CHAMPAGNE = 0xfffff4d9.toInt()

internal class FireworkPool(private val motion: Boolean) {
    class Shell {
        private companion object {
            val colors = intArrayOf(
                0xffff799c.toInt(), 0xffffcb72.toInt(), 0xff73f5cc.toInt(),
                0xff69ceff.toInt(), 0xffbf98ff.toInt(), 0xffff8ddc.toInt(),
            )
        }

        var age = RISE + BLOOM
        var manual = false
        val active get() = age < riseTime + BLOOM
        var riseTime = RISE
        var startY = .94f
        var targetX = 0f
        var targetY = 0f
        var radius = 0f
        var color = 0
        var accent = 0
        val horizontal = FloatArray(SPARKS)
        val vertical = FloatArray(SPARKS)

        fun reset(horizontalFraction: Float, verticalFraction: Float, random: Random) {
            age = 0f
            targetX = horizontalFraction
            targetY = verticalFraction
            startY = (targetY + .12f).coerceIn(.94f, .995f)
            riseTime = min(RISE, .16f + (startY - targetY) * .88f)
            val inset = min(targetX, 1f - targetX)
            radius = min((inset - .008f).coerceAtLeast(.09f), .122f + random.nextFloat() * .035f)
            val hue = random.nextInt(colors.size)
            color = colors[hue]
            accent = colors[(hue + random.nextInt(1, 4)) % colors.size]
            seedRing(0, RAYS, .82f, random)
            seedRing(RAYS, INNER, .52f, random)
            seedRing(RAYS + INNER, CORE, .24f, random)
        }

        private fun seedRing(start: Int, count: Int, base: Float, random: Random) {
            val phase = random.nextFloat() * TAU
            for (index in 0 until count) {
                val angle = phase + TAU * (index + random.nextFloat() * .34f) / count
                val reach = base + random.nextFloat() * .18f
                horizontal[start + index] = cos(angle) * reach
                vertical[start + index] = sin(angle) * reach
            }
        }
    }

    val shells = Array(3) { Shell() }
    private val random = Random(2412)
    private var next = 0
    private var nextLeft = true
    private var countdown = 1.6f

    fun advance(delta: Float) {
        if (!delta.isFinite() || delta <= 0f) return
        for (shell in shells) if (shell.active) shell.age += delta
        if (!motion) return
        countdown -= delta
        if (countdown <= 0f) {
            val edge = .15f + .09f * random.nextFloat()
            val height = .17f + .16f * random.nextFloat()
            val inset = min(edge, .30f - .34f * height)
            fire(if (nextLeft) inset else 1f - inset, height, manual = false)
        }
    }

    fun launch(xFraction: Float, yFraction: Float) {
        if (!xFraction.isFinite() || !yFraction.isFinite()) return
        fire(xFraction.coerceIn(.04f, .96f), yFraction.coerceIn(.04f, .96f), manual = true)
    }

    private fun fire(xFraction: Float, yFraction: Float, manual: Boolean) {
        shells[next].manual = manual
        shells[next].reset(xFraction, yFraction, random)
        next = (next + 1) % shells.size
        nextLeft = if (xFraction == .5f) !nextLeft else xFraction > .5f
        countdown = 3.4f + 1.8f * random.nextFloat()
    }
}

internal class WinterSky(private val motion: Boolean) {
    private val fireworks = FireworkPool(motion)
    private val ink = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND }
    private val backdrop = createWinterBackdrop()
    private val backdropRect = RectF()
    private val backdropPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val halo = Paint().apply {
        shader = RadialGradient(0f, 0f, 1f, intArrayOf(CHAMPAGNE, 0x80ffcf93.toInt(), 0x00ffad68),
            floatArrayOf(0f, .2f, 1f), Shader.TileMode.CLAMP)
    }
    private val heads = FloatArray(RAYS * 2)
    private val tails = FloatArray(RAYS * 4)
    private val wisps = FloatArray(RAYS * 4)

    private class SnowLayer(val count: Int, val size: Float, speed: Float, val tint: Int, random: Random) {
        val start = FloatArray(count) { random.nextFloat() }
        val phase = FloatArray(count) { random.nextFloat() }
        val fall = FloatArray(count) { random.nextFloat() }
        val rate = FloatArray(count) { speed * (.75f + random.nextFloat() * .5f) }
        val points = FloatArray(count * 2)
    }

    private val snow = Random(1224).let { random ->
        arrayOf(
            SnowLayer(84, .0026f, .032f, 0x61badbf8, random),
            SnowLayer(46, .0042f, .058f, 0x97e6f6ff.toInt(), random),
            SnowLayer(18, .0065f, .092f, 0xd7fff9ec.toInt(), random),
            SnowLayer(8, .016f, .077f, 0xb6e3faff.toInt(), random),
        )
    }
    private val crystal = FloatArray(6 * 12).apply {
        for (arm in 0 until 6) {
            val angle = arm * TAU / 6
            val alongX = cos(angle)
            val alongY = sin(angle)
            val offset = arm * 12
            this[offset + 2] = alongX
            this[offset + 3] = alongY
            for (branch in 0..1) {
                val base = offset + 4 + branch * 4
                val side = if (branch == 0) .23f else -.23f
                this[base] = alongX * .55f
                this[base + 1] = alongY * .55f
                this[base + 2] = alongX * .78f - alongY * side
                this[base + 3] = alongY * .78f + alongX * side
            }
        }
    }

    fun advance(delta: Float) {
        fireworks.advance(delta)
        if (!motion || !delta.isFinite() || delta <= 0f) return
        for (layer in snow) {
            for (index in 0 until layer.count) {
                layer.fall[index] = (layer.fall[index] + delta * layer.rate[index]) % 1f
            }
        }
    }

    fun launch(xFraction: Float, yFraction: Float) = fireworks.launch(xFraction, yFraction)

    fun drawManualFireworks(canvas: Canvas, width: Float, height: Float) = drawFireworks(canvas, width, height, true)

    private fun drawFireworks(canvas: Canvas, width: Float, height: Float, manual: Boolean) {
        val unit = min(width, height)
        if (unit <= 0f || !width.isFinite() || !height.isFinite()) return
        for (shell in fireworks.shells) {
            if (!shell.active || shell.manual != manual) continue
            val centerX = shell.targetX * width
            val centerY = shell.targetY * height
            if (shell.age < shell.riseTime) {
                drawRocket(canvas, shell, centerX, centerY, height, unit)
            } else {
                drawBloom(canvas, shell, centerX, centerY, unit)
            }
        }
    }

    fun drawBackground(canvas: Canvas, width: Float, height: Float) {
        backdropRect.set(0f, 0f, width, height)
        canvas.drawBitmap(backdrop, null, backdropRect, backdropPaint)
        drawFireworks(canvas, width, height, false)
        val unit = min(width, height)
        for (layer in snow) {
            val size = unit * layer.size
            val driftRange = min(size * 5f, .042f * unit)
            val crystals = layer === snow.last()
            ink.color = layer.tint
            ink.strokeWidth = if (crystals) .095f else size
            for (index in 0 until layer.count) {
                val fall = layer.fall[index]
                val phase = layer.phase[index]
                val drift = sin(TAU * (phase + fall * 1.7f)) * driftRange
                val left = layer.start[index] * width + drift
                val top = fall * (height + size * 2) - size
                if (crystals) {
                    canvas.save()
                    canvas.translate(left, top)
                    canvas.rotate(phase * 360f + fall * if (index % 2 == 0) 210f else -160f)
                    val radius = size * (.72f + phase * .48f)
                    canvas.scale(radius, radius)
                    canvas.drawLines(crystal, ink)
                    canvas.drawCircle(0f, 0f, .14f, ink)
                    canvas.restore()
                } else {
                    layer.points[index * 2] = left
                    layer.points[index * 2 + 1] = top
                }
            }
            if (!crystals) canvas.drawPoints(layer.points, ink)
        }
    }

    private companion object {
        fun createWinterBackdrop(): Bitmap {
            val bitmap = Bitmap.createBitmap(480, 800, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            val base = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(235f, 300f, 700f,
                    intArrayOf(0xff174b43.toInt(), 0xff0c302e.toInt(), 0xff061922.toInt()),
                    floatArrayOf(0f, .52f, 1f), Shader.TileMode.CLAMP)
            }
            canvas.drawRect(0f, 0f, 480f, 800f, base)
            val vignette = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(240f, 390f, 620f,
                    intArrayOf(0x00020c11, 0x00020c11, 0xa800090e.toInt()),
                    floatArrayOf(0f, .58f, 1f), Shader.TileMode.CLAMP)
            }
            canvas.drawRect(0f, 0f, 480f, 800f, vignette)
            val words = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0x3bffe7bc
                textSize = 17f
                typeface = android.graphics.Typeface.create("serif", android.graphics.Typeface.ITALIC)
            }
            listOf("MAGIC" to (39f to 250f), "JOY" to (390f to 330f),
                "LOVE" to (25f to 560f), "MEMORIES" to (330f to 660f)).forEach { (label, point) ->
                canvas.drawText(label, point.first, point.second, words)
            }
            val bubbles = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0x22d9f6e6
                style = Paint.Style.STROKE
                strokeWidth = 1f
            }
            for (index in 0 until 18) {
                val x = (index * 83 % 457) + 12f
                val y = (index * 137 % 775) + 12f
                val radius = 2.5f + (index % 4) * 1.6f
                canvas.drawCircle(x, y, radius, bubbles)
            }
            return bitmap
        }
    }

    private fun glow(canvas: Canvas, left: Float, top: Float, radius: Float, alpha: Int) {
        canvas.save()
        canvas.translate(left, top)
        canvas.scale(radius, radius)
        halo.alpha = alpha
        canvas.drawCircle(0f, 0f, 1f, halo)
        canvas.restore()
    }

    private fun drawRocket(canvas: Canvas, shell: FireworkPool.Shell, centerX: Float, centerY: Float,
        height: Float, unit: Float) {
        val remaining = 1f - shell.age / shell.riseTime
        val rise = height * shell.startY - centerY
        val drift = min(.09f * unit, rise * .28f)
        val offset = when {
            shell.targetX < .1f || shell.targetX in .5f..0.9f -> drift
            else -> -drift
        }
        val headX = centerX + offset * remaining
        val headY = centerY + rise * remaining * (.32f + .68f * remaining)
        var left = headX
        var top = headY
        for (step in 1..7) {
            val time = min(1f, remaining + step * .023f)
            val endX = centerX + offset * time
            val endY = centerY + rise * time * (.32f + .68f * time)
            ink.color = if (step < 3) CHAMPAGNE else shell.color
            ink.alpha = (8 - step) * 30
            ink.strokeWidth = unit * .00056f * (9 - step)
            canvas.drawLine(left, top, endX, endY, ink)
            left = endX
            top = endY
            if (time == 1f) break
        }
        glow(canvas, headX, headY, unit * .023f, 175)
        ink.color = CHAMPAGNE
        canvas.drawCircle(headX, headY, unit * .004f, ink)
    }

    private fun drawBloom(canvas: Canvas, shell: FireworkPool.Shell, centerX: Float, centerY: Float, unit: Float) {
        val progress = (shell.age - shell.riseTime) / BLOOM
        val radius = shell.radius * unit
        if (progress < .18f) {
            glow(canvas, centerX, centerY, radius * (.24f + progress * 2), (230 * (1 - progress / .18f)).toInt())
        }
        drawRing(canvas, shell, centerX, centerY, radius, progress, 0, RAYS, shell.color)
        drawRing(canvas, shell, centerX, centerY, radius, progress * 1.13f, RAYS, INNER, shell.accent)
        drawRing(canvas, shell, centerX, centerY, radius, progress * 1.42f, RAYS + INNER, CORE, CHAMPAGNE)
    }

    private fun reach(time: Float): Float {
        val remaining = 1f - time
        return 1f - remaining * remaining * remaining
    }

    private fun drawRing(canvas: Canvas, shell: FireworkPool.Shell, centerX: Float, centerY: Float,
        radius: Float, time: Float, start: Int, count: Int, color: Int) {
        if (time >= 1f) return
        val mid = (time - .052f).coerceAtLeast(0f)
        val end = (time - .13f).coerceAtLeast(0f)
        val headReach = radius * reach(time)
        val tailReach = radius * reach(mid)
        val wispReach = radius * reach(end)
        val gravity = radius * .42f
        val headY = centerY + gravity * time * time
        val tailY = centerY + gravity * mid * mid
        val wispY = centerY + gravity * end * end
        for (index in 0 until count) {
            val across = shell.horizontal[start + index]
            val down = shell.vertical[start + index]
            val base = index * 4
            heads[index * 2] = centerX + across * headReach
            heads[index * 2 + 1] = headY + down * headReach
            tails[base] = heads[index * 2]
            tails[base + 1] = heads[index * 2 + 1]
            tails[base + 2] = centerX + across * tailReach
            tails[base + 3] = tailY + down * tailReach
            wisps[base] = tails[base + 2]
            wisps[base + 1] = tails[base + 3]
            wisps[base + 2] = centerX + across * wispReach
            wisps[base + 3] = wispY + down * wispReach
        }
        val fade = min(1f, (1f - time) * 1.65f)
        ink.color = color
        ink.strokeWidth = radius * .012f
        ink.alpha = (64 * fade).toInt()
        canvas.drawLines(wisps, 0, count * 4, ink)
        ink.strokeWidth = radius * .021f
        ink.alpha = (164 * fade).toInt()
        canvas.drawLines(tails, 0, count * 4, ink)
        ink.strokeWidth = radius * .082f
        ink.alpha = (44 * fade).toInt()
        canvas.drawPoints(heads, 0, count * 2, ink)
        ink.strokeWidth = radius * (.018f + .024f * fade)
        ink.alpha = (248 * fade).toInt()
        canvas.drawPoints(heads, 0, count * 2, ink)
    }
}
