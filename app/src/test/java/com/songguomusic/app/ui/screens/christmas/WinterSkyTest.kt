package com.songguomusic.app.ui.screens.christmas

import org.junit.Assert.*
import org.junit.Test

class WinterSkyTest {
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
        assertEquals(3, slots.size)
        repeat(1000) { index ->
            pool.advance(.01f)
            pool.launch(.5f, .5f)
            val slot = index % slots.size
            val shell = pool.shells[slot]
            assertSame(slots[slot], shell)
            assertSame(buffers[slot], shell.horizontal)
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
        for (horizontal in listOf(-1f, .25f, .5f, .51f, 1.5f)) {
            for (vertical in listOf(-1f, .25f, .5f, .8f, .95f, 2f)) {
                pool.launch(horizontal, vertical)
                pool.advance(Float.NaN)
                pool.advance(-1f)
                val shell = pool.shells.single { it.active }
                assertEquals(0f, shell.age, 0f)
                assertEquals(horizontal.coerceIn(.04f, .96f), shell.targetX, .001f)
                assertEquals(vertical.coerceIn(.04f, .96f), shell.targetY, .001f)
                assertTrue(shell.startY > shell.targetY && shell.startY <= 1f)
                if (vertical >= .95f) assertTrue(shell.riseTime in 0.1f..0.25f)
                assertNotEquals(shell.color, shell.accent)
                pool.advance(3f)
            }
        }
    }
}
