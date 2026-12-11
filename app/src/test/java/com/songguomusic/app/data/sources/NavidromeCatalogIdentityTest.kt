package com.songguomusic.app.data.sources

import com.songguomusic.app.data.model.MusicSource
import com.songguomusic.app.data.remote.catalog.validCatalogId
import org.junit.Assert.*
import org.junit.Test

class NavidromeCatalogIdentityTest {
    @Test fun catalogScopeTracksSavedServerAndAccountButIgnoresDisplayName() {
        val source = MusicDataSource("server-a", "navidrome", "名称", "https://example.invalid", "encrypted-fixture")
        val credentials = MusicSourceCredentials("account-a", "password-fixture")
        val scope = navidromeCatalogOwner(source, credentials)
        assertEquals(scope, navidromeCatalogOwner(source.copy(name = "重命名"), credentials))
        val changed = listOf(
            source.copy(id = "server-b") to credentials,
            source.copy(address = "https://other.invalid") to credentials,
            source.copy(credentialCiphertext = "other-encrypted-fixture") to credentials,
            source to credentials.copy(username = "account-b"),
        ).map { (saved, login) -> navidromeCatalogOwner(saved, login) }
        assertEquals(5, (changed + scope).toSet().size)
        val reference = navidromeCatalogId(source.id, scope, "artist-1")
        assertEquals(listOf(source.id, scope, "artist-1"), decodeNavidromeCatalogId(reference))
    }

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
