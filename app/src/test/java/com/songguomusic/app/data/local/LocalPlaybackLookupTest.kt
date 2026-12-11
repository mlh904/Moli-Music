package com.songguomusic.app.data.local

import com.songguomusic.app.data.model.MusicSource
import com.songguomusic.app.data.model.Song
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class LocalPlaybackLookupTest {
    private fun song(id: Long, source: MusicSource = MusicSource.LOCAL) =
        Song(id, "歌曲 $id", "歌手", "专辑", 1, 1000, null, 0, 0, source = source)

    @Test fun missingEarlierFilesKeepTheSelectedDuplicateOccurrence() = runBlocking {
        val result = resolveSavedPlaybackQueue(emptyList(), listOf(9, 2, 2, 3), 2, "LOCAL:7") {
            listOf(song(2), song(3))
        }
        assertEquals(listOf(2L, 2L, 3L), result?.songs?.map(Song::id))
        assertEquals(1, result?.index)
        assertNull(resolveSavedPlaybackQueue(emptyList(), listOf(9, 2), 0, null) { listOf(song(2)) })
    }

    @Test fun completeRemoteSnapshotsUseTheirOwnSongsAndNeverReadTheLocalLibrary() = runBlocking {
        for (source in MusicSource.entries.filter { it != MusicSource.LOCAL }) {
            val rows = listOf(song(2, source), song(3, source))
            val result = resolveSavedPlaybackQueue(rows, listOf(2, 3), 1, "${source.name}:7") {
                error("A complete $source queue must not scan MediaStore")
            }
            assertSame(rows, result?.songs)
            assertEquals(1, result?.index)
        }
    }

    @Test fun incompleteRemoteSnapshotsAndInvalidIndicesCannotResolveAsLocalFiles() = runBlocking {
        val localRead: suspend () -> List<Song> = { error("Remote or invalid queue must not scan MediaStore") }
        assertNull(resolveSavedPlaybackQueue(emptyList(), listOf(2), 0, "NAVIDROME:server:7", localRead))
        assertNull(resolveSavedPlaybackQueue(listOf(song(2, MusicSource.QQ)), listOf(2, 3), 0, null, localRead))
        assertNull(resolveSavedPlaybackQueue(listOf(song(2)), listOf(2), 1, "LOCAL:7", localRead))
    }

    @Test fun largeLegacyQueueTraversalRunsOffTheCallingThread() = runBlocking {
        val caller = Thread.currentThread()
        val touchedCaller = AtomicBoolean(false)
        val rows = object : AbstractList<Song>() {
            override val size = 20_000
            override fun get(index: Int): Song {
                if (Thread.currentThread() === caller) touchedCaller.set(true)
                return song(index.toLong())
            }
        }
        val result = checkNotNull(resolveSavedPlaybackQueue(emptyList(), (0L until 20_000L).toList(), 19_999, "LOCAL:7") { rows })
        assertFalse("Legacy ID mapping must yield Main before traversing songs", touchedCaller.get())
        assertEquals(19_999L, result.songs[result.index].id)
    }

    @Test fun cancelledRestoreDoesNotPublishAQueueAfterThePageIsCovered() = runBlocking {
        val readStarted = CompletableDeferred<Unit>()
        val readResult = CompletableDeferred<List<Song>>()
        var published = false
        val job = launch {
            resolveSavedPlaybackQueue(emptyList(), listOf(2), 0, "LOCAL:7") {
                readStarted.complete(Unit)
                readResult.await()
            }
            published = true
        }
        readStarted.await()
        job.cancelAndJoin()
        readResult.complete(listOf(song(2)))
        assertFalse(published)
    }
}
