package com.songguomusic.app.data.model

import java.util.Locale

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
