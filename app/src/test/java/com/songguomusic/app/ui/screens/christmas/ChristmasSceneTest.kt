package com.songguomusic.app.ui.screens.christmas

import com.songguomusic.app.data.model.MusicSource
import com.songguomusic.app.data.model.Song
import com.songguomusic.app.data.prefs.RecentSession
import com.songguomusic.app.data.model.LyricDocument
import com.songguomusic.app.data.model.LyricLine
import com.songguomusic.app.ui.screens.home.HomeRecentPlayback
import com.songguomusic.app.ui.screens.player.PlayingLyricsState
import org.junit.Assert.*
import org.junit.Test

class ChristmasSceneTest {
    @Test fun fullscreenKeepsTreeFramingAndHitCoordinatesBetweenControls() {
        for ((width, height) in listOf(1080f to 2400f, 1920f to 1080f, 1080f to 1440f)) {
            val original = TreeCamera().apply { frame(width, height - 420f, 0f) }
            val camera = TreeCamera().apply { frame(width, height, 0f, 160f, 260f) }
            assertEquals(original.unit, camera.unit, .001f)
            assertEquals(original.starY + 160f, camera.starY, .001f)
            assertTrue(camera.hitsStar(width / 2, original.starY + 160f, 1f))
            assertTrue(camera.starY > 160f && camera.centerY + 6.2f * camera.unit < height - 260f)
            camera.zoom = 1.4f
            camera.frame(width, height, 0f, 160f, 260f)
            assertEquals(original.unit, camera.sceneUnit, .001f)
        }
    }

    @Test fun snowFollowsProjectedPineRimsAndBuildsGradually() {
        for (tier in 0 until TIERS) {
            val height = tier.toFloat() / TIERS
            val radius = skirt(height)
            val center = SnowRim(tier, 0f)
            assertEquals(radius, SnowRim(tier, TAU / 4).x, .001f)
            assertEquals(3.5f - ((height - .5f) * TREE_HEIGHT + 3.5f - radius * .025f) * 29f / (29f - radius),
                center.y, .001f)
            for (step in 0..32) {
                val yaw = TAU * step / 32
                val full = center.thickness(1f, yaw)
                assertEquals(0f, center.thickness(0f, yaw), 0f)
                assertTrue(full in 0f.. .135f && center.thickness(.3f, yaw) <= full)
                assertEquals(full, center.thickness(1f, yaw + TAU), .0001f)
            }
        }
    }

    @Test fun depthOrderIncludesEveryPointAndSortsInsideBinsAfterRotation() {
        val points = createTree()
        val order = DepthOrder(points)
        val camera = TreeCamera()
        for (step in 0..8) {
            camera.yaw = step * .8f
            camera.frame(950f, 1360f, step / 8f)
            order.heads.fill(-1)
            for (index in points.indices) order.insert(index, points[index].project(camera))
            val seen = BooleanArray(points.size)
            var last = Float.NEGATIVE_INFINITY
            for (head in order.heads) {
                var index = head
                while (index >= 0) {
                    assertFalse(seen[index])
                    seen[index] = true
                    assertTrue(points[index].distance >= last)
                    last = points[index].distance
                    index = points[index].next
                }
            }
            assertTrue(seen.all { it })
        }
    }

    @Test fun starRejectsEmptyCornersAndHonorsMinimumTouchRadius() {
        val camera = TreeCamera()
        camera.frame(950f, 1360f, 0f)
        assertFalse(camera.hitsStar(camera.centerX + 90f, camera.starY + 90f, 25f))
        assertTrue(camera.hitsStar(camera.centerX, camera.starY - 105f, 25f))
        camera.frame(95f, 136f, 0f)
        assertTrue(camera.hitsStar(camera.centerX + 24f, camera.starY, 25f))
        assertFalse(camera.hitsStar(camera.centerX + 26f, camera.starY, 25f))
    }

    private fun song(id: Long, server: String? = null) = Song(id, "song $id", "", "", 0, 1000, null, 0, 0,
        source = if (server == null) MusicSource.LOCAL else MusicSource.NAVIDROME, dataSourceId = server)

    @Test fun recentSelectionBeforeFavoritesThenQueueWithStableDeduplicationAndCap() {
        val songs = (1L..30L).map { song(it) }
        val recent = HomeRecentPlayback(RecentSession("专辑", songs.map(Song::id), 9, 0, 1, songs),
            null, 0, "builtin:LOCAL")
        val result = christmasSongs("builtin:LOCAL", listOf(recent), listOf(song(10), song(21)), songs, listOf(song(31)))
        assertEquals(MAX_CARDS, result.size)
        assertEquals(listOf(10L, 21L, 1L, 2L), result.take(4).map(Song::id))
        assertEquals(result.size, result.distinctBy(Song::stableKey).size)
    }

    @Test fun recommendationsAndCurrentQueueNeverCrossServerBoundaries() {
        val queue = listOf(song(1), song(1, "other"), song(1, "mine"))
        val daily = listOf(song(2, "mine"), song(3, "other"))
        assertEquals(listOf(song(1, "mine"), song(2, "mine")),
            christmasSongs("navidrome:mine", emptyList(), emptyList(), queue, daily))
        assertTrue(christmasSongs("builtin:QQ", emptyList(), queue, queue, daily).isEmpty())
    }

    @Test fun turningHalfwaySwapsDepthAndProjectedSizeAndMovesHitTarget() {
        val card = createTree()[PARTICLES]
        val camera = TreeCamera()
        camera.frame(950f, 1360f, 0f)
        val near = card.project(camera)
        val originalX = card.screenX
        val originalY = card.screenY
        val scale = card.scale
        assertTrue(card.contains(originalX, originalY, 7f))
        camera.yaw = TAU / 2
        camera.frame(950f, 1360f, 0f)
        assertTrue(card.project(camera) < near)
        assertTrue(card.scale < scale)
        assertFalse(card.contains(originalX, originalY, 7f))
        val rotated = card.scale
        camera.zoom = 2f
        camera.frame(950f, 1360f, 0f)
        card.project(camera)
        assertEquals(rotated * 2, card.scale, .001f)
        assertTrue(card.contains(card.screenX + card.scale * .45f, card.screenY, 7f))
        assertFalse(card.contains(card.screenX + card.scale * .7f, card.screenY, 7f))
        assertFalse(card.contains(card.screenX, card.screenY + card.scale * .61f, 7f))
    }

    @Test fun morphStaysInFrontOfCameraAndReassemblesExactly() {
        val points = createTree()
        val camera = TreeCamera()
        camera.frame(900f, 1600f, 0f)
        val origin = points.map { it.project(camera); it.screenX to it.screenY }
        for (step in 1..12) {
            camera.yaw = TAU * step / 12
            camera.frame(900f, 1600f, step / 12f)
            for (point in points) {
                assertTrue(point.project(camera) in 0 until DEPTH_BINS)
                assertTrue(point.scale.isFinite() && point.scale > 0f)
            }
        }
        camera.yaw = 0f
        camera.frame(900f, 1600f, 0f)
        assertEquals(origin, points.map { it.project(camera); it.screenX to it.screenY })
    }

    @Test fun tapStopsAtSlopOrTimeoutAndStarFollowsZoomWithFixedCenter() {
        assertTrue(withinTapLimits(7f, 8f, 180))
        assertFalse(withinTapLimits(9f, 8f, 80))
        assertFalse(withinTapLimits(0f, 8f, 321))
        val camera = TreeCamera()
        camera.frame(950f, 1360f, 0f)
        val originalStar = camera.starY
        camera.transform(237.5f, 1f, 950)
        camera.transform(0f, 1.3f, 950)
        camera.frame(950f, 1360f, 0f)
        assertEquals(1360f * .47f, camera.centerY, 0f)
        assertEquals(TAU / 4, camera.yaw, .001f)
        assertEquals(130f, camera.unit, .001f)
        assertFalse(camera.hitsStar(camera.centerX, originalStar, 25f))
        assertTrue(camera.hitsStar(camera.centerX + 95f, camera.starY, 25f))
        camera.transform(0f, 5f, 950)
        assertEquals(2.15f, camera.zoom, 0f)
        camera.transform(0f, .01f, 950)
        assertEquals(.68f, camera.zoom, 0f)
    }

    @Test fun allDecorationKindsRotateThroughFrontAndBottomRowStaysOnTree() {
        val points = createTree()
        val ornaments = points.drop(FIRST_ORNAMENT)
        assertEquals(24, ornaments.size)
        assertEquals(Ornament.entries.indices.toSet(), ornaments.map { it.style - ORNAMENT }.toSet())
        val camera = TreeCamera()
        val front = mutableSetOf<TreePoint>()
        for (step in 0 until 12) {
            camera.yaw = TAU * step / 12
            camera.frame(950f, 1360f, 0f)
            for (point in points.drop(GALAXY_SPARKS)) {
                point.project(camera)
                if (point.distance > 0f) front += point
                assertTrue(point.screenY < camera.centerY + 5.3f * camera.unit)
                if (point.style == CARD) assertFalse(camera.hitsStar(point.screenX, point.screenY, 25f))
            }
        }
        assertTrue(front.containsAll(points.drop(GALAXY_SPARKS)))
    }

    @Test fun lightsAreBoundedAndAlternateAlongAnAscendingSpiral() {
        for (compact in listOf(true, false)) {
            val lights = lightString(compact)
            assertEquals(if (compact) 56 else 80, lights.size)
            lights.forEachIndexed { index, point ->
                assertEquals(index % 4, point.style)
                if (index > 0) assertTrue(point.vertical > lights[index - 1].vertical)
                assertTrue(point.vertical < TREE_HEIGHT / 2)
            }
        }
    }

    @Test fun rotationCoastsOnlyAfterReleaseAndStopsOnContact() {
        val camera = TreeCamera()
        camera.touching = true
        camera.transform(50f, 1f, 950)
        val drag = camera.yaw
        camera.coast(.016f)
        assertEquals(drag, camera.yaw, 0f)
        camera.touching = false
        camera.coast(.016f)
        assertTrue(camera.yaw > drag)
        val released = camera.yaw
        camera.touching = true
        camera.touching = false
        camera.coast(.1f)
        assertEquals(released, camera.yaw, 0f)
    }

    @Test fun cardsAndOrnamentsUseDistinctRibbonAnchors() {
        val points = createTree()
        val decorations = points.drop(PARTICLES)
        val anchors = decorations.map(TreePoint::anchor)
        assertEquals(MAX_CARDS + ORNAMENT_COUNT, anchors.size)
        assertEquals(anchors.size, anchors.toSet().size)
        assertTrue(anchors.all { it in GALAXY_SPARKS until PARTICLES })
        assertTrue(decorations.take(MAX_CARDS).all { it.style == CARD })
    }

    @Test fun treeSnowShedsWithBoundedCoverageAndResumesAccumulation() {
        val snow = TreeSnow()
        val initial = snow.groundCoverage
        assertTrue(snow.shake())
        snow.advance(.1f)
        assertEquals(initial, snow.groundCoverage, 0f)
        repeat(12) { snow.advance(.1f) }
        assertTrue(snow.groundCoverage > initial)
        assertTrue((0 until MAX_SHED_SNOW_CLUMPS).all { snow.progress(it) == 1f })
        repeat(10_000) { snow.advance(.1f) }
        assertEquals(1f, snow.branchCoverage, 0f)
        assertEquals(1f, snow.groundCoverage, 0f)
        assertTrue(snow.shake())
        assertFalse(snow.shake())
        assertTrue(snow.branchCoverage < .1f)
        repeat(20) { snow.advance(.1f) }
        assertEquals(SHED_SNOW_DURATION, snow.shedAge, .0001f)
        val afterShake = snow.branchCoverage
        repeat(100) { snow.advance(.1f) }
        assertTrue(snow.branchCoverage > afterShake)
        assertTrue(snow.groundCoverage <= 1f)
        assertTrue(snow.shake())
    }

    @Test fun treeHitAreaSeparatesTreeFromNightSky() {
        val camera = TreeCamera()
        camera.frame(950f, 1360f, 0f)
        assertTrue(camera.hitsTree(camera.centerX, camera.centerY))
        assertTrue(camera.hitsTree(camera.centerX, camera.centerY + camera.unit * 5.2f))
        assertFalse(camera.hitsTree(camera.centerX, camera.centerY - camera.unit * 5.6f))
    }

    @Test fun ribbonLyricsOnlyExposeTheMatchingNonblankPlayingLine() {
        val state = PlayingLyricsState("song", LyricDocument(listOf(
            LyricLine(100, "第一行"), LyricLine(300, "第二行"),
        )))
        assertNull(state.ribbonLine("song", false, 350))
        assertNull(state.ribbonLine("other", true, 350))
        assertEquals("第一行", state.ribbonLine("song", true, 250))
        assertEquals("第二行", state.ribbonLine("song", true, 350))
        assertNull(state.copy(loading = true).ribbonLine("song", true, 350))
        assertNull(PlayingLyricsState("song", LyricDocument(listOf(LyricLine(0, "  "))))
            .ribbonLine("song", true, 0))
        assertNull(PlayingLyricsState("song", null).ribbonLine("song", true, 350))
    }
}
