package com.songguomusic.app

import com.songguomusic.app.diagnostics.frameExceedsRefreshBudget
import org.junit.Assert.*
import org.junit.Test

class FramePerformanceBudgetPropertiesTest {
    @Test fun eachDisplayRateUsesItsOwnFrameBudget() {
        assertFalse(frameExceedsRefreshBudget(16_000_000L, 60f))
        assertTrue(frameExceedsRefreshBudget(17_000_000L, 60f))
        assertTrue(frameExceedsRefreshBudget(12_000_000L, 90f))
        assertTrue(frameExceedsRefreshBudget(9_000_000L, 120f))
        assertFalse(frameExceedsRefreshBudget(8_000_000L, 120f))
    }

    @Test fun invalidRatesAndNonpositiveFrameDurationsAreNotClassifiedAsMissedBudgets() {
        for (rate in listOf(0f,-1f,Float.NaN,Float.POSITIVE_INFINITY))
            assertFalse(frameExceedsRefreshBudget(1_000_000_000L,rate))
        assertFalse(frameExceedsRefreshBudget(0L,120f))
        assertFalse(frameExceedsRefreshBudget(-1L,120f))
    }
}
