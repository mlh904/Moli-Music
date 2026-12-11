package com.songguomusic.app.data.sources

import com.songguomusic.app.data.model.MusicSource
import com.songguomusic.app.data.model.Song
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NavidromeResponseProjectionTest {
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
}
