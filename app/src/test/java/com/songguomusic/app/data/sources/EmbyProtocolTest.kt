package com.songguomusic.app.data.sources

import java.util.UUID
import com.songguomusic.app.player.EmbyEvent
import com.songguomusic.app.player.EmbyPlayback
import com.songguomusic.app.player.EmbyTrack
import com.songguomusic.app.player.ShuffleQueueNavigator
import com.songguomusic.app.data.model.MusicSource
import com.songguomusic.app.data.model.Song
import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import okhttp3.OkHttpClient
import okhttp3.Request
import kotlinx.serialization.json.*
import org.junit.Assert.*
import org.junit.Test

class EmbyProtocolTest {
    @Test fun stableInstallationIdentity() {
        val device = stableDeviceId(null)
        assertEquals(device, stableDeviceId(device))
        assertNotEquals(device, stableDeviceId(null))
    }

    @Test fun refreshIsBoundedAndMediaFallbackUsesAuthenticatedProxy() {
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        val root = "http://127.0.0.1:${server.address.port}/proxy"
        val device = stableDeviceId(null)
        val owner = UUID.randomUUID().toString()
        val calls = java.util.concurrent.CopyOnWriteArrayList<String>()
        var access = ""
        server.createContext("/proxy/") { exchange ->
            val path = exchange.requestURI.path.removePrefix("/proxy/")
            calls.add(path)
            val query = exchange.requestURI.query.orEmpty().split('&')
            var contents = "{}"
            val code = when {
                exchange.requestHeaders.getFirst("X-Emby-Authorization")?.contains("DeviceId=\"$device\"") != true -> 400
                path == "Users/AuthenticateByName" -> {
                    access = UUID.randomUUID().toString()
                    contents = buildJsonObject { put("UserId", "9"); put("AccessToken", access) }.toString()
                    200
                }
                exchange.requestHeaders.getFirst("X-Emby-Token") != access -> 403
                path == "deny" || (path in setOf("retry", "Audio/42/universal") && calls.count { it == path } == 1) -> 401
                path == "Items/42/Images/Primary" -> 500
                path == "Audio/42/universal" -> if (query.containsAll(listOf("UserId=9", "DeviceId=$device", "api_key=$access",
                    "Container=aac", "TranscodingProtocol=http", "TranscodingContainer=mp3", "MaxStreamingBitrate=192000", "AudioCodec=mp3"))) 200 else 400
                path in setOf("retry", "Items/12/Images/Primary") -> 200
                else -> 404
            }
            val bytes = contents.toByteArray()
            exchange.sendResponseHeaders(code, bytes.size.toLong())
            exchange.responseBody.use { it.write(bytes) }
        }
        server.start()
        try {
            val session = EmbySession(OkHttpClient(), root, owner, MusicSourceCredentials("test", UUID.randomUUID().toString()), device)
            session.login()
            EmbyMedia.sessions[owner] = session
            session.api("retry")
            assertThrows(SourceConnectionException::class.java) { session.api("deny") }
            assertEquals(2, calls.count { it == "deny" })
            val client = OkHttpClient.Builder().addInterceptor(EmbyMedia).build()
            fun fetch(url: String) {
                client.newCall(Request.Builder().url(url).build()).execute().use {
                    assertEquals(200, it.code)
                    assertEquals(url, it.request.url.toString())
                    assertFalse(url.contains(access))
                }
            }
            fetch(embyMediaUrl(root, owner, "42", false, "12"))
            assertEquals(listOf("Items/42/Images/Primary", "Items/12/Images/Primary"), calls.takeLast(2))
            fetch(embyMediaUrl(root, owner, "42", true, transcode = true))
            assertEquals(4, calls.count { it == "Users/AuthenticateByName" })
        } finally {
            EmbyMedia.sessions.remove(owner)
            server.stop(0)
        }
    }

    @Test fun reportsPauseResumeAndSwitchInOrder() {
        val events = mutableListOf<EmbyEvent>()
        val playback = EmbyPlayback { events.add(it) }
        val first = EmbyTrack("one", "42")
        val other = EmbyTrack("two", "42")
        playback.update(first, false, 0)
        playback.update(first, true, 0)
        playback.update(first, true, 500)
        playback.update(first, true, 10000, tick = true)
        playback.update(first, false, 11000)
        assertFalse(playback.running)
        playback.update(first, false, 11000, tick = true)
        playback.update(first, true, 11000)
        playback.update(other, true, 0)
        playback.update(null, false, 0)
        assertEquals(listOf("", "/Progress", "/Progress", "/Progress", "/Stopped", "", "/Stopped"), events.map { it.path })
        assertEquals(EmbyEvent(first, "/Stopped", 11000, true), events[4])
        assertEquals(other, events[5].track)
        assertTrue(events[2].paused)
    }

    @Test fun equalSizeSourceSwitchDropsShuffleHistory() {
        val navigator = ShuffleQueueNavigator(kotlin.random.Random(42))
        navigator.reset(4, 0)
        val last = navigator.next(4, 0)
        assertNotEquals(0, last)
        navigator.reset(4, last)
        assertEquals(last, navigator.previous(4, last))
        var index = last
        val visited = mutableSetOf(index)
        repeat(3) {
            index = navigator.next(4, index)
            assertTrue(visited.add(index))
        }
    }

    @Test fun sameRemoteIdDoesNotMergeQueueAndArchiveIdentities() {
        val first = Song(1, "title", "artist", "album", 2, 1000, null, 0, 0, MusicSource.NAVIDROME, "42", dataSourceId = "server1")
        val other = first.copy(dataSourceId = "server2")
        assertNotEquals(first.stableKey, other.stableKey)
        assertNotEquals(first.sourceIdentity, other.sourceIdentity)
    }

    @Test fun authenticateAndOpenRangeOnLoopback() {
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        val access = UUID.randomUUID().toString()
        val owner = UUID.randomUUID().toString()
        val root = "http://127.0.0.1:${server.address.port}/proxy"
        server.createContext("/proxy/Users/AuthenticateByName") { exchange ->
            val valid = exchange.requestMethod == "POST" && exchange.requestHeaders.getFirst("X-Emby-Authorization")?.startsWith("MediaBrowser ") == true
            val response = buildJsonObject { put("UserId", "9"); put("AccessToken", access) }.toString().toByteArray()
            exchange.sendResponseHeaders(if (valid) 200 else 401, response.size.toLong())
            exchange.responseBody.use { it.write(response) }
        }
        server.createContext("/proxy/Audio/42/stream") { exchange ->
            val valid = exchange.requestHeaders.getFirst("X-Emby-Token") == access &&
                exchange.requestHeaders.getFirst("Range") == "bytes=1-2" && exchange.requestURI.query == "Static=true"
            exchange.sendResponseHeaders(if (valid) 206 else 403, 2)
            exchange.responseBody.use { it.write(byteArrayOf(1, 2)) }
        }
        server.start()
        try {
            val session = EmbySession(OkHttpClient(), root, owner, MusicSourceCredentials("test", UUID.randomUUID().toString()), stableDeviceId(null))
            session.login()
            EmbyMedia.sessions[owner] = session
            val request = Request.Builder().url(embyMediaUrl(root, owner, "42", true)).header("Range", "bytes=1-2").build()
            OkHttpClient.Builder().addInterceptor(EmbyMedia).build().newCall(request).execute().use { response ->
                assertEquals(206, response.code)
                assertArrayEquals(byteArrayOf(1, 2), response.body.bytes())
            }
        } finally {
            EmbyMedia.sessions.remove(owner)
            server.stop(0)
        }
    }

    @Test fun proxyPrefixSurvives() {
        assertEquals("https://host.invalid/a%20b/emby", embyBase(" https://host.invalid/a%20b/emby/// "))
        assertEquals("http://host.invalid:8096", embyBase("http://host.invalid:8096/"))
    }

    @Test fun unsafeAddressesAndPathsFailClosed() {
        for (address in listOf("file:///music", "http://user@host.invalid", "https://host.invalid/?q=x", "https://host.invalid/#x")) {
            assertThrows(SourceConnectionException::class.java) { embyBase(address) }
        }
        assertThrows(SourceConnectionException::class.java) { embyId("../other") }
    }

    @Test fun requiresBothIdentityAndAccess() {
        val value = UUID.randomUUID().toString()
        val response = buildJsonObject {
            putJsonObject("User") { put("Id", "42") }; put("AccessToken", value)
        }
        val auth = embyAuth(response)
        assertEquals("42", auth.user)
        assertTrue(auth.access == value)
        assertFalse(auth.toString().contains(value))
        for (key in response.keys) {
            assertThrows(SourceConnectionException::class.java) { embyAuth(JsonObject(response - key)) }
        }
    }

    @Test fun mapsAlbumArtistDurationAndFavorite() {
        val record = embyRecord(Json.parseToJsonElement("""{"Name":"Rain","Id":"42","RunTimeTicks":12500000,
            "ArtistItems":[{"Name":"Water","Id":"9"}],"AlbumId":"12","UserData":{"IsFavorite":true}}""").jsonObject)
        assertEquals("Rain", record.field("title"))
        assertEquals("Water", record.field("artist"))
        assertEquals("9", record.field("artistId"))
        assertEquals("12", record.field("coverArt"))
        assertEquals("1.25", record.field("duration"))
        assertEquals("true", record.field("starred"))
        assertThrows(SourceConnectionException::class.java) { embyRecord(JsonObject(emptyMap())) }
    }

    @Test fun staticStreamAndImageAreScoped() {
        val root = "https://host.invalid/music"
        assertEquals("$root/Audio/42/stream?Static=true&moliEmby=scope", embyMediaUrl(root, "scope", "42", true))
        assertEquals("$root/Items/42/Images/Primary?MaxWidth=600&moliEmby=scope", embyMediaUrl(root, "scope", "42", false))
    }

    @Test fun lyricsNormalizeTicksAndHandleAbsence() {
        val lyrics = Json.parseToJsonElement("""{"Lyrics":[{"Text":"Hello","Start":615000000}]}""").jsonObject
        assertEquals("[01:01.50]Hello", embyLyrics(lyrics))
        assertNull(embyLyrics(JsonObject(emptyMap())))
    }
}
