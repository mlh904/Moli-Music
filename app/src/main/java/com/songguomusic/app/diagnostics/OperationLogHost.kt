package com.songguomusic.app.diagnostics

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Handler
import android.os.HandlerThread
import android.view.FrameMetrics
import android.view.MotionEvent
import android.view.Window
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import androidx.navigation.NavHostController
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlin.math.abs

/** Intentionally session-only: app restart defaults to off, with no settings/disk read. */
internal object OperationLogRuntime {
    var enabled by mutableStateOf(false)
        private set
    var hasSession by mutableStateOf(false)
        private set
    var session by mutableStateOf<OperationLog?>(null)
        private set

    fun start(refreshRate: Float) {
        stop()
        val rate = refreshRate.takeIf { it.isFinite() && it > 0f } ?: 60f
        session = OperationLog(System.currentTimeMillis(), System.nanoTime(), (1_000_000_000.0 / rate).toLong().coerceAtLeast(1L))
        hasSession = true
        enabled = true
    }

    fun stop() {
        // Close the core immediately: callbacks queued before effect disposal cannot append data.
        session?.stop(System.nanoTime())
        enabled = false
    }
}

internal tailrec fun Context.operationLogActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.operationLogActivity()
    else -> null
}

private data class PagerLogState(val moving: Boolean, val target: Int, val settled: Int)

/**
 * Attach once to AppRoot. Disabled means no pointer callback, FrameMetrics listener, thread or flows.
 * It delegates every original window callback, never consumes a touch, and never changes animation.
 */
@Composable
@OptIn(ExperimentalFoundationApi::class)
internal fun OperationLogHost(navController: NavHostController, pagerState: PagerState) {
    if (!OperationLogRuntime.enabled) return
    val session = OperationLogRuntime.session ?: return
    val activity = LocalContext.current.operationLogActivity()
    val lifecycleOwner = LocalLifecycleOwner.current
    val lifecycleState by lifecycleOwner.lifecycle.currentStateAsState()
    val resumed = lifecycleState.isAtLeast(Lifecycle.State.RESUMED)
    DisposableEffect(session, resumed, activity) {
        val window = activity?.window
        if (!resumed || window == null) {
            onDispose { }
        } else {
            val worker = HandlerThread("moli-operation-log").apply { start() }
            val listener = Window.OnFrameMetricsAvailableListener { _, metrics, dropped ->
                session.frame(
                    vsyncNanos = metrics.getMetric(FrameMetrics.INTENDED_VSYNC_TIMESTAMP),
                    totalDurationNanos = metrics.getMetric(FrameMetrics.TOTAL_DURATION),
                    droppedReports = dropped,
                    animationDurationNanos = metrics.getMetric(FrameMetrics.ANIMATION_DURATION),
                    commandIssueDurationNanos = metrics.getMetric(FrameMetrics.COMMAND_ISSUE_DURATION),
                    drawDurationNanos = metrics.getMetric(FrameMetrics.DRAW_DURATION),
                    gpuDurationNanos = metrics.getMetric(FrameMetrics.GPU_DURATION),
                    inputHandlingDurationNanos = metrics.getMetric(FrameMetrics.INPUT_HANDLING_DURATION),
                    layoutMeasureDurationNanos = metrics.getMetric(FrameMetrics.LAYOUT_MEASURE_DURATION),
                    swapBuffersDurationNanos = metrics.getMetric(FrameMetrics.SWAP_BUFFERS_DURATION),
                    syncDurationNanos = metrics.getMetric(FrameMetrics.SYNC_DURATION),
                    unknownDelayDurationNanos = metrics.getMetric(FrameMetrics.UNKNOWN_DELAY_DURATION),
                    firstDrawFrame = metrics.getMetric(FrameMetrics.FIRST_DRAW_FRAME).toInt(),
                    vsyncTimestampNanos = metrics.getMetric(FrameMetrics.VSYNC_TIMESTAMP),
                    deadlineNanos = metrics.getMetric(FrameMetrics.DEADLINE),
                    frameTimelineVsyncId = metrics.getMetric(FrameMetrics.FRAME_TIMELINE_VSYNC_ID),
                )
            }
            window.addOnFrameMetricsAvailableListener(listener, Handler(worker.looper))
            val original = window.callback
            val touchSlop = 24f * activity.resources.displayMetrics.density
            var downX = 0f
            var downY = 0f
            var swipeRecorded = false
            val callback = object : Window.Callback by original {
                override fun dispatchTouchEvent(event: MotionEvent): Boolean {
                    when (event.actionMasked) {
                        MotionEvent.ACTION_DOWN -> {
                            downX = event.x
                            downY = event.y
                            swipeRecorded = false
                            session.fingerDown(System.nanoTime())
                        }
                        MotionEvent.ACTION_MOVE -> if (!swipeRecorded && abs(event.x - downX) > touchSlop &&
                            abs(event.x - downX) > abs(event.y - downY) * 1.2f) {
                            swipeRecorded = true
                            session.horizontalMotion()
                        }
                        MotionEvent.ACTION_UP -> session.fingerUp(System.nanoTime())
                        MotionEvent.ACTION_CANCEL -> session.fingerUp(System.nanoTime(), cancelled = true)
                    }
                    return original.dispatchTouchEvent(event)
                }
            }
            window.callback = callback
            onDispose {
                session.fingerUp(System.nanoTime(), cancelled = true)
                window.removeOnFrameMetricsAvailableListener(listener)
                if (window.callback === callback) window.callback = original
                worker.quitSafely()
            }
        }
    }
    LaunchedEffect(session, resumed, pagerState) {
        if (!resumed) return@LaunchedEffect
        var transition = -1L
        var fromPage = pagerState.settledPage
        try {
            snapshotFlow { PagerLogState(pagerState.isScrollInProgress, pagerState.targetPage, pagerState.settledPage) }
                .collect { state ->
                    if (state.moving && transition < 0) {
                        fromPage = state.settled
                        transition = session.begin(operationRootPage(fromPage), operationRootPage(state.target), System.nanoTime())
                    } else if (!state.moving) {
                        if (transition >= 0) session.finish(transition, operationRootPage(state.settled), System.nanoTime())
                        transition = -1L
                        fromPage = state.settled
                    }
                }
        } finally {
            if (transition >= 0) session.finish(transition, operationRootPage(fromPage), System.nanoTime(), cancelled = true)
        }
    }
    LaunchedEffect(session, resumed, navController) {
        if (!resumed) return@LaunchedEffect
        var previousRoute = navController.currentBackStackEntry?.destination?.route
        navController.currentBackStackEntryFlow.collectLatest { entry ->
            val route = entry.destination.route
            if (route == previousRoute) return@collectLatest
            val from = operationPageForRoute(previousRoute, pagerState.settledPage)
            val to = operationPageForRoute(route, pagerState.settledPage)
            previousRoute = route
            val transition = session.begin(from, to, System.nanoTime())
            var completed = false
            try {
                entry.lifecycle.currentStateFlow.first { it.isAtLeast(Lifecycle.State.RESUMED) }
                completed = true
            } finally {
                session.finish(transition, to, System.nanoTime(), cancelled = !completed)
            }
        }
    }
}
