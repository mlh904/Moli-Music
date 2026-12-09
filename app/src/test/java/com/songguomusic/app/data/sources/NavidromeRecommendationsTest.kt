package com.songguomusic.app.data.sources

import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.*
import org.junit.Assert.*
import org.junit.Test

class NavidromeRecommendationsTest {
    private fun response(body: String) = Json.parseToJsonElement(body).jsonObject

    @Test fun dailyUsesNewestAlbumsAndRandomSongsWithoutInventingTracks() = runBlocking {
        val calls = mutableListOf<String>()
        val rows = navidromeRecommendationRecords(NavidromeRecommendation.DAILY) { method, params ->
            calls += method
            when (method) {
                "getAlbumList2" -> {
                    assertEquals("newest", params["type"])
                    response("""{"albumList2":{"album":[{"id":"album-a"}]}}""")
                }
                "getAlbum" -> {
                    assertEquals("album-a", params["id"])
                    response("""{"album":{"song":[{"id":"one","title":"Recent"}]}}""")
                }
                "getRandomSongs" -> response("""{"randomSongs":{"song":[{"id":"one"},{"id":"two"},{"title":"Missing ID"}]}}""")
                else -> error("Unexpected method")
            }
        }
        assertEquals(listOf("getAlbumList2", "getAlbum", "getRandomSongs"), calls)
        assertEquals(listOf("one", "two"), rows.map { it["id"]!!.jsonPrimitive.content })
        assertEquals("Recent", rows.first()["title"]!!.jsonPrimitive.content)
    }

    @Test fun radarKeepsStarredThenFrequentThenDiscoveryAndDeduplicates() = runBlocking {
        val rows = navidromeRecommendationRecords(NavidromeRecommendation.RADAR) { method, params ->
            when (method) {
                "getStarred2" -> response("""{"starred2":{"song":[{"id":"star"}]}}""")
                "getAlbumList2" -> {
                    assertEquals("frequent", params["type"])
                    response("""{"albumList2":{"album":[{"id":"frequent"}]}}""")
                }
                "getAlbum" -> response("""{"album":{"song":[{"id":"star"},{"id":"frequent"}]}}""")
                "getRandomSongs" -> response("""{"randomSongs":{"song":[{"id":"random"}]}}""")
                else -> error("Unexpected method")
            }
        }
        assertEquals(listOf("star", "frequent", "random"), rows.map { it["id"]!!.jsonPrimitive.content })
    }

    @Test fun emptyLibraryStaysEmptyAndMalformedResponseFails() = runBlocking {
        val empty = navidromeRecommendationRecords(NavidromeRecommendation.DAILY) { method, _ ->
            response(if (method == "getAlbumList2") """{"albumList2":{}}""" else """{"randomSongs":{}}""")
        }
        assertTrue(empty.isEmpty())
        try {
            navidromeRecommendationRecords(NavidromeRecommendation.RADAR) { _, _ -> response("{}") }
            fail("Missing server data must fail")
        } catch (_: SourceConnectionException) { }
    }
}
