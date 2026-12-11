package com.songguomusic.app.util

import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import org.junit.Assert.*
import org.junit.Test

class ArtworkRequestPlanTest {
    private fun cover(size: Int = 300, host: String = "example.invalid", token: String = "first") =
        "https://$host/rest/getCoverArt.view?id=cover&u=account&t=$token&s=salt&size=$size"

    @Test fun navidromeCoversUseTheOriginalSizeBuckets() {
        for ((pixels, expected) in listOf(1 to 160, 160 to 160, 161 to 300, 300 to 300,
            301 to 600, 600 to 600)) {
            val plan = artworkRequestPlan(cover(), pixels)
            assertEquals(expected != 300, plan.resized)
            assertEquals(expected.toString(), plan.download.toHttpUrlOrNull()?.queryParameter("size"))
            assertEquals(cover(), plan.original)
        }
    }

    @Test fun privateHttpServerPortsAndReverseProxyPathsRemainSupported() {
        val source = "http://192.0.2.10:4533/music/rest/getCoverArt.view?id=cover&u=account&t=first&s=salt&size=300&v=1.16.1"
        val plan = artworkRequestPlan(source, 96)
        assertEquals("160", plan.download.toHttpUrlOrNull()?.queryParameter("size"))
        assertEquals("/music/rest/getCoverArt.view", plan.download.toHttpUrlOrNull()?.encodedPath)
        assertEquals("1.16.1", plan.download.toHttpUrlOrNull()?.queryParameter("v"))
        assertEquals(4533, plan.download.toHttpUrlOrNull()?.port)
    }

    @Test fun rotatedTokensAndSizeBucketsKeepDistinctIsolatedStableKeys() {
        val original = checkNotNull(subsonicArtworkIdentity(cover(token = "first")))
        val rotated = checkNotNull(subsonicArtworkIdentity(cover(token = "second")))
        assertEquals(original, rotated)
        assertNotEquals(original, checkNotNull(subsonicArtworkIdentity(cover(size = 600))))
        for (changed in listOf(cover(host = "other.invalid"), cover().replace("id=cover", "id=other"),
            cover().replace("u=account", "u=other"))) {
            assertNotEquals(original, checkNotNull(subsonicArtworkIdentity(changed)))
        }
        val plan = artworkRequestPlan(cover(), 96)
        val small = checkNotNull(subsonicArtworkIdentity(plan.download))
        assertNotEquals(original, small)
        assertEquals(small, checkNotNull(subsonicArtworkIdentity(artworkRequestPlan(
            cover(token = "second"), 96).download)))
        assertEquals(original, checkNotNull(subsonicArtworkIdentity(artworkRequestPlan(cover(), 300).download)))
    }

    @Test fun unknownSignedUrlsMissingAuthenticationAndOriginalSizeKeepTheirExactIdentity() {
        for (source in listOf("https://example.invalid/cover.jpg?id=cover&size=300",
            cover().replace("&s=salt", ""), cover().replace("&u=account", ""),
            cover().replace("https://", "https://user:password@"), cover(601))) {
            assertEquals(ArtworkRequestPlan(source, source), artworkRequestPlan(source, 96))
        }
        assertEquals(cover(), artworkRequestPlan(cover(), null).download)
        assertEquals(cover(), artworkRequestPlan(cover(), 0).download)
        assertEquals(cover(), artworkRequestPlan(cover(), 900).download)
        assertEquals(cover(), artworkRequestPlan(cover(), 2048).download)
        assertEquals(cover(size = 160), artworkRequestPlan(cover(size = 160), 96).download)
    }
}
