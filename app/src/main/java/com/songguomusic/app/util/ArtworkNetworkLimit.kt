package com.songguomusic.app.util

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first

/** Covers the complete HTTP response body, across all hosts and all retained image loaders. */
internal class ArtworkNetworkLimit(initialLimit: Int = 12) {
    private val lock = Any()
    private var active = 0
    private var limit = initialLimit
    private val revision = MutableStateFlow(0L)

    init { require(initialLimit > 0) }

    fun resize(value: Int) = synchronized(lock) {
        require(value > 0)
        limit = value
        revision.value++
    }

    suspend fun <T> withPermit(block: suspend () -> T): T {
        while (true) {
            val observed = revision.value
            val acquired = synchronized(lock) {
                if (active < limit) { active++; true } else false
            }
            if (acquired) break
            revision.first { it != observed }
        }
        try { return block() }
        finally { synchronized(lock) { active--; revision.value++ } }
    }
}
