package com.songguomusic.app.data.prefs

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import java.io.File
import java.nio.file.Files
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StartupAutoplayPreferencesTest {
    @Test fun startupAutoplayDefaultsOffAndPersistsAcrossReopen() = runBlocking {
        val directory = Files.createTempDirectory("moli-startup-autoplay").toFile()
        val file = File(directory, "settings.preferences_pb")
        var scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            var settings = SettingsRepository(PreferenceDataStoreFactory.create(scope = scope, produceFile = { file }))
            assertFalse(settings.startupAutoplay.first())

            settings.setStartupAutoplay(true)
            scope.coroutineContext[Job]!!.cancelAndJoin()
            scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
            settings = SettingsRepository(PreferenceDataStoreFactory.create(scope = scope, produceFile = { file }))
            assertTrue(settings.startupAutoplay.first())

            settings.setStartupAutoplay(false)
            scope.coroutineContext[Job]!!.cancelAndJoin()
            scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
            settings = SettingsRepository(PreferenceDataStoreFactory.create(scope = scope, produceFile = { file }))
            assertFalse(settings.startupAutoplay.first())
        } finally {
            scope.coroutineContext[Job]!!.cancelAndJoin()
            directory.deleteRecursively()
        }
    }
}
