package com.songguomusic.app.data.sources

import com.songguomusic.app.data.listening.*
import com.songguomusic.app.data.model.MusicSource
import com.songguomusic.app.data.model.Song
import com.songguomusic.app.data.musicarchive.MusicArchiveCodec
import com.songguomusic.app.data.musicarchive.MusicArchiveTrackReference
import com.songguomusic.app.player.listening.*
import com.songguomusic.app.player.history.*
import java.time.Instant
import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class NavidromeArchiveIntegrationTest {
    @Test fun archiveReplayRetainsRecordedAccountForFirstAndLazyQueueEntries() = runBlocking {
        val source = "NAVIDROME:Server-A"
        val metadata = ListeningTrackMetadata("歌曲", "艺人")
        val account = ListeningAccountScope.Online(source, "recorded-account-hash")
        val tracks = listOf("track-1", "track-2").mapIndexed { index, id ->
            HistoryReplayTrack("event-$index", TrackIdentity.Online(source, id), metadata, 180_000, account)
        }
        var resolved = 0
        var played = emptyList<Song>()
        val engine = HistoryReplayEngine(object : HistoryReplayReader {
            override suspend fun event(eventId: String, date: LocalDate) = tracks.firstOrNull { it.eventId == eventId }
            override suspend fun day(date: LocalDate, maxEntries: Int) = tracks
            override suspend fun currentDeviceScope() = "device"
        }, object : HistoryReplayResources {
            override suspend fun local(mediaStoreId: Long) = error("Unexpected local replay")
            override suspend fun online(song: Song): HistoryResourceResolution {
                resolved++
                assertEquals("recorded-account-hash", song.platformData["dataSourceAccount"])
                return HistoryResourceResolution(song)
            }
        }, object : HistoryReplayPlayback {
            override suspend fun captureGuard() = HistoryPlaybackGuard(1, 1, 1)
            override suspend fun isCurrent(guard: HistoryPlaybackGuard) = true
            override suspend fun playSong(guard: HistoryPlaybackGuard, song: Song, stillRequested: () -> Boolean) = error("Unexpected single replay")
            override suspend fun enqueueNext(guard: HistoryPlaybackGuard, song: Song, stillRequested: () -> Boolean) = error("Unexpected enqueue")
            override suspend fun playDay(guard: HistoryPlaybackGuard, songs: List<Song>, date: LocalDate, stillRequested: () -> Boolean): Boolean {
                played = songs
                return stillRequested()
            }
        })
        assertTrue(engine.playDay(LocalDate.of(2026, 12, 11)).successful)
        assertEquals(1, resolved)
        assertEquals(listOf("track-1", "track-2"), played.map(Song::remoteId))
        assertTrue(played.all { it.source == MusicSource.NAVIDROME && it.dataSourceId == "Server-A" &&
            it.platformData["dataSourceAccount"] == "recorded-account-hash" })
    }

    @Test fun listeningEventReachesHistoryAndArchiveWithServerAndAccountIntact() {
        val song = Song(1, "歌曲", "艺人", "专辑", 0, 180_000, null, 0, 0,
            source = MusicSource.NAVIDROME, dataSourceId = "Server-A", remoteId = "track:42")
        val source = song.sourceIdentity
        var monotonicMs = 1_000L
        var epochMs = Instant.parse("2026-12-11T01:00:00Z").toEpochMilli()
        val reducer = ListeningEventReducer("session", ListeningClock { ListeningTime(monotonicMs, epochMs, "UTC") },
            ListeningIdFactory { "event" })
        val context = ListeningContext(TrackIdentity.Online(source, song.remoteId!!),
            ListeningAccountScope.Online(source, "account-scope"), "queue", 1)
        val playing = ListeningPlaybackState(context, true, completeDurationMs = song.durationMs)
        reducer.reduce(ListeningInput("session", 1, playing))
        monotonicMs += 2_000
        epochMs += 2_000
        val snapshot = requireNotNull(reducer.reduce(ListeningInput("session", 2, playing.copy(positionMs = 2_000))).currentEvent)
        val encoded = ListeningRecordCodec.encode(snapshot)
        assertEquals(snapshot, ListeningRecordCodec.decode(encoded))
        val event = ListeningStoredEvent("event", snapshot.revision, encoded, ListeningTrackMetadata(song.title, song.artist), 1)
        val query = ListeningHistoryQuery(source = source).normalized()
        assertEquals("NAVIDROME:Server-A", query.source)
        val entry = requireNotNull(event.toHistoryEntry(query))
        assertNotNull(event.toHistoryEntry(ListeningHistoryQuery(source = "NAVIDROME").normalized()))
        assertNull(event.toHistoryEntry(ListeningHistoryQuery(source = "NAVIDROME:Server-B").normalized()))
        val reference = MusicArchiveTrackReference(entry.eventId, trackKey(snapshot.context.trackIdentity),
            accountKey(snapshot.context.accountScope), event.metadata, entry.date.toString())
        assertEquals(reference, MusicArchiveCodec.decodeTrack(MusicArchiveCodec.encodeTrack(reference)))
        assertTrue(reference.trackKey.startsWith("ONLINE:NAVIDROME:Server-A:"))
        assertTrue(reference.accountScopeKey.startsWith("ONLINE:NAVIDROME:Server-A:"))
        assertThrows(IllegalArgumentException::class.java) {
            MusicArchiveCodec.validateTrack(reference.copy(accountScopeKey = "ONLINE:NAVIDROME:Server-B:account-scope"))
        }
    }

    @Test fun authenticatedSubsonicCoverIsOmittedFromPortableHistoryMetadata() {
        val metadata = ListeningTrackMetadata("歌曲", "艺人", coverUri =
            "https://example.invalid/rest/getCoverArt.view?id=cover&u=user&t=token&s=salt&v=1.16.1")
        assertNull(ListeningRecordCodec.sanitizeMetadata(metadata).coverUri)
        assertFalse(ListeningRecordCodec.encodeMetadata(metadata).contains("token"))
        for (query in listOf("%75=user&%74=token&%73=salt", "%55=user&%54=token&%53=salt", "%70=password")) {
            val encodedKeys = metadata.copy(coverUri = "https://example.invalid/rest/getCoverArt.view?id=cover&$query")
            assertNull(ListeningRecordCodec.sanitizeMetadata(encodedKeys).coverUri)
            assertFalse(ListeningRecordCodec.encodeMetadata(encodedKeys).contains("example.invalid"))
        }
        val publicCover = metadata.copy(coverUri = "https://example.invalid/cover.jpg?size=300")
        assertEquals(publicCover, ListeningRecordCodec.sanitizeMetadata(publicCover))
    }

    @Test fun malformedServerScopesCannotEnterListeningStorage() {
        for (source in listOf("NAVIDROME:", "NAVIDROME:server:extra", "NAVIDROME:https://example.invalid")) {
            assertFalse(isOnlineListeningSource(source))
        }
        assertTrue(isOnlineListeningSource("NAVIDROME:550e8400-e29b-41d4-a716-446655440000"))
        assertTrue(isOnlineListeningSource("PLUGIN:existing.plugin"))
        assertTrue(isOnlineListeningSource("QQ"))
    }
}
