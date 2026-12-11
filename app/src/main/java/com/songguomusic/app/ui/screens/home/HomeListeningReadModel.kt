package com.songguomusic.app.ui.screens.home

import androidx.annotation.MainThread
import com.songguomusic.app.data.musicarchive.MusicArchiveCalendarDay
import com.songguomusic.app.data.musicarchive.MusicArchiveDay
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.transform

/** Each new upstream emission gets a new identity, including the first one after Room restarts. */
internal class ListeningWallChange(val filter: ListeningWallFilter)

/** Reuse only the wall's currently displayed, successfully read month. */
internal class HomeListeningCoverReads {
    private data class Request(val month: YearMonth, val today: LocalDate, val change: ListeningWallChange)

    private var lastRead: Request? = null

    suspend fun load(month: YearMonth, today: LocalDate, change: ListeningWallChange, read: suspend () -> Unit) {
        val request = Request(month, today, change)
        if (request == lastRead) return
        read()
        lastRead = request
    }
}

/** Reopening or revisiting a day can reuse pages only against the same live history emission. */
internal class HomeListeningCoverPages {
    private data class Request(val date: LocalDate, val offset: Int, val change: ListeningWallChange)

    private val pages = LinkedHashMap<Request, MusicArchiveDay>(12, .75f, true)

    @MainThread
    suspend fun load(
        date: LocalDate,
        offset: Int,
        change: ListeningWallChange,
        read: suspend () -> MusicArchiveDay,
    ): MusicArchiveDay {
        val request = Request(date, offset, change)
        pages[request]?.let { return it }
        val page = read()
        currentCoroutineContext().ensureActive()
        pages[request] = page
        if (pages.size > 10) pages.remove(pages.keys.first())
        return page
    }
}

/** A VM-owned completed projection can seed a remounted page without starting any work. */
internal class HomeListeningDaysSnapshot {
    private val empty = HomeListeningDays()
    private var today: LocalDate? = null
    private var filter: ListeningWallFilter? = null
    private var value = empty

    fun peek(today: LocalDate, knownFilter: ListeningWallFilter? = null): HomeListeningDays =
        value.takeIf { this.today == today && (knownFilter == null || filter == knownFilter) } ?: empty

    fun publish(today: LocalDate, filter: ListeningWallFilter, value: HomeListeningDays) {
        this.today = today
        this.filter = filter
        this.value = value
    }
}

internal class HomeListeningMonthCache {
    private data class Month(
        val change: ListeningWallChange,
        val today: LocalDate,
        val days: List<MusicArchiveCalendarDay>,
    )

    private val cache = linkedMapOf<YearMonth, Month>()
    private var filter: ListeningWallFilter? = null

    suspend fun refresh(
        months: List<YearMonth>,
        today: LocalDate,
        change: ListeningWallChange,
        read: suspend (YearMonth, YearMonth) -> List<MusicArchiveCalendarDay>,
        publish: (HomeListeningDays) -> Unit,
    ) {
        if (filter != change.filter) {
            if (cache.isNotEmpty()) publish(HomeListeningDays())
            filter = change.filter
            cache.clear()
        }
        val pending = months.filter { month ->
            val entry = cache[month]
            entry == null || entry.change !== change || entry.today != today
        }.sorted()
        var index = 0
        val loaded = mutableMapOf<YearMonth, Month>()
        while (index < pending.size) {
            val start = index++
            while (index < pending.size && pending[index] == pending[index - 1].plusMonths(1)) index++
            val days = try {
                val payload = read(pending[start], pending[index - 1])
                withContext(Dispatchers.Default) { payload.groupBy { YearMonth.from(it.date) } }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                continue
            }
            for (position in start until index) {
                val month = pending[position]
                loaded[month] = Month(change, today, days[month].orEmpty())
            }
        }
        if (loaded.isEmpty()) return
        val next = LinkedHashMap(cache)
        for ((month, entry) in loaded) {
            next.remove(month)
            next[month] = entry
        }
        while (next.size > 12) {
            val oldest = next.keys.first { it !in months }
            next.remove(oldest)
        }
        // Capture the bounded month map before leaving Main; workers never read mutable cache.
        val snapshot = next.mapValues { it.value.days }
        val projection = withContext(Dispatchers.Default) { HomeListeningDays(snapshot) }
        // A cancelled filter/window request must not mark an unpublished projection as loaded.
        cache.clear()
        cache.putAll(next)
        publish(projection)
    }
}

/** A retiring/parked projection can release only its own listening display lease. */
internal class HomeListeningVisibility {
    private val owners = mutableSetOf<Any>()
    private val mutableActive = MutableStateFlow(false)
    val active: StateFlow<Boolean> = mutableActive.asStateFlow()

    @MainThread
    fun setActive(owner: Any, active: Boolean) {
        if (active) owners.add(owner) else owners.remove(owner)
        mutableActive.value = owners.isNotEmpty()
    }
}

/**
 * Prime startup readiness with one real read, even if Home starts precomposed or covered.
 * Thereafter only a visible/resumed Home observes the display history query. Existing
 * shareIn replay and UI StateFlows retain their last values while this upstream sleeps.
 * Recollection deliberately forwards an equal snapshot: today's date may have changed.
 * This gates no listening writer, account work, archive consumer or history contents.
 */
@OptIn(ExperimentalCoroutinesApi::class)
internal fun <T> Flow<T>.primeHomeListeningHistory(surfaceActive: Flow<Boolean>): Flow<T> = flow {
    var primed = false
    emitAll(surfaceActive.distinctUntilChanged().flatMapLatest { active ->
        val reads = when {
            active -> this@primeHomeListeningHistory
            !primed -> this@primeHomeListeningHistory.take(1)
            else -> emptyFlow()
        }
        reads.transform { value ->
            emit(value)
            // Set only after the real value has crossed the output boundary.
            primed = true
        }
    })
}
