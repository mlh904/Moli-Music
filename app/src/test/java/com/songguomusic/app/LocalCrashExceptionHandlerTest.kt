package com.songguomusic.app

import com.songguomusic.app.diagnostics.LocalCrashExceptionHandler
import org.junit.Assert.*
import org.junit.Test

class LocalCrashExceptionHandlerTest {
    @Test fun captureFailuresStillDeliverTheOriginalExceptionToTheOriginalHandler() {
        for (failure in listOf(java.io.IOException("disk full"), OutOfMemoryError("allocation failed"))) {
            val original = IllegalStateException("original crash")
            val thread = Thread.currentThread()
            var calls = 0
            LocalCrashExceptionHandler(
                capture = { _, _ -> throw failure },
                previous = Thread.UncaughtExceptionHandler { observedThread, observed ->
                    calls++
                    assertSame(thread, observedThread)
                    assertSame(original, observed)
                },
                terminate = { fail("The original handler must retain ownership") },
            ).uncaughtException(thread, original)
            assertEquals(1, calls)
        }
    }

    @Test fun reportIsCapturedBeforeDelegatingAndMissingOrFailedHandlersTerminate() {
        var captured = false
        var terminated = 0
        val crash = IllegalStateException()
        LocalCrashExceptionHandler(
            capture = { _, observed -> assertSame(crash, observed); captured = true },
            previous = Thread.UncaughtExceptionHandler { _, _ ->
                assertTrue(captured)
                throw IllegalStateException("runtime handler failed")
            },
            terminate = { terminated++ },
        ).uncaughtException(Thread.currentThread(), crash)
        assertEquals(1, terminated)
        LocalCrashExceptionHandler(capture = { _, _ -> }, previous = null, terminate = { terminated++ })
            .uncaughtException(Thread.currentThread(), crash)
        assertEquals(2, terminated)
    }
}
