package com.songguomusic.app.data.model

import java.util.Locale

internal val audioFileFieldKeys = setOf("audioSampleRate", "audioBitRateKbps", "audioFormat", "audioSizeBytes")

internal fun measuredAudioFields(existing: Map<String, String>, sampleRate: Int, bitrate: Int, mime: String?): Map<String, String> =
    existing + buildMap {
        if (sampleRate > 0) put("audioSampleRate", sampleRate.toString())
        if (bitrate > 0) put("audioBitRateKbps", (bitrate / 1000.0).toString())
        audioFormatFromMime(mime)?.let { put("audioFormat", it) }
    }

/** Only concrete MIME types are converted; no codec/size is guessed from a requested tier. */
internal fun audioFormatFromMime(mime: String?): String? = when (mime?.substringBefore(';')?.lowercase(Locale.ROOT)) {
    "audio/flac", "audio/x-flac" -> "FLAC"
    "audio/mpeg" -> "MP3"
    "audio/mp4", "audio/x-m4a" -> "M4A"
    "audio/aac", "audio/mp4a-latm" -> "AAC"
    "audio/ogg", "application/ogg" -> "OGG"
    "audio/opus" -> "OPUS"
    "audio/alac" -> "ALAC"
    "audio/wav", "audio/x-wav", "audio/wave" -> "WAV"
    else -> null
}

/** Only measured / server-returned metadata belongs here; never nominal quality defaults. */
internal fun audioFileInfo(data: Map<String, String>): String? {
    fun positive(key: String) = data[key]?.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0 }
    fun number(value: Double) = String.format(Locale.ROOT, "%.2f", value).trimEnd('0').trimEnd('.')
    val parts = buildList {
        data["audioQuality"]?.takeIf { it.isNotBlank() }?.let(::add)
        positive("audioSampleRate")?.let { add("${number(it / 1000)}kHz") }
        positive("audioBitRateKbps")?.let { add("${number(it)}kbps") }
        data["audioFormat"]?.takeIf { it.matches(Regex("[a-zA-Z0-9]{1,12}")) }
            ?.let { add(it.uppercase(Locale.ROOT)) }
        positive("audioSizeBytes")?.let {
            add(if (it >= 1024 * 1024) "${number(it / (1024 * 1024))}M" else "${number(it / 1024)}KB")
        }
    }
    return parts.takeIf { it.isNotEmpty() }?.joinToString("·")
}
