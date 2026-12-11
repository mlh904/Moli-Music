package com.songguomusic.app

import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.songguomusic.app.data.model.MusicSource
import com.songguomusic.app.ui.components.MusicSourceArtwork
import com.songguomusic.app.ui.components.MusicSourceAccountMark
import com.songguomusic.app.ui.components.MusicSourceResourceImage
import com.songguomusic.app.ui.components.loadMusicSourceArtwork
import com.songguomusic.app.ui.components.musicSourceMarkSelection
import com.songguomusic.app.ui.components.platformVisualStyle
import com.songguomusic.app.ui.components.transparentMusicSourceResource
import java.util.concurrent.atomic.AtomicInteger
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

/** Real Android resource decoding. The complete drawer interaction sequence remains a separate device test. */
@RunWith(AndroidJUnit4::class)
class MusicSourceArtworkDeviceTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test fun localAdaptiveAvatarRendersAndTheVectorOnlyPathRejectsItSafely() {
        assertNull(loadMusicSourceArtwork(context.resources, context.theme, R.mipmap.ic_launcher))
        val avatar = loadMusicSourceArtwork(context.resources, context.theme,
            R.mipmap.ic_launcher, allowAdaptiveIcon = true)
        assertTrue("API 26+ local avatar must decode its adaptive background and M foreground",
            avatar is MusicSourceArtwork.Raster)
        val bitmap = (avatar as MusicSourceArtwork.Raster).image
        assertTrue(bitmap.width > 0 && bitmap.height > 0)
    }

    @Test fun allRealSourceMarksAndLogosDecodeWithoutFallback() {
        for (source in MusicSource.entries) {
            val mark = transparentMusicSourceResource(musicSourceMarkSelection(source))
            if (mark != null) {
                assertTrue("$source transparent mark must decode as vector",
                    loadMusicSourceArtwork(context.resources, context.theme, mark) is MusicSourceArtwork.Vector)
            }
            assertNotNull("$source platform logo must decode",
                loadMusicSourceArtwork(context.resources, context.theme, platformVisualStyle(source).iconRes))
        }
        assertTrue(loadMusicSourceArtwork(context.resources, context.theme,
            R.drawable.youtube_music_source_mark) is MusicSourceArtwork.Vector)
    }

    @Test fun missingIdsAndUnsupportedXmlReturnFallback() {
        for (id in listOf(0, -1, Int.MAX_VALUE, android.R.drawable.btn_default)) {
            assertNull("Invalid/selector resource must return fallback: $id",
                loadMusicSourceArtwork(context.resources, context.theme, id))
        }
    }

    @Test fun reportedLocalAccountComposableAndEverySourceCanComposeAndDraw() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val commits = AtomicInteger()
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                activity.setContent {
                    MaterialTheme {
                        Column {
                            // This LOCAL branch was MusicSourceMark.kt:122 in the supplied report.
                            MusicSourceAccountMark("builtin:LOCAL", avatarUrl = null)
                            MusicSource.entries.forEach { source ->
                                MusicSourceAccountMark(musicSourceMarkSelection(source), avatarUrl = null)
                            }
                            MusicSourceResourceImage(0, "资源失效兜底", Modifier.size(44.dp))
                        }
                        SideEffect { commits.incrementAndGet() }
                    }
                }
            }
            instrumentation.waitForIdleSync()
            instrumentation.uiAutomation.takeScreenshot()?.recycle()
            assertTrue("Real account/source composition must complete", commits.get() > 0)
        }
    }
}
