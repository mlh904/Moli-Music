package com.songguomusic.app.diagnostics

/** Capture errors must not replace the original exception or skip Android's runtime handler. */
internal class LocalCrashExceptionHandler(
    private val capture: (Thread, Throwable) -> Unit,
    private val previous: Thread.UncaughtExceptionHandler?,
    private val terminate: () -> Unit,
) : Thread.UncaughtExceptionHandler {
    override fun uncaughtException(thread: Thread, throwable: Throwable) {
        try {
            capture(thread, throwable)
        } catch (_: Throwable) {
            // Includes allocation/IO failures on the crash path.
        }
        try {
            if (previous != null) previous.uncaughtException(thread, throwable) else terminate()
        } catch (_: Throwable) {
            terminate()
        }
    }
}
