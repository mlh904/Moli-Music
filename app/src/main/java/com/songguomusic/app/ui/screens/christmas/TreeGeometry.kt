package com.songguomusic.app.ui.screens.christmas

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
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
internal const val GARLAND_SAMPLES_PER_TURN = 48
internal const val ORNAMENT_COUNT = 24
internal const val CARD_SCALE = .64f

internal fun withinTapLimits(travel: Float, slop: Float, durationMs: Long) = travel <= slop && durationMs <= 320L

internal fun skirt(height: Float): Float =
    TREE_RADIUS * (1 - height) * (1 - .17f * sqrt(height * 6 % 1))

internal class TreePoint(
    val horizontal: Float, val vertical: Float, val depth: Float,
    val galaxyX: Float, val galaxyY: Float, val galaxyZ: Float,
    val style: Int, val phase: Float, val anchor: Int = -1,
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
        return abs(deltaX * cos(angle) + deltaY * sin(angle)) < CARD_WIDTH * CARD_SCALE &&
            abs(deltaY * cos(angle) - deltaX * sin(angle)) < CARD_HEIGHT * CARD_SCALE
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
    private var velocity = 0f
    private var sinceDrag = 0f
    var touching = false
        set(value) {
            if (value || sinceDrag > .09f) velocity = 0f
            field = value
        }

    fun coast(delta: Float) {
        sinceDrag += delta
        if (touching) return
        val damping = exp(-5f * delta)
        yaw = (yaw + velocity * (1f - damping) / 5f) % TAU
        velocity *= damping
    }
    val starY get() = centerY - STAR_TOP * unit

    fun hitsStar(touchX: Float, touchY: Float, minRadius: Float): Boolean {
        val radius = maxOf(minRadius, unit * 1.08f)
        val dx = touchX - centerX
        val dy = touchY - starY
        return dx * dx + dy * dy <= radius * radius
    }

    fun hitsTree(touchX: Float, touchY: Float): Boolean {
        if (unit <= 0f || morph >= .45f) return false
        val localX = abs((touchX - centerX) / unit)
        val localY = (touchY - centerY) / unit
        if (localX <= .4f && localY in 4.9f..5.7f) return true
        for (tier in 0 until TIERS) {
            val hem = tierHem(tier)
            val top = tierTop(tier)
            val across = localX / tierWidth(tier)
            if (across > 1f || localY > branchEdge(hem, across) + .14f) continue
            if (localY >= top + (hem - top) * across - .12f) return true
        }
        return false
    }

    fun transform(horizontal: Float, factor: Float, width: Int) {
        val rotation = horizontal / width.coerceAtLeast(1) * TAU
        velocity = if (factor != 1f || abs(rotation) < .001f) 0f else
            (.35f * velocity + .65f * rotation / sinceDrag.coerceIn(.012f, .04f)).coerceIn(-4f, 4f)
        sinceDrag = 0f
        yaw = (yaw + rotation) % TAU
        zoom = (zoom * factor).coerceIn(.68f, 2.15f)
    }

    var sceneUnit = 0f
        private set

    fun frame(width: Float, height: Float, spread: Float, top: Float = 0f, bottom: Float = 0f) {
        val available = (height - top - bottom).coerceAtLeast(1f)
        centerX = width * .5f
        centerY = top + available * .47f
        sceneUnit = minOf(width / 9.5f, available / 13.6f)
        unit = sceneUnit * zoom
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
internal const val TREE_SPARKS = 72
internal const val GALAXY_SPARKS = 600
internal const val GARLAND = 240
internal const val PARTICLES = GALAXY_SPARKS + GARLAND
internal const val FIRST_ORNAMENT = PARTICLES + MAX_CARDS

internal fun ribbonWinding(sample: Int): Float = sample / GARLAND_SAMPLES_PER_TURN.toFloat()

internal const val TIERS = 6
internal fun tierWidth(tier: Int) = 3.94f - tier * .604f
internal fun tierHem(tier: Int) = 4.94f - tier * 1.636f
internal fun tierTop(tier: Int) = if (tier == TIERS - 1) -TREE_HEIGHT / 2 else tierHem(tier) - 3.38f
internal fun branchEdge(hem: Float, across: Float) = hem + .33f * (1f - across * across)

private val cardNodes = intArrayOf(140, 86, 50, 154, 98, 38, 126, 74, 26, 112, 62, 14)
private val ornamentNodes = intArrayOf(5, 9, 20, 32, 44, 56, 68, 80, 92, 105, 119, 133,
    147, 161, 168, 175, 182, 189, 196, 203, 211, 219, 227, 235)

internal fun lightString(compact: Boolean): Array<TreePoint> {
    val count = if (compact) 56 else 80
    return Array(count) { index ->
        val fraction = index.toFloat() / (count - 1)
        val height = .035f + .875f * (1f - sqrt(1f - .96f * fraction)) / .8f
        val angle = spiralAngle((height - .065f) / .174f + .48f)
        val radius = spiralRadius(height) - .045f
        TreePoint(sin(angle) * radius, (height - .5f) * TREE_HEIGHT, cos(angle) * radius,
            0f, 0f, 0f, index % 4, index * 2.4f)
    }
}

internal fun spiralHeight(winding: Float): Float = .065f + .174f * winding

internal fun satinWidth(vertical: Float) = .275f - .11f * ((vertical + 1f) / 5f).coerceIn(0f, 1f)

internal fun spiralAngle(winding: Float): Float = winding * TAU + .9f

internal fun spiralRadius(height: Float) = TREE_RADIUS * (1 - height) * .92f + .09f

internal fun createTree(): Array<TreePoint> {
    val random = Random(1225)
    return Array(FIRST_ORNAMENT + ORNAMENT_COUNT) { index ->
        val phase = random.nextFloat()
        val angle: Float
        val height: Float
        val radius: Float
        val style: Int
        val anchor = when {
            index >= FIRST_ORNAMENT -> GALAXY_SPARKS + ornamentNodes[index - FIRST_ORNAMENT]
            index >= PARTICLES -> GALAXY_SPARKS + cardNodes[index - PARTICLES]
            else -> -1
        }
        when {
            anchor >= 0 -> {
                val winding = ribbonWinding(anchor - GALAXY_SPARKS)
                val anchorHeight = spiralHeight(winding)
                height = anchorHeight - if (index < FIRST_ORNAMENT) .072f else .018f
                angle = spiralAngle(winding)
                radius = spiralRadius(anchorHeight)
                val ornament = index - FIRST_ORNAMENT
                style = if (ornament < 0) CARD else ORNAMENT +
                    if (ornament % 3 == 0) Ornament.BAUBLE.ordinal else ornament % Ornament.entries.size
            }
            index < GALAXY_SPARKS -> {
                height = 1 - sqrt(random.nextFloat())
                angle = random.nextFloat() * TAU
                radius = skirt(height) + .17f
                style = if (index % 4 == 0) GLINT else random.nextInt(3)
            }
            else -> {
                val winding = ribbonWinding(index - GALAXY_SPARKS)
                height = spiralHeight(winding)
                angle = spiralAngle(winding)
                radius = spiralRadius(height)
                style = RIBBON
            }
        }
        val galaxyRadius = if (style == CARD) 3.55f else .5f + random.nextFloat() * 6.8f
        val galaxyAngle = if (style == CARD) (index - PARTICLES) * 2.4f else (index % 130) * TAU / 130 + galaxyRadius * .38f
        val galaxyY = if (style == CARD) ((index - PARTICLES) % 4 - 1.5f) * 2.45f else (random.nextFloat() - .5f) * 10f
        return@Array TreePoint(sin(angle) * radius, (height - .5f) * TREE_HEIGHT,
            cos(angle) * radius, sin(galaxyAngle) * galaxyRadius, galaxyY, cos(galaxyAngle) * galaxyRadius,
            style, phase, anchor)
    }
}
