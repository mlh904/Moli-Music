package com.songguomusic.app.data.sources

import com.songguomusic.app.data.model.MusicSource
import com.songguomusic.app.data.remote.catalog.validCatalogId
import org.junit.Assert.*
import org.junit.Test

class NavidromeCatalogIdentityTest {
    @Test fun sameRemoteIdInDifferentServersAndAccountsNeverSharesCatalogCacheKey() {
        val first = navidromeCatalogId("server-a", "account-a", "remote.with/slash")
        val otherServer = navidromeCatalogId("server-b", "account-a", "remote.with/slash")
        val otherAccount = navidromeCatalogId("server-a", "account-b", "remote.with/slash")
        assertEquals(3, setOf(first, otherServer, otherAccount).size)
        assertEquals(listOf("server-a", "account-a", "remote.with/slash"), decodeNavidromeCatalogId(first))
        assertTrue(validCatalogId(MusicSource.NAVIDROME, first))
    }
    @Test fun malformedAndUnscopedReferencesCannotEnterSharedCatalog() {
        for (id in listOf("", "remote-id", "a.b", "a.b.c.d", "...")) {
            assertFalse(validCatalogId(MusicSource.NAVIDROME, id))
        }
        assertTrue(validCatalogId(MusicSource.QQ, "Mid123"))
        assertTrue(validCatalogId(MusicSource.NETEASE, "123"))
    }
}
