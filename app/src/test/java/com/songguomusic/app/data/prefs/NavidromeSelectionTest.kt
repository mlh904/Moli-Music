package com.songguomusic.app.data.prefs

import org.junit.Assert.*
import org.junit.Test

class NavidromeSelectionTest {
    @Test fun sourceInstancesStayDistinctAndNeverBecomeBuiltinOrPlugin() {
        for (id in listOf("server-a", "server-b")) {
            val key = "navidrome:$id"
            assertEquals(key, normalizeSourceSwitcherSelection(key))
            assertEquals(id, browsingNavidromeId(key))
            assertNull(browsingBuiltinSource(key))
            assertNull(browsingPluginId(key))
        }
    }
    @Test fun rejectsAddressesAndEmptyInstances() {
        for (key in listOf("navidrome:", "navidrome:https://example.invalid", "navidrome:a/b")) {
            assertNull(normalizeSourceSwitcherSelection(key))
        }
        assertEquals("builtin:QQ", normalizeSourceSwitcherSelection("builtin:QQ"))
        assertEquals("plugin:example", normalizeSourceSwitcherSelection("plugin:example"))
    }

    @Test fun randomServerSelectionsRemainScopedAndAddressesAreRejected() {
        val random=kotlin.random.Random(9023)
        repeat(1000) {
            val id=java.util.UUID(random.nextLong(),random.nextLong()).toString()
            val key="navidrome:$id"
            assertEquals(key,normalizeSourceSwitcherSelection(key))
            assertEquals(id,browsingNavidromeId(key))
            assertNull(browsingBuiltinSource(key));assertNull(browsingPluginId(key))
            assertNull(normalizeSourceSwitcherSelection("navidrome:https://$id.invalid"))
        }
    }
}
