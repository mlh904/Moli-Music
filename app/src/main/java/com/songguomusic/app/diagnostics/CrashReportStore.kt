package com.songguomusic.app.diagnostics

import java.io.File
import java.io.FileOutputStream
import java.io.IOException

/** Android's rename replaces atomically; a failed write leaves the previous report intact. */
internal fun storeCrashReport(destination: File, report: String) {
    val directory = destination.parentFile ?: throw IOException("Missing report directory")
    if (!directory.isDirectory && !directory.mkdirs() && !directory.isDirectory) {
        throw IOException("Cannot create report directory")
    }
    // Multiple app processes can crash independently; their temporary files must not collide.
    val temporary = File.createTempFile("crash-", ".tmp", directory)
    try {
        FileOutputStream(temporary).use { stream ->
            stream.write(report.toByteArray(Charsets.UTF_8))
            stream.fd.sync()
        }
        if (!temporary.renameTo(destination)) throw IOException("Cannot save crash report")
    } finally {
        temporary.delete()
    }
}
