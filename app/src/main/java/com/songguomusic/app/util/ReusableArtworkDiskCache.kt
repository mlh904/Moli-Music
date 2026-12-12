package com.songguomusic.app.util

import coil3.disk.DiskCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import okio.Path

/** Keeps the owner stable; a new journal waits for every borrowed reader/writer to close. */
internal class ReusableArtworkDiskCache(
    private val cacheDirectory: Path,
    initialMaxBytes: Long = 512L * 1024 * 1024,
) : DiskCache {
    private var capacity = initialMaxBytes
    @Volatile private var delegate: DiskCache = build()
    private var leases = 0
    private var pendingClear = false
    private var pendingTrim = false
    private var pendingCapacity: Long? = null
    private val pending = MutableStateFlow(false)

    private fun build(): DiskCache = DiskCache.Builder()
        .directory(cacheDirectory).maxSizeBytes(capacity)
        .cleanupCoroutineContext(Dispatchers.IO).build()

    override val size: Long get() = delegate.size
    override val maxSize: Long get() = delegate.maxSize
    override val directory: Path get() = cacheDirectory
    override val fileSystem get() = delegate.fileSystem

    @Synchronized fun resize(maxBytes: Long) {
        require(maxBytes > 0)
        pendingCapacity = maxBytes
        // A previous process may have left more bytes than this instance's initial limit.
        pendingTrim = pendingTrim || delegate.size > maxBytes
        applyPending()
    }

    suspend fun awaitMaintenance() { pending.first { !it } }

    @Synchronized private fun applyPending() {
        pending.value = pendingClear || pendingTrim || pendingCapacity?.let { it != capacity } == true
        if (leases != 0 || !pending.value) return
        if (pendingClear) delegate.clear()
        delegate.shutdown()
        capacity = pendingCapacity ?: capacity
        delegate = build()
        // Coil only trims an existing journal on cleanup/write/close, not on size().
        // A shrink must work even if the user never requests another image.
        if (delegate.size > capacity) {
            delegate.shutdown()
            delegate = build()
            delegate.size
        }
        pendingClear = false
        pendingTrim = false
        pendingCapacity = null
        pending.value = false
    }

    @Synchronized override fun openSnapshot(key: String): DiskCache.Snapshot? {
        if (pending.value) return null
        return delegate.openSnapshot(key)?.let(::snapshotLease)
    }

    @Synchronized override fun openEditor(key: String): DiskCache.Editor? {
        if (pending.value) return null
        return delegate.openEditor(key)?.let(::editorLease)
    }

    private fun snapshotLease(snapshot: DiskCache.Snapshot): DiskCache.Snapshot {
        leases++
        return object : DiskCache.Snapshot {
            private var closed = false
            override val metadata get() = snapshot.metadata
            override val data get() = snapshot.data
            override fun close() = synchronized(this@ReusableArtworkDiskCache) {
                if (!closed) {
                    closed = true
                    try { snapshot.close() } finally { leases--; applyPending() }
                }
            }
            override fun closeAndOpenEditor(): DiskCache.Editor? = synchronized(this@ReusableArtworkDiskCache) {
                if (closed) return@synchronized null
                if (pending.value) { close(); return@synchronized null }
                closed = true
                try { snapshot.closeAndOpenEditor()?.let(::editorLease) }
                finally { leases--; applyPending() }
            }
        }
    }

    private fun editorLease(editor: DiskCache.Editor): DiskCache.Editor {
        leases++
        return object : DiskCache.Editor {
            private var closed = false
            override val metadata get() = editor.metadata
            override val data get() = editor.data
            override fun commit() = synchronized(this@ReusableArtworkDiskCache) {
                if (!closed) {
                    closed = true
                    try { editor.commit() } finally { leases--; applyPending() }
                }
            }
            override fun abort() = synchronized(this@ReusableArtworkDiskCache) {
                if (!closed) {
                    closed = true
                    try { editor.abort() } finally { leases--; applyPending() }
                }
            }
            override fun commitAndOpenSnapshot(): DiskCache.Snapshot? = synchronized(this@ReusableArtworkDiskCache) {
                if (closed) return@synchronized null
                closed = true
                try {
                    val snapshot = editor.commitAndOpenSnapshot()
                    if (pending.value) { snapshot?.close(); null } else snapshot?.let(::snapshotLease)
                } finally { leases--; applyPending() }
            }
        }
    }

    @Synchronized override fun remove(key: String) = delegate.remove(key)
    @Synchronized override fun clear() { pendingClear = true; applyPending() }
    @Synchronized override fun shutdown() = delegate.shutdown()
}
