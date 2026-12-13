package com.songguomusic.app.ui.screens.christmas

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.annotation.MainThread
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancel
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.isActive
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

internal class ChristmasMusicBox(context: Context, private val onUnavailable: () -> Unit) {
    private val manager = context.applicationContext.getSystemService(AudioManager::class.java)
    private val mainHandler = Handler(Looper.getMainLooper())
    private val worker = CoroutineScope(Dispatchers.Default.limitedParallelism(1))
    private val attributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
        .build()

    private var cachedPcm: ShortArray? = null
    private var playback: Job? = null
    private var track: AudioTrack? = null
    private var focus: AudioFocusRequest? = null

    @MainThread
    fun start() {
        if (!worker.isActive || playback?.isActive == true || manager == null) return
        val cached = cachedPcm
        playback = worker.launch {
            val session = coroutineContext.job
            try {
                val pcm = cached ?: JingleBells.render { ensureActive() }
                ensureActive()
                val audio = AudioTrack.Builder()
                    .setAudioAttributes(attributes)
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .setSampleRate(JingleBells.SAMPLE_RATE)
                            .build(),
                    )
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(pcm.size * Short.SIZE_BYTES)
                    .build()
                try {
                    ensureActive()
                    check(audio.write(pcm, 0, pcm.size) == pcm.size)
                    check(audio.setLoopPoints(0, pcm.size, -1) == AudioTrack.SUCCESS)
                    withContext(Dispatchers.Main.immediate) {
                        cachedPcm = pcm
                        beginPlayback(audio, session)
                    }
                    awaitCancellation()
                } finally {
                    audio.release()
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: RuntimeException) {
                Log.w(TAG, "Music box unavailable", failure)
                withContext(Dispatchers.Main.immediate) { if (playback === session) unavailable() }
            }
        }
    }

    private fun beginPlayback(audio: AudioTrack, session: Job) {
        track = audio
        try {
            val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(attributes)
                .setWillPauseWhenDucked(true)
                .setOnAudioFocusChangeListener({ change ->
                    if (playback === session) onFocusChange(change)
                }, mainHandler)
                .build()
            focus = request
            if (manager?.requestAudioFocus(request) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
                audio.play()
            } else {
                unavailable()
            }
        } catch (failure: RuntimeException) {
            Log.w(TAG, "Cannot start music box", failure)
            unavailable()
        }
    }

    private fun onFocusChange(change: Int) {
        try {
            when (change) {
                AudioManager.AUDIOFOCUS_GAIN -> track?.play()
                AudioManager.AUDIOFOCUS_LOSS_TRANSIENT,
                AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> track?.pause()
                AudioManager.AUDIOFOCUS_LOSS -> unavailable()
            }
        } catch (failure: IllegalStateException) {
            Log.w(TAG, "Cannot apply music box focus change", failure)
            unavailable()
        }
    }

    private fun unavailable() {
        stop()
        onUnavailable()
    }

    @MainThread
    fun stop() {
        val session = playback ?: return
        playback = null
        runCatching { track?.pause() }
        track = null
        session.cancel()
        focus?.let { request -> runCatching { manager?.abandonAudioFocusRequest(request) } }
        focus = null
    }

    @MainThread
    fun release() {
        stop()
        worker.cancel()
        cachedPcm = null
    }

    private companion object {
        const val TAG = "ChristmasMusicBox"
    }
}

internal object JingleBells {
    const val SAMPLE_RATE = 24_000
    private const val EIGHTH = SAMPLE_RATE * 30 / 100
    private const val ATTACK = SAMPLE_RATE / 250

    private val melody = intArrayOf(
        76, 76, 76, 0, 76, 76, 76, 0,
        76, 79, 72, 74, 76, 0, 0, 0,
        77, 77, 77, 77, 77, 76, 76, 76,
        76, 74, 74, 76, 74, 0, 79, 0,
        76, 76, 76, 0, 76, 76, 76, 0,
        76, 79, 72, 74, 76, 0, 0, 0,
        77, 77, 77, 77, 77, 76, 76, 76,
        79, 79, 77, 74, 72, 0, 0, 0,
    )
    private val accompaniment = intArrayOf(
        48, 55, 64, 55, 48, 55, 60, 64,
        53, 60, 52, 60, 50, 57, 55, 65,
        48, 55, 64, 67, 48, 55, 60, 64,
        53, 60, 52, 60, 55, 59, 48, 0,
    )

    fun render(checkActive: () -> Unit = {}): ShortArray {
        checkActive()
        val mix = FloatArray(melody.size * EIGHTH)
        val tones = mutableMapOf<Int, FloatArray>()

        fun strike(pitch: Int, start: Int, gain: Float) {
            if (pitch == 0) return
            checkActive()
            val tone = tones.getOrPut(pitch) { tine(pitch) }
            val length = minOf(tone.size, mix.size - start)
            for (frame in 0 until length) {
                mix[start + frame] += tone[frame] * gain
            }
        }

        for (step in melody.indices) {
            val start = step * EIGHTH
            strike(melody[step], start, if (step % 2 == 0) 0.32f else 0.27f)
            if (step % 2 == 0) strike(accompaniment[step / 2], start, 0.14f)
        }
        checkActive()
        return ShortArray(mix.size) { frame ->
            val fade = minOf(1f, (mix.lastIndex - frame).toFloat() / EIGHTH)
            (mix[frame] * fade * Short.MAX_VALUE).roundToInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }

    private fun tine(pitch: Int): FloatArray {
        val tone = FloatArray(SAMPLE_RATE * 2)
        val frequency = 440.0 * 2.0.pow((pitch - 69) / 12.0)

        fun partial(ratio: Double, amplitude: Double, decaySeconds: Double) {
            val angle = 2 * PI * frequency * ratio / SAMPLE_RATE
            val decay = exp(-1.0 / (SAMPLE_RATE * decaySeconds))
            val coefficient = 2 * decay * cos(angle)
            val damping = decay * decay
            var previous = 0.0
            var current = amplitude * sin(angle)
            for (frame in 1 until tone.size) {
                tone[frame] += current.toFloat()
                val next = coefficient * current - damping * previous
                previous = current
                current = next
            }
        }

        partial(1.0, 1.0, 0.24)
        partial(2.002, 0.38, 0.12)
        partial(3.013, 0.19, 0.075)
        partial(4.18, 0.09, 0.04)
        for (frame in 0 until ATTACK) {
            tone[frame] *= frame.toFloat() / ATTACK
            tone[tone.lastIndex - frame] *= frame.toFloat() / ATTACK
        }
        return tone
    }
}
