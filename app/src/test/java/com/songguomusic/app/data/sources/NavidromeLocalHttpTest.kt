package com.songguomusic.app.data.sources

import java.net.InetAddress
import java.net.ServerSocket
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.CountDownLatch
import kotlin.concurrent.thread
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.*
import org.junit.Test

/** Production async HTTP transport against loopback sockets; all accounts are fixtures. */
class NavidromeLocalHttpTest {
    @Test fun standardSubsonicPingArtistsAndSongDoNotNeedExtensionDiscovery() = runBlocking {
        LocalSubsonicServer { endpoint -> when (endpoint) {
            "ping.view" -> 200 to """{"subsonic-response":{"status":"ok"}}"""
            "getArtists.view" -> 200 to """{"subsonic-response":{"status":"ok","artists":{"index":[{"artist":[{"id":"artist-42","name":"ID3 artist"}]}]}}}"""
            "getSong.view" -> 200 to """{"subsonic-response":{"status":"ok","song":{"id":"song-42","sampleRate":48000,"samplingRate":44100}}}"""
            else -> 404 to "unsupported endpoint"
        } }.use { server ->
            val protocol = NavidromeProtocol()
            val credentials = MusicSourceCredentials("fixture-user", "fixture-password")
            protocol.checkConnection(server.address, credentials.username, credentials.password)
            val artists = navidromeArtistRecords { endpoint, params ->
                protocol.request(server.address, credentials, endpoint, params)
            }
            assertEquals("artist-42", artists.single().getValue("id").jsonPrimitive.content)
            val song = protocol.request(server.address, credentials, "getSong", mapOf("id" to "song-42"))
                .getValue("song").jsonObject
            assertEquals("48000", navidromeAudioFields(song)["audioSampleRate"])
            assertEquals(listOf("ping.view", "getArtists.view", "getSong.view"), server.endpoints.toList())
        }
    }

    @Test fun actualHttpAndSubsonicFailuresNeverBecomeSuccessfulConnections() = runBlocking {
        for ((status, body) in listOf(
            401 to """{"subsonic-response":{"status":"ok"}}""",
            200 to "<html>reverse proxy login</html>",
            200 to """{"subsonic-response":{"status":"failed","error":{"code":40}}}""",
        )) {
            LocalSubsonicServer { status to body }.use { server ->
                val error = runCatching { NavidromeProtocol().checkConnection(server.address, "fixture-user", "fixture-password") }
                    .exceptionOrNull()
                assertTrue("HTTP $status must fail", error is SourceConnectionException)
                assertFalse(error!!.message.orEmpty().contains("fixture-password"))
                assertEquals(listOf("ping.view"), server.endpoints.toList())
            }
        }
    }

    @Test fun cancellingActualPendingHttpRemainsCoroutineCancellation() = runBlocking {
        val reply = CountDownLatch(1)
        LocalSubsonicServer {
            reply.await()
            200 to """{"subsonic-response":{"status":"ok"}}"""
        }.use { server ->
            try {
                val connection = async { NavidromeProtocol().checkConnection(server.address, "fixture-user", "fixture-password") }
                withTimeout(5_000) { server.requestReceived.await() }
                connection.cancel()
                assertTrue(runCatching { connection.await() }.exceptionOrNull() is CancellationException)
                val cancelled = CancellationException("optional-cover-cancelled")
                assertSame(cancelled, runCatching { optionalPlaylistCover { throw cancelled } }.exceptionOrNull())
                assertEquals("", optionalPlaylistCover { throw SourceConnectionException("fixture server unavailable") })
            } finally {
                reply.countDown()
            }
        }
    }

    private class LocalSubsonicServer(private val respond: (String) -> Pair<Int, String>) : AutoCloseable {
        private val socket = ServerSocket(0, 8, InetAddress.getByName("127.0.0.1"))
        val address = "http://127.0.0.1:${socket.localPort}"
        val endpoints = ConcurrentLinkedQueue<String>()
        val requestReceived = CompletableDeferred<Unit>()
        @Volatile private var closed = false
        private val worker = thread(name = "subsonic-http-fixture", isDaemon = true) {
            try {
                while (!closed) socket.accept().use { client ->
                    client.soTimeout = 5_000
                    val input = client.getInputStream().bufferedReader(Charsets.US_ASCII)
                    val request = input.readLine() ?: return@use
                    while (!input.readLine().isNullOrEmpty()) { /* Consume HTTP headers. */ }
                    val endpoint = request.substringAfter(' ').substringBefore(' ')
                        .substringBefore('?').substringAfterLast('/')
                    endpoints += endpoint
                    requestReceived.complete(Unit)
                    val (status, body) = respond(endpoint)
                    val bytes = body.toByteArray(Charsets.UTF_8)
                    val output = client.getOutputStream()
                    output.write("HTTP/1.1 $status Fixture\r\nContent-Type: application/json\r\nContent-Length: ${bytes.size}\r\nConnection: close\r\n\r\n"
                        .toByteArray(Charsets.US_ASCII))
                    output.write(bytes)
                    output.flush()
                }
            } catch (error: Exception) {
                if (!closed) requestReceived.completeExceptionally(error)
            }
        }

        override fun close() {
            closed = true
            socket.close()
            worker.join(5_000)
            check(!worker.isAlive) { "Loopback server failed to close" }
        }
    }
}
