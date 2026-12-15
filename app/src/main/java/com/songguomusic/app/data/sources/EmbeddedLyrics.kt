package com.songguomusic.app.data.sources

import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.charset.Charset
import java.nio.charset.CodingErrorAction
import okhttp3.Response

/** One bounded Range response: [bytes] plus the full file size when the server reported it. */
internal data class EmbeddedRangeChunk(val bytes: ByteArray, val totalLength: Long?)

/**
 * Reads lyrics embedded in the audio file itself (ID3 USLT/SYLT, FLAC/OGG Vorbis
 * LYRICS, MP4 (c)lyr) using only bounded Range reads, so playback is never blocked
 * by a whole-file download. Credentials and lyric text are never logged here.
 */
internal object EmbeddedLyrics {
    private const val HEAD_BYTES = 256 * 1024L
    private const val MAX_TAG_BYTES = 8L * 1024 * 1024
    private const val MAX_TAIL_BYTES = 2L * 1024 * 1024
    private const val MAX_TEXT_CHARS = 200_000

    fun fetch(fetchRange: (Long, Long) -> EmbeddedRangeChunk?): String? {
        val head = runCatching { fetchRange(0L, HEAD_BYTES - 1) }.getOrNull() ?: return null
        if (head.bytes.isEmpty()) return null
        parse(head.bytes)?.let { return it }
        val total = head.totalLength
        // ID3 tag larger than the head chunk: fetch exactly the tag (bounded).
        if (head.bytes.startsWithAscii("ID3") && head.bytes.size >= 10) {
            val tagSize = 10L + synchsafe(head.bytes, 6)
            if (tagSize > head.bytes.size && tagSize <= MAX_TAG_BYTES) {
                val chunk = runCatching { fetchRange(0L, tagSize - 1) }.getOrNull()
                if (chunk != null) parse(chunk.bytes)?.let { return it }
            }
            return null
        }
        // FLAC/OGG metadata can extend past the head chunk (cover art first).
        if (head.bytes.startsWithAscii("fLaC") || head.bytes.startsWithAscii("OggS")) {
            val want = minOf(MAX_TAG_BYTES, total ?: MAX_TAG_BYTES)
            if (want > head.bytes.size) {
                val chunk = runCatching { fetchRange(0L, want - 1) }.getOrNull()
                if (chunk != null) parse(chunk.bytes)?.let { return it }
            }
            return null
        }
        // MP4: moov may sit after a huge mdat. Fetch the tail and locate moov there.
        if (isMp4(head.bytes) && total != null && total > head.bytes.size) {
            val tailSize = minOf(MAX_TAIL_BYTES, total)
            val tailStart = maxOf(head.bytes.size.toLong(), total - tailSize)
            val tail = runCatching { fetchRange(tailStart, total - 1) }.getOrNull() ?: return null
            parse(tail.bytes)?.let { return it }
            val moov = findBox(tail.bytes, "moov") ?: return null
            if (moov.second in 1..MAX_TAG_BYTES && moov.first + moov.second <= tail.bytes.size) {
                parse(tail.bytes.copyOfRange(moov.first, (moov.first + moov.second).toInt()))
                    ?.let { return it }
            }
            val moovStart = tailStart + moov.first
            val moovSize = moov.second
            if (moovSize in 1..MAX_TAG_BYTES && moovStart + moovSize <= total) {
                val chunk = runCatching { fetchRange(moovStart, moovStart + moovSize - 1) }.getOrNull()
                if (chunk != null) parse(chunk.bytes)?.let { return it }
            }
        }
        return null
    }

    fun parse(bytes: ByteArray): String? {
        if (bytes.size < 8) return null
        val candidates = when {
            bytes.startsWithAscii("ID3") -> parseId3(bytes)
            bytes.startsWithAscii("fLaC") -> parseFlac(bytes)
            bytes.startsWithAscii("OggS") -> parseOgg(bytes)
            isMp4(bytes) || findBox(bytes, "moov") != null -> parseMp4(bytes)
            else -> emptyList()
        }
        return pickBest(candidates)
    }

    private fun pickBest(candidates: List<String>): String? {
        val cleaned = candidates.map { clean(it) }.filter { it.isNotBlank() }
        if (cleaned.isEmpty()) return null
        return cleaned.firstOrNull { LRC_TIME.containsMatchIn(it) } ?: cleaned.first()
    }

    private fun clean(text: String): String =
        text.replace("\u0000", "").replace("\r\n", "\n").replace('\r', '\n')
            .trim().take(MAX_TEXT_CHARS)

    private val LRC_TIME = Regex("\\[\\d{1,3}:\\d{2}([.:]\\d{1,3})?]")

    // ---- ID3v2 (MP3) ----
    private fun parseId3(bytes: ByteArray): List<String> {
        if (bytes.size < 10) return emptyList()
        val major = bytes[3].toInt() and 0xFF
        val flags = bytes[5].toInt() and 0xFF
        val tagEnd = minOf(bytes.size.toLong(), 10L + synchsafe(bytes, 6)).toInt()
        var body = bytes.copyOfRange(10, tagEnd)
        if (flags and 0x80 != 0) body = deunsync(body)
        var pos = 0
        if (major >= 3 && flags and 0x40 != 0 && body.size >= 4) {
            val extSize = if (major == 4) synchsafe(body, 0).toInt() else beInt(body, 0)
            pos = if (major == 4) extSize else extSize + 4
        }
        val out = mutableListOf<String>()
        while (true) {
            val headerSize: Int
            val id: String
            val frameSize: Int
            if (major == 2) {
                headerSize = 6
                if (pos + headerSize > body.size) break
                id = ascii(body, pos, 3)
                frameSize = ((body[pos + 3].toInt() and 0xFF) shl 16) or
                    ((body[pos + 4].toInt() and 0xFF) shl 8) or (body[pos + 5].toInt() and 0xFF)
            } else {
                headerSize = 10
                if (pos + headerSize > body.size) break
                id = ascii(body, pos, 4)
                frameSize = if (major == 4) synchsafe(body, pos + 4).toInt() else beInt(body, pos + 4)
            }
            if (id.isBlank() || id[0] == '\u0000' || frameSize <= 0) break
            val start = pos + headerSize
            val end = minOf(body.size, start + frameSize)
            if (start >= end) break
            val frame = body.copyOfRange(start, end)
            when (id) {
                "USLT", "ULT" -> decodeUslt(frame)?.let(out::add)
                "SYLT", "SLT" -> decodeSylt(frame)?.let(out::add)
                "TXXX", "TXX" -> decodeTxxx(frame)?.let(out::add)
            }
            pos = start + frameSize
        }
        return out
    }

    private fun decodeUslt(frame: ByteArray): String? {
        if (frame.size < 5) return null
        val enc = frame[0].toInt() and 0xFF
        val descEnd = terminatedEnd(frame, 4, enc) ?: return null
        if (descEnd >= frame.size) return null
        return decodeText(frame, descEnd, frame.size - descEnd, enc)
    }

    private fun decodeTxxx(frame: ByteArray): String? {
        if (frame.isEmpty()) return null
        val enc = frame[0].toInt() and 0xFF
        val descEnd = terminatedEnd(frame, 1, enc) ?: return null
        val desc = decodeText(frame, 1, descEnd - 1 - terminatorSize(enc), enc)?.trim()?.uppercase()
        if (desc !in setOf("LYRICS", "UNSYNCEDLYRICS", "UNSYNCED LYRICS")) return null
        if (descEnd >= frame.size) return null
        return decodeText(frame, descEnd, frame.size - descEnd, enc)
    }

    private fun decodeSylt(frame: ByteArray): String? {
        if (frame.size < 7) return null
        val enc = frame[0].toInt() and 0xFF
        val timeFormat = frame[4].toInt() and 0xFF
        var pos = terminatedEnd(frame, 6, enc) ?: return null
        val lines = mutableListOf<Pair<Long, String>>()
        while (pos < frame.size) {
            val textEnd = terminatedEnd(frame, pos, enc) ?: break
            val text = decodeText(frame, pos, textEnd - pos - terminatorSize(enc), enc)?.trim().orEmpty()
            if (textEnd + 4 > frame.size) break
            val stamp = beInt(frame, textEnd).toLong() and 0xFFFFFFFFL
            val ms = if (timeFormat == 1) (stamp * 1152L * 1000L / 44100L) else stamp
            if (text.isNotEmpty()) lines += ms to text
            pos = textEnd + 4
        }
        if (lines.isEmpty()) return null
        return lines.sortedBy { it.first }.joinToString("\n") { (ms, text) ->
            val m = ms / 60000
            val s = (ms % 60000) / 1000
            val cs = (ms % 1000) / 10
            "[%02d:%02d.%02d]%s".format(m, s, cs, text)
        }
    }

    // ---- FLAC / OGG Vorbis comment ----
    private fun parseFlac(bytes: ByteArray): List<String> {
        var pos = 4
        while (pos + 4 <= bytes.size) {
            val header = bytes[pos].toInt() and 0xFF
            val last = header and 0x80 != 0
            val type = header and 0x7F
            val length = ((bytes[pos + 1].toInt() and 0xFF) shl 16) or
                ((bytes[pos + 2].toInt() and 0xFF) shl 8) or (bytes[pos + 3].toInt() and 0xFF)
            val start = pos + 4
            val end = minOf(bytes.size, start + length)
            if (type == 4 && end > start) {
                return parseVorbisComment(bytes, start, end)
            }
            if (last || start + length > bytes.size) break
            pos = start + length
        }
        return emptyList()
    }

    private fun parseOgg(bytes: ByteArray): List<String> {
        var pos = 0
        val packet = ByteArrayOutputStream()
        while (pos + 27 <= bytes.size) {
            if (!bytes.startsWithAscii("OggS", pos)) {
                val next = indexOfAscii(bytes, "OggS", pos + 1)
                if (next < 0) break
                pos = next
                continue
            }
            val segments = bytes[pos + 26].toInt() and 0xFF
            val tableStart = pos + 27
            if (tableStart + segments > bytes.size) break
            var dataPos = tableStart + segments
            var packetDone = false
            for (i in 0 until segments) {
                val segLen = bytes[tableStart + i].toInt() and 0xFF
                val available = minOf(segLen, maxOf(0, bytes.size - dataPos))
                if (available > 0) packet.write(bytes, dataPos, available)
                dataPos += segLen
                if (segLen < 255) packetDone = true
                if (dataPos > bytes.size) break
            }
            if (packetDone && packet.size() > 0) {
                val data = packet.toByteArray()
                packet.reset()
                when {
                    data.startsWithAscii("\u0003vorbis") ->
                        return parseVorbisComment(data, 7, data.size)
                    data.startsWithAscii("OpusTags") ->
                        return parseVorbisComment(data, 8, data.size)
                }
            }
            if (dataPos <= pos || dataPos > bytes.size) break
            pos = dataPos
        }
        return emptyList()
    }

    private fun parseVorbisComment(bytes: ByteArray, start: Int, end: Int): List<String> {
        var pos = start
        fun leLength(): Int? {
            if (pos + 4 > end) return null
            val v = leInt(bytes, pos)
            pos += 4
            return v
        }
        val vendorLength = leLength() ?: return emptyList()
        if (vendorLength < 0 || pos + vendorLength > end) return emptyList()
        pos += vendorLength
        val count = leLength() ?: return emptyList()
        if (count < 0 || count > 10000) return emptyList()
        val out = mutableListOf<String>()
        repeat(count) {
            val length = leLength() ?: return out
            if (length < 0 || pos + length > end) return out
            val entry = decodeUtf8OrGbk(bytes, pos, length)
            pos += length
            val eq = entry.indexOf('=')
            if (eq > 0) {
                val key = entry.substring(0, eq).trim().uppercase()
                if (key in setOf("LYRICS", "UNSYNCEDLYRICS", "UNSYNCED LYRICS", "SYLT")) {
                    out += entry.substring(eq + 1)
                }
            }
        }
        return out
    }

    // ---- MP4 / M4A ----
    private fun isMp4(bytes: ByteArray): Boolean =
        bytes.size >= 12 && bytes.startsWithAscii("ftyp", 4)

    private fun parseMp4(bytes: ByteArray): List<String> {
        val out = mutableListOf<String>()
        walkBoxes(bytes, 0, bytes.size, out)
        return out
    }

    private fun walkBoxes(bytes: ByteArray, start: Int, end: Int, out: MutableList<String>) {
        var pos = start
        while (pos + 8 <= end) {
            var size = beInt(bytes, pos).toLong() and 0xFFFFFFFFL
            val type = boxType(bytes, pos + 4)
            var header = 8
            if (size == 1L) {
                if (pos + 16 > end) return
                size = beLong(bytes, pos + 8)
                header = 16
            } else if (size == 0L) {
                size = (end - pos).toLong()
            }
            if (size < header) return
            val boxEnd = minOf(end.toLong(), pos + size).toInt()
            val contentStart = pos + header
            when (type) {
                "moov", "udta", "ilst" -> walkBoxes(bytes, contentStart, boxEnd, out)
                "meta" -> walkBoxes(bytes, contentStart + 4, boxEnd, out)
                "\u00A9lyr" -> parseMp4DataBox(bytes, contentStart, boxEnd)?.let(out::add)
                "----" -> parseMp4Freeform(bytes, contentStart, boxEnd)?.let(out::add)
            }
            if (pos + size >= end) return
            pos += size.toInt()
        }
    }

    private fun parseMp4DataBox(bytes: ByteArray, start: Int, end: Int): String? {
        var pos = start
        while (pos + 8 <= end) {
            val size = beInt(bytes, pos).toLong() and 0xFFFFFFFFL
            val type = boxType(bytes, pos + 4)
            if (size < 8) return null
            val boxEnd = minOf(end.toLong(), pos + size).toInt()
            if (type == "data" && pos + 16 <= boxEnd) {
                val dataType = beInt(bytes, pos + 8)
                val textStart = pos + 16
                val length = boxEnd - textStart
                if (length <= 0) return null
                return when (dataType) {
                    2 -> decodeText(bytes, textStart, length, 1)
                    else -> decodeUtf8OrGbk(bytes, textStart, length)
                }
            }
            pos += size.toInt()
        }
        return null
    }

    private fun parseMp4Freeform(bytes: ByteArray, start: Int, end: Int): String? {
        var pos = start
        var name: String? = null
        var value: String? = null
        while (pos + 8 <= end) {
            val size = beInt(bytes, pos).toLong() and 0xFFFFFFFFL
            val type = boxType(bytes, pos + 4)
            if (size < 8) return null
            val boxEnd = minOf(end.toLong(), pos + size).toInt()
            when (type) {
                "name" -> if (pos + 12 <= boxEnd) {
                    name = decodeUtf8OrGbk(bytes, pos + 12, boxEnd - pos - 12).trim().uppercase()
                }
                "data" -> value = parseMp4DataBox(bytes, pos, boxEnd)
                    ?: if (pos + 16 <= boxEnd) decodeUtf8OrGbk(bytes, pos + 16, boxEnd - pos - 16) else null
            }
            pos += size.toInt()
        }
        return if (name in setOf("LYRICS", "UNSYNCEDLYRICS", "UNSYNCED LYRICS")) value else null
    }

    /** Finds a top-level-ish box header anywhere (used on a tail chunk); returns offset to size. */
    private fun findBox(bytes: ByteArray, type: String): Pair<Int, Long>? {
        var pos = 0
        while (true) {
            val idx = indexOfAscii(bytes, type, pos)
            if (idx < 4) return null
            val size = beInt(bytes, idx - 4).toLong() and 0xFFFFFFFFL
            if (size >= 8 && size <= MAX_TAG_BYTES * 4) return (idx - 4) to size
            pos = idx + 4
        }
    }

    // ---- helpers ----
    private fun ByteArray.startsWithAscii(text: String, offset: Int = 0): Boolean {
        if (offset < 0 || offset + text.length > size) return false
        for (i in text.indices) {
            if ((this[offset + i].toInt() and 0xFF) != (text[i].code and 0xFF)) return false
        }
        return true
    }

    private fun indexOfAscii(bytes: ByteArray, text: String, from: Int): Int {
        var i = maxOf(0, from)
        while (i + text.length <= bytes.size) {
            if (bytes.startsWithAscii(text, i)) return i
            i++
        }
        return -1
    }

    private fun ascii(bytes: ByteArray, offset: Int, length: Int): String =
        String(bytes, offset, length, Charsets.US_ASCII)

    private fun boxType(bytes: ByteArray, offset: Int): String {
        if (offset + 4 > bytes.size) return ""
        val chars = CharArray(4)
        for (i in 0 until 4) chars[i] = (bytes[offset + i].toInt() and 0xFF).toChar()
        return String(chars)
    }

    private fun synchsafe(bytes: ByteArray, offset: Int): Long {
        var value = 0L
        for (i in 0 until 4) {
            value = (value shl 7) or ((bytes[offset + i].toInt() and 0x7F).toLong())
        }
        return value
    }

    private fun beInt(bytes: ByteArray, offset: Int): Int {
        var value = 0
        for (i in 0 until 4) value = (value shl 8) or (bytes[offset + i].toInt() and 0xFF)
        return value
    }

    private fun beLong(bytes: ByteArray, offset: Int): Long {
        var value = 0L
        for (i in 0 until 8) value = (value shl 8) or ((bytes[offset + i].toInt() and 0xFF).toLong())
        return value
    }

    private fun leInt(bytes: ByteArray, offset: Int): Int {
        var value = 0
        for (i in 3 downTo 0) value = (value shl 8) or (bytes[offset + i].toInt() and 0xFF)
        return value
    }

    private fun deunsync(body: ByteArray): ByteArray {
        val out = ByteArrayOutputStream(body.size)
        var i = 0
        while (i < body.size) {
            out.write(body[i].toInt())
            if ((body[i].toInt() and 0xFF) == 0xFF && i + 1 < body.size && body[i + 1].toInt() == 0) i++
            i++
        }
        return out.toByteArray()
    }

    private fun terminatorSize(enc: Int): Int = if (enc == 1 || enc == 2) 2 else 1

    /** Returns the offset just past the terminator of the string starting at [start]. */
    private fun terminatedEnd(bytes: ByteArray, start: Int, enc: Int): Int? {
        if (enc == 1 || enc == 2) {
            var i = start
            while (i + 1 < bytes.size) {
                if (bytes[i].toInt() == 0 && bytes[i + 1].toInt() == 0) return i + 2
                i += 2
            }
            return null
        }
        var i = start
        while (i < bytes.size) {
            if (bytes[i].toInt() == 0) return i + 1
            i++
        }
        return null
    }

    private fun decodeText(bytes: ByteArray, start: Int, length: Int, enc: Int): String? {
        if (length <= 0 || start < 0 || start + length > bytes.size) return null
        return when (enc) {
            1 -> String(bytes, start, length, Charsets.UTF_16)
            2 -> String(bytes, start, length, Charsets.UTF_16BE)
            3 -> decodeUtf8OrGbk(bytes, start, length)
            else -> decodeUtf8OrGbk(bytes, start, length)
        }.trim('\uFEFF', '\u0000', ' ', '\n', '\r', '\t')
    }

    private fun decodeUtf8OrGbk(bytes: ByteArray, start: Int, length: Int): String {
        val slice = ByteBuffer.wrap(bytes, start, length)
        val utf8 = runCatching {
            Charsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT)
                .decode(slice.duplicate()).toString()
        }.getOrNull()
        if (utf8 != null) return utf8.trim('\uFEFF')
        val gbk = runCatching { Charset.forName("GBK") }.getOrNull()
        if (gbk != null) {
            val decoded = runCatching {
                gbk.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .decode(slice.duplicate()).toString()
            }.getOrNull()
            if (decoded != null) return decoded
        }
        return String(bytes, start, length, Charsets.ISO_8859_1)
    }
}

/**
 * Turns a Range response into a bounded chunk. If the server ignores Range and
 * answers 200, only the requested number of bytes is read before closing, so the
 * whole file is never downloaded.
 */
internal fun embeddedRangeChunk(response: Response, start: Long, endInclusive: Long): EmbeddedRangeChunk? {
    if (response.code != 200 && response.code != 206) return null
    val body = response.body
    val want = (endInclusive - start + 1).coerceIn(0L, 16L * 1024 * 1024).toInt()
    val total = response.header("Content-Range")?.substringAfterLast('/')?.toLongOrNull()
        ?: body.contentLength().takeIf { it >= 0 && response.code == 200 }
    val out = ByteArrayOutputStream(minOf(want, 256 * 1024))
    val buffer = ByteArray(32 * 1024)
    body.byteStream().use { input ->
        var remaining = want
        while (remaining > 0) {
            val read = input.read(buffer, 0, minOf(buffer.size, remaining))
            if (read < 0) break
            out.write(buffer, 0, read)
            remaining -= read
        }
    }
    if (out.size() == 0) return null
    return EmbeddedRangeChunk(out.toByteArray(), total)
}
