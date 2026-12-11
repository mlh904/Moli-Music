package com.songguomusic.app

import com.songguomusic.app.diagnostics.storeCrashReport
import java.io.File
import java.io.IOException
import java.nio.file.Files
import org.junit.Assert.*
import org.junit.Test

class CrashReportStoreTest {
    @Test fun aSecondCrashReplacesTheCompleteReportAndLeavesNoTemporaryFiles() {
        val root = Files.createTempDirectory("moli-crash-report").toFile()
        try {
            val file = File(root, "diagnostics/latest-crash.txt")
            storeCrashReport(file, "old report")
            val report = "FATAL EXCEPTION: main\nCaused by: 抽屉测试\n".repeat(200)
            storeCrashReport(file, report)
            assertEquals(report, file.readText())
            assertEquals(listOf("latest-crash.txt"), file.parentFile!!.list()!!.toList())
        } finally { root.deleteRecursively() }
    }

    @Test fun failedReplacementKeepsTheExistingDestinationAndCleansItsTemporaryFile() {
        val root = Files.createTempDirectory("moli-crash-report").toFile()
        try {
            val destination = File(root, "latest-crash.txt").apply { mkdirs() }
            val saved = File(destination, "keep.txt").apply { writeText("preserve") }
            val failure = runCatching { storeCrashReport(destination, "new report") }.exceptionOrNull()
            assertTrue(failure is IOException)
            assertEquals("preserve", saved.readText())
            assertEquals(listOf("latest-crash.txt"), root.list()!!.toList())
        } finally { root.deleteRecursively() }
    }
}
