package com.songguomusic.app.ui.components

import androidx.compose.ui.graphics.vector.PathParser
import com.songguomusic.app.data.model.MusicSource
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.*
import org.junit.Test
import org.w3c.dom.Element

class MusicSourceArtworkRegressionTest {
    private val sourceRoot = File("src").takeIf(File::isDirectory) ?: File("app/src")
    private val resources = File(sourceRoot, "main/res")

    @Test fun reportedApi36CrashIsTheLocalAdaptiveLauncherRatherThanNavidrome() {
        val report = File(sourceRoot, "test/resources/crashes/moli-r11-crash.txt").readText()
        assertTrue(report.contains("HUAWEI PLA-AL10"))
        assertTrue(report.contains("Android: 16 (API 36)"))
        assertTrue(report.contains("Last operation: 抽屉展开"))
        assertTrue(report.contains("loadVectorResource(PainterResources.android.kt:95)"))
        assertTrue(report.contains("MusicSourceAccountMark-3f6hBDE(MusicSourceMark.kt:122)"))
        assertTrue(report.contains("MusicSourceSwitcher.kt:578"))

        // Every supported API (minSdk 26) can select this anydpi-v26 launcher XML.
        val launcher = xml("mipmap-anydpi-v26/ic_launcher.xml")
        assertEquals("adaptive-icon", launcher.tagName)
        assertFalse(isMusicSourceVectorRoot(launcher.tagName))
        val navidrome = xml("drawable/navidrome_music_source_mark.xml")
        assertEquals("vector", navidrome.tagName)
        assertTrue(isMusicSourceVectorRoot(navidrome.tagName))
    }

    @Test fun reportedExceptionFallsBackInsteadOfEscapingFromTheImageLoader() {
        val report = File(sourceRoot, "test/resources/crashes/moli-r11-crash.txt").readText()
        val frames = Regex("\\tat (.+)\\(([^:()]+):(\\d+)\\)").findAll(report).map { match ->
            val location = match.groupValues[1]
            StackTraceElement(location.substringBeforeLast('.'), location.substringAfterLast('.'),
                match.groupValues[2], match.groupValues[3].toInt())
        }.toList()
        assertTrue(frames.size > 100)
        val reportedCrash = IllegalArgumentException().apply { stackTrace = frames.toTypedArray() }
        assertNull(loadMusicSourceArtworkOrNull<String>(1) { throw reportedCrash })
    }

    @Test fun zeroAndNegativeIdsNeverReachTheResourceLoader() {
        for (id in listOf(0, -1, Int.MIN_VALUE)) {
            assertNull(loadMusicSourceArtworkOrNull<String>(id) { error("invalid ID reached Android resources") })
        }
    }

    @Test fun missingMalformedAndUnsupportedResourcesSelectFallbackWhileValidArtworkSurvives() {
        for (failure in listOf(IllegalArgumentException("malformed vector"),
            IllegalStateException("resource missing"), UnsupportedOperationException("not a drawable"))) {
            assertNull(loadMusicSourceArtworkOrNull<String>(1) { throw failure })
        }
        for (root in listOf(null, "", "adaptive-icon", "selector", "layer-list", "shape")) {
            assertNull(loadMusicSourceArtworkOrNull(1) { "image".takeIf { isMusicSourceVectorRoot(root) } })
        }
        assertEquals("image", loadMusicSourceArtworkOrNull(1) { "image" })
    }

    @Test fun everyBuiltinTransparentMarkHasANonzeroVectorResourceAndParseablePaths() {
        val names = mapOf(
            MusicSource.NETEASE to "netease_cloud_music_logo",
            MusicSource.KUGOU to "kugou_music_mark",
            MusicSource.QQ to "qq_music_mark",
            MusicSource.QISHUI to "qishui_music_mark",
            MusicSource.SPOTIFY to "spotify_music_logo",
            MusicSource.NAVIDROME to "navidrome_music_source_mark",
            MusicSource.LOCAL to "local_music_source_mark",
        )
        assertEquals(MusicSource.entries.toSet() - MusicSource.PLUGIN, names.keys)
        for ((source, name) in names) {
            val id = transparentMusicSourceResource(musicSourceMarkSelection(source))
            assertNotNull("$source must have a mark", id)
            assertTrue("$source resource ID must be nonzero", requireNotNull(id) > 0)
            val variants = resources.listFiles().orEmpty().filter { it.name.startsWith("drawable") }
                .map { File(it, "$name.xml") }.filter(File::isFile)
            assertTrue("$source XML resource missing", variants.isNotEmpty())
            variants.forEach(::assertValidVector)
        }
        assertEquals(transparentMusicSourceResource("builtin:NETEASE"), transparentMusicSourceResource("plugin:netease"))
        assertNull(transparentMusicSourceResource("plugin:unknown"))
        assertNull(transparentMusicSourceResource("builtin:INVALID"))
    }

    @Test fun allXmlPlatformLogosAndPlaybackYouTubeMarkAreValidVectors() {
        for (name in listOf("local_music_source_logo", "youtube_music_source_mark")) {
            assertValidVector(File(resources, "drawable/$name.xml"))
        }
    }

    @Test fun embyOnlyUsesOneDensityIndependentVectorAndKeepsPlaybackIdentity() {
        val variants = resources.walkTopDown().filter { it.nameWithoutExtension == "emby_music_source_mark" }.toList()
        assertEquals(listOf(File(resources, "drawable/emby_music_source_mark.xml")), variants)
        assertValidVector(variants.single())
        val mark = xml("drawable/emby_music_source_mark.xml")
        val reference = xml("drawable/navidrome_music_source_mark.xml")
        for (attribute in listOf("android:width", "android:height")) {
            assertEquals(reference.getAttribute(attribute), mark.getAttribute(attribute))
        }
        val song = com.songguomusic.app.data.model.Song(1, "", "", "", 0, 0, null, 0, 0, MusicSource.NAVIDROME)
        assertEquals(serverMark("navidrome"), playbackMark(song))
        assertEquals(serverMark("emby"), playbackMark(song.copy(platformData = mapOf("embyOwner" to "owner"))))
        assertEquals(com.songguomusic.app.R.drawable.emby_music_source_mark, transparentMusicSourceResource(serverMark("emby")))
        assertNotEquals(transparentMusicSourceResource(serverMark("navidrome")), transparentMusicSourceResource(serverMark("emby")))
    }

    @Test fun navidromeSettingsDockAndPlaybackUseTheSameSafeMark() {
        val protocols = mapOf("one" to "navidrome", "two" to "emby")
        val mark = serverMark("navidrome")
        assertEquals(mark, dockMark("navidrome:one", protocols))
        assertEquals(EMBY_MARK, dockMark("navidrome:two", protocols))
        assertEquals("builtin:LOCAL", dockMark("builtin:LOCAL", protocols))
        assertEquals("navidrome:gone", dockMark("navidrome:gone", protocols))
        assertEquals("Navidrome", musicSourceMarkLabel(mark, null))
        val resource = requireNotNull(transparentMusicSourceResource(mark))
        assertEquals(com.songguomusic.app.R.drawable.navidrome_music_source_mark, resource)
        assertEquals(resource, transparentMusicSourceResource("builtin:NAVIDROME"))
        assertFalse(musicSourceArtworkPrewarmPlan().single { it.resourceId == resource }.allowAdaptiveIcon)
        assertNull(loadMusicSourceArtworkOrNull<String>(resource) { throw IllegalArgumentException("decode failed") })
        assertNull(loadMusicSourceArtworkOrNull<String>(0) { error("missing resource reached decoder") })
    }

    @Test fun prewarmPlanIsBoundedDistinctAndCoversEverySynchronousResource() {
        val plan = musicSourceArtworkPrewarmPlan()
        assertEquals(11, plan.size)
        assertEquals(plan.size, plan.map { it.resourceId to it.allowAdaptiveIcon }.toSet().size)
        assertTrue(plan.all { it.resourceId > 0 })
        assertEquals(1, plan.count { it.resourceId == com.songguomusic.app.R.mipmap.ic_launcher })
        assertTrue(plan.single { it.resourceId == com.songguomusic.app.R.mipmap.ic_launcher }.allowAdaptiveIcon)
        val expectedMarks = setOf(
            com.songguomusic.app.R.drawable.netease_cloud_music_logo,
            com.songguomusic.app.R.drawable.kugou_music_mark,
            com.songguomusic.app.R.drawable.qq_music_mark,
            com.songguomusic.app.R.drawable.qishui_music_mark,
            com.songguomusic.app.R.drawable.spotify_music_logo,
            com.songguomusic.app.R.drawable.navidrome_music_source_mark,
            com.songguomusic.app.R.drawable.emby_music_source_mark,
            com.songguomusic.app.R.drawable.local_music_source_mark,
        )
        assertEquals(expectedMarks, plan.filterNot { it.allowAdaptiveIcon }.take(8).map { it.resourceId }.toSet())
        assertTrue(plan.any { it.resourceId == com.songguomusic.app.R.drawable.navidrome_music_source_mark })
        assertTrue(plan.any { it.resourceId == com.songguomusic.app.R.drawable.local_music_source_logo })
        assertTrue(plan.any { it.resourceId == com.songguomusic.app.R.drawable.youtube_music_source_mark })
    }

    @Test fun visibleImagePathKeepsSynchronousFallbackAndResourceFreeFallback() {
        val source = File("src").takeIf(File::isDirectory)
            ?.let { File(it, "main/java/com/songguomusic/app/ui/components/MusicSourceArtwork.kt") }
            ?: File("app/src/main/java/com/songguomusic/app/ui/components/MusicSourceArtwork.kt")
        val text = source.readText()
        assertTrue(text.contains("MusicSourceArtworkCache.load(resources, theme,"))
        assertTrue(text.contains("allowAdaptiveIcon && root == \"adaptive-icon\""))
        assertTrue(text.contains("null -> GenericMusicSourceIcon(modifier, contentDescription, fallbackTint)"))
    }

    private fun xml(relative: String): Element =
        DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(File(resources, relative)).documentElement

    private fun assertValidVector(file: File) {
        val vector = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file).documentElement
        assertTrue("${file.name} must be vector XML", isMusicSourceVectorRoot(vector.tagName))
        for (attribute in listOf("viewportWidth", "viewportHeight")) {
            assertTrue("${file.name} $attribute", vector.getAttribute("android:$attribute").toFloat() > 0f)
        }
        val paths = vector.getElementsByTagName("path")
        assertTrue("${file.name} must contain artwork", paths.length > 0)
        for (index in 0 until paths.length) {
            val path = (paths.item(index) as Element).getAttribute("android:pathData")
            assertTrue("${file.name} path $index", PathParser().parsePathString(path).toNodes().isNotEmpty())
        }
    }
}
