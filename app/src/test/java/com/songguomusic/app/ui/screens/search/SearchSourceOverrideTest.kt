package com.songguomusic.app.ui.screens.search

import com.songguomusic.app.data.model.MusicSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SearchSourceOverrideTest {
    private fun scope(
        selection: String? = "builtin:QQ",
        remembered: MusicSource = MusicSource.QQ,
        override: MusicSource? = null,
        navidromeId: String? = "server-a",
    ) = resolveSearchSourceScope(
        selection = selection,
        remembered = remembered,
        availableSources = listOf(MusicSource.LOCAL, MusicSource.NETEASE, MusicSource.QQ, MusicSource.KUGOU, MusicSource.NAVIDROME),
        installedPlugins = emptyList(),
        searchablePlugins = emptySet(),
        activePlugin = null,
        navidromeSourceId = navidromeId,
        overrideSource = override,
    )

    @Test fun searchOnlyOverrideUsesTheTemporarySourceWithoutChangingBrowsingSelection() {
        val normal = scope(selection = "builtin:QQ")
        val overridden = scope(selection = "builtin:QQ", override = MusicSource.NETEASE)
        assertEquals(MusicSource.QQ, normal.source)
        assertEquals(MusicSource.NETEASE, overridden.source)
        assertEquals(MusicSource.NETEASE, overridden.overrideSource)
        assertEquals("builtin:QQ", normal.browsingSelection)
        assertEquals("builtin:NETEASE", overridden.browsingSelection)
        assertEquals("override:NETEASE", overridden.resolutionKey)
        assertNotEquals(normal.searchIdentity, overridden.searchIdentity)
    }

    @Test fun switchingBackToTheBrowsingSourceKeepsIdentityStable() {
        val normal = scope(selection = "builtin:QQ")
        val overrideToSame = scope(selection = "builtin:QQ", override = MusicSource.QQ)
        assertEquals(MusicSource.QQ, overrideToSame.source)
        assertNotEquals(normal.searchIdentity, overrideToSame.searchIdentity)
        assertEquals("override:QQ", overrideToSame.resolutionKey)
    }

    @Test fun overrideToNavidromeCarriesTheConfiguredServerOnlyInItsScopeIdentity() {
        val overridden = scope(selection = "builtin:QQ", override = MusicSource.NAVIDROME)
        assertEquals(MusicSource.NAVIDROME, overridden.source)
        assertEquals("server-a", overridden.dataSourceId)
        assertEquals("navidrome:server-a", overridden.pluginScope)
        assertNull(scope(selection = "builtin:QQ").overrideSource)
    }

    @Test fun noOverrideStillFallsBackToRememberedSource() {
        val result = scope(selection = null, remembered = MusicSource.KUGOU)
        assertEquals(MusicSource.KUGOU, result.source)
        assertEquals(null, result.overrideSource)
    }
}
