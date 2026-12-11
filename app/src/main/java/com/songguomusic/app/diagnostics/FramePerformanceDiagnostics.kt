package com.songguomusic.app.diagnostics

import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import android.view.FrameMetrics
import android.view.Window
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal data class FramePerformanceSnapshot(
    val refreshRateHz: Float,
    val averageFrameMillis: Float,
    val maximumFrameMillis: Float,
    val overBudgetPercent: Float,
    val sampleFrames: Int,
    val droppedMetricCallbacks: Int,
)

internal fun frameExceedsRefreshBudget(frameDurationNanos: Long, refreshRateHz: Float): Boolean =
    frameDurationNanos > 0L && refreshRateHz.isFinite() && refreshRateHz > 0f &&
        frameDurationNanos > 1_000_000_000.0 / refreshRateHz

/** Window frame metrics are collected only while the user's opt-in setting is enabled. */
internal object FramePerformanceDiagnostics {
    private val main = Handler(Looper.getMainLooper())
    private val lock = Any()
    private val mutableSnapshot = MutableStateFlow<FramePerformanceSnapshot?>(null)
    val snapshot: StateFlow<FramePerformanceSnapshot?> = mutableSnapshot.asStateFlow()

    @Volatile private var activeWindow: Window? = null
    @Volatile private var targetRefreshRateHz = 0f
    private var callbackThread: HandlerThread? = null
    private var listener: Window.OnFrameMetricsAvailableListener? = null
    private var session: Any? = null
    private var totalFrameNanos = 0L
    private var maximumFrameNanos = 0L
    private var overBudgetFrames = 0
    private var measuredFrames = 0
    private var droppedCallbacks = 0

    private val publish = object : Runnable {
        override fun run() {
            val window = activeWindow ?: return
            val rate = currentRefreshRate(window)
            if (rate > 0f) targetRefreshRateHz = rate
            val sample = synchronized(lock) {
                if (measuredFrames == 0) null else FramePerformanceSnapshot(
                    refreshRateHz = rate,
                    averageFrameMillis = totalFrameNanos.toDouble().div(measuredFrames).div(1_000_000.0).toFloat(),
                    maximumFrameMillis = maximumFrameNanos / 1_000_000f,
                    overBudgetPercent = overBudgetFrames * 100f / measuredFrames,
                    sampleFrames = measuredFrames,
                    droppedMetricCallbacks = droppedCallbacks,
                )
            }
            if (sample != null) mutableSnapshot.value = sample
            main.postDelayed(this, SAMPLE_INTERVAL_MS)
        }
    }

    @Synchronized fun start(window: Window) {
        if (activeWindow === window && listener != null) return
        stop()
        mutableSnapshot.value = null
        synchronized(lock) {
            totalFrameNanos = 0L
            maximumFrameNanos = 0L
            overBudgetFrames = 0
            measuredFrames = 0
            droppedCallbacks = 0
        }
        targetRefreshRateHz = currentRefreshRate(window)
        val token = Any()
        synchronized(lock) { session = token }
        val callback = Window.OnFrameMetricsAvailableListener { _, metrics, dropped ->
            if (metrics.getMetric(FrameMetrics.FIRST_DRAW_FRAME) == 0L) {
                val duration = metrics.getMetric(FrameMetrics.TOTAL_DURATION)
                if (duration > 0L) synchronized(lock) {
                    if (session === token) {
                        totalFrameNanos += duration
                        if (duration > maximumFrameNanos) maximumFrameNanos = duration
                        val rateAtFrame = targetRefreshRateHz
                        if (frameExceedsRefreshBudget(duration, rateAtFrame)) overBudgetFrames++
                        measuredFrames++
                        droppedCallbacks += dropped.coerceAtLeast(0)
                    }
                }
            }
        }
        listener = callback
        activeWindow = window
        try {
            val thread = HandlerThread("moli-frame-diagnostics")
            callbackThread = thread
            thread.start()
            window.addOnFrameMetricsAvailableListener(callback, Handler(thread.looper))
            publish.run()
        } catch (_: Throwable) {
            stop()
        }
    }

    @Synchronized fun stop() {
        main.removeCallbacks(publish)
        val window = activeWindow
        val callback = listener
        activeWindow = null
        listener = null
        synchronized(lock) { session = null }
        if (window != null && callback != null) {
            runCatching { window.removeOnFrameMetricsAvailableListener(callback) }
        }
        runCatching { callbackThread?.quitSafely() }
        callbackThread = null
        targetRefreshRateHz = 0f
    }

    private fun currentRefreshRate(window: Window): Float = runCatching {
        window.decorView.display?.refreshRate?.takeIf { it.isFinite() && it > 0f } ?: 0f
    }.getOrDefault(0f)

    private const val SAMPLE_INTERVAL_MS = 750L
}
