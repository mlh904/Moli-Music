package com.songguomusic.app.ui.screens.search

import com.songguomusic.app.data.model.MusicSource
import com.songguomusic.app.data.model.Song
import org.junit.Assert.*
import org.junit.Test

class SearchPagingTest {
    private fun song(id: Int, server: String) = Song(
        id.toLong(), "Song $id", "Artist", "Album", 0, 0, null, 0, 0,
        source = MusicSource.NAVIDROME, remoteId = id.toString(), dataSourceId = server,
    )

    @Test fun fullPageFromAnotherServerKeepsCursorWithoutExposingItsRows() {
        val scope = SearchSourceScope(MusicSource.NAVIDROME, dataSourceId = "selected")
        val page = songSearchPage(List(20) { song(it, "other") }, 0, scope)
        assertTrue(page.items.isEmpty())
        assertEquals(20, page.nextOffset)

        val next = songSearchPage(listOf(song(21, "selected"), song(22, "other")),
            checkNotNull(page.nextOffset), scope)
        assertEquals(listOf("21"), next.items.map(Song::remoteId))
        assertFalse(next.hasMore)
    }

    @Test fun partialVisiblePageDoesNotDiscardRawProvidersNextCursor() {
        val scope = SearchSourceScope(MusicSource.NAVIDROME, dataSourceId = "selected")
        val page = songSearchPage(List(20) { song(it, if (it == 0) "selected" else "other") }, 20, scope)
        assertEquals(1, page.items.size)
        assertEquals(40, page.nextOffset)
    }

    @Test fun terminalOrOverflowingCursorCannotPageAgain() {
        val scope = SearchSourceScope(MusicSource.NAVIDROME, dataSourceId = "selected")
        assertNull(songSearchPage(emptyList(), 20, scope).nextOffset)
        assertNull(songSearchPage(List(20) { song(it, "selected") }, Int.MAX_VALUE - 5, scope).nextOffset)
    }
}
