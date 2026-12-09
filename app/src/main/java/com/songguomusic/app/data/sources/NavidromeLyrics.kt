package com.songguomusic.app.data.sources

import java.util.Locale
import kotlinx.serialization.json.*

/** Only server lyrics, with real timestamps. Untimed text remains untimed. */
internal fun structuredLyricsLrc(root: JsonObject): String? {
    val lists = root["lyricsList"] as? JsonObject ?: return null
    val lyrics = (lists["structuredLyrics"] as? JsonArray)?.firstOrNull() as? JsonObject ?: return null
    val synced = (lyrics["synced"] as? JsonPrimitive)?.booleanOrNull == true
    val lines = (lyrics["line"] as? JsonArray).orEmpty().mapNotNull { item ->
        val line = item as? JsonObject ?: return@mapNotNull null
        val text = (line["value"] as? JsonPrimitive)?.contentOrNull ?: return@mapNotNull null
        val start = (line["start"] as? JsonPrimitive)?.longOrNull
        if (synced && start != null && start >= 0)
            String.format(Locale.ROOT, "[%02d:%02d.%03d]%s", start / 60000, start / 1000 % 60, start % 1000, text)
        else text
    }
    return lines.joinToString("\n").takeIf(String::isNotBlank)
}
