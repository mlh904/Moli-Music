package com.songguomusic.app.ui.screens.player

import androidx.compose.animation.VectorConverter
import androidx.compose.animation.core.TargetBasedAnimation
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import com.songguomusic.app.data.model.LyricDocument
import com.songguomusic.app.data.model.LyricLine
import java.awt.Color.RGBtoHSB
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.roundToInt

class LandscapePlayerTest {
    @Test fun referenceDiscLeavesRoomAboveTransport() {
        val disc = resinGeometry(841f, 393f)
        val inset = disc.diameter / 2 - disc.overflow
        val growth = (disc.diameter / 361.8f - 1f) * 100f
        assertTrue(growth in 20f..24f)
        assertEquals(435.5f, disc.diameter, .001f)
        assertEquals(117.585f, disc.overflow, .001f)
        assertEquals(772.835f, 873f - inset, .001f)
        assertEquals(100.165f, inset, .001f)
        assertEquals(209.04f, disc.label, .001f)
        assertEquals(4.355f, disc.label / 2 - inset, .001f)
        assertEquals(17.085f, 335f - inset - disc.diameter / 2, .001f)
        println("growthPercent=$growth")
        println("labelCrop=${disc.label / 2 - inset} artworkCrop=${disc.label * .47f - inset}")
    }

    @Test fun largerDiscIncreasesOverflowWithoutClippingControls() {
        for ((width, height) in listOf(480f to 280f, 519f to 320f, 520f to 320f,
            800f to 360f, 1024f to 768f, 960f to 360f, 841f to 393f, 1568f to 800f)) {
            val disc = resinGeometry(width, height)
            val available = height - if (width < 520f) 106 else 58
            val radius = disc.diameter / 2
            val screenWidth = width + 32f
            val inset = radius - disc.overflow
            val centerX = screenWidth - inset
            val gap = available - inset - radius
            val oldDiameter = minOf(1.08f * available, .564f * width)
            val oldInset = oldDiameter * .25f
            assertTrue(disc.diameter >= oldDiameter * 1.12f)
            assertEquals(disc.diameter * .27f, disc.overflow, .001f)
            assertTrue(disc.overflow > oldInset)
            assertTrue(disc.label / 2 - inset <= 12f)
            assertTrue(inset > 0 && inset < radius)
            assertTrue(centerX - radius > screenWidth / 2 && gap >= 12f - .001f)
            assertEquals(.48f, disc.label / disc.diameter, .0001f)
            val size = disc.diameter.roundToInt()
            val label = disc.label.roundToInt()
            val offset = VinylLabelAlignment.align(IntSize(label, label), IntSize(size, size), LayoutDirection.Ltr)
            assertEquals(size / 2f, offset.x + label / 2f, .5f)
            assertEquals(size / 2f, offset.y + label / 2f, .5f)
            println("screen=${screenWidth}x$height old=$oldDiameter oldInset=$oldInset oldGap=${available - oldDiameter * .75f} diameter=${disc.diameter} " +
                "center=($centerX,$inset) topRightOverflow=${disc.overflow} bottom=${inset + radius} " +
                "label=${disc.label} gap=$gap")
        }
    }

    private fun hsv(color: Color): FloatArray {
        val rgb = color.toArgb()
        return RGBtoHSB(rgb shr 16 and 255, rgb shr 8 and 255, rgb and 255, null)
            .also { it[0] *= 360f }
    }

    private fun sample(name: String, vararg areas: Pair<Int, Long>): Color {
        val pixels = areas.flatMap { (count, rgb) -> List(count) { rgb.toInt() } }.toIntArray()
        val color = requireNotNull(landscapeTint(pixels))
        val (hue, saturation, value) = hsv(color)
        println(String.format(Locale.ROOT, "%s RGB=(%d,%d,%d) HSV=(%.2f,%.2f%%,%.2f%%)",
            name, (color.red * 255).roundToInt(), (color.green * 255).roundToInt(),
            (color.blue * 255).roundToInt(), hue, saturation * 100, value * 100))
        return color
    }

    @Test fun blackWithWhiteLettersStaysDarkAndNeutral() {
        val black = sample("black", 85 to 0xff000000, 15 to 0xffffffff)
        assertEquals(black.red, black.blue, .005f)
        assertTrue(hsv(black)[1] < .02f && hsv(black)[2] < .1f)
    }

    @Test fun palePinkAndWhiteResistRedAccents() {
        val pink = sample("pink", 65 to 0xffffdae5, 30 to 0xffffffff, 5 to 0xffff0000)
        val (hue, saturation, value) = hsv(pink)
        assertTrue(hue in 325f..355f && saturation in .05f.. .22f && value > .9f)
    }

    @Test fun darkGreenWinsOverYellowFlowers() {
        val green = sample("green", 80 to 0xff17472e, 20 to 0xffffcc00)
        val (hue, saturation, value) = hsv(green)
        assertTrue(hue in 120f..165f && saturation > .4f && value < .36f)
    }

    @Test fun grayAndWhiteStayNeutralAndEmptyHasNoTint() {
        assertEquals(null, landscapeTint(intArrayOf(0x000000ff)))
        for (cover in listOf(0xff888888, 0xff81898a, 0xff030609, 0xffffffff, 0xff000000)) {
            val tint = sample("neutral", 85 to cover, 15 to 0xffff0011)
            assertEquals(0f, hsv(tint)[1], .001f)
            assertEquals(Color(cover).red, tint.red, .04f)
        }
    }

    @Test fun backgroundVinylAndCloudsShareHueWithoutAmplification() {
        for (source in listOf(Color(0xff17472e), Color(0xffffdae5), Color(0xff3289ee))) {
            val palette = resinColors(source)
            val (hue, saturation, value) = hsv(source)
            for (tone in listOf(palette.base, palette.body, palette.light, palette.vinyl,
                mistColor(palette.vinyl), flowColor(palette.vinyl))) {
                val actual = hsv(tone)
                assertEquals(hue, actual[0], 2f)
                assertTrue(actual[1] <= saturation + .012f)
                assertEquals(value, actual[2], .20f)
            }
        }
    }

    @Test fun tintTweenHasIntermediateColorAtHalfTime() {
        val animation = TargetBasedAnimation(landscapeTintTween, Color.VectorConverter(Color.White.colorSpace),
            Color.Black, Color.White)
        val middle = animation.getValueFromNanos(325_000_000L)
        assertTrue(middle.red in .1f.. .9f)
        assertEquals(middle.red, middle.blue, .005f)
        assertEquals(Color.White, animation.getValueFromNanos(650_000_000L))
    }

    @Test fun backgroundDarkeningIncreasesContinuouslyWithBrightnessAndHasALimit() {
        val alphas = (0..1000).map { landscapeBackgroundScrimAlpha(it / 1000f) }
        assertTrue(alphas.all { it in .08f.. .58f })
        assertTrue(alphas.zipWithNext().all { (before, after) -> after >= before && after - before < .016f })
        assertTrue(landscapeBackgroundScrimAlpha(.85f) - landscapeBackgroundScrimAlpha(.03f) > .35f)
        assertEquals(alphas.first(), landscapeBackgroundScrimAlpha(-1f), 0f)
        assertEquals(alphas.last(), landscapeBackgroundScrimAlpha(2f), 0f)
    }

    @Test fun backgroundKeepsCoverHueWhiteTextContrastAndDiscSeparation() {
        for (source in listOf(Color.White, Color(0xffffdae5), Color(0xff17472e),
            Color(0xff3289ee), Color.Gray, Color.Black)) {
            val palette = resinColors(source)
            val tones = landscapeBackgroundColors(palette)
            assertEquals(2, tones.size)
            for (tone in tones) {
                assertEquals(1f, tone.alpha, 0f)
                assertTrue("white text contrast: $source / $tone", 1.05f / (tone.luminance() + .05f) >= 4.5f)
                assertTrue("disc separation: $source / $tone",
                    hsv(palette.vinyl)[2] - hsv(tone)[2] >= .06f)
                val sourcePeak = maxOf(source.red, source.green, source.blue)
                val tonePeak = maxOf(tone.red, tone.green, tone.blue)
                if (sourcePeak > 0f) {
                    // Allow channel rounding in Compose's packed 8-bit sRGB colors.
                    for ((original, actual) in listOf(source.red to tone.red,
                        source.green to tone.green, source.blue to tone.blue)) {
                        assertEquals(original / sourcePeak * tonePeak, actual, .006f)
                    }
                } else assertEquals(0f, hsv(tone)[1], .001f)
            }
            // Adjacent tones stay close; the full-screen gradient has no light/dark zones.
            assertTrue(abs(hsv(tones[0])[2] - hsv(tones[1])[2]) < .04f)
            if (source == Color.White || source == Color(0xffffdae5)) {
                assertTrue(tones.all { hsv(it)[2] in .35f.. .5f })
            }
            println("background source=$source " +
                "luminance=${tones.map { it.luminance() }} whiteContrast=${tones.map { 1.05f / (it.luminance() + .05f) }}")
        }
    }

    @Test fun horizontalReleaseRequiresThresholdAndDirection() {
        assertEquals(DiscSkip.Next, discSkip(Offset(-73f, 5f), 72f))
        assertEquals(DiscSkip.Previous, discSkip(Offset(72f, -8f), 72f))
        assertEquals(null, discSkip(Offset(-71f, 0f), 72f))
        assertEquals(null, discSkip(Offset(80f, 90f), 72f))
    }
    @Test fun mistIsSeededAndScatteredAcrossTheDisc() {
        val field = mistField()
        assertEquals(field, mistField())
        assertTrue(field.size in 18..30)
        assertTrue(field.all { it.lobes.size in 4..6 && it.period in 6_000_000_000L..14_000_000_000L })
        fun spread(value: (MistCloud) -> Float) = field.maxOf(value) - field.minOf(value)
        assertTrue(spread { it.radius } > .16f)
        assertTrue(spread { it.center.getDistance() } > .3f)
        assertTrue(spread { it.at(0).alpha } > .15f)
        val angles = field.map { kotlin.math.atan2(it.center.y, it.center.x) }.sorted()
        val gaps = angles.zipWithNext { first, second -> second - first }
        assertTrue(gaps.max() - gaps.min() > .25f)
        println("lobes=${field.sumOf { it.lobes.size }}")
        for (values in listOf(field.map { it.radius }, field.map { it.center.getDistance() },
            field.map { it.alpha }, field.map { it.period / 1e9f })) println("${values.min()}..${values.max()}")
    }

    @Test fun mistDeformsContinuouslyAcrossCloudAndDiscTurns() {
        for (cloud in mistField()) {
            val start = cloud.at(0)
            val later = cloud.at(3_000_000_000L)
            assertTrue((start.center - later.center).getDistance() > .02f)
            assertTrue(start.radius != later.radius && start.alpha != later.alpha)
            assertTrue(start.tilt != later.tilt && start.stretch != later.stretch)
            for (time in listOf(cloud.period, VINYL_TURN_NS)) {
                val before = cloud.at(time - 8_000_000L)
                val after = cloud.at(time + 8_000_000L)
                assertTrue((before.center - after.center).getDistance() < .001f)
                assertEquals(before.radius, after.radius, .001f)
                assertEquals(before.alpha, after.alpha, .001f)
                assertEquals(before.tilt, after.tilt, .25f)
                assertEquals(before.stretch, after.stretch, .004f)
            }
        }
    }

    @Test fun mistUsesDiscClipAndRemainsVisibleThroughoutRotation() {
        assertEquals(268f, vinylClipRadius(Size(536f, 536f)), .001f)
        val disc = resinGeometry(841f, 393f)
        val limit = 1f - 2 * disc.overflow / disc.diameter
        val field = mistField()
        for (time in 0L until VINYL_TURN_NS step 100_000_000L) {
            val angle = Math.toRadians(vinylRotationDegrees(time).toDouble())
            val cosine = kotlin.math.cos(angle)
            val sine = kotlin.math.sin(angle)
            val visible = field.count { cloud ->
                val center = cloud.at(time).center
                assertTrue(center.getDistance() in disc.label / disc.diameter..1f)
                center.x * cosine - center.y * sine <= limit && center.x * sine + center.y * cosine >= -limit
            }
            assertTrue(visible >= 3)
        }
    }

    @Test fun mistKeepsVinylHue() {
        val green = mistColor(Color.Green)
        val blue = mistColor(Color.Blue)
        val gray = mistColor(Color.Gray)
        assertTrue(green.green > maxOf(green.red, green.blue))
        assertTrue(blue.blue > maxOf(blue.red, blue.green))
        assertEquals(gray.red, gray.green, .001f)
        assertEquals(gray.red, gray.blue, .001f)
        assertTrue(gray.red > Color.Gray.red)
    }

    @Test fun flowingCloudsMoveWithoutVinylRotationAndBreatheIndependently() {
        val field = flowingMistField()
        assertEquals(3, field.size)
        assertTrue(FLOW_CORE_RADIUS in .7f.. .8f)
        assertTrue(FLOW_HALO_RADIUS in 1.15f..1.25f)
        val peaks = mutableSetOf<Long>()
        for (cloud in field) {
            val times = 0L..36_000L step 50L
            val frames = times.map { cloud.at(it) }
            val separation = times.map { (cloud.lobeOffset(1, it) - cloud.lobeOffset(3, it)).getDistance() }
            assertTrue(separation.max() - separation.min() > .32f)
            assertTrue(frames.maxOf { it.stretch } - frames.minOf { it.stretch } > .22f)
            assertTrue(frames.maxOf { it.tilt } - frames.minOf { it.tilt } > 40f)
            assertTrue(frames.all { it.radius in .395f.. .465f })
            assertEquals(1f, cloud.lobes.maxOf { it.weight }, 0f)
            assertEquals(.2604f, frames.minOf { flowHaloAlpha(it.alpha) }, .001f)
            assertEquals(.3948f, frames.maxOf { flowHaloAlpha(it.alpha) }, .001f)
            assertEquals(.62f, frames.minOf { it.alpha }, .001f)
            assertEquals(.94f, frames.maxOf { it.alpha }, .001f)
            assertTrue(frames.maxOf { it.radius } - frames.minOf { it.radius } > .065f)
            peaks += (0L..8_000L step 50L).maxBy { cloud.at(it).alpha }
            println("flow ${cloud.index}: lobes=${separation.min()}..${separation.max()} alpha=${frames.minOf { it.alpha }}..${frames.maxOf { it.alpha }}")
        }
        assertEquals(field.size, peaks.size)
    }

    @Test fun flowChangesDirectionAndDepthWithoutOrbiting() {
        val band = flowBand(Size(500f, 500f), 240f)
        for (cloud in flowingMistField()) {
            val centers = (0L..36_000L step 50L).map { cloud.at(it).center }
            val radii = centers.map { it.getDistance() }
            val steps = centers.zipWithNext { start, end -> (end - start).getDistance() }
            val turns = centers.zipWithNext { start, end ->
                atan2(start.x * end.y - start.y * end.x, start.x * end.x + start.y * end.y)
            }
            val radial = radii.zipWithNext { start, end -> abs(end - start) }.sum() / steps.sum()
            val tangent = turns.indices.sumOf { abs(turns[it] * radii[it]).toDouble() } / steps.sum()
            val reversals = turns.zipWithNext().count { (before, after) -> before * after < 0 }
            val travel = turns.sumOf { abs(it.toDouble()) }
            val minPath = steps.windowed(20).minOf { it.sum() }
            val shift = centers.windowed(41).map { (it.last() - it.first()).getDistance() }.average()
            val minReach = centers.windowed(61).minOf { window ->
                (40..60).maxOf { (window[it] - window.first()).getDistance() }
            }
            println("flow ${cloud.index}: radius=${radii.min()}..${radii.max()} reversals=$reversals " +
                "net=${turns.sum()} travel=$travel tangent=$tangent radial=$radial speed=${steps.sum()/36} " +
                "minPath1s=$minPath meanShift2s=$shift minReach2to3s=$minReach")
            assertTrue(radii.all { it * 250 in band })
            assertTrue(radii.max() - radii.min() > .35f)
            assertTrue(reversals >= 10 && abs(turns.sum()) < travel * .12)
            assertTrue(tangent < .78 && radial > .50f)
            assertTrue(steps.max() < .045f && steps.sum() / 36 in .34f.. .50f)
            assertTrue(minPath > .10f && shift > .38 && minReach > .11f)
        }
    }

    @Test fun flowPairsChangeSpacingHeadingAndDensityIndependently() {
        val tracks = flowingMistField().map { cloud -> (0L..36_000L step 50L).map { cloud.at(it) } }
        for (first in tracks.indices) for (second in first + 1 until tracks.size) {
            val pairs = tracks[first].zip(tracks[second])
            val spacing = pairs.map { (left, right) -> (left.center - right.center).getDistance() }
            val divergent = pairs.zipWithNext().count { (start, end) ->
                val left = end.first.center - start.first.center
                val right = end.second.center - start.second.center
                left.x * right.x + left.y * right.y < 0f
            }
            val contrast = pairs.map { (left, right) -> abs(left.alpha - right.alpha) }.average()
            println("pair $first/$second: spacing=${spacing.min()}..${spacing.max()} divergent=$divergent/720 contrast=$contrast")
            assertTrue(spacing.max() - spacing.min() > .55f)
            assertTrue(divergent > 240 && contrast > .10)
        }
    }

    @Test fun flowingLightExcludesLabelAndOutsideDiscAndKeepsHue() {
        val band = flowBand(Size(550f, 500f), 240f)
        assertEquals(120f, band.start, 0f)
        assertEquals(250f, band.endInclusive, 0f)
        assertTrue(119f !in band && 185f in band && 251f !in band)
        for (tint in listOf(Color.Red, Color.Green, Color.Blue, Color.Black)) {
            val light = flowColor(tint)
            assertEquals(hsv(tint)[0], hsv(light)[0], .01f)
            assertTrue(hsv(light)[2] >= hsv(tint)[2])
        }
    }

    @Test fun vinylStopsAtPausedPhase() {
        val quarter = advanceVinyl(0L, VINYL_TURN_NS / 4)
        assertEquals(90f, vinylRotationDegrees(quarter), .001f)
        assertEquals(90f, vinylRotationDegrees(advanceVinyl(quarter, 0)), .001f)
        assertEquals(180f, vinylRotationDegrees(advanceVinyl(quarter, quarter)), .001f)
        assertEquals(0f, vinylRotationDegrees(advanceVinyl(quarter, 3 * quarter)), .001f)
    }

    @Test fun sixteenSecondsPerTurnIndependentOfFrameRate() {
        assertEquals(16_000_000_000L, VINYL_TURN_NS)
        val quarter = (1..400).fold(0L) { phase, _ -> advanceVinyl(phase, 10_000_000L) }
        assertEquals(VINYL_TURN_NS / 4, quarter)
        assertEquals(0L, advanceVinyl(quarter, 3 * quarter))
    }

    @Test fun pauseAndClockResetPreservePhase() {
        val phase = advanceVinyl(0, 123_456_789)
        assertEquals(phase, advanceVinyl(phase, 0))
        assertEquals(phase, advanceVinyl(phase, -1))
        assertEquals(phase + 1, advanceVinyl(phase, 1))
    }

    @Test fun longElapsedTimeIsReducedBeforeAddition() {
        assertEquals(Long.MAX_VALUE % VINYL_TURN_NS - 1, advanceVinyl(VINYL_TURN_NS - 1, Long.MAX_VALUE))
    }

    @Test fun lyricClockSupportsSeekAndEmptyDocuments() {
        val lyrics = LyricDocument(listOf(LyricLine(500, "A"), LyricLine(2200, "B", "乙")))
        assertEquals(-1, lyrics.indexAt(499))
        assertEquals(1, lyrics.indexAt(2200))
        assertEquals(0, lyrics.indexAt(500))
        assertEquals(-1, LyricDocument(emptyList()).indexAt(500))
    }
}
