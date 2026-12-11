package com.songguomusic.app.diagnostics

import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.IdentityHashMap

internal data class CrashReportEnvironment(
    val packageName: String,
    val manufacturer: String,
    val model: String,
    val device: String,
    val androidRelease: String,
    val apiLevel: Int,
    val appVersionName: String,
    val appVersionCode: Long,
    val processId: Int,
)

internal enum class CrashOperation(val description: String) {
    APP_STARTED("App 启动"),
    DRAWER_OPEN("抽屉打开"),
    DRAWER_EXPAND("抽屉展开"),
    DRAWER_ACCOUNT_SWITCH("抽屉切换账号"),
    DRAWER_ACCOUNT_REFRESH("抽屉刷新账号"),
    DRAWER_LOGOUT("抽屉退出账号"),
    DRAWER_SOURCE_SWITCH("抽屉切换音源"),
    DRAWER_LOGIN("抽屉登录"),
    DRAWER_FOLD("抽屉收起"),
    DRAWER_DISMISS("抽屉关闭"),
}

internal data class CrashOperationMark(val operation: CrashOperation, val atEpochMillis: Long)

private val crashTimeFormatter = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss 'UTC'")
    .withZone(ZoneOffset.UTC)

/** Stack frames and cause/suppressed types are retained; arbitrary exception messages are not. */
internal fun formatFatalCrashReport(
    environment: CrashReportEnvironment,
    operation: CrashOperationMark,
    crashedAtEpochMillis: Long,
    mainThread: Boolean,
    throwable: Throwable,
): String {
    val out = StringBuilder(8_192)
    out.appendLine("FATAL EXCEPTION: ${if (mainThread) "main" else "app-thread"}")
    out.appendLine("Process: ${environment.packageName}, PID: ${environment.processId}")
    out.appendLine("Device: ${environment.manufacturer} ${environment.model} (${environment.device})")
    out.appendLine("Android: ${environment.androidRelease} (API ${environment.apiLevel})")
    out.appendLine("App: ${environment.packageName} ${environment.appVersionName} (${environment.appVersionCode})")
    out.appendLine("Time: ${crashTimeFormatter.format(Instant.ofEpochMilli(crashedAtEpochMillis))}")
    out.appendLine("Last operation: ${operation.operation.description} at ${crashTimeFormatter.format(Instant.ofEpochMilli(operation.atEpochMillis))}")
    out.appendLine("Exception messages omitted to keep account and server details out of local diagnostics.")
    appendThrowable(out, throwable, "", "", IdentityHashMap(), 0)
    return out.toString().take(MAX_REPORT_CHARS)
}

private fun appendThrowable(
    out: StringBuilder,
    throwable: Throwable,
    prefix: String,
    heading: String,
    seen: IdentityHashMap<Throwable, Boolean>,
    depth: Int,
) {
    if (out.length >= MAX_REPORT_CHARS) return
    if (depth >= MAX_THROWABLE_DEPTH || seen.put(throwable, true) != null) {
        out.append(prefix).append(heading).appendLine("[cause cycle or depth limit]")
        return
    }
    out.append(prefix).append(heading).appendLine(throwable.javaClass.name)
    val stack = throwable.stackTrace
    val enclosing = enclosingStack.get()
    val common = commonFrames(stack, enclosing)
    val uniqueCount = (stack.size - common).coerceAtMost(MAX_STACK_FRAMES)
    for (index in 0 until uniqueCount) {
        if (out.length >= MAX_REPORT_CHARS) return
        out.append(prefix).append("\tat ").appendLine(stack[index].toString())
    }
    if (uniqueCount < stack.size - common) out.append(prefix).appendLine("\t... stack truncated ...")
    if (common > 0) out.append(prefix).append("\t... ").append(common).appendLine(" more")
    enclosingStack.set(stack)
    try {
        throwable.suppressed.take(MAX_SUPPRESSED).forEach { suppressed ->
            appendThrowable(out, suppressed, "$prefix\t", "Suppressed: ", seen, depth + 1)
        }
        throwable.cause?.let { cause ->
            appendThrowable(out, cause, prefix, "Caused by: ", seen, depth + 1)
        }
    } finally {
        enclosingStack.set(enclosing)
    }
}

private val enclosingStack = ThreadLocal.withInitial { emptyArray<StackTraceElement>() }

private fun commonFrames(stack: Array<StackTraceElement>, enclosing: Array<StackTraceElement>): Int {
    var count = 0
    var left = stack.lastIndex
    var right = enclosing.lastIndex
    while (left >= 0 && right >= 0 && stack[left] == enclosing[right]) {
        count++
        left--
        right--
    }
    return count
}

private const val MAX_REPORT_CHARS = 512 * 1024
private const val MAX_STACK_FRAMES = 8_192
private const val MAX_THROWABLE_DEPTH = 32
private const val MAX_SUPPRESSED = 64
