package com.songguomusic.app.util

import org.junit.Assert.*
import org.junit.Test

class SubsonicResourceCacheKeyTest {
    private val resource = "https://example.invalid/rest/stream.view?id=song&u=test&t=first&s=salt-one&maxBitRate=192"
    @Test fun randomizedAuthenticationReusesOneResource() {
        val key = subsonicResourceCacheKey(resource)
        assertNotNull(key)
        assertEquals(key, subsonicResourceCacheKey(resource.replace("first", "second").replace("salt-one", "salt-two")))
        assertFalse(key!!.contains("test"))
        assertEquals(subsonicResourceCacheKey(resource.replace("stream.view", "getCoverArt.view")),
            subsonicResourceCacheKey(resource.replace("stream.view", "getCoverArt.view").replace("first", "second")))
    }
    @Test fun keepsAccountsSongsAndQualitiesSeparate() {
        val key = subsonicResourceCacheKey(resource)
        listOf(resource.replace("u=test", "u=other"), resource.replace("id=song", "id=other"),
            resource.replace("192", "320"), resource.replace("example.invalid", "other.invalid")).forEach {
            assertNotEquals(key, subsonicResourceCacheKey(it))
        }
        assertNull(subsonicResourceCacheKey("https://example.invalid/image.jpg"))
    }

    @Test fun randomAuthRotationsReuseResourcesButNeverOtherOwnersOrQualities() {
        val random=kotlin.random.Random(9022)
        repeat(1000) {
            val user="u${random.nextLong()}";val id="s${random.nextLong()}"
            val url="https://example.invalid/rest/stream.view?id=$id&u=$user&t=${random.nextLong()}&s=${random.nextLong()}&maxBitRate=192"
            val rotated=url.replace(Regex("([?&][ts]=)[^&]+")) { "${it.groupValues[1]}${random.nextLong()}" }
            val key=subsonicResourceCacheKey(url)
            assertNotNull(key);assertEquals(key,subsonicResourceCacheKey(rotated))
            assertNotEquals(key,subsonicResourceCacheKey(url.replace("u=$user","u=other-$user")))
            assertNotEquals(key,subsonicResourceCacheKey(url.replace("maxBitRate=192","maxBitRate=320")))
            assertNotEquals(key,subsonicResourceCacheKey(url.replace("id=$id","id=other-$id")))
        }
    }

    @Test fun displayedNavidromeCoverReusesCoilMemoryAndDerivedArtworkIdentity() {
        val cover = resource.replace("stream.view", "getCoverArt.view") + "&size=300"
        val rotated = cover.replace("first", "second").replace("salt-one", "salt-two")
        val coilKey = checkNotNull(subsonicResourceCacheKey(cover))
        assertEquals(coilKey, artworkDisplayIdentity(cover))
        assertEquals(coilKey, artworkDisplayIdentity(rotated))
        assertEquals(artworkMemoryMatchIdentity(coilKey), artworkMemoryMatchIdentity(rotated))
        val encodedPath = cover.replace("getCoverArt.view", "%67etCoverArt.view")
        assertEquals(subsonicResourceCacheKey(encodedPath), artworkDisplayIdentity(encodedPath))
        assertFalse(artworkDisplayIdentity(cover).contains("example.invalid"))
    }

    @Test fun displayedNavidromeCoverKeepsServerAccountCoverAndSizeSeparate() {
        val cover = resource.replace("stream.view", "getCoverArt.view") + "&size=300"
        val identity = artworkDisplayIdentity(cover)
        listOf(cover.replace("example.invalid", "other.invalid"),
            cover.replace("u=test", "u=other"), cover.replace("id=song", "id=other"),
            cover.replace("size=300", "size=600"), cover.replace("/rest/", "/other/rest/")).forEach {
            assertNotEquals(identity, artworkDisplayIdentity(it))
            assertNotEquals(artworkMemoryMatchIdentity(cover), artworkMemoryMatchIdentity(it))
        }
    }

    @Test fun streamAndUnknownSignedImageUrlsKeepTheirOriginalDisplayIdentity() {
        val signed = "https://example.invalid/image.jpg?id=song&u=test&t=first&s=salt-one"
        val missingAuth = "https://example.invalid/rest/getCoverArt.view?id=song&u=test"
        listOf(resource, signed, missingAuth).forEach {
            assertNull(subsonicArtworkIdentity(it))
            assertEquals(it, artworkDisplayIdentity(it))
            assertEquals(it, artworkMemoryMatchIdentity(it))
        }
        assertNotNull(subsonicResourceCacheKey(resource))
    }
}
