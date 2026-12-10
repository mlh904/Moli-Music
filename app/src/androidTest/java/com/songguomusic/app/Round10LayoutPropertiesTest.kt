package com.songguomusic.app

import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.songguomusic.app.ui.screens.home.deriveAmbientCollectionPalette
import com.songguomusic.app.ui.screens.mine.UnifiedPlaylistGlassGroup
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.launch
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.random.Random

@RunWith(AndroidJUnit4::class)
class Round10LayoutPropertiesTest {
    @Test fun randomLibraryScrollsRemeasureTheRealBackgroundWithoutRecomposingIt() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val commits = AtomicInteger()
        val keys = List(400) { "playlist-$it" }
        val palette = deriveAmbientCollectionPalette(Color(0xFF33573E))
        val state = LazyListState()
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                activity.setContent {
                    MaterialTheme {
                        Box(Modifier.fillMaxSize()) {
                            UnifiedPlaylistGlassGroup(state, keys, palette, onCommitted = { commits.incrementAndGet() })
                            LazyColumn(state = state) {
                                item(key = "navigation") { Text("音乐库", Modifier.height(80.dp)) }
                                items(keys, key = { it }) { Text(it, Modifier.height(80.dp)) }
                            }
                        }
                    }
                }
            }
            instrumentation.waitForIdleSync()
            // Wait for real layout, not merely the composition's first SideEffect.
            repeat(3) { instrumentation.uiAutomation.takeScreenshot()?.recycle() }
            val initial = commits.get()
            assertTrue("Scene must actually compose", initial > 0)
            val random = Random(10004)
            repeat(80) { iteration ->
                val done = CountDownLatch(1)
                scenario.onActivity { activity ->
                    activity.lifecycleScope.launch {
                        try { state.scrollToItem(random.nextInt(1, 390), random.nextInt(0, 60)) }
                        finally { done.countDown() }
                    }
                }
                assertTrue("Scroll timed out at seed=10004 iteration=$iteration", done.await(3, TimeUnit.SECONDS))
                instrumentation.waitForIdleSync()
                instrumentation.uiAutomation.takeScreenshot()?.recycle()
                assertEquals("Scroll must not recompose the background, iteration=$iteration", initial, commits.get())
                assertTrue(state.layoutInfo.visibleItemsInfo.isNotEmpty())
            }
        }
    }
}
