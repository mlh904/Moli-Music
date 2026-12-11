package com.songguomusic.app.data.sources

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class CacheFirstRecommendationTest {
    @Test fun retainedCacheIsVisibleBeforeSuspendedNetworkCompletes() = runBlocking {
        val cache = DailyRecommendationCache<Int>()
        val visible = CompletableDeferred<List<Int>>()
        val network = CompletableDeferred<List<Int>>()
        var stored: Pair<String, List<Int>>? = "yesterday" to listOf(1, 2)
        val load = async {
            cache.load("account:daily", "today", read = { stored },
                write = { date, values -> stored = date to values },
                publishCached = { visible.complete(it) }, fetch = { network.await() })
        }
        assertEquals(listOf(1, 2), visible.await())
        assertFalse(load.isCompleted)
        network.complete(listOf(3))
        assertEquals(listOf(3), load.await())
        assertEquals("today" to listOf(3), stored)
    }

    @Test fun freshCachePublishesWithoutAnyNetwork() = runBlocking {
        var published = emptyList<Int>()
        val result = DailyRecommendationCache<Int>().load("owner:daily", "today",
            read = { "today" to listOf(7) }, write = { _, _ -> error("Unexpected write") },
            publishCached = { published = it }, fetch = { error("Unexpected network") })
        assertEquals(listOf(7), published)
        assertEquals(published, result)
    }

    @Test fun failedSyncRetainsDisplayedCacheAndDoesNotPoisonDisk() = runBlocking {
        var visible = emptyList<Int>()
        var writes = 0
        val stored = "yesterday" to listOf(4)
        val result = runCatching { DailyRecommendationCache<Int>().load("owner:radar", "today",
            read = { stored }, write = { _, _ -> writes++ }, publishCached = { visible = it },
            fetch = { throw java.io.IOException("offline") }) }
        assertTrue(result.isFailure)
        assertEquals(listOf(4), visible)
        assertEquals(0, writes)
    }

    @Test fun explicitRefreshPublishesExistingRowsThenReplacesOnSuccess() = runBlocking {
        val events = mutableListOf<String>()
        val result = DailyRecommendationCache<Int>().load("owner:daily", "today", force = true,
            read = { "today" to listOf(1) }, write = { _, _ -> events += "write" },
            publishCached = { events += "cached:${it.single()}" },
            fetch = { events += "network"; listOf(2) })
        assertEquals(listOf("cached:1", "network", "write"), events)
        assertEquals(listOf(2), result)
    }

    @Test fun clearedCacheStartsNewFillRatherThanReturningEmptyForever() = runBlocking {
        val cache = DailyRecommendationCache<Int>()
        var disk: Pair<String, List<Int>>? = "today" to listOf(5)
        var fetches = 0
        suspend fun load() = cache.load("owner:daily", "today", read = { disk },
            write = { date, values -> disk = date to values }, fetch = { fetches++; listOf(9) })
        assertEquals(listOf(5), load())
        disk = null
        assertEquals(listOf(9), load())
        assertEquals(1, fetches)
        assertEquals("today" to listOf(9), disk)
    }
}
