package com.songguomusic.app.player

import androidx.media3.datasource.cache.Cache
import androidx.media3.datasource.cache.CacheSpan
import java.io.File
import java.lang.reflect.Proxy
import org.junit.Assert.*
import org.junit.Test

class ResizableAudioCacheEvictorTest {
    private class Store(limit: Long) {
        val evictor = ResizableAudioCacheEvictor(limit)
        val removed = mutableListOf<CacheSpan>()
        val cache: Cache = Proxy.newProxyInstance(Cache::class.java.classLoader, arrayOf(Cache::class.java)) { _, method, args ->
            if (method.name == "removeSpan") {
                val span = args!![0] as CacheSpan
                removed += span
                evictor.onSpanRemoved(cacheInstance(), span)
            }
            null
        } as Cache
        private fun cacheInstance(): Cache = cache
        fun add(key: String, size: Long, touched: Long) = CacheSpan(key, 0, size, touched, File(key)).also {
            evictor.onSpanAdded(cache, it)
        }
    }

    @Test fun shrinkingImmediatelyEvictsLeastRecentlyUsedSpans() {
        val store = Store(300)
        val first = store.add("first", 100, 1)
        val second = store.add("second", 100, 2)
        store.add("third", 100, 3)
        store.evictor.resize(store.cache, 120)
        assertEquals(listOf(first, second), store.removed)
    }
    @Test fun touchedSpanSurvivesAndTheSameOwnerCanCacheAfterClearing() {
        val store = Store(200)
        val first = store.add("first", 100, 1)
        val second = store.add("second", 100, 2)
        val touched = CacheSpan("first", 0, 100, 3, File("first"))
        store.evictor.onSpanTouched(store.cache, first, touched)
        store.evictor.resize(store.cache, 100)
        assertEquals(listOf(second), store.removed)
        store.evictor.onSpanRemoved(store.cache, touched)
        store.add("fresh", 100, 4)
        assertEquals(1, store.removed.size)
    }
    @Test fun growingAllowsMoreSpansAndIncomingWritesReserveCapacity() {
        val store = Store(100)
        val first = store.add("first", 100, 1)
        store.evictor.resize(store.cache, 300)
        store.add("second", 100, 2)
        assertTrue(store.removed.isEmpty())
        store.evictor.onStartFile(store.cache, "third", 0, 150)
        assertEquals(listOf(first), store.removed)
    }
}
