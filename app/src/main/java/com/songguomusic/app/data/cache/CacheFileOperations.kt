package com.songguomusic.app.data.cache

import java.io.File
import java.nio.file.Files

/** Disposable files only. Never follows symlinks out of a cache directory. Call on IO. */
internal object CacheFileOperations {
    fun count(directory: File, include: (File) -> Boolean = { true }): Int {
        if (Files.isSymbolicLink(directory.toPath())) return 0
        if (directory.isFile) return if (include(directory)) 1 else 0
        return directory.listFiles().orEmpty().sumOf { count(it, include) }
    }

    fun size(directory: File): Long {
        if (Files.isSymbolicLink(directory.toPath())) return 0L
        if (directory.isFile) return directory.length()
        return directory.listFiles().orEmpty().sumOf(::size)
    }

    /** Retains the directory so existing owners can write again after clearing. */
    fun clearContents(directory: File): Boolean {
        if (Files.isSymbolicLink(directory.toPath())) return directory.delete()
        if (!directory.exists()) return directory.mkdirs()
        return directory.listFiles().orEmpty().map { child ->
            if (Files.isSymbolicLink(child.toPath()) || child.isFile) child.delete()
            else clearContents(child) && child.delete()
        }.all { it }
    }
}
