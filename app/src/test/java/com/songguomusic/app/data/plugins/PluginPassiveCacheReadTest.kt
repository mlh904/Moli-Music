package com.songguomusic.app.data.plugins

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonPrimitive
import org.junit.Assert.*
import org.junit.Test

class PluginPassiveCacheReadTest {
    private val key = PluginSnapshotKey("plugin", "hash", "account:one", "playlists")
    private class Storage(var snapshot: PluginStoredSnapshot?) : PluginSnapshotStorage {
        var writes = 0
        override suspend fun read(key: PluginSnapshotKey) = snapshot?.takeIf { it.key == key }
        override suspend fun write(value: PluginStoredSnapshot, commit: (() -> Unit) -> Boolean) {
            commit { writes++; snapshot = value }
        }
    }

    @Test fun offscreenStaleDiskReadNeverStartsRefreshAndVisibleReadRevalidatesInBackground() = runBlocking {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        try {
            val storage = Storage(PluginStoredSnapshot(key, 1, JsonPrimitive("cached")))
            var refreshEvents = 0
            var calls = 0
            val cache = PluginBusinessSnapshotCache(scope, storage, { true }, { _, _, _, _ -> refreshEvents++ }, { 1_000_000L })
            assertEquals(JsonPrimitive("cached"), cache.cachedSnapshot(key)?.value)
            assertTrue(cache.state(key).isCached)
            assertFalse(cache.state(key).isRefreshing)
            assertEquals(0, refreshEvents)
            assertEquals(0, storage.writes)
            val finish = CompletableDeferred<Unit>()
            val displayed = cache.getSnapshot(key, false, 10) { calls++; finish.await(); JsonPrimitive("fresh") }
            assertEquals(JsonPrimitive("cached"), displayed.value)
            assertEquals(1, calls)
            assertTrue(cache.state(key).isRefreshing)
            finish.complete(Unit)
            assertEquals(JsonPrimitive("fresh"), cache.cachedSnapshot(key)?.value)
            assertFalse(cache.state(key).isRefreshing)
            assertEquals(1, storage.writes)
        } finally { scope.cancel() }
    }

    @Test fun accountRetiredWhileDiskReadWasRunningCannotPublishItsSeed() = runBlocking {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        try {
            var current = true
            val storage = object : PluginSnapshotStorage {
                override suspend fun read(key: PluginSnapshotKey): PluginStoredSnapshot {
                    current = false
                    return PluginStoredSnapshot(key, 1, JsonPrimitive("old account"))
                }
                override suspend fun write(value: PluginStoredSnapshot, commit: (() -> Unit) -> Boolean) = error("Unexpected write")
            }
            val cache = PluginBusinessSnapshotCache(scope, storage, { current }, { _, _, _, _ -> }, { 100L })
            try { cache.cachedSnapshot(key); fail("Retired owner was published") }
            catch (_: CancellationException) { }
        } finally { scope.cancel() }
    }

    @Test fun passiveReadPreservesAuthenticationFailureAndExplicitRetryCanRecover() = runBlocking {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        try {
            val storage = Storage(PluginStoredSnapshot(key, 1, JsonPrimitive("cached")))
            val cache = PluginBusinessSnapshotCache(scope, storage, { true }, { _, _, _, _ -> }, { 100L })
            try {
                cache.getSnapshot(key, true, 10) { throw MusicPluginException("请重新登录", "signIn") }
                fail("Expected source authentication failure")
            } catch (_: MusicPluginException) { }
            try { cache.cachedSnapshot(key); fail("Passive cache hid an authentication failure") }
            catch (error: MusicPluginException) { assertEquals("signIn", error.code) }
            cache.getSnapshot(key, true, 10) { JsonPrimitive("recovered") }
            assertEquals(JsonPrimitive("recovered"), cache.cachedSnapshot(key)?.value)
        } finally { scope.cancel() }
    }
}
