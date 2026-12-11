package com.songguomusic.app.data.sources

import org.junit.Assert.*
import org.junit.Test

class NavidromeCoverSizeRegressionTest {
    @Test fun repositoryKeepsTheOriginalThreeHundredPixelSourceForLoaderBucketing() {
        val source = java.io.File("src").takeIf(java.io.File::isDirectory)
            ?: java.io.File("app/src")
        val text = java.io.File(source, "main/java/com/songguomusic/app/data/sources/NavidromeRepository.kt").readText()
        assertTrue(text.contains("mapOf(\"id\" to it, \"size\" to \"300\")"))
    }
}
