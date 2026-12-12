package com.songguomusic.app.data.cache

import android.content.Context
import com.songguomusic.app.player.audioCacheBytes
import com.songguomusic.app.player.clearAudioCache
import com.songguomusic.app.util.clearArtworkCache
import com.songguomusic.app.util.SongArtworkDiskCache
import com.songguomusic.app.util.ArtworkCacheRuntime
import com.songguomusic.app.player.configureAudioCache
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal data class ManagedCacheSize(
    val artworkBytes: Long, val audioBytes: Long,
    val artworkCount: Int, val manualCoverCount: Int, val manualCoverBytes: Long,
)

@Singleton
internal class CacheManagementRepository @Inject constructor(@ApplicationContext private val context: Context) {
    suspend fun size(): ManagedCacheSize = withContext(Dispatchers.IO) {
        val live = SongArtworkDiskCache.get(context)
        val legacy = File(context.cacheDir, "image_cache")
        val manual = File(context.filesDir, "manual_covers")
        ManagedCacheSize(
            live.size + CacheFileOperations.size(legacy), audioCacheBytes(context),
            CacheFileOperations.count(live.directory.toFile(), ::isCommittedImage) +
                CacheFileOperations.count(legacy, ::isCommittedImage),
            CacheFileOperations.count(manual), CacheFileOperations.size(manual),
        )
    }

    suspend fun clearArtwork(): Unit = withContext(Dispatchers.IO) { clearArtworkCache(context) }
    suspend fun clearAudio() { clearAudioCache(context) }

    suspend fun setArtworkCapacity(mb: Int) { ArtworkCacheRuntime.configureCapacity(context, mb.toLong() * 1024 * 1024) }
    suspend fun setAudioCapacity(mb: Int) { configureAudioCache(context, mb.toLong() * 1024 * 1024) }
    fun setArtworkConcurrency(value: Int) { ArtworkCacheRuntime.networkLimit.resize(value) }

    // Whitelist disposable cover caches. Downloads, manual covers, credentials, library snapshots,
    // operation logs and the live Media3 directory are never traversed or recursively deleted.
    private fun isCommittedImage(file: File) = file.name.matches(Regex("[a-f0-9]{64}\\.1")) &&
        File(file.parentFile, file.name.removeSuffix(".1") + ".0").isFile
}
