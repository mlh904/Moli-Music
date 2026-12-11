package com.songguomusic.app.data.sources

import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

/** Fake credentials and deterministic HTTP responses; no socket or user server is accessed. */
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

    @Test fun protocolEnqueuesGetWithFreshSalt() = runBlocking {
        val requests = mutableListOf<Request>()
        val protocol = respondingProtocol(200, """{"subsonic-response":{"status":"ok"}}""", requests)
        repeat(2) {
            protocol.checkConnection("https://example.invalid/rest/", "test-user", "test-password")
        }
        assertEquals(2, requests.size)
        for (request in requests) {
            assertEquals("GET", request.method)
            assertEquals("/rest/ping.view", request.url.encodedPath)
            assertEquals("no-store", request.header("Cache-Control"))
            assertEquals("MoliMusic", request.url.queryParameter("c"))
            assertFalse(request.url.toString().contains("test-password"))
            assertNull(request.url.queryParameter("p"))
            val salt = requireNotNull(request.url.queryParameter("s"))
            assertTrue(salt.length >= 6)
            assertTrue(salt.matches(Regex("[a-f0-9]+")))
            assertEquals(subsonicPingUrl("https://example.invalid", "test-user", "test-password", salt), request.url)
        }
        assertNotEquals(requests[0].url.queryParameter("s"), requests[1].url.queryParameter("s"))
    }

    @Test fun httpErrorIsReportedEvenIfBodySaysOk() = runBlocking {
        val protocol = respondingProtocol(401, """{"subsonic-response":{"status":"ok"}}""")
        try {
            protocol.checkConnection("https://example.invalid", "test-user", "test-password")
            fail("Expected HTTP error")
        } catch (e: SourceConnectionException) {
            assertTrue(e.reason.contains("HTTP 401"))
            assertTrue(e.reason.contains("鉴权失败"))
        }
    }

    // Intercept only the wire transport. The real OkHttp async call, protocol URL creation,
    // status/body validation and dispatcher handoff still execute as in production.
    private fun respondingProtocol(status: Int, body: String, requests: MutableList<Request> = mutableListOf()): NavidromeProtocol =
        NavidromeProtocol(OkHttpClient.Builder().addInterceptor { chain ->
            requests += chain.request()
            Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1)
                .code(status).message("Test").body(body.toResponseBody()).build()
        }.build())
}
