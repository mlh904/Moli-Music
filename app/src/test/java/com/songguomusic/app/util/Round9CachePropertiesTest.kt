package com.songguomusic.app.util

import java.nio.file.Files
import okio.Path.Companion.toOkioPath
import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class Round9CachePropertiesTest {
    @Test fun randomClearResizeAndRewriteNeverDisableTheRetainedLoaderCache() {
        val random=Random(9011)
        val directory=Files.createTempDirectory("moli-r9-cache").toFile()
        val cache=AdjustableArtworkDiskCache(directory.toOkioPath(),512)
        val oracle=mutableMapOf<String,String>()
        try {
            repeat(300) { iteration ->
                when(random.nextInt(4)) {
                    0 -> { cache.clear();oracle.clear();assertEquals(0L,cache.size) }
                    1 -> { val mb=listOf(512,1024,2048,4096).random(random);cache.configure(mb);assertEquals(mb*1024L*1024L,cache.maxSize) }
                    else -> {
                        val key="key-${random.nextInt(12)}";val bytes="image-$iteration-${random.nextLong()}"
                        val editor=requireNotNull(cache.openEditor(key))
                        cache.fileSystem.write(editor.metadata) { writeUtf8("metadata") }
                        cache.fileSystem.write(editor.data) { writeUtf8(bytes) }
                        editor.commit();oracle[key]=bytes
                    }
                }
                for(key in (0..11).map { "key-$it" }) {
                    val actual=cache.openSnapshot(key)?.use { cache.fileSystem.read(it.data) { readUtf8() } }
                    assertEquals("seed=9011 iteration=$iteration key=$key",oracle[key],actual)
                }
            }
        } finally { cache.shutdown();directory.deleteRecursively() }
    }
}
