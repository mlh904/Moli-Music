package com.songguomusic.app.data.sources

import com.songguomusic.app.lyrics.LrcParser
import com.sun.net.httpserver.HttpServer
import java.io.ByteArrayOutputStream
import java.net.InetSocketAddress
import java.util.Base64
import java.util.concurrent.atomic.AtomicLong
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EmbeddedLyricsTest {
    private val lrc = "[00:01.00]first line\n[00:05.50]second line"
    private val plain = "plain one\nplain two\nplain three"

    @Test fun mp3UsltTimedAndPlain() {
        assertEquals(lrc, EmbeddedLyrics.parse(mp3Uslt(lrc)))
        assertEquals(plain, EmbeddedLyrics.parse(mp3Uslt(plain)))
        val doc = LrcParser.parse(plain)
        assertNotNull(doc)
        assertEquals(3, doc!!.lines.size)
        assertEquals("plain two", doc.lines[1].text)
        val timed = LrcParser.parse(lrc)
        assertEquals(5500L, timed!!.lines[1].timeMs)
    }

    @Test fun mp3SyltBecomesLrc() {
        val parsed = EmbeddedLyrics.parse(mp3Sylt())
        assertEquals("[00:01.00]first line\n[00:05.50]second line", parsed)
    }

    @Test fun flacAndOggVorbisLyrics() {
        assertEquals(lrc, EmbeddedLyrics.parse(flac(lrc)))
        assertEquals(plain, EmbeddedLyrics.parse(flac(plain, "UNSYNCEDLYRICS")))
        assertEquals(lrc, EmbeddedLyrics.parse(ogg(lrc)))
    }

    @Test fun m4aLyricsWithMoovAfterMdat() {
        val file = m4a(lrc, mdatBytes = 3_000_000)
        assertEquals(lrc, EmbeddedLyrics.parse(file))
        // Range fetch: head + tail/moov only, never the whole 600KB+ file.
        val ranges = mutableListOf<Pair<Long, Long>>()
        val fetched = EmbeddedLyrics.fetch { start, end ->
            ranges += start to end
            val from = start.toInt().coerceIn(0, file.size)
            val to = (end + 1).toInt().coerceIn(from, file.size)
            EmbeddedRangeChunk(file.copyOfRange(from, to), file.size.toLong())
        }
        assertEquals(lrc, fetched)
        val totalFetched = ranges.sumOf { it.second - it.first + 1 }
        assertTrue("fetched=$totalFetched file=${file.size}", totalFetched < file.size)
        println("M4A range fetch: ranges=$ranges fetched=$totalFetched file=${file.size}")
    }

    @Test fun noLyricsReturnsNull() {
        assertNull(EmbeddedLyrics.parse(ByteArray(1024)))
        assertNull(EmbeddedLyrics.parse(flac("")))
    }

    @Test fun webDavEmbeddedViaRangeWithAuth() {
        val file = mp3Uslt(lrc) + ByteArray(2_000_000)
        val served = AtomicLong(0)
        val server = rangeServer(file, served) { exchange ->
            val expected = "Basic " + Base64.getEncoder()
                .encodeToString("user:pass".toByteArray())
            if (exchange.requestHeaders.getFirst("Authorization") != expected) {
                exchange.responseHeaders.add("WWW-Authenticate", "Basic realm=\"dav\"")
                exchange.sendResponseHeaders(401, -1)
                true
            } else false
        }
        try {
            val session = WebDavSession(
                "src", "http://127.0.0.1:${server.address.port}/dav/", "user", "pass",
                OkHttpClient(),
            )
            assertEquals(lrc, session.embeddedLyrics("music/song.mp3"))
            assertTrue("served=${served.get()}", served.get() in 1 until file.size.toLong())
            println("WebDAV embedded: served=${served.get()} file=${file.size}")
        } finally {
            server.stop(0)
        }
    }

    @Test fun embyEmbeddedViaRangeWithAuth() {
        val file = flac(lrc) + ByteArray(2_000_000)
        val served = AtomicLong(0)
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { exchange ->
            val path = exchange.requestURI.path
            when {
                path.endsWith("Users/AuthenticateByName") -> {
                    val body = """{"AccessToken":"tok","User":{"Id":"u1"}}"""
                        .toByteArray()
                    exchange.responseHeaders.add("Content-Type", "application/json")
                    exchange.sendResponseHeaders(200, body.size.toLong())
                    exchange.responseBody.use { it.write(body) }
                }
                path.contains("/Audio/") -> {
                    assertTrue(
                        exchange.requestHeaders.getFirst("X-Emby-Token") == "tok" ||
                            exchange.requestURI.rawQuery.orEmpty().contains("api_key=tok"),
                    )
                    serveRange(exchange, file, served)
                }
                else -> exchange.sendResponseHeaders(404, -1)
            }
        }
        server.start()
        try {
            val session = EmbySession(
                OkHttpClient(), "http://127.0.0.1:${server.address.port}", "src",
                MusicSourceCredentials("user", "pass"), "device-1",
            )
            session.login()
            assertEquals(lrc, session.embeddedLyrics("item42"))
            assertTrue("served=${served.get()}", served.get() in 1 until file.size.toLong())
            println("Emby embedded: served=${served.get()} file=${file.size}")
        } finally {
            server.stop(0)
        }
    }

    private fun rangeServer(
        file: ByteArray,
        served: AtomicLong,
        reject: (com.sun.net.httpserver.HttpExchange) -> Boolean,
    ): HttpServer {
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { exchange ->
            if (!reject(exchange)) serveRange(exchange, file, served)
        }
        server.start()
        return server
    }

    private fun serveRange(
        exchange: com.sun.net.httpserver.HttpExchange,
        file: ByteArray,
        served: AtomicLong,
    ) {
        val range = exchange.requestHeaders.getFirst("Range")
        val match = range?.let { Regex("bytes=(\\d+)-(\\d+)").find(it) }
        if (match == null) {
            exchange.sendResponseHeaders(200, file.size.toLong())
            exchange.responseBody.use { it.write(file) }
            served.addAndGet(file.size.toLong())
            return
        }
        val start = match.groupValues[1].toInt().coerceIn(0, file.size)
        val end = match.groupValues[2].toInt().coerceIn(start - 1, file.size - 1)
        val length = maxOf(0, end - start + 1)
        exchange.responseHeaders.add("Content-Range", "bytes $start-$end/${file.size}")
        exchange.sendResponseHeaders(206, length.toLong())
        exchange.responseBody.use { it.write(file, start, length) }
        served.addAndGet(length.toLong())
    }

    // ---- sample file builders ----
    private fun be32(value: Int): ByteArray = byteArrayOf(
        (value ushr 24).toByte(), (value ushr 16).toByte(),
        (value ushr 8).toByte(), value.toByte(),
    )

    private fun le32(value: Int): ByteArray = byteArrayOf(
        value.toByte(), (value ushr 8).toByte(),
        (value ushr 16).toByte(), (value ushr 24).toByte(),
    )

    private fun synchsafe(value: Int): ByteArray = byteArrayOf(
        ((value ushr 21) and 0x7F).toByte(), ((value ushr 14) and 0x7F).toByte(),
        ((value ushr 7) and 0x7F).toByte(), (value and 0x7F).toByte(),
    )

    private fun id3Frame(id: String, body: ByteArray): ByteArray =
        id.toByteArray() + be32(body.size) + byteArrayOf(0, 0) + body

    private fun id3(frames: ByteArray): ByteArray =
        "ID3".toByteArray() + byteArrayOf(3, 0, 0) + synchsafe(frames.size) + frames +
            ByteArray(4096)

    private fun mp3Uslt(text: String): ByteArray {
        val body = byteArrayOf(3) + "eng".toByteArray() + byteArrayOf(0) +
            text.toByteArray(Charsets.UTF_8)
        return id3(id3Frame("USLT", body))
    }

    private fun mp3Sylt(): ByteArray {
        val out = ByteArrayOutputStream()
        out.write(3)
        out.write("eng".toByteArray())
        out.write(2) // milliseconds
        out.write(1) // lyrics
        out.write(0) // empty descriptor
        out.write("first line".toByteArray()); out.write(0); out.write(be32(1000))
        out.write("second line".toByteArray()); out.write(0); out.write(be32(5500))
        return id3(id3Frame("SYLT", out.toByteArray()))
    }

    private fun vorbisComment(key: String, text: String): ByteArray {
        val entry = "$key=$text".toByteArray(Charsets.UTF_8)
        return le32(4) + "test".toByteArray() + le32(1) + le32(entry.size) + entry
    }

    private fun flac(text: String, key: String = "LYRICS"): ByteArray {
        val comment = vorbisComment(key, text)
        val header = byteArrayOf(
            0x84.toByte(),
            (comment.size ushr 16).toByte(), (comment.size ushr 8).toByte(),
            comment.size.toByte(),
        )
        return "fLaC".toByteArray() + header + comment + ByteArray(4096)
    }

    private fun ogg(text: String): ByteArray {
        val packet = byteArrayOf(3) + "vorbis".toByteArray() + vorbisComment("LYRICS", text)
        val segments = mutableListOf<Int>()
        var remaining = packet.size
        while (remaining >= 255) { segments += 255; remaining -= 255 }
        segments += remaining
        val out = ByteArrayOutputStream()
        out.write("OggS".toByteArray())
        out.write(0); out.write(2)
        out.write(ByteArray(8)); out.write(ByteArray(4)); out.write(ByteArray(4))
        out.write(ByteArray(4)) // checksum (parser ignores)
        out.write(segments.size)
        segments.forEach { out.write(it) }
        out.write(packet)
        return out.toByteArray() + ByteArray(4096)
    }

    private fun box(type: String, content: ByteArray): ByteArray =
        be32(content.size + 8) + type.toByteArray(Charsets.ISO_8859_1) + content

    private fun m4a(text: String, mdatBytes: Int): ByteArray {
        val data = box(
            "data",
            be32(1) + be32(0) + text.toByteArray(Charsets.UTF_8),
        )
        val lyr = box("\u00A9lyr", data)
        val ilst = box("ilst", lyr)
        val meta = box("meta", ByteArray(4) + ilst)
        val moov = box("moov", box("udta", meta))
        val ftyp = box("ftyp", "M4A ".toByteArray() + be32(0) + "M4A mp42".toByteArray())
        val mdat = box("mdat", ByteArray(mdatBytes))
        return ftyp + mdat + moov
    }
}
