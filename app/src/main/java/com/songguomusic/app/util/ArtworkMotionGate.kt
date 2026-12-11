package com.songguomusic.app.util

import coil3.ImageLoader
import coil3.decode.DecodeResult
import coil3.decode.Decoder
import coil3.fetch.SourceFetchResult
import coil3.intercept.Interceptor
import coil3.request.ImageResult
import coil3.request.Options
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update

/** A cancelled/retired pager releases only its own hold, never another pager's hold. */
internal class ArtworkMotionGate {
    private val holds = MutableStateFlow<Set<Any>>(emptySet())

    fun hold(owner: Any) { holds.update { it + owner } }
    fun release(owner: Any) { holds.update { it - owner } }
    suspend fun awaitIdle() { holds.first { it.isEmpty() } }

    suspend fun <T> deferDuringMotion(work: suspend () -> T): T {
        awaitIdle()
        val result = work()
        awaitIdle()
        return result
    }
}

internal val rootPagerArtworkGate = ArtworkMotionGate()

/** Keep existing painters visible; postpone new image work and completed-image UI delivery. */
internal class PagerArtworkInterceptor : Interceptor {
    override suspend fun intercept(chain: Interceptor.Chain): ImageResult =
        rootPagerArtworkGate.deferDuringMotion {
            val request = chain.request
            chain.withRequest(request.newBuilder()
                .decoderFactory(PagerDeferredDecoderFactory(request.decoderFactory)).build()).proceed()
        }
}

/** A fetch started before the swipe may finish during it. Gate its decode separately too. */
private class PagerDeferredDecoderFactory(private val requested: Decoder.Factory?) : Decoder.Factory {
    override fun create(result: SourceFetchResult, options: Options, imageLoader: ImageLoader): Decoder =
        object : Decoder {
            override suspend fun decode(): DecodeResult? {
                rootPagerArtworkGate.awaitIdle()
                requested?.create(result, options, imageLoader)?.let { decoder ->
                    rootPagerArtworkGate.deferDuringMotion { decoder.decode() }?.let { return it }
                }
                // Preserve Coil's registered factory order and nullable-decoder fallback. The
                // wrapper lives on this request, so imageLoader.components never contains it.
                var startIndex = 0
                while (true) {
                    rootPagerArtworkGate.awaitIdle()
                    val candidate = imageLoader.components.newDecoder(result, options, imageLoader, startIndex)
                        ?: error("Unable to create a decoder that supports: ${result.source}")
                    startIndex = candidate.second + 1
                    rootPagerArtworkGate.deferDuringMotion { candidate.first.decode() }?.let { return it }
                }
            }
        }
}
