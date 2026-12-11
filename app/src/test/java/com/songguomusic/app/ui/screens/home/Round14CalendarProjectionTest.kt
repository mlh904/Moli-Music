package com.songguomusic.app.ui.screens.home

import com.songguomusic.app.data.musicarchive.MusicArchiveCalendarDay
import java.time.LocalDate
import java.time.YearMonth
import java.util.concurrent.CountDownLatch
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class Round14CalendarProjectionTest {
    private val today = LocalDate.of(2026, 12, 11)
    private fun day(date: LocalDate, songs: Int = 1) = MusicArchiveCalendarDay(date, 60_000, songs)

    @Test fun replacementWindowPreservesUnreadDaysAndRemovesStaleRowsWithoutMutatingTheDisplayedCache() = runBlocking {
        val before = today.minusDays(3)
        val empty = today.minusDays(1)
        val old = ArchiveCalendarCache(mapOf(before to day(before), empty to day(empty)), setOf(before, empty))
        val replacement = day(today, 4)
        val next = old.merge(empty to today.plusDays(2), listOf(day(today), replacement, day(today.plusDays(1))),
            today.minusDays(10), today) { it.date }
        assertEquals(setOf(before, today), next.entries.keys)
        assertEquals(replacement, next.entries[today])
        assertEquals(setOf(before, empty, today), next.coveredDays)
        assertFalse(next.coveredDays.contains(today.minusDays(2)))
        assertEquals(setOf(before, empty), old.entries.keys)
        assertEquals(setOf(before, empty), old.coveredDays)
    }

    @Test fun largeCalendarPayloadAndExistingCacheAreTraversedOffTheCallerThread() = runBlocking {
        val caller = Thread.currentThread()
        val touchedCaller = AtomicBoolean(false)
        val payload = object : AbstractList<MusicArchiveCalendarDay>() {
            override val size = 20_000
            override fun get(index: Int): MusicArchiveCalendarDay {
                if (Thread.currentThread() === caller) touchedCaller.set(true)
                return day(today.minusDays(index.toLong()))
            }
        }
        val rows = object : AbstractMap<LocalDate, MusicArchiveCalendarDay>() {
            override val entries: Set<Map.Entry<LocalDate, MusicArchiveCalendarDay>>
                get() {
                    if (Thread.currentThread() === caller) touchedCaller.set(true)
                    return mapOf(today to day(today)).entries
                }
        }
        val next = ArchiveCalendarCache(rows).merge(today.minusDays(19_999) to today,
            payload, today.minusDays(19_999), today) { it.date }
        assertFalse("Calendar traversal and cache copy must stay off Main/caller", touchedCaller.get())
        assertEquals(20_000, next.entries.size)
        assertEquals(20_000, next.coveredDays.size)
    }

    @Test fun cancelledCalendarWindowCannotPublishOverTheNextFilter() = runBlocking {
        val entered = CompletableDeferred<Unit>()
        val release = CountDownLatch(1)
        val old = ArchiveCalendarCache<MusicArchiveCalendarDay>()
        var displayed = old
        val stale = launch {
            displayed = old.merge(today to today, listOf(day(today)), today, today) {
                entered.complete(Unit)
                release.await()
                it.date
            }
        }
        entered.await()
        assertSame("Keep the finished cache visible while a replacement is being mapped", old, displayed)
        stale.cancel()
        val current = old.merge(today to today, listOf(day(today, 7)), today, today) { it.date }
        displayed = current
        release.countDown()
        stale.cancelAndJoin()
        assertSame(current, displayed)
        assertEquals(7, displayed.entries.getValue(today).songCount)
    }

    @Test fun monthPayloadGroupingUsesBackgroundButPublishesOnTheCallerThread() = runBlocking {
        val caller = Thread.currentThread()
        val touchedCaller = AtomicBoolean(false)
        val rows = object : AbstractList<MusicArchiveCalendarDay>() {
            override val size = 5_000
            override fun get(index: Int): MusicArchiveCalendarDay {
                if (Thread.currentThread() === caller) touchedCaller.set(true)
                return day(today.minusDays((index % 11).toLong()))
            }
        }
        val month = YearMonth.from(today)
        val cache = HomeListeningMonthCache()
        cache.refresh(listOf(month), today, ListeningWallChange(ListeningWallFilter(false, emptySet())),
            read = { _, _ -> rows }, publish = {
                assertSame(caller, Thread.currentThread())
                assertEquals(5_000, it.days.size)
                assertEquals(setOf(month), it.coveredMonths)
            })
        assertFalse("The Room result must not be regrouped on Main/caller", touchedCaller.get())
    }

    @Test fun monthCacheRetainsCompletedLocalSnapshotAndReloadsForANewFilter() = runBlocking {
        val month = YearMonth.from(today)
        val cache = HomeListeningMonthCache()
        val change = ListeningWallChange(ListeningWallFilter(false, emptySet()))
        var reads = 0
        var displayed = HomeListeningDays()
        suspend fun refresh(request: ListeningWallChange) = cache.refresh(listOf(month), today, request,
            read = { _, _ -> reads++; listOf(day(today, reads)) }, publish = { displayed = it })
        refresh(change)
        refresh(change)
        assertEquals(1, reads)
        assertEquals(1, displayed.songCount(today))
        refresh(ListeningWallChange(ListeningWallFilter(true, setOf("QQ"))))
        assertEquals(2, reads)
        assertEquals(2, displayed.songCount(today))
        assertEquals(0, displayed.songCount(today.minusDays(1)))
        assertNull(displayed.songCount(today.minusMonths(1)))
    }

    @Test fun remountedCalendarCanPeekCompletedProjectionWithoutAnotherRead() = runBlocking {
        val snapshot = HomeListeningDaysSnapshot()
        val filter = ListeningWallFilter(false, emptySet())
        val change = ListeningWallChange(filter)
        var reads = 0
        var displayed = snapshot.peek(today, filter)
        assertTrue(displayed.coveredMonths.isEmpty())
        HomeListeningMonthCache().refresh(listOf(YearMonth.from(today)), today, change,
            read = { _, _ -> reads++; listOf(day(today, 7)) }, publish = {
                displayed = it
                snapshot.publish(today, filter, it)
            })
        repeat(10) { assertSame(displayed, snapshot.peek(today, filter)) }
        assertEquals(7, snapshot.peek(today, filter).songCount(today))
        assertEquals("Peeking a remounted hidden page must not start another read", 1, reads)
        assertTrue(snapshot.peek(today.plusDays(1), filter).coveredMonths.isEmpty())
        assertTrue(snapshot.peek(today, ListeningWallFilter(true, setOf("QQ"))).coveredMonths.isEmpty())
    }

    @Test fun cancelledReplacementKeepsThePreviouslyCompletedProjection() = runBlocking {
        val snapshot = HomeListeningDaysSnapshot()
        val filter = ListeningWallFilter(false, emptySet())
        val previous = HomeListeningDays(mapOf(YearMonth.from(today) to listOf(day(today, 3))))
        snapshot.publish(today, filter, previous)
        val entered = CompletableDeferred<Unit>()
        val pending = launch {
            HomeListeningMonthCache().refresh(listOf(YearMonth.from(today)), today, ListeningWallChange(filter),
                read = { _, _ -> entered.complete(Unit); kotlinx.coroutines.awaitCancellation() },
                publish = { snapshot.publish(today, filter, it) })
        }
        entered.await()
        pending.cancelAndJoin()
        assertSame(previous, snapshot.peek(today, filter))
        val cleared = HomeListeningDays()
        snapshot.publish(today, filter, cleared)
        assertSame("An explicitly emptied filter projection must replace the old snapshot", cleared, snapshot.peek(today))
    }
}
