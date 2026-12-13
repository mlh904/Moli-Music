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
internal const val STAR_TOP = TREE_HEIGHT / 2 + .28f
internal const val DEPTH_BINS = 128
internal const val CARD_WIDTH = .72f
internal const val CARD_HEIGHT = .86f

internal fun withinTapLimits(travel: Float, slop: Float, durationMs: Long) = travel <= slop && durationMs <= 320L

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
        val focal = 29f - 10f * mix
        scale = camera.unit * focal / (focal - distance)
        screenX = camera.centerX + (lateral * camera.cosine + forward * camera.sine) * scale
        val horizon = -3.5f * (1f - mix)
        screenY = camera.centerY - horizon * camera.unit - (up - horizon - distance * .025f) * scale
        return ((distance + 8f) * DEPTH_BINS / 16f).toInt().coerceIn(0, DEPTH_BINS - 1)
    }

    fun contains(touchX: Float, touchY: Float, tilt: Float): Boolean {
        if (scale <= 0f) return false
        val deltaX = (touchX - screenX) / scale
        val deltaY = (touchY - screenY) / scale
        val angle = tilt * TAU / 360f
        return abs(deltaX * cos(angle) + deltaY * sin(angle)) < CARD_WIDTH &&
            abs(deltaY * cos(angle) - deltaX * sin(angle)) < CARD_HEIGHT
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
    val starY get() = centerY - STAR_TOP * unit

    fun hitsStar(touchX: Float, touchY: Float, minRadius: Float): Boolean {
        val radius = maxOf(minRadius, unit * 1.08f)
        val dx = touchX - centerX
        val dy = touchY - starY
        return dx * dx + dy * dy <= radius * radius
    }

    fun transform(horizontal: Float, vertical: Float, factor: Float, width: Int, height: Int) {
        yaw = (yaw + horizontal / width.coerceAtLeast(1) * TAU) % TAU
        zoom = (zoom * factor).coerceIn(.68f, 2.15f)
        pitchOffset = (pitchOffset + vertical / height.coerceAtLeast(1)).coerceIn(-.56f, .56f)
    }

    fun frame(width: Float, height: Float, spread: Float) {
        centerX = width * .5f
        centerY = height * .47f + pitchOffset * height
        unit = minOf(width / 9.5f, height / 13.6f) * zoom
        cosine = cos(yaw)
        sine = sin(yaw)
        morph = spread * spread * (3f - 2f * spread)
    }
}

internal class DepthOrder(private val points: Array<TreePoint>) {
    val heads = IntArray(DEPTH_BINS) { -1 }

    fun insert(index: Int, bin: Int) {
        val point = points[index]
        var previous = -1
        var cursor = heads[bin]
        while (cursor >= 0 && points[cursor].distance <= point.distance) {
            previous = cursor
            cursor = points[cursor].next
        }
        point.next = cursor
        if (previous < 0) heads[bin] = index else points[previous].next = index
    }
}

internal const val RIBBON = 3
internal const val GLINT = 4
internal const val CARD = 5
internal const val ORNAMENT = 6
internal const val TREE_SPARKS = 120
internal const val GALAXY_SPARKS = 600
internal const val GARLAND = 240
internal const val PARTICLES = GALAXY_SPARKS + GARLAND
internal const val FIRST_ORNAMENT = PARTICLES + MAX_CARDS

internal fun createTree(): Array<TreePoint> {
    val random = Random(1225)
    val rows = intArrayOf(0, 1, 2, 3, 1, 2, 3, 0, 1, 2, 3, 3)
    val slots = intArrayOf(0, 0, 0, 0, 1, 1, 1, 1, 2, 2, 2, 3)
    val counts = intArrayOf(2, 3, 3, 4)
    val ringSizes = intArrayOf(4, 5, 7, 9, 11)
    return Array(FIRST_ORNAMENT + ringSizes.sum()) { index ->
        val phase = random.nextFloat()
        val angle: Float
        val height: Float
        val radius: Float
        val style: Int
        when {
            index >= FIRST_ORNAMENT -> {
                val ornament = index - FIRST_ORNAMENT
                var slot = ornament
                var ring = 0
                while (slot >= ringSizes[ring]) slot -= ringSizes[ring++]
                height = .87f - ring * .214f + .024f * (phase - .5f)
                angle = (slot + .35f) * TAU / ringSizes[ring] + ring * 1.45f
                radius = TREE_RADIUS * (1 - height) + .23f
                style = ORNAMENT + if (slot % 3 == 0) Ornament.BAUBLE.ordinal else ornament % Ornament.entries.size
            }
            index >= PARTICLES -> {
                val card = index - PARTICLES
                val row = rows[card]
                height = .74f - row * .21f
                angle = (if (row % 2 == 0) -.5f else .56f) + slots[card] * TAU / counts[row]
                radius = TREE_RADIUS * (1 - height) + .42f
                style = CARD
            }
            index < GALAXY_SPARKS -> {
                height = 1 - sqrt(random.nextFloat())
                angle = random.nextFloat() * TAU
                radius = skirt(height) + .17f
                style = if (index % 4 == 0) GLINT else random.nextInt(3)
            }
            else -> {
                val winding = (index - GALAXY_SPARKS) / 48f
                height = .025f + .184f * winding
                angle = winding * TAU + .9f
                radius = TREE_RADIUS * (1 - height) + .16f
                style = RIBBON
            }
        }
        val galaxyRadius = if (style == CARD) 3.55f else .5f + random.nextFloat() * 6.8f
        val galaxyAngle = if (style == CARD) angle else (index % 130) * TAU / 130 + galaxyRadius * .38f
        val galaxyY = if (style == CARD) (height - .4f) * 12f else (random.nextFloat() - .5f) * 10f
        return@Array TreePoint(sin(angle) * radius, (height - .5f) * TREE_HEIGHT,
            cos(angle) * radius, sin(galaxyAngle) * galaxyRadius, galaxyY, cos(galaxyAngle) * galaxyRadius,
            style, phase)
    }
}
