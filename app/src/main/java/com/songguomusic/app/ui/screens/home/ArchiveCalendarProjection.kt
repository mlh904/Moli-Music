package com.songguomusic.app.ui.screens.home

import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Completed display snapshots stay readable while a replacement window is mapped off Main. */
internal data class ArchiveCalendarCache<T>(
    val entries: Map<LocalDate, T> = emptyMap(),
    val coveredDays: Set<LocalDate> = emptySet(),
) {
    /** Covered empty days must remain distinct from days that have never been read. */
    suspend fun merge(
        window: Pair<LocalDate, LocalDate>,
        payload: List<T>,
        first: LocalDate,
        today: LocalDate,
        dateOf: (T) -> LocalDate,
    ): ArchiveCalendarCache<T> = withContext(Dispatchers.Default) {
        val from = maxOf(window.first, first)
        val through = minOf(window.second, today)
        val nextEntries = entries.toMutableMap()
        val nextCovered = coveredDays.toMutableSet()
        var date = from
        while (date <= through) {
            nextEntries.remove(date)
            nextCovered.add(date)
            date = date.plusDays(1)
        }
        payload.forEach { entry ->
            val date = dateOf(entry)
            if (date in from..through) nextEntries[date] = entry
        }
        ArchiveCalendarCache(nextEntries, nextCovered)
    }
}
