package com.songguomusic.app

import com.songguomusic.app.ui.components.chrome.ChromeHistoryPolicy
import org.junit.Assert.*
import org.junit.Test

class ChromeDisplayCadencePropertiesTest {
    @Test fun everyNewDisplayFrameMaySubmitAt60_90_120Hz() {
        for (hz in listOf(60,90,120)) {
            val interval=1_000_000_000L/hz
            var previous=1_000_000_000L
            repeat(1000) {
                val current=previous+interval
                assertTrue("$hz Hz frame must not be gated by an old 33ms limit",
                    ChromeHistoryPolicy.canSubmit(current,previous,inFlight=false))
                val timing=ChromeHistoryPolicy.frameTiming(current,previous)
                assertEquals(interval/1_000_000_000f,timing.deltaSeconds,.00001f)
                assertTrue(timing.meanBlend in 0f..1f)
                previous=current
            }
        }
    }

    @Test fun gpuFenceStillPreventsOverlappingBatchesAndDuplicateFrameSubmission() {
        val now=1_000_000_000L
        assertFalse(ChromeHistoryPolicy.canSubmit(now+8_333_333L,now,inFlight=true))
        assertFalse(ChromeHistoryPolicy.canSubmit(now,now,inFlight=false))
        assertFalse(ChromeHistoryPolicy.canSubmit(now-1L,now,inFlight=false))
        assertEquals(1f,ChromeHistoryPolicy.frameTiming(now,0).meanBlend,0f)
    }
}
