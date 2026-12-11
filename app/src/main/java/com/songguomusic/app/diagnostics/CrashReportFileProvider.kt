package com.songguomusic.app.diagnostics

import androidx.core.content.FileProvider

/** A separate provider keeps local crash sharing independent of APK update files. */
class CrashReportFileProvider : FileProvider()
