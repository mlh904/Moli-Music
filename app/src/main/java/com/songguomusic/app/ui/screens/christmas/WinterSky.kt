package com.songguomusic.app.ui.screens.christmas

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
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
internal const val MAX_FALLING_SNOW = 180

internal class FireworkPool(private val motion: Boolean) {
    class Shell {
        private companion object {
            val colors = intArrayOf(
                0xffffbcaf.toInt(), 0xffffd28a.toInt(), 0xffa7efdf.toInt(),
                0xff9adfff.toInt(), 0xffc5c4ff.toInt(), 0xffffccdb.toInt(),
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
            startY = (targetY + .12f).coerceIn(.94f, 1f)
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
        fire(xFraction.coerceIn(0f, 1f), yFraction.coerceIn(0f, 1f), manual = true)
    }

    private fun fire(xFraction: Float, yFraction: Float, manual: Boolean) {
        shells[next].manual = manual
        shells[next].reset(xFraction, yFraction, random)
        next = (next + 1) % shells.size
        nextLeft = if (xFraction == .5f) !nextLeft else xFraction > .5f
        countdown = 3.4f + 1.8f * random.nextFloat()
    }
}

internal class SnowLayer(
    val count: Int, val size: Float, speed: Float, val sway: Float, val tint: Int, random: Random,
) {
    val start = FloatArray(count) { random.nextFloat() }
    val phase = FloatArray(count) { random.nextFloat() }
    val fall = FloatArray(count) { random.nextFloat() }
    val rate = FloatArray(count) { speed * (.88f + random.nextFloat() * .24f) }
    val points = FloatArray(count * 2)

    fun advance(delta: Float) {
        if (!delta.isFinite() || delta <= 0f) return
        for (index in 0 until count) {
            fall[index] = (fall[index] + delta * rate[index]) % 1f
        }
    }

    fun drift(index: Int): Float {
        val angle = TAU * (phase[index] + fall[index] * 2f)
        return sway * (.76f * sin(angle) + .24f * sin(angle * 2f + TAU * start[index]))
    }
}

internal fun snowLayers(): Array<SnowLayer> {
    val random = Random(1224)
    return arrayOf(
        SnowLayer(72, .0035f, .032f, .012f, 0x61badbf8, random),
        SnowLayer(48, .006f, .058f, .025f, 0x97e6f6ff.toInt(), random),
        SnowLayer(36, .009f, .085f, .04f, 0xbdf4fbff.toInt(), random),
        SnowLayer(24, .016f, .115f, .056f, 0xbbe3faff.toInt(), random),
    )
}

internal class WinterSky(private val motion: Boolean) {
    private val polarNight = PolarNight()
    private val fireworks = FireworkPool(motion)
    private val ink = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND }
    private val halo = Paint().apply {
        shader = RadialGradient(0f, 0f, 1f, intArrayOf(CHAMPAGNE, 0x80ffcf93.toInt(), 0x00ffad68),
            floatArrayOf(0f, .2f, 1f), Shader.TileMode.CLAMP)
    }
    private val heads = FloatArray(RAYS * 2)
    private val tails = FloatArray(RAYS * 4)
    private val wisps = FloatArray(RAYS * 4)

    private val snow = snowLayers()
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
        if (!motion) return
        polarNight.advance(delta)
        for (layer in snow) layer.advance(delta)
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

    fun drawBackground(canvas: Canvas, width: Float, height: Float, camera: TreeCamera) {
        if (!width.isFinite() || !height.isFinite() || width <= 0f || height <= 0f) return
        polarNight.drawSky(canvas, width, height, camera.centerY, camera.sceneUnit)
        drawFireworks(canvas, width, height, false)
        polarNight.drawLandscape(canvas)
        drawSnow(canvas, width, height, false)
    }

    fun drawForeground(canvas: Canvas, width: Float, height: Float) = drawSnow(canvas, width, height, true)

    private fun drawSnow(canvas: Canvas, width: Float, height: Float, foreground: Boolean) {
        val unit = min(width, height)
        for (level in snow.indices) {
            if ((level >= 2) != foreground) continue
            val layer = snow[level]
            val size = unit * layer.size
            val crystals = layer === snow.last()
            ink.color = layer.tint
            ink.strokeWidth = if (crystals) .13f else size
            val count = if (unit < 720f) layer.count * 2 / 3 else layer.count
            for (index in 0 until count) {
                val fall = layer.fall[index]
                val phase = layer.phase[index]
                val drift = layer.drift(index) * unit
                val left = layer.start[index] * width + drift
                val top = fall * (height + size * 2) - size
                if (crystals) {
                    canvas.save()
                    canvas.translate(left, top)
                    canvas.rotate(phase * 360f + fall * if (index % 2 == 0) 210f else -160f)
                    val radius = size * (.72f + phase * .48f)
                    canvas.scale(radius, radius)
                    ink.alpha = 34
                    canvas.drawCircle(0f, 0f, 1.16f, ink)
                    ink.alpha = 143
                    canvas.drawLines(crystal, ink)
                    canvas.drawCircle(0f, 0f, .14f, ink)
                    canvas.restore()
                } else {
                    layer.points[index * 2] = left
                    layer.points[index * 2 + 1] = top
                }
            }
            if (!crystals) canvas.drawPoints(layer.points, 0, count * 2, ink)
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
        val drift = (rise * .28f).coerceIn(.045f * unit, .09f * unit)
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
        if (progress < .24f) {
            val flash = 1f - progress / .24f
            glow(canvas, centerX, centerY, radius * (.32f + progress * 2), (245 * flash).toInt())
            ink.color = CHAMPAGNE
            ink.alpha = (255 * flash).toInt()
            canvas.drawCircle(centerX, centerY, radius * .075f * flash, ink)
        }
        drawRing(canvas, shell, centerX, centerY, radius, progress, 0, RAYS, shell.color)
        drawRing(canvas, shell, centerX, centerY, radius, (progress - .055f) * 1.13f, RAYS, INNER, shell.accent)
        drawRing(canvas, shell, centerX, centerY, radius, (progress - .11f) * 1.42f, RAYS + INNER, CORE, CHAMPAGNE)
    }

    private fun reach(time: Float): Float {
        val remaining = 1f - time
        return 1f - remaining * remaining * remaining
    }

    private fun drawRing(canvas: Canvas, shell: FireworkPool.Shell, centerX: Float, centerY: Float,
        radius: Float, time: Float, start: Int, count: Int, color: Int) {
        if (time < 0f || time >= 1f) return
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
        if (start == 0) {
            ink.color = CHAMPAGNE
            ink.strokeWidth = radius * .018f
            ink.alpha = ((170f + 70f * cos(TAU * time * 5f)) * fade).toInt()
            canvas.drawPoints(heads, 0, count * 2, ink)
        }
    }
}
