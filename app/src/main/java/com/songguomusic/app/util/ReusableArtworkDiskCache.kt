package com.songguomusic.app.util

import coil3.disk.DiskCache
import kotlinx.coroutines.Dispatchers
import okio.Path

/**
 * Restored from 12c0e45's AdjustableArtworkDiskCache: retain Coil's owner and reopen its
 * journal after clearing. Deleting the live directory leaves retained loaders unwritable.
 */
internal class ReusableArtworkDiskCache(private val cacheDirectory: Path) : DiskCache {
    @Volatile private var delegate: DiskCache = build()

    private fun build(): DiskCache = DiskCache.Builder()
        .directory(cacheDirectory)
        .maxSizeBytes(512L * 1024 * 1024)
        .cleanupCoroutineContext(Dispatchers.IO)
        .build()

    override val size: Long get() = delegate.size
    override val maxSize: Long get() = delegate.maxSize
    override val directory: Path get() = delegate.directory
    override val fileSystem get() = delegate.fileSystem
    @Synchronized override fun openSnapshot(key: String) = delegate.openSnapshot(key)
    @Synchronized override fun openEditor(key: String) = delegate.openEditor(key)
    @Synchronized override fun remove(key: String) = delegate.remove(key)
    @Synchronized override fun clear() {
        delegate.clear()
        delegate.shutdown()
        delegate = build()
    }
    @Synchronized override fun shutdown() = delegate.shutdown()
}
