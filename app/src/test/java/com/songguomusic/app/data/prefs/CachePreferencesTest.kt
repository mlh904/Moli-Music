package com.songguomusic.app.data.prefs

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import java.io.File
import java.nio.file.Files
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.Assert.*
import org.junit.Test

class CachePreferencesTest {
    @Test fun allCacheChoicesSurviveClosingAndReopeningTheActualDataStore() = runBlocking {
        val directory = Files.createTempDirectory("moli-cache-preferences").toFile()
        val file = File(directory, "settings.preferences_pb")
        var scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            var settings = SettingsRepository(PreferenceDataStoreFactory.create(scope = scope, produceFile = { file }))
            assertEquals(512, settings.artworkCacheCapacityMb.first())
            assertEquals(1024, settings.audioCacheCapacityMb.first())
            assertEquals(12, settings.artworkRequestConcurrency.first())
            for ((mb, concurrency) in cacheCapacityChoicesMb.zip(artworkConcurrencyChoices)) {
                settings.setArtworkCacheCapacityMb(mb)
                settings.setAudioCacheCapacityMb(mb)
                settings.setArtworkRequestConcurrency(concurrency)
                scope.coroutineContext[Job]!!.cancelAndJoin()
                scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
                settings = SettingsRepository(PreferenceDataStoreFactory.create(scope = scope, produceFile = { file }))
                assertEquals(mb, settings.artworkCacheCapacityMb.first())
                assertEquals(mb, settings.audioCacheCapacityMb.first())
                assertEquals(concurrency, settings.artworkRequestConcurrency.first())
            }
        } finally { scope.coroutineContext[Job]!!.cancelAndJoin(); directory.deleteRecursively() }
    }

    @Test fun invalidValuesDoNotCreateAnUnselectablePersistedLimit() = runBlocking {
        val directory = Files.createTempDirectory("moli-cache-preferences-invalid").toFile()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val settings = SettingsRepository(PreferenceDataStoreFactory.create(scope = scope,
                produceFile = { File(directory, "settings.preferences_pb") }))
            for (value in listOf(-1, 0, 513, Int.MAX_VALUE)) {
                try { settings.setArtworkCacheCapacityMb(value); fail() } catch (_: IllegalArgumentException) { }
                try { settings.setAudioCacheCapacityMb(value); fail() } catch (_: IllegalArgumentException) { }
                try { settings.setArtworkRequestConcurrency(value); fail() } catch (_: IllegalArgumentException) { }
            }
            assertEquals(512, settings.artworkCacheCapacityMb.first())
            assertEquals(1024, settings.audioCacheCapacityMb.first())
            assertEquals(12, settings.artworkRequestConcurrency.first())
        } finally { scope.coroutineContext[Job]!!.cancelAndJoin(); directory.deleteRecursively() }
    }
}
