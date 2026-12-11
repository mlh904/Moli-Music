package com.songguomusic.app

import android.Manifest
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.view.doOnPreDraw
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.songguomusic.app.data.prefs.AnimationSpeed
import com.songguomusic.app.data.prefs.FontColorPreference
import com.songguomusic.app.data.prefs.SettingsRepository
import com.songguomusic.app.diagnostics.FramePerformanceDiagnostics
import com.songguomusic.app.diagnostics.FramePerformanceOverlay
import com.songguomusic.app.ui.AppRoot
import com.songguomusic.app.ui.theme.MineradioTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var settingsRepository: SettingsRepository
    @Inject lateinit var mainActivityStartState: MainActivityStartState
    private val refreshRateController by lazy { WindowRefreshRateController(window) }

    override fun dump(prefix: String, fd: java.io.FileDescriptor?, writer: java.io.PrintWriter, args: Array<out String>?) {
        super.dump(prefix, fd, writer, args)
        writer.println(prefix + "SONG_CHROME_RUNTIME " + com.songguomusic.app.ui.components.chrome.ChromeRuntimeDiagnostics.describe())
    }

    @OptIn(androidx.activity.ExperimentalActivityApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        // Preserve the existing callback priority across page START/STOP while
        // adopting the newer dispatcher implementation.
        androidx.activity.ActivityFlags.isOnBackPressedLifecycleOrderMaintained = false
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Edge-to-edge 底部由 Compose 自己绘制，禁止系统补一层导航栏对比色矩形。
            window.isNavigationBarContrastEnforced = false
        }
        updateWindowBackground(resources.configuration)
        requestNotificationPermissionIfNeeded()
        setContent {
            // Keep business startup concurrent; the existing AppRoot first-draw gate waits for
            // these disk settings so its first visible frame uses the saved speed and text color.
            val animationSpeed: AnimationSpeed? by settingsRepository.animationSpeed
                .collectAsStateWithLifecycle(initialValue = null)
            val fontColor: FontColorPreference? by settingsRepository.fontColor
                .collectAsStateWithLifecycle(initialValue = null)
            val frameDiagnosticsEnabled by settingsRepository.framePerformanceDiagnosticsEnabled
                .collectAsStateWithLifecycle(initialValue = false)
            MineradioTheme(
                animationSpeed = animationSpeed?.multiplier ?: 1f,
                customFontColorArgb = fontColor?.argb,
            ) {
                Box(Modifier.fillMaxSize()) {
                    AppRoot(
                        measureHomeStartup = savedInstanceState == null,
                        motionSettingsReady = animationSpeed != null && fontColor != null,
                    )
                    if (frameDiagnosticsEnabled) FramePerformanceOverlay(
                        Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(8.dp),
                    )
                }
            }
        }
        lifecycleScope.launch {
            repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.RESUMED) {
                settingsRepository.framePerformanceDiagnosticsEnabled.collectLatest { enabled ->
                    if (enabled) FramePerformanceDiagnostics.start(window)
                    else FramePerformanceDiagnostics.stop()
                }
            }
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        enableEdgeToEdge()
        updateWindowBackground(newConfig)
        refreshRateController.refresh()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
            // Activity 1.13 also reapplies edge-to-edge from a decor child. Restore
            // the App-owned bar before drawing, even if that child runs after us.
            window.decorView.doOnPreDraw { window.isNavigationBarContrastEnforced = false }
        }
    }

    // uiMode is handled in place: keep the Compose tree, decoded artwork and glass producers alive.
    private fun updateWindowBackground(configuration: Configuration) {
        val dark = configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
        window.setBackgroundDrawable(ColorDrawable(com.songguomusic.app.ui.theme.windowBackgroundArgb(dark)))
    }

    override fun onStart() {
        super.onStart()
        mainActivityStartState.setStarted(true)
    }

    override fun onResume() {
        super.onResume()
        refreshRateController.start()
    }

    override fun onPause() {
        refreshRateController.stop()
        FramePerformanceDiagnostics.stop()
        super.onPause()
    }

    override fun onStop() {
        mainActivityStartState.setStarted(false)
        super.onStop()
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1001)
        }
    }
}
