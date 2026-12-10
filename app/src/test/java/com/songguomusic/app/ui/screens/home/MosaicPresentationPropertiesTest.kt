package com.songguomusic.app.ui.screens.home

import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class MosaicPresentationPropertiesTest {
    @Test fun onlySuccessfulCurrentIdentityDecodesReleaseTilesAndFailuresRestoreThem() {
        val random = Random(10003)
        repeat(1_000) {
            var identity = "account-0"
            var model = MosaicPresentation(identity)
            var successful = false
            repeat(80) { event ->
                when (random.nextInt(4)) {
                    0 -> {
                        identity = "account-" + event + "-" + random.nextInt()
                        model = MosaicPresentation(identity)
                        successful = false
                    }
                    1 -> {
                        model = model.decoded(identity)
                        successful = true
                    }
                    2 -> {
                        model = model.failed(identity)
                        successful = false
                    }
                    else -> {
                        val stale = "stale-$identity"
                        val before = model
                        model = model.decoded(stale).failed(stale)
                        assertEquals(before, model)
                    }
                }
                assertEquals(!successful, model.showTiles)
                assertEquals(identity, model.key)
            }
        }
        assertTrue(MosaicPresentation(null).decoded("stale").showTiles)
    }
}
