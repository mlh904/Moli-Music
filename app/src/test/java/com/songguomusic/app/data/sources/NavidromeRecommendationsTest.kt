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

    @Test fun transientFailureIsRetriedOnceAndSucceeds() = runBlocking {
        var attempts = 0
        val result = withNavidromeRetry(retryDelayMs = 0L) {
            attempts++
            if (attempts == 1) throw SourceConnectionException("连接或读取超时") else "loaded"
        }
        assertEquals("loaded", result)
        assertEquals(2, attempts)
    }

    @Test fun secondTransientFailureIsNotRetriedAgain() = runBlocking {
        var attempts = 0
        try {
            withNavidromeRetry(retryDelayMs = 0L) {
                attempts++
                throw SourceConnectionException("网络不通，无法连接服务器，请检查地址与端口")
            }
            fail("A second failure must surface")
        } catch (_: SourceConnectionException) { }
        assertEquals(2, attempts)
    }

    @Test fun authAndMalformedFailuresAreNotRetried() = runBlocking {
        for (reason in listOf("鉴权失败，用户名或密码不正确（错误码 40）", "Subsonic 响应缺少 albumList2 数据")) {
            var attempts = 0
            try {
                withNavidromeRetry(retryDelayMs = 0L) {
                    attempts++
                    throw SourceConnectionException(reason)
                }
                fail("A final failure must surface")
            } catch (_: SourceConnectionException) { }
            assertEquals(reason, 1, attempts)
        }
    }

    @Test fun cancellationIsNeverRetried() = runBlocking {
        var attempts = 0
        try {
            withNavidromeRetry(retryDelayMs = 0L) {
                attempts++
                throw kotlinx.coroutines.CancellationException("stopped")
            }
            fail("Cancellation must propagate")
        } catch (_: kotlinx.coroutines.CancellationException) { }
        assertEquals(1, attempts)
    }

    @Test fun failureReasonIsCurated() {
        assertEquals("连接或读取超时", navidromeRecommendationFailure(SourceConnectionException("连接或读取超时")))
        assertEquals("Navidrome 推荐加载失败", navidromeRecommendationFailure(IllegalStateException("http://user:secret@host")))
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
