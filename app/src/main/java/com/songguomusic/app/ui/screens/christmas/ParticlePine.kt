package com.songguomusic.app.ui.screens.christmas

import android.graphics.Canvas
import android.graphics.Paint
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

internal const val PINE_COUNT = 7200

internal class PineDust(random: Random, index: Int) {
    private val rim = index % 7 == 0
    val height = if (rim) (random.nextInt(TIERS) + random.nextFloat() * .075f) / TIERS
        else 1f - sqrt(random.nextFloat())
    private val angle = random.nextFloat() * TAU
    private val shell = if (rim) 1f else .24f + .8f * sqrt(random.nextFloat())
    private val radius = skirt(height) * shell
    val point: TreePoint
    val phaseSin: Float
    val phaseCos: Float
    init {
        val reach = 1f + random.nextFloat() * 6.3f
        val turn = angle + reach * .38f
        point = TreePoint(sin(angle) * radius, (height - .5f) * TREE_HEIGHT, cos(angle) * radius,
            sin(turn) * reach, (random.nextFloat() - .5f) * 10f, cos(turn) * reach, 0, 0f)
        val phase = height * 14f + angle * 2f + random.nextFloat() * 2.6f
        phaseSin = sin(phase)
        phaseCos = cos(phase)
    }
    val tint = when {
        rim -> 3
        shell < .67f -> 0
        index % 13 == 0 -> 4
        height + random.nextFloat() * .56f > .65f -> 2
        else -> 1
    }
}

internal class ParticlePine {
    private val random = Random(71125)
    private val dust = Array(PINE_COUNT) { PineDust(random, it) }
    private val colors = intArrayOf(0xffea8049.toInt(), 0xffff9c93.toInt(), 0xffffd893.toInt(),
        0xfffff4da.toInt(), 0xff96ebf9.toInt())
    private val batches = Array(colors.size * 4) { batch ->
        FloatArray(2 * dust.count { it.tint == batch % colors.size })
    }
    private val counts = IntArray(batches.size)
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND }

    fun draw(canvas: Canvas, camera: TreeCamera, seconds: Float, compact: Boolean) {
        val fade = (1f - camera.morph) * (1f - camera.morph)
        if (fade == 0f) return
        counts.fill(0)
        val count = if (compact) PINE_COUNT * 2 / 3 else PINE_COUNT
        val waveSin = sin(seconds * 1.52f)
        val waveCos = cos(seconds * 1.52f)
        for (index in 0 until count) {
            val mote = dust[index]
            val point = mote.point
            point.project(camera)
            val wave = mote.phaseSin * waveCos - mote.phaseCos * waveSin
            val light = wave + point.distance * .49f
            val level = ((light + 1.35f) * 1.32f).toInt().coerceIn(0, 3)
            val batch = level * colors.size + mote.tint
            val offset = counts[batch]
            batches[batch][offset] = point.screenX
            batches[batch][offset + 1] = point.screenY
            counts[batch] = offset + 2
        }
        val size = camera.unit * if (compact) .039f else .033f
        for (batch in batches.indices) {
            val level = batch / colors.size
            val diameter = size * (.72f + .23f * level)
            paint.color = colors[batch % colors.size]
            if (level == 3) {
                paint.strokeWidth = diameter * 4.1f
                paint.alpha = (19 * fade).toInt()
                canvas.drawPoints(batches[batch], 0, counts[batch], paint)
                paint.strokeWidth = diameter * 2.1f
                paint.alpha = (53 * fade).toInt()
                canvas.drawPoints(batches[batch], 0, counts[batch], paint)
            }
            paint.strokeWidth = diameter
            paint.alpha = ((64 + 63 * level) * fade).toInt()
            canvas.drawPoints(batches[batch], 0, counts[batch], paint)
        }
    }
}
