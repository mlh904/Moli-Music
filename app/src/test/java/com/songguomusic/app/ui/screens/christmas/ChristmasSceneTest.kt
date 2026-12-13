package com.songguomusic.app.ui.screens.christmas

import com.songguomusic.app.data.model.MusicSource
import com.songguomusic.app.data.model.Song
import com.songguomusic.app.data.prefs.RecentSession
import com.songguomusic.app.ui.screens.home.HomeRecentPlayback
import org.junit.Assert.*
import org.junit.Test

class ChristmasSceneTest {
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
        assertTrue(card.contains(card.screenX + card.scale * .7f, card.screenY, 7f))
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

    @Test fun tapStopsAtSlopOrTimeoutAndStarFollowsPanAndZoom() {
        assertTrue(withinTapLimits(7f, 8f, 180))
        assertFalse(withinTapLimits(9f, 8f, 80))
        assertFalse(withinTapLimits(0f, 8f, 321))
        val camera = TreeCamera()
        camera.frame(950f, 1360f, 0f)
        val originalStar = camera.starY
        camera.transform(237.5f, 408f, 1.3f, 950, 1360)
        camera.frame(950f, 1360f, 0f)
        assertEquals(TAU / 4, camera.yaw, .001f)
        assertEquals(130f, camera.unit, .001f)
        assertFalse(camera.hitsStar(camera.centerX, originalStar, 25f))
        assertTrue(camera.hitsStar(camera.centerX + 95f, camera.starY, 25f))
        camera.transform(0f, 0f, 5f, 950, 1360)
        assertEquals(2.15f, camera.zoom, 0f)
        camera.transform(0f, 0f, .01f, 950, 1360)
        assertEquals(.68f, camera.zoom, 0f)
    }

    @Test fun allDecorationKindsRotateThroughFrontAndBottomRowStaysOnTree() {
        val points = createTree()
        val ornaments = points.drop(FIRST_ORNAMENT)
        assertEquals(36, ornaments.size)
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
}
