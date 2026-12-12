package com.songguomusic.app.util

import java.nio.file.Files
import kotlinx.coroutines.runBlocking
import okio.Path.Companion.toOkioPath
import org.junit.Assert.*
import org.junit.Test

class ArtworkCapacityTest {
    @Test fun reopeningAnOverfullStoreEnforcesEvenAnUnchangedInitialLimit() {
        val directory = Files.createTempDirectory("moli-artwork-reopen-limit").toFile()
        val before = ReusableArtworkDiskCache(directory.toOkioPath(), 2048)
        write(before, "one", 700); write(before, "two", 700)
        before.shutdown()
        val after = ReusableArtworkDiskCache(directory.toOkioPath(), 800)
        try {
            after.resize(800)
            assertTrue(after.size <= 800)
            write(after, "fresh", 30)
            assertNotNull(after.openSnapshot("fresh")?.use { it.data })
        } finally { after.shutdown(); directory.deleteRecursively() }
    }
    @Test fun shrinkEvictsExistingEntriesWithoutWaitingForANewWriteAndCanGrowAgain() = temporary { cache ->
        write(cache, "old", 700); write(cache, "new", 700)
        cache.resize(800)
        assertEquals(800L, cache.maxSize)
        assertTrue(cache.size <= 800)
        assertNull(cache.openSnapshot("old"))
        assertNotNull(cache.openSnapshot("new")?.use { it.data })
        cache.resize(2048)
        write(cache, "next", 700)
        assertNotNull(cache.openSnapshot("next")?.use { it.data })
        assertTrue(cache.size > 800)
    }

    @Test fun resizingWaitsForBorrowedSnapshotWithoutClosingItsFile() = temporary { cache ->
        write(cache, "one", 700); write(cache, "two", 700)
        val borrowed = requireNotNull(cache.openSnapshot("one"))
        cache.resize(800)
        assertEquals(2048L, cache.maxSize)
        assertEquals(700L, cache.fileSystem.metadata(borrowed.data).size)
        assertNull(cache.openEditor("during-maintenance"))
        borrowed.close()
        assertEquals(800L, cache.maxSize)
        assertTrue(cache.size <= 800)
        write(cache, "fresh", 50)
        assertNotNull(cache.openSnapshot("fresh")?.use { it.data })
    }

    @Test fun clearingAnOutstandingWriterCannotRestoreItsPreClearEntry() = temporary { cache ->
        val editor = requireNotNull(cache.openEditor("old"))
        cache.fileSystem.write(editor.metadata) { writeUtf8("meta") }
        cache.fileSystem.write(editor.data) { write(ByteArray(100)) }
        cache.clear()
        editor.commit()
        runBlocking { cache.awaitMaintenance() }
        assertEquals(0L, cache.size)
        assertNull(cache.openSnapshot("old"))
        write(cache, "new", 70)
        assertTrue(cache.size > 0)
    }

    @Test fun editorAndSnapshotHandoffsReleaseEveryLeaseExactlyOnce() = temporary { cache ->
        write(cache, "one", 90)
        val snapshot = requireNotNull(cache.openSnapshot("one"))
        val editor = requireNotNull(snapshot.closeAndOpenEditor())
        snapshot.close()
        val next = requireNotNull(editor.commitAndOpenSnapshot())
        cache.clear()
        next.close(); next.close(); editor.abort()
        runBlocking { cache.awaitMaintenance() }
        assertEquals(0L, cache.size)
        write(cache, "two", 90)
        assertNotNull(cache.openSnapshot("two")?.use { it.data })
    }

    private fun write(cache: ReusableArtworkDiskCache, key: String, size: Int) {
        val editor = requireNotNull(cache.openEditor(key))
        cache.fileSystem.write(editor.metadata) { writeUtf8("meta") }
        cache.fileSystem.write(editor.data) { write(ByteArray(size)) }
        editor.commit()
    }
    private fun temporary(block: (ReusableArtworkDiskCache) -> Unit) {
        val directory = Files.createTempDirectory("moli-artwork-limit").toFile()
        val cache = ReusableArtworkDiskCache(directory.toOkioPath(), 2048)
        try { block(cache) } finally { cache.shutdown(); directory.deleteRecursively() }
    }
}
