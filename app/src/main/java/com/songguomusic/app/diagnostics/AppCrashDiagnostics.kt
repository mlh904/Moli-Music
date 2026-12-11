package com.songguomusic.app.diagnostics

import android.content.Context
import android.os.Build
import android.os.Process
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import kotlin.system.exitProcess

/** Local-only crash capture. It stores no exception messages, account values or connection URLs. */
internal object AppCrashDiagnostics {
    private val writing = AtomicBoolean(false)
    private val lastOperation = AtomicReference(CrashOperationMark(CrashOperation.APP_STARTED, System.currentTimeMillis()))
    @Volatile private var installedFor: String? = null

    fun install(context: Context, versionName: String, versionCode: Long) {
        // Application.attachBaseContext runs before LoadedApk publishes its Application.
        val app = context.applicationContext ?: context
        val process = runCatching { if (Build.VERSION.SDK_INT >= 28) ApplicationProcessName.name() else app.packageName }
            .getOrDefault(app.packageName)
        if (installedFor == process) return
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        val environment = CrashReportEnvironment(
            packageName = app.packageName,
            manufacturer = Build.MANUFACTURER.orEmpty(),
            model = Build.MODEL.orEmpty(),
            device = Build.DEVICE.orEmpty(),
            androidRelease = Build.VERSION.RELEASE.orEmpty(),
            apiLevel = Build.VERSION.SDK_INT,
            appVersionName = versionName,
            appVersionCode = versionCode,
            processId = Process.myPid(),
        )
        Thread.setDefaultUncaughtExceptionHandler(LocalCrashExceptionHandler(
            capture = { thread, throwable -> capture(app, environment, thread, throwable) },
            previous = previous,
            terminate = ::terminateProcess,
        ))
        installedFor = process
    }

    fun recordOperation(operation: CrashOperation) {
        try { lastOperation.set(CrashOperationMark(operation, System.currentTimeMillis())) }
        catch (_: Throwable) { }
    }

    fun latestReportFile(context: Context): File = File(File(context.filesDir, "diagnostics"), "latest-crash.txt")

    fun readLatestReport(context: Context): String? = try {
        latestReportFile(context).takeIf(File::isFile)?.readText(Charsets.UTF_8)
    } catch (_: Throwable) {
        null
    }

    private fun capture(context: Context, environment: CrashReportEnvironment, thread: Thread, throwable: Throwable) {
        if (!writing.compareAndSet(false, true)) return
        try {
            val report = formatFatalCrashReport(
                environment = environment,
                operation = lastOperation.get(),
                crashedAtEpochMillis = System.currentTimeMillis(),
                mainThread = thread === LooperMainThread.current,
                throwable = throwable,
            )
            storeCrashReport(latestReportFile(context), report)
        } catch (_: Throwable) {
            // Deliberately best effort: the runtime's original crash handler still runs next.
        } finally {
            writing.set(false)
        }
    }

    private fun terminateProcess(): Nothing {
        Process.killProcess(Process.myPid())
        exitProcess(10)
    }
}

/** Isolated to keep the uncaught-handler path resilient to unusual thread setup. */
private object LooperMainThread {
    val current: Thread? by lazy { runCatching { android.os.Looper.getMainLooper().thread }.getOrNull() }
}

private object ApplicationProcessName {
    fun name(): String = android.app.Application.getProcessName()
}
