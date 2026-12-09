package com.songguomusic.app.data.sources

import java.net.ServerSocket
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

/** Fake credentials and loopback responses only; no user server or account is accessed. */
class NavidromeProtocolTest {
    @Test fun normalizesWhitespaceAndRestSuffix() {
        assertEquals("https://example.invalid", normalizeSubsonicAddress(" https://example.invalid/rest/// "))
        assertEquals("https://example.invalid/music", normalizeSubsonicAddress("https://example.invalid/music/rest/"))
        assertEquals("https://example.invalid/music", normalizeSubsonicAddress("https://example.invalid/music/"))
    }

    @Test fun preservesReverseProxyPathEncoding() {
        assertEquals("https://example.invalid/music%20server", normalizeSubsonicAddress("https://example.invalid/music%20server/rest"))
    }

    @Test fun rejectsInvalidOrCredentialBearingAddresses() {
        listOf("", "example.invalid", "ftp://example.invalid", "https://user:pass@example.invalid",
            "https://example.invalid?token=test", "https://example.invalid/#fragment").forEach { address ->
            assertThrows(SourceConnectionException::class.java) { normalizeSubsonicAddress(address) }
        }
    }

    @Test fun pingUsesTokenAndCorrectEndpoint() {
        val url = subsonicPingUrl("https://example.invalid/music/rest/", "test-user", "test-password", "fixed-salt")
        assertEquals("/music/rest/ping.view", url.encodedPath)
        assertEquals("8388750216438f776d5134bd27c4ad67", url.queryParameter("t"))
        assertEquals("test-user", url.queryParameter("u"))
        assertEquals("fixed-salt", url.queryParameter("s"))
        assertEquals("1.16.1", url.queryParameter("v"))
        assertEquals("MoliMusic", url.queryParameter("c"))
        assertEquals("json", url.queryParameter("f"))
        assertNull(url.queryParameter("p"))
        assertFalse(url.toString().contains("test-password"))
    }

    @Test fun acceptsOnlyExplicitSubsonicOk() {
        validateSubsonicPing("""{"subsonic-response":{"status":"ok","version":"1.16.1"}}""")
        listOf("<html>login</html>", "{}", "[]", """{"status":"ok"}""",
            """{"subsonic-response":{}}""", """{"subsonic-response":{"status":"unknown"}}""").forEach {
            assertThrows(SourceConnectionException::class.java) { validateSubsonicPing(it) }
        }
    }

    @Test fun authenticationErrorNeverEchoesServerMessage() {
        val error = assertThrows(SourceConnectionException::class.java) {
            validateSubsonicPing("""{"subsonic-response":{"status":"failed","error":{"code":40,"message":"test-password"}}}""")
        }
        assertTrue(error.reason.contains("鉴权失败"))
        assertFalse(error.reason.contains("test-password"))
    }

    @Test fun preservesOtherSubsonicErrorCodes() {
        val error = assertThrows(SourceConnectionException::class.java) {
            validateSubsonicPing("""{"subsonic-response":{"status":"failed","error":{"code":70}}}""")
        }
        assertTrue(error.reason.contains("70"))
    }

    @Test fun protocolPerformsRealGetWithFreshSalt() = runBlocking {
        withServer(200, """{"subsonic-response":{"status":"ok"}}""") { address, request ->
            NavidromeProtocol().checkConnection("$address/rest/", "test-user", "test-password")
            val line = request()
            assertTrue(line.startsWith("GET /rest/ping.view?"))
            assertTrue(line.contains("c=MoliMusic"))
            assertFalse(line.contains("test-password"))
            assertFalse(line.contains("&p="))
            val salt = line.substringAfter("&s=").substringBefore('&')
            assertTrue(salt.length >= 6)
            assertTrue(salt.matches(Regex("[a-f0-9]+")))
        }
    }

    @Test fun httpErrorIsReportedEvenIfBodySaysOk() = runBlocking {
        withServer(401, """{"subsonic-response":{"status":"ok"}}""") { address, _ ->
            try {
                NavidromeProtocol().checkConnection(address, "test-user", "test-password")
                fail("Expected HTTP error")
            } catch (e: SourceConnectionException) {
                assertTrue(e.reason.contains("HTTP 401"))
                assertTrue(e.reason.contains("鉴权失败"))
            }
        }
    }

    private suspend fun withServer(
        status: Int, body: String,
        check: suspend (String, () -> String) -> Unit,
    ) {
        ServerSocket(0, 1, java.net.InetAddress.getByName("127.0.0.1")).use { server ->
            server.soTimeout = 5_000
            val executor = Executors.newSingleThreadExecutor()
            try {
                val received = executor.submit<String> {
                    server.accept().use { socket ->
                        socket.soTimeout = 5_000
                        val reader = socket.getInputStream().bufferedReader()
                        val request = reader.readLine()
                        while (!reader.readLine().isNullOrEmpty()) Unit
                        val bytes = body.toByteArray(Charsets.UTF_8)
                        val headers = "HTTP/1.1 $status Test\r\nContent-Type: application/json\r\nContent-Length: ${bytes.size}\r\nConnection: close\r\n\r\n"
                        socket.getOutputStream().apply { write(headers.toByteArray()); write(bytes); flush() }
                        request
                    }
                }
                check("http://127.0.0.1:${server.localPort}") { received.get(5, TimeUnit.SECONDS) }
            } finally { executor.shutdownNow() }
        }
    }
}
