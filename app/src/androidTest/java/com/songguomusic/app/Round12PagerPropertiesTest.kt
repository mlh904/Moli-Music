package com.songguomusic.app

import android.os.SystemClock
import androidx.activity.compose.setContent
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.layout
import androidx.lifecycle.lifecycleScope
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.songguomusic.app.ui.motion.ProgressivePagerPage
import com.songguomusic.app.ui.motion.moveRootPagerToTab
import com.songguomusic.app.ui.motion.rememberRootPagerPreparedRadius
import java.util.Collections
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicIntegerArray
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.launch
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

/** Real Pager/layout/draw checks; these deliberately make no device performance claims. */
@RunWith(AndroidJUnit4::class)
class Round12PagerPropertiesTest {
    @Test fun idlePreparationKeepsEveryTargetMountedAndTabJumpsPaintOnlyItsOpaquePage() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val prepare = mutableStateOf(false)
        val mounted = AtomicIntegerArray(4)
        val measured = Collections.synchronizedSet(mutableSetOf<Int>())
        val frames = Collections.synchronizedList(mutableListOf<Pair<Int, Float>>())
        val observe = AtomicBoolean(false)
        val colors = listOf(Color.Red, Color.Green, Color.Blue, Color.Yellow)
        lateinit var pager: PagerState
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                activity.setContent {
                    MaterialTheme {
                        val state = rememberPagerState { 4 }
                        SideEffect { pager = state }
                        val radius by rememberRootPagerPreparedRadius(state, prepare.value,
                            hasHorizontalTouch = { false }, sceneRevision = { 0L })
                        HorizontalPager(state = state, beyondViewportPageCount = radius,
                            modifier = Modifier.fillMaxSize().drawWithContent {
                                if (observe.get()) frames.add(state.currentPage to state.currentPageOffsetFraction)
                                drawContent()
                            }) { page ->
                            ProgressivePagerPage(state, page, allowDeferredMount = true,
                                hasHorizontalTouch = { false }, preparedRadius = radius) {
                                DisposableEffect(page) {
                                    mounted.incrementAndGet(page)
                                    onDispose { mounted.decrementAndGet(page) }
                                }
                                Box(Modifier.fillMaxSize().layout { measurable, constraints ->
                                    val placeable = measurable.measure(constraints)
                                    measured.add(page)
                                    layout(placeable.width, placeable.height) { placeable.place(0, 0) }
                                }.background(colors[page]))
                            }
                        }
                    }
                }
            }
            instrumentation.waitForIdleSync()
            assertEquals("Hidden distant bodies must wait until preparation is allowed", 0, mounted.get(3))
            scenario.onActivity { prepare.value = true }
            val deadline = SystemClock.uptimeMillis() + 5_000
            while ((0..3).any { mounted.get(it) != 1 || !measured.contains(it) } &&
                SystemClock.uptimeMillis() < deadline) {
                instrumentation.waitForIdleSync()
                SystemClock.sleep(20) // Test polling only, never a production navigation wait.
            }
            (0..3).forEach { page ->
                assertEquals("Every target must already be composed exactly once: $page", 1, mounted.get(page))
                assertTrue("Every target must already be measured: $page", measured.contains(page))
            }
            for (target in listOf(3, 0, 2, 1)) {
                val completed = CountDownLatch(1)
                val failure = AtomicReference<Throwable?>()
                scenario.onActivity { activity ->
                    frames.clear()
                    observe.set(true)
                    activity.lifecycleScope.launch {
                        try {
                            moveRootPagerToTab(pager, target)
                            assertEquals(target, pager.currentPage)
                            assertEquals(target, pager.settledPage)
                            assertEquals(target, pager.targetPage)
                            assertEquals(0f, pager.currentPageOffsetFraction, 0f)
                            assertFalse(pager.isScrollInProgress)
                        } catch (error: Throwable) { failure.set(error) }
                        finally { completed.countDown() }
                    }
                }
                assertTrue("Tab request timed out", completed.await(3, TimeUnit.SECONDS))
                failure.get()?.let { throw AssertionError("Tab did not complete atomically", it) }
                instrumentation.waitForIdleSync()
                val screenshot = checkNotNull(instrumentation.uiAutomation.takeScreenshot())
                try {
                    val expected = colors[target].toArgb()
                    for (y in 4..6) for (x in 4..6) {
                        val pixel = screenshot.getPixel(screenshot.width * x / 10, screenshot.height * y / 10)
                        for (shift in listOf(0, 8, 16)) assertTrue("Page $target has overlapping/faded pixels",
                            kotlin.math.abs((pixel ushr shift and 255) - (expected ushr shift and 255)) <= 2)
                    }
                } finally { screenshot.recycle() }
                observe.set(false)
                val painted = synchronized(frames) { frames.toList() }
                assertTrue("Need at least one real drawn frame", painted.isNotEmpty())
                assertTrue("Tab must not paint old/intermediate pages or fractional travel: $painted",
                    painted.all { it.first == target && it.second == 0f })
                (0..3).forEach { assertEquals("Tab must reuse its prepared body", 1, mounted.get(it)) }
            }

            // A pending native fling may not resume after the deliberately selected tab.
            val interrupted = CountDownLatch(1)
            val failure = AtomicReference<Throwable?>()
            scenario.onActivity { activity ->
                activity.lifecycleScope.launch {
                    try {
                        val fling = launch { pager.animateScrollToPage(3, animationSpec = tween(1_000)) }
                        repeat(2) { withFrameNanos { } }
                        moveRootPagerToTab(pager, 0)
                        repeat(3) { withFrameNanos { } }
                        assertTrue("Tab must cancel the previous native fling", fling.isCancelled)
                        assertEquals(0, pager.currentPage)
                        assertEquals(0f, pager.currentPageOffsetFraction, 0f)
                    } catch (error: Throwable) { failure.set(error) }
                    finally { interrupted.countDown() }
                }
            }
            assertTrue("Fling interruption timed out", interrupted.await(3, TimeUnit.SECONDS))
            failure.get()?.let { throw AssertionError("A trailing fling replaced the selected tab", it) }
        }
    }
}
