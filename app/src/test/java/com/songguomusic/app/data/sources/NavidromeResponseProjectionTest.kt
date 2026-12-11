package com.songguomusic.app.data.sources

import com.songguomusic.app.data.model.MusicSource
import com.songguomusic.app.data.model.Song
import com.songguomusic.app.data.remote.PlatformPlaylist
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class NavidromeResponseProjectionTest {
    @Test fun legacyCatalogCompositesAreNotUsedBeforeAnySongsHaveLoaded() {
        val legacy = playlist("server-composite")
        val current = navidromePlaylistArtwork(legacy)
        assertEquals("", current.artworkUrl)
        assertEquals(legacy.id, current.id)
        assertEquals(legacy.name, current.name)
        assertEquals(100, current.trackCount)
        assertEquals("", navidromePlaylistArtwork(playlist(), cached = legacy).artworkUrl)
    }

    @Test fun detailAndLegacyDiskSnapshotsAlwaysUseFirstSongInsteadOfPlaylistComposite() {
        val tracks = listOf(song("first", "first-cover"), song("second", "second-cover"))
        val resolved = navidromePlaylistArtwork(playlist("server-composite"), tracks)
        assertEquals("first-cover", resolved.artworkUrl)
        assertEquals("fixture", resolved.platformData["dataSourceId"])
        assertEquals(resolved, navidromePlaylistArtwork(resolved, tracks))
    }

    @Test fun cachedSingleArtworkSurvivesSerializationAndMetadataRefresh() {
        val resolved = navidromePlaylistArtwork(playlist("server-composite"), listOf(song("first", "first-cover")))
        val restored = Json.decodeFromString(PlatformPlaylist.serializer(),
            Json.encodeToString(PlatformPlaylist.serializer(), resolved))
        assertEquals("first-cover", navidromePlaylistArtwork(restored).artworkUrl)
        val refreshed = navidromePlaylistArtwork(playlist("new-server-composite").copy(name = "Renamed", trackCount = 200),
            cached = restored)
        assertEquals("first-cover", refreshed.artworkUrl)
        assertEquals("Renamed", refreshed.name)
        assertEquals(200, refreshed.trackCount)
        assertEquals("", navidromePlaylistArtwork(playlist(), cached = restored.copy(id = "other-playlist")).artworkUrl)
    }

    @Test fun emptyOrUncoveredFirstSongUsesPlaceholderWithoutBorrowingAnotherCover() {
        assertEquals("", navidromePlaylistArtwork(playlist("server-composite"), emptyList()).artworkUrl)
        assertEquals("", navidromePlaylistArtwork(playlist("server-composite"),
            listOf(song("first", null), song("second", "second-cover"))).artworkUrl)
    }

    @Test fun otherProvidersKeepTheirOriginalArtwork() {
        val original = playlist("provider-cover").copy(source = MusicSource.QQ)
        assertSame(original, navidromePlaylistArtwork(original, listOf(song("first", "first-cover"))))
    }

    @Test fun playlistCatalogUsesOnlyOneMetadataRequestAndNeverLoadsTrackListsForArtwork() = runBlocking {
        val requests = mutableListOf<String>()
        val rows = navidromePlaylistRecords { endpoint, _ ->
            requests += endpoint
            Json.parseToJsonElement("""{"playlists":{"playlist":[{"id":"p1","name":"Fixture","songCount":100,"coverArt":"c1"}]}}""") as JsonObject
        }
        assertEquals("p1", rows.single()["id"]?.toString()?.trim('"'))
        assertEquals(listOf("getPlaylists"), requests)
    }

    @Test fun likedSongsPublishOneImmutableBatchAfterProjection() {
        val records = Json.parseToJsonElement("""[
            {"id":"1","starred":"2026-01-01T00:00:00Z"},
            {"id":"2","starred":"2026-01-02T00:00:00Z"},
            {"id":"3"}
        ]""").let { it as kotlinx.serialization.json.JsonArray }.map { it as JsonObject }
        val batches = mutableListOf<Set<String>>()
        val result = projectNavidromeSongs(records, { row ->
            Song(id = 0, title = "", artist = "", album = "", albumId = 0, durationMs = 0,
                path = null, dateAddedSec = 0, track = 0, source = MusicSource.NAVIDROME,
                remoteId = row.getValue("id").toString().trim('"'), dataSourceId = "fixture")
        }, batches::add)

        assertEquals(3, result.size)
        assertEquals(1, batches.size)
        assertEquals(setOf("NAVIDROME:fixture:1", "NAVIDROME:fixture:2"), batches.single())
        assertTrue(result.none { it.platformData.containsKey("password") })
    }

    private fun playlist(artwork: String = "") = PlatformPlaylist(MusicSource.NAVIDROME,
        "server:fixture:p1", "Fixture", 100, artwork, platformData = mapOf("dataSourceId" to "fixture"))

    private fun song(id: String, artwork: String?) = Song(id = 0, title = "", artist = "", album = "",
        albumId = 0, durationMs = 0, path = null, dateAddedSec = 0, track = 0,
        source = MusicSource.NAVIDROME, remoteId = id, dataSourceId = "fixture", remoteArtworkUrl = artwork)
}
