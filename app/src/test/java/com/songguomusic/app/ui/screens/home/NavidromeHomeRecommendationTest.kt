package com.songguomusic.app.ui.screens.home

import com.songguomusic.app.data.model.MusicSource
import com.songguomusic.app.data.model.Song
import com.songguomusic.app.data.sources.NavidromeRecommendation
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class NavidromeHomeRecommendationTest {
    private val day = LocalDate.of(2026, 12, 11)
    private fun identity(kind: NavidromeRecommendation = NavidromeRecommendation.DAILY,
        server: String = "server-a", owner: String = "opaque-owner", window: LocalDate = day) =
        NavidromeRecommendationIdentity(kind, server, owner, window)

    private fun song(server: String = "server-a", remote: String = "song-a") = Song(
        id = 1L, title = "title", artist = "artist", album = "album", albumId = 1L,
        durationMs = 1_000L, path = null, dateAddedSec = 0L, track = 1,
        source = MusicSource.NAVIDROME, remoteId = remote, dataSourceId = server,
        remoteArtworkUrl = cover(server, remote, "one"),
    )

    private fun cover(server: String, remote: String, token: String, size: Int = 300) =
        "https://$server.invalid/rest/getCoverArt.view?id=$remote&u=account&t=$token&s=salt&size=$size"

    @Test fun loadedSongsReceiveTheOriginalMosaicIdentityInsteadOfThirtyLiveTiles() {
        val result = navidromeHomeRecommendation(identity(), List(30) { song(remote = "song-$it") }, day)
        assertEquals(30, result.songs.size)
        assertEquals(identity().mosaicIdentity, result.mosaic?.identity)
        assertNotNull(result.mosaic)
    }

    @Test fun dailyRadarServersAndAccountsHaveDifferentCacheScopes() {
        val keys = listOf(identity(), identity(NavidromeRecommendation.RADAR),
            identity(server = "server-b"), identity(owner = "other-owner")).map {
            recommendationMosaicKey(it.mosaicIdentity, listOf("NAVIDROME:server-a:song-a" to cover("server-a", "song-a", "one")),
                900, 276, 3f, day)
        }
        assertEquals(4, keys.toSet().size)
        keys.forEach { assertTrue(requireNotNull(it).matches(Regex("[a-f0-9]{64}"))) }
    }

    @Test fun rotatingAuthenticationKeepsTheSameDurableMosaicKey() {
        val identity = identity().mosaicIdentity
        val original = recommendationMosaicKey(identity, List(35) {
            "NAVIDROME:server-a:song-$it" to cover("server-a", "song-$it", "first")
        }, 900, 276, 3f, day)
        val rotated = recommendationMosaicKey(identity, List(35) {
            "NAVIDROME:server-a:song-$it" to cover("server-a", "song-$it", "second")
        }, 900, 276, 3f, day)
        assertNotNull(original)
        assertEquals(original, rotated)
    }

    @Test fun coverOrderAndIdentityStillInvalidateTheMosaic() {
        val identity = identity().mosaicIdentity
        // The hash function deliberately has no Android Uri dependency; feed the same wire
        // identity the composable passes without invoking Uri.parse in a plain JVM test.
        fun key(rows: List<Pair<String, String>>) = recommendationMosaicKey(identity, rows, 900, 276, 3f, day)
        fun members(songs: List<Song>) = songs.map { it.stableKey to it.remoteArtworkUrl.orEmpty() }
        val songs = listOf(song(remote = "a"), song(remote = "b"), song(remote = "c"))
        assertNotEquals(key(members(songs)), key(members(songs.reversed())))
        assertNotEquals(key(members(songs)), key(members(songs.map {
            it.copy(remoteArtworkUrl = cover("server-a", "changed", "one"))
        })))
        assertNotEquals(key(members(songs)), key(members(songs.map { it.copy(dataSourceId = "server-b") })))
    }

    @Test fun emptyStaleOrOtherServerRowsNeverGainAMosaicIdentity() {
        assertNull(navidromeHomeRecommendation(identity(), emptyList(), day).mosaic)
        assertNull(navidromeHomeRecommendation(identity(window = day.minusDays(1)), listOf(song()), day).mosaic)
        assertNull(navidromeHomeRecommendation(identity(), listOf(song(server = "server-b")), day).mosaic)
    }

    @Test fun mosaicUsesTheSameCalendarDateAsTheNavidromeRecommendationDiskCache() {
        val identity = identity()
        val old = navidromeHomeRecommendation(identity, listOf(song()), day.minusDays(1))
        assertNull(old.mosaic)
        val current = navidromeHomeRecommendation(identity, listOf(song()), day)
        assertNotNull(current.mosaic)
        assertEquals(day, requireNotNull(current.mosaic).identity.windowDate)
    }

    @Test fun keyContainsNeitherServerAddressNorAccountPasswordOrRotatingToken() {
        val key = requireNotNull(recommendationMosaicKey(identity().mosaicIdentity,
            listOf("NAVIDROME:server-a:song-a" to cover("server-a", "song-a", "secret-token")),
            900, 276, 3f, day))
        assertFalse(key.contains("server-a"))
        assertFalse(key.contains("account"))
        assertFalse(key.contains("secret-token"))
        assertFalse(key.contains("salt"))
    }
}
