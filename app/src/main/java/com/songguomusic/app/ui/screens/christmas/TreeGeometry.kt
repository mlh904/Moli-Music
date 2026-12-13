package com.songguomusic.app.ui.screens.christmas

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

// Native adaptation of Octy-10/xmas src/page.html (88eda72): R, z, spinY, aTree/aGalaxy.
// See THIRD_PARTY_NOTICES.md and assets/licenses/Octy-10-xmas-MIT.txt.
internal const val TAU = (2 * PI).toFloat()
internal const val TREE_HEIGHT = 9.8f
internal const val TREE_RADIUS = 3.8f
internal const val STAR_TOP = TREE_HEIGHT / 2 + .35f
internal const val DEPTH_BINS = 16

internal fun skirt(height: Float): Float =
    TREE_RADIUS * (1 - height) * (1 - .17f * sqrt(height * 6 % 1))

internal class TreePoint(
    val horizontal: Float, val vertical: Float, val depth: Float,
    val galaxyX: Float, val galaxyY: Float, val galaxyZ: Float,
    val style: Int, val phase: Float,
) {
    var screenX = 0f
    var screenY = 0f
    var scale = 0f
    var distance = 0f
    var next = -1

    fun project(camera: TreeCamera): Int {
        val mix = camera.morph
        val lateral = horizontal + (galaxyX - horizontal) * mix
        val forward = depth + (galaxyZ - depth) * mix
        val up = vertical + (galaxyY - vertical) * mix
        distance = forward * camera.cosine - lateral * camera.sine
        scale = camera.unit * 19f / (19f - distance)
        screenX = camera.centerX + (lateral * camera.cosine + forward * camera.sine) * scale
        screenY = camera.centerY - (up - distance * .075f) * scale
        return ((distance + 5f) * DEPTH_BINS / 10f).toInt().coerceIn(0, DEPTH_BINS - 1)
    }

    fun contains(touchX: Float, touchY: Float, tilt: Float): Boolean {
        if (scale <= 0f) return false
        val deltaX = (touchX - screenX) / scale
        val deltaY = (touchY - screenY) / scale
        val angle = tilt * TAU / 360f
        return abs(deltaX * cos(angle) + deltaY * sin(angle)) < .78f &&
            abs(deltaY * cos(angle) - deltaX * sin(angle)) < .93f
    }
}

internal class TreeCamera {
    var centerX = 0f
    var centerY = 0f
    var unit = 0f
    var sine = 0f
    var cosine = 1f
    var morph = 0f
    var yaw = 0f
    var zoom = 1f
    var pitchOffset = 0f

    fun frame(width: Float, height: Float, spread: Float) {
        centerX = width * .5f
        centerY = height * .47f + pitchOffset * height
        unit = minOf(width / 9.5f, height / 13.6f) * zoom
        cosine = cos(yaw)
        sine = sin(yaw)
        morph = spread * spread * (3f - 2f * spread)
    }
}

internal const val FOLIAGE = 0
internal const val RIBBON = 3
internal const val PEARL = 4
internal const val GLINT = 5
internal const val CARD = 6
internal const val PARTICLES = 1650

internal fun createTree(): Array<TreePoint> {
    val random = Random(1225)
    val rows = intArrayOf(0, 1, 2, 3, 1, 2, 3, 0, 1, 2, 3, 3)
    val slots = intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 2, 2, 2, 3)
    return Array(PARTICLES + MAX_CARDS) { index ->
        val phase = random.nextFloat()
        val angle: Float
        val height: Float
        val radius: Float
        val style: Int
        when {
            index >= PARTICLES -> {
                val card = index - PARTICLES
                val row = rows[card]
                height = .724f - row * .213f
                angle = (if (row % 2 == 0) -.5f else .56f) + slots[card] * TAU / intArrayOf(2, 3, 3, 4)[row]
                radius = skirt(height) + .38f
                style = CARD
            }
            index < 1100 -> {
                height = 1 - sqrt(random.nextFloat())
                angle = random.nextFloat() * TAU
                radius = skirt(height) * (if (index % 4 == 0) phase else .84f + phase * .19f)
                style = if (index % 19 == 0) GLINT else random.nextInt(3)
            }
            index < 1450 -> {
                height = .03f + .92f * (index - 1100) / 350f
                angle = height * TAU * 5.5f
                radius = TREE_RADIUS * (1 - height) + .075f
                style = RIBBON
            }
            else -> {
                height = ((index - 1450) / 40 + .002f) / 6
                angle = (index % 40) * TAU / 40 + height * 4
                radius = skirt(height) + .05f
                style = PEARL
            }
        }
        val galaxyRadius = if (style == CARD) 3.55f else .5f + random.nextFloat() * 6.8f
        val galaxyAngle = if (style == CARD) angle else (index % 130) * TAU / 130 + galaxyRadius * .38f
        val galaxyY = if (style == CARD) (height - .4f) * 12f else (random.nextFloat() - .5f) * 10f
        return@Array TreePoint(sin(angle) * radius, (height - .5f) * TREE_HEIGHT - .3f * radius / TREE_RADIUS,
            cos(angle) * radius, sin(galaxyAngle) * galaxyRadius, galaxyY, cos(galaxyAngle) * galaxyRadius,
            style, phase)
    }
}
