package com.songguomusic.app

import com.songguomusic.app.diagnostics.*
import org.junit.Assert.*
import org.junit.Test

class CrashReportFormatterPropertiesTest {
    private val environment = CrashReportEnvironment(
        packageName = "com.songguomusic.app", manufacturer = "Moli", model = "Test Device",
        device = "test_device", androidRelease = "16", apiLevel = 36,
        appVersionName = "1.2.0", appVersionCode = 29, processId = 1234,
    )

    @Test fun crashRecordIncludesDeviceVersionTimeOperationAndCompleteCauseFrames() {
        val root = IllegalStateException("private user=alice password=example server=https://music.example.test")
        root.stackTrace = arrayOf(StackTraceElement("com.songguomusic.Drawer", "fold", "Drawer.kt", 87))
        val cause = IllegalArgumentException("private cause text")
        cause.stackTrace = arrayOf(StackTraceElement("com.songguomusic.Glass", "draw", "Glass.kt", 31))
        root.initCause(cause)
        root.addSuppressed(UnsupportedOperationException("suppressed private text"))
        val report = formatFatalCrashReport(
            environment,
            CrashOperationMark(CrashOperation.DRAWER_FOLD, 1_765_000_000_000L),
            1_765_000_001_000L,
            mainThread = true,
            throwable = root,
        )

        assertTrue(report.contains("FATAL EXCEPTION: main"))
        assertTrue(report.contains("Device: Moli Test Device (test_device)"))
        assertTrue(report.contains("Android: 16 (API 36)"))
        assertTrue(report.contains("App: com.songguomusic.app 1.2.0 (29)"))
        assertTrue(report.contains("Last operation: 抽屉收起"))
        assertTrue(report.contains("java.lang.IllegalStateException"))
        assertTrue(report.contains("\tat com.songguomusic.Drawer.fold(Drawer.kt:87)"))
        assertTrue(report.contains("Caused by: java.lang.IllegalArgumentException"))
        assertTrue(report.contains("\tat com.songguomusic.Glass.draw(Glass.kt:31)"))
        assertTrue(report.contains("Suppressed: java.lang.UnsupportedOperationException"))
        assertFalse(report.contains("alice"))
        assertFalse(report.contains("example"))
        assertFalse(report.contains("music.example.test"))
        assertFalse(report.contains("private cause text"))
    }

    @Test fun randomCauseChainsRetainEveryFrameWhileNeverReadingMessagesOrToString() {
        val random = kotlin.random.Random(11001)
        repeat(200) { iteration ->
            val depth = random.nextInt(1, 20)
            var crash: Throwable? = null
            val frames = mutableListOf<String>()
            repeat(depth) { level ->
                val frame = StackTraceElement("Drawer$iteration", "fold$level", "Drawer.kt", level + 1)
                frames.add(frame.toString())
                crash = object : RuntimeException(null, crash) {
                    override val message: String get() = error("Diagnostic code must not read account messages")
                    override fun toString(): String = error("Diagnostic code must not read account strings")
                }.apply { stackTrace = arrayOf(frame) }
            }
            val report = formatFatalCrashReport(environment,
                CrashOperationMark(CrashOperation.DRAWER_FOLD, 0), 1, true, requireNotNull(crash))
            frames.forEach { assertTrue("Missing cause frame $it", report.contains(it)) }
            assertEquals(depth - 1, Regex("Caused by:").findAll(report).count())
        }
    }

    @Test fun cyclicCausesTerminateWithinTheLocalReportLimit() {
        val first = IllegalStateException("private first")
        val second = IllegalArgumentException("private second")
        first.initCause(second)
        second.initCause(first)
        val report = formatFatalCrashReport(environment,
            CrashOperationMark(CrashOperation.DRAWER_OPEN, 0), 1, false, first)
        assertTrue(report.contains("FATAL EXCEPTION: app-thread"))
        assertTrue(report.contains("Caused by: java.lang.IllegalArgumentException"))
        assertTrue(report.contains("cause cycle or depth limit"))
        assertTrue(report.length <= 512 * 1024)
        assertFalse(report.contains("private first"))
    }
}
