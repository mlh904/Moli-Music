package com.songguomusic.app

import android.app.Application
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.PlatformContext
import com.songguomusic.app.player.PlayerController
import com.songguomusic.app.network.SongHttpClients
import com.songguomusic.app.diagnostics.AppCrashDiagnostics
import com.songguomusic.app.diagnostics.CrashOperation
import com.songguomusic.app.util.createArtworkImageLoader
import com.songguomusic.app.util.configureArtworkLoading
import com.songguomusic.app.data.prefs.SettingsRepository
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

@HiltAndroidApp
class SongguoMusicApp : Application(), SingletonImageLoader.Factory {

    override fun attachBaseContext(base: android.content.Context) {
        super.attachBaseContext(base)
        runCatching { AppCrashDiagnostics.install(this, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE.toLong()) }
        if (!isPluginLoginProcess()) com.songguomusic.app.data.backup.BackupInstaller.install(dataDir)
    }

    override fun newImageLoader(context: PlatformContext): ImageLoader = createArtworkImageLoader(context, httpClients.artwork)

    @Inject
    lateinit var httpClients: SongHttpClients

    @Inject
    lateinit var playerController: dagger.Lazy<PlayerController>

    @Inject
    lateinit var settingsRepository: SettingsRepository

    override fun onCreate() {
        super.onCreate()
        AppCrashDiagnostics.recordOperation(CrashOperation.APP_STARTED)
        if (isPluginLoginProcess()) return
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            combine(settingsRepository.imageCacheCapacityMb, settingsRepository.imageRequestConcurrency) { capacity, concurrency ->
                capacity to concurrency
            }.collect { (capacity, concurrency) -> configureArtworkLoading(this@SongguoMusicApp, capacity, concurrency) }
        }
        // Defer constructing the full PlayerController graph until after Application.onCreate()
        // so MainActivity cold-start inflation and first-frame composition are not blocked.
        android.os.Handler(android.os.Looper.getMainLooper()).post {
            playerController.get().restoreSession()
        }
    }

    private fun isPluginLoginProcess(): Boolean = android.os.Build.VERSION.SDK_INT >= 28 &&
        getProcessName().endsWith(":plugin_login")
}
