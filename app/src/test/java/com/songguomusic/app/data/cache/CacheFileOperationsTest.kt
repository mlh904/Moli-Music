package com.songguomusic.app.data.cache

import java.io.File
import java.nio.file.Files
import org.junit.Assert.*
import org.junit.Test

class CacheFileOperationsTest {
    @Test fun recursiveSizeCountsOnlyPayloads() = temporary { directory ->
        File(directory, "first").writeBytes(ByteArray(17))
        File(directory, "nested").mkdirs()
        File(directory, "nested/second").writeBytes(ByteArray(31))
        assertEquals(48L, CacheFileOperations.size(directory))
        assertEquals(0L, CacheFileOperations.size(File(directory, "missing")))
    }

    @Test fun clearRetainsRootAndImmediatelyAllowsRecaching() = temporary { directory ->
        File(directory, "nested").mkdirs()
        File(directory, "nested/before").writeBytes(ByteArray(12))
        assertTrue(CacheFileOperations.clearContents(directory))
        assertTrue(directory.isDirectory)
        assertEquals(0L, CacheFileOperations.size(directory))
        File(directory, "after").writeBytes(ByteArray(29))
        assertEquals(29L, CacheFileOperations.size(directory))
        assertTrue(CacheFileOperations.clearContents(directory))
        assertTrue(CacheFileOperations.clearContents(directory))
    }

    @Test fun sizeAndClearNeverFollowLinksToAccountOrDownloadFiles() = temporary { directory ->
        val outside = Files.createTempDirectory("moli-private-test").toFile()
        try {
            val saved = File(outside, "download").apply { writeBytes(ByteArray(49)) }
            Files.createSymbolicLink(File(directory, "external").toPath(), outside.toPath())
            assertEquals(0L, CacheFileOperations.size(directory))
            assertTrue(CacheFileOperations.clearContents(directory))
            assertEquals(49L, saved.length())
        } finally { outside.deleteRecursively() }
    }

    @Test fun clearingMissingCacheCreatesWritableRoot() = temporary { directory ->
        val missing = File(directory, "new-cache")
        assertTrue(CacheFileOperations.clearContents(missing))
        File(missing, "fresh").writeBytes(ByteArray(5))
        assertEquals(5L, CacheFileOperations.size(missing))
    }

    private fun temporary(block: (File) -> Unit) {
        val directory = Files.createTempDirectory("moli-cache-test").toFile()
        try { block(directory) } finally { directory.deleteRecursively() }
    }
}
