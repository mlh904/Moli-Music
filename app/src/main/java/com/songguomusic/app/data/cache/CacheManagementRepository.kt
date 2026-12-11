package com.songguomusic.app.data.cache

import android.content.Context
import com.songguomusic.app.player.audioCacheBytes
import com.songguomusic.app.player.clearAudioCache
import com.songguomusic.app.util.clearArtworkCache
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal data class ManagedCacheSize(val artworkBytes: Long, val audioBytes: Long)

@Singleton
internal class CacheManagementRepository @Inject constructor(@ApplicationContext private val context: Context) {
    suspend fun size(): ManagedCacheSize = withContext(Dispatchers.IO) {
        ManagedCacheSize(artworkDirectories().sumOf(CacheFileOperations::size), audioCacheBytes(context))
    }

    suspend fun clearArtwork(): Unit = withContext(Dispatchers.IO) { clearArtworkCache(context) }
    suspend fun clearAudio() { clearAudioCache(context) }

    // Whitelist disposable cover caches. Downloads, manual covers, credentials, library snapshots,
    // operation logs and the live Media3 directory are never traversed or recursively deleted.
    private fun artworkDirectories() = listOf("coil3_disk_cache", "image_cache")
        .map { File(context.cacheDir, it) }
}
