package com.songguomusic.app.util

import java.nio.file.Files
import okio.Path.Companion.toOkioPath
import org.junit.Assert.*
import org.junit.Test

class ArtworkDiskCacheLifecycleTest {
    @Test fun clearingAndResizingKeepTheSameCacheWritable() {
        val directory = Files.createTempDirectory("moli-artwork-cache").toFile()
        val cache = AdjustableArtworkDiskCache(directory.toOkioPath(), 512)
        fun write(key: String) {
            val editor = requireNotNull(cache.openEditor(key))
            cache.fileSystem.write(editor.metadata) { writeUtf8("metadata") }
            cache.fileSystem.write(editor.data) { writeUtf8("image bytes") }
            editor.commit()
        }
        try {
            write("before")
            assertNotNull(cache.openSnapshot("before")?.use { it.data })
            cache.clear()
            assertNull(cache.openSnapshot("before"))
            write("after")
            assertNotNull(cache.openSnapshot("after")?.use { it.data })
            cache.configure(1024)
            assertEquals(1024L * 1024 * 1024, cache.maxSize)
            write("resized")
            assertNotNull(cache.openSnapshot("resized")?.use { it.data })
        } finally {
            cache.shutdown()
            directory.deleteRecursively()
        }
    }
}
