package com.songguomusic.app.util

import java.nio.file.Files
import okio.Path.Companion.toOkioPath
import org.junit.Assert.*
import org.junit.Test

class ReusableArtworkDiskCacheTest {
    @Test fun retainedCoilOwnerCanWriteAfterMultipleClears() {
        val directory = Files.createTempDirectory("moli-artwork-cache").toFile()
        val cache = ReusableArtworkDiskCache(directory.toOkioPath())
        fun write(key: String) {
            val editor = requireNotNull(cache.openEditor(key))
            cache.fileSystem.write(editor.metadata) { writeUtf8("metadata") }
            cache.fileSystem.write(editor.data) { write(ByteArray(19)) }
            editor.commit()
        }
        try {
            repeat(3) { index ->
                write("before-$index")
                assertNotNull(cache.openSnapshot("before-$index")?.use { it.data })
                assertTrue(cache.size > 0L)
                cache.clear()
                assertNull(cache.openSnapshot("before-$index"))
                assertEquals(0L, cache.size)
                write("after-$index")
                assertNotNull(cache.openSnapshot("after-$index")?.use { it.data })
                assertTrue(cache.size > 0L)
            }
        } finally { cache.shutdown(); directory.deleteRecursively() }
    }
}
