package com.songguomusic.app.ui.components

import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class FrostedBackdropPropertiesTest {
    @Test fun sharedSceneUsesQuarterPixelsWhileKeepingTheSameVisibleBlurSupport() {
        val native = checkNotNull(frostedBufferPlan(1080f, 2400f, 60f))
        val shared = checkNotNull(sharedFrostedBufferPlan(1080f, 2400f, 60f))
        assertEquals(native.width, shared.width * 2)
        assertEquals(native.height, shared.height * 2)
        assertEquals(native.inset, shared.inset * 2)
        assertEquals(native.width.toLong() * native.height, shared.width.toLong() * shared.height * 4)
        assertNull(sharedFrostedBufferPlan(Float.MAX_VALUE, 2400f, 60f))
        assertNull(sharedFrostedBufferPlan(1080f, Float.NaN, 60f))
    }

    @Test fun arbitraryGeometryNeverAllocatesAnInvalidOrOversizedFilterTarget() {
        val random = Random(10001)
        val edges = listOf(0f, -1f, Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY,
            Float.MAX_VALUE, 1f, 1080f, 2400f, 4096f)
        repeat(20_000) {
            fun value() = if (random.nextBoolean()) edges.random(random) else Float.fromBits(random.nextInt())
            val width = value()
            val height = value()
            val radius = value()
            val plan = frostedBufferPlan(width, height, radius)
            if (plan != null) {
                assertTrue(width.isFinite() && height.isFinite() && radius.isFinite())
                assertTrue(width > 0 && height > 0 && radius > 0)
                assertTrue(plan.width in 1..4096 && plan.height in 1..4096)
                assertTrue(plan.width.toLong() * plan.height * 4 <= 20L * 1024 * 1024)
                assertTrue(plan.inset in 1..512)
                assertTrue(plan.width >= width && plan.height >= height)
            }
            if (!width.isFinite() || !height.isFinite() || width <= 0 || height <= 0) assertNull(plan)
        }
    }

    @Test fun sharedSamplingMatchesConsumerLocalSamplingAcrossRandomScrollTranslations() {
        val random = Random(10002)
        repeat(5_000) {
            val consumerInset = random.nextInt(1, 200).toFloat()
            val sourceInset = random.nextInt(1, 200).toFloat()
            val rasterScale = SharedFrostedRasterScale
            val tx = random.nextDouble(-3000.0, 3000.0).toFloat()
            val ty = random.nextDouble(-3000.0, 3000.0).toFloat()
            val sourceX = random.nextFloat() * 1080
            val sourceY = random.nextFloat() * 2400
            val mapping = MenuBackdropAffine(1f, 0f, 0f, 1f, tx + consumerInset, ty + consumerInset)
            assertTrue(canShareFrostedBlur(mapping.xx, mapping.xy, mapping.yx, mapping.yy))
            // A source texel includes its own margin. Undo it before the same live
            // mapping, then undo the consumer margin: the visible position is unchanged.
            val sharedX = (sourceX * rasterScale + sourceInset - sourceInset) / rasterScale + mapping.tx - consumerInset
            val sharedY = (sourceY * rasterScale + sourceInset - sourceInset) / rasterScale + mapping.ty - consumerInset
            assertEquals((sourceX + tx).toDouble(), sharedX.toDouble(), .001)
            assertEquals((sourceY + ty).toDouble(), sharedY.toDouble(), .001)
            assertFalse(canShareFrostedBlur(random.nextDouble(1.01, 3.0).toFloat(), 0f, 0f, 1f))
            assertFalse(canShareFrostedBlur(1f, .1f, 0f, 1f))
        }
        assertFalse(canShareFrostedBlur(Float.NaN, 0f, 0f, 1f))
        assertFalse(canShareFrostedBlur(1f, 0f, 0f, Float.POSITIVE_INFINITY))
    }
}
