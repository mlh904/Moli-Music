package com.songguomusic.app.ui.screens.christmas

import org.junit.Assert.*
import org.junit.Test

class WinterSkyTest {
    @Test fun auroraLoopsAcrossBothScreenEdgesWithoutReallocating() {
        for (columns in listOf(32, 56)) {
            val mesh = AuroraMesh(columns)
            val points = mesh.vertices
            val bottom = (columns + 1) * 2
            mesh.update(0f)
            val initial = points.copyOf()
            for (step in 1..120) {
                mesh.update(TAU * step / 120f)
                assertSame(points, mesh.vertices)
                if (step == 30) assertFalse(initial.contentEquals(points))
                for (row in 0..1) {
                    val start = row * bottom
                    assertTrue(points[start] < 0f)
                    assertTrue(points[start + columns * 2] > 1f)
                    for (index in start until start + columns * 2 step 2) {
                        assertTrue(points[index] < points[index + 2])
                    }
                }
                for (index in 1 until bottom step 2) {
                    assertTrue(points[index] < points[bottom + index])
                    assertTrue(points[bottom + index] in 0.2f..0.48f)
                }
            }
            assertArrayEquals(initial, points, .00001f)
        }
    }

    @Test fun nearerSnowFallsFasterAndSwingsWiderWithinBudget() {
        val layers = snowLayers()
        assertEquals(4, layers.size)
        assertEquals(180, layers.sumOf { it.count })
        assertTrue(layers.sumOf { it.count } <= MAX_FALLING_SNOW)
        for ((far, near) in layers.asList().zipWithNext()) {
            assertTrue(far.rate.maxOrNull()!! < near.rate.minOrNull()!!)
            assertTrue(far.sway < near.sway)
            assertTrue(far.size < near.size)
        }
    }

    @Test fun snowWrapsWithContinuousBoundedSwayAndIgnoresInvalidTime() {
        for (layer in snowLayers()) {
            val points = layer.points
            val initial = layer.fall.copyOf()
            layer.advance(Float.NaN)
            layer.advance(Float.POSITIVE_INFINITY)
            layer.advance(-1f)
            assertArrayEquals(initial, layer.fall, 0f)
            layer.fall[0] = 0f
            val drift = layer.drift(0)
            layer.fall[0] = 1f
            assertEquals(drift, layer.drift(0), .00001f)
            layer.advance(.5f)
            assertEquals(.5f * layer.rate[0], layer.fall[0], .00001f)
            repeat(100) {
                layer.advance(.25f)
                for (index in 0 until layer.count) {
                    assertTrue(layer.fall[index] >= 0f && layer.fall[index] < 1f)
                    assertTrue(layer.drift(index) in -layer.sway..layer.sway)
                }
            }
            assertSame(points, layer.points)
        }
    }

    @Test fun reducedMotionOnlyAdvancesManualFireworksUntilTheyExpire() {
        val pool = FireworkPool(false)
        pool.advance(60f)
        assertFalse(pool.shells.any { it.active })
        pool.launch(.8f, .2f)
        val shell = pool.shells.single { it.active }
        pool.advance(.5f)
        assertEquals(.5f, shell.age, .001f)
        pool.advance(1.5f)
        assertTrue(shell.active)
        pool.advance(.3f)
        assertFalse(pool.shells.any { it.active })
    }

    @Test fun automaticLaunchAlternatesSides() {
        val pool = FireworkPool(true)
        repeat(30) { index ->
            pool.advance(if (index == 0) 1.7f else 5.3f)
            val shell = pool.shells.single { it.active }
            assertEquals(index % 2 == 0, shell.targetX < .5f)
            assertTrue(shell.targetY in 0.17f..0.33f)
            assertTrue(shell.targetX + shell.radius < .43f || shell.targetX - shell.radius > .57f)
            assertEquals(.62f, shell.riseTime, .001f)
        }
    }

    @Test fun manualLaunchDefersPendingAutomaticLaunch() {
        val pool = FireworkPool(true)
        pool.advance(1.5f)
        pool.launch(.2f, .25f)
        pool.advance(3f)
        assertFalse(pool.shells.any { it.active })
        pool.advance(2.3f)
        assertTrue(pool.shells.single { it.active }.targetX > .5f)
    }

    @Test fun repeatedTapsRecycleOldestSlotAndReuseSparkStorage() {
        val pool = FireworkPool(false)
        val slots = pool.shells.copyOf()
        val buffers = slots.map { it.horizontal }
        val verticalBuffers = slots.map { it.vertical }
        assertEquals(3, slots.size)
        repeat(1000) { index ->
            pool.advance(.01f)
            pool.launch(.5f, .5f)
            val slot = index % slots.size
            val shell = pool.shells[slot]
            assertSame(slots[slot], shell)
            assertSame(buffers[slot], shell.horizontal)
            assertSame(verticalBuffers[slot], shell.vertical)
            assertEquals(40, shell.vertical.size)
            assertEquals(40, shell.horizontal.size)
            assertEquals(0f, shell.age, 0f)
        }
        assertEquals(3, pool.shells.count { it.active })
        pool.advance(3f)
        assertFalse(pool.shells.any { it.active })
    }

    @Test fun manualBurstsFollowTapsIncludingCenterBottomAndCorners() {
        val pool = FireworkPool(false)
        pool.launch(Float.NaN, .2f)
        pool.launch(.2f, Float.POSITIVE_INFINITY)
        assertFalse(pool.shells.any { it.active })
        for (horizontal in listOf(-1f, 0f, .001f, .25f, .5f, .51f, .999f, 1f, 1.5f)) {
            for (vertical in listOf(-1f, 0f, .001f, .25f, .5f, .8f, .95f, .999f, 1f, 2f)) {
                pool.launch(horizontal, vertical)
                pool.advance(Float.NaN)
                pool.advance(-1f)
                val shell = pool.shells.single { it.active }
                assertEquals(0f, shell.age, 0f)
                assertTrue(shell.manual)
                assertEquals(horizontal.coerceIn(0f, 1f), shell.targetX, 0f)
                assertEquals(vertical.coerceIn(0f, 1f), shell.targetY, 0f)
                if (shell.targetY < 1f) assertTrue(shell.startY > shell.targetY)
                assertTrue(shell.startY in shell.targetY..1f)
                if (vertical >= .95f) assertTrue(shell.riseTime in 0.1f..0.25f)
                assertNotEquals(shell.color, shell.accent)
                pool.advance(3f)
            }
        }
    }
}
