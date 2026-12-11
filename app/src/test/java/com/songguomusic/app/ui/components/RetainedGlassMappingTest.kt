package com.songguomusic.app.ui.components

import androidx.compose.ui.unit.IntSize
import org.junit.Assert.*
import org.junit.Test

class RetainedGlassMappingTest {
    private val source = Any()
    private val sourceSize = IntSize(1080, 2400)
    private val cardSize = IntSize(400, 120)
    private val first = MenuBackdropAffine(1f, 0f, 0f, 1f, 18f, 42f)
    private val next = MenuBackdropAffine(1f, 0f, 0f, 1f, 34f, 50f)

    @Test fun movingPageKeepsPreparedMapWithoutResamplingTransientCoordinates() {
        val cache = RetainedGlassMapping()
        cache.resolve(source, sourceSize, cardSize, true) { first }
        repeat(240) {
            assertSame(first, cache.resolve(source, sourceSize, cardSize, false) {
                fail("Prepared page glass must not sample while the page is moving")
                null
            })
        }
        assertSame(next, cache.resolve(source, sourceSize, cardSize, true) { next })
    }

    @Test fun firstMovingDrawCanPrepareAnAvailableSourceInsteadOfShowingEmptyTint() {
        val cache = RetainedGlassMapping()
        assertSame(first, cache.resolve(source, sourceSize, cardSize, false) { first })
        assertSame(first, cache.resolve(source, sourceSize, cardSize, false) { null })
    }

    @Test fun independentDockLensKeepsLiveMotionAndOnlyFallsBackOnAMissingMap() {
        val cache = RetainedGlassMapping()
        cache.resolve(source, sourceSize, cardSize, true) { first }
        assertSame(next, cache.resolve(source, sourceSize, cardSize, false, preferRetained = false) { next })
        assertSame(next, cache.resolve(source, sourceSize, cardSize, false, preferRetained = false) { null })
        assertSame(first, cache.resolve(source, sourceSize, cardSize, false, preferRetained = false) { first })
    }

    @Test fun stoppedPageRejectsMissingGeometryInsteadOfHoldingAnUnrelatedOldMap() {
        val cache = RetainedGlassMapping()
        cache.resolve(source, sourceSize, cardSize, true) { first }
        assertNull(cache.resolve(source, sourceSize, cardSize, true) { null })
        assertNull(cache.resolve(source, sourceSize, cardSize, false) { null })
    }

    @Test fun producerResizeConsumerResizeAndFilterPaddingInvalidateRetainedMap() {
        listOf<(RetainedGlassMapping) -> MenuBackdropAffine?>(
            { it.resolve(Any(), sourceSize, cardSize, false) { null } },
            { it.resolve(source, IntSize(1080, 2200), cardSize, false) { null } },
            { it.resolve(source, sourceSize, IntSize(420, 120), false) { null } },
            { it.resolve(source, sourceSize, cardSize, false, padding = 40) { null } },
        ).forEach { change ->
            val cache = RetainedGlassMapping()
            cache.resolve(source, sourceSize, cardSize, true) { first }
            assertNull(change(cache))
            assertNull(cache.resolve(source, sourceSize, cardSize, false) { null })
        }
    }

    @Test fun zeroSizedAndColdSourcesNeverManufactureASamplingMap() {
        val cache = RetainedGlassMapping()
        assertNull(cache.resolve(source, sourceSize, cardSize, false) { null })
        cache.resolve(source, sourceSize, cardSize, true) { first }
        assertNull(cache.resolve(source, IntSize.Zero, cardSize, false) { fail("Zero source must not sample"); first })
        assertNull(cache.resolve(source, sourceSize, IntSize.Zero, false) { fail("Zero consumer must not sample"); first })
    }
}
