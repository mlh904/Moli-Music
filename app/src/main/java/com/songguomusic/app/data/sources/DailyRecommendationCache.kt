package com.songguomusic.app.data.sources

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Bounded locks serialize cold requests for the same owner/collection, including disk publication. */
internal class DailyRecommendationCache<T> {
    private val locks = Array(32) { Mutex() }

    suspend fun load(
        key: String,
        today: String,
        force: Boolean = false,
        read: suspend () -> Pair<String, List<T>>?,
        write: suspend (String, List<T>) -> Unit,
        fetch: suspend () -> List<T>,
    ): List<T> = locks[(key.hashCode() and Int.MAX_VALUE) % locks.size].withLock {
        if (!force) read()?.takeIf { it.first == today && it.second.isNotEmpty() }?.let { return@withLock it.second }
        // Exceptions/cancellation and empty libraries never poison today's durable answer.
        fetch().also { if (it.isNotEmpty()) write(today, it) }
    }
}
