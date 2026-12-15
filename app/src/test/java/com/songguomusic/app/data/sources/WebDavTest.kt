package com.songguomusic.app.data.sources

import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test

class WebDavTest {
    @Test fun normalizeKeepsPathPrefixAndStripsCredentials() {
        assertEquals("https://example.com:8443/dav/music/", normalizeWebDavAddress("https://user:secret@example.com:8443/dav/music"))
        assertEquals("http://192.168.1.2:8080/", normalizeWebDavAddress("192.168.1.2:8080"))
        assertEquals("http://host/dav/", normalizeWebDavAddress("http://host/dav/?x=1#frag"))
    }

    @Test fun parsesPropfindWithNamespacesAndEncodedNames() {
        val xml = """<?xml version="1.0"?><d:multistatus xmlns:d="DAV:">
            <d:response><d:href>/dav/music/</d:href><d:propstat><d:prop><d:resourcetype><d:collection/></d:resourcetype></d:prop><d:status>HTTP/1.1 200 OK</d:status></d:propstat></d:response>
            <d:response><d:href>/dav/music/%E4%B8%AD%E6%96%87%20%E6%AD%8C/</d:href><d:propstat><d:prop><d:displayname>中文 歌</d:displayname><d:resourcetype><d:collection/></d:resourcetype></d:prop><d:status>HTTP/1.1 200 OK</d:status></d:propstat></d:response>
            <d:response><d:href>/dav/music/01%20Song%20One.flac</d:href><d:propstat><d:prop><d:resourcetype/><d:getcontentlength>12345</d:getcontentlength><d:getcontenttype>audio/flac</d:getcontenttype><d:getlastmodified>Wed, 16 Dec 2026 03:00:00 GMT</d:getlastmodified></d:prop><d:status>HTTP/1.1 200 OK</d:status></d:propstat></d:response>
            </d:multistatus>"""
        val entries = WebDavSession.parsePropfind(xml, "http://host/dav/music/".toHttpUrl())
        assertEquals(3, entries.size)
        assertTrue(entries[1].isDirectory)
        assertEquals("中文 歌", entries[1].name)
        assertTrue(entries[2].isAudio)
        assertEquals(12345L, entries[2].sizeBytes)
        assertNotNull(entries[2].modifiedMs)
    }

    @Test fun digestMatchesRfcExample() {
        val auth = WebDavAuth("Mufasa", "Circle Of Life")
        val request = Request.Builder().url("http://host/dir/index.html").build()
        val header = auth.digestAuthorization(
            request,
            "Digest realm=\"testrealm@host.com\", qop=\"auth,auth-int\", nonce=\"dcd98b7102dd2f0e8b11d0f600bfb0c093\", opaque=\"5ccc069c403ebaf9f0171e9517f40e41\"",
            cnonceOverride = "0a4f113b", ncOverride = 1,
        )
        assertTrue(header!!.contains("response=\"6629fae49393a05397450978507c4ef1\""))
        assertTrue(header.contains("nc=00000001"))
    }

    @Test fun basicChallengeAndCoverLyricMatching() {
        val auth = WebDavAuth("user", "pass")
        val request = Request.Builder().url("http://host/dav/").build()
        assertEquals("Basic dXNlcjpwYXNz", auth.authorization(request, listOf("Basic realm=\"dav\"")))
        fun entry(name: String) = WebDavEntry("http://host/dav/$name".toHttpUrl(), name, false)
        val entries = listOf(entry("song.mp3"), entry("Song.LRC"), entry("folder.jpg"), entry("cover.png"), entry("notes.txt"))
        assertEquals("cover.png", WebDavFiles.coverIn(entries)?.name)
        assertEquals("Song.LRC", WebDavFiles.lyricFor(entries, entries[0])?.name)
        assertTrue(WebDavFiles.naturalCompare("2 song", "10 song") < 0)
        val id = WebDavIds.encode("wd:", "中文/01 Song.flac")
        assertEquals("中文/01 Song.flac", WebDavIds.decode(id, "wd:"))
    }

    /** Live check against a local WebDAV server; enabled only when env vars are present. */
    @Test fun liveLocalServerBrowseSearchLyricsAndRange() {
        val url = System.getenv("WEBDAV_TEST_URL")
        assumeTrue("WEBDAV_TEST_URL not set", !url.isNullOrBlank())
        val session = WebDavSession("live", url!!, System.getenv("WEBDAV_TEST_USER").orEmpty(), System.getenv("WEBDAV_TEST_PASS").orEmpty(), OkHttpClient())
        val root = session.list("")
        println("WEBDAV_LIVE root entries=" + root.joinToString(",") { it.name + if (it.isDirectory) "/" else "" })
        assertTrue(root.isNotEmpty())
        val tree = session.tree()
        println("WEBDAV_LIVE folders=${tree.folders.size} songs=${tree.songs.size}")
        assertTrue(tree.songs.isNotEmpty())
        val first = tree.songs.first()
        val query = first.entry.name.substringBeforeLast('.').take(4)
        assertTrue(session.search(query, 10).isNotEmpty())
        val relative = session.relativePath(first.entry.url)
        val rangeRequest = Request.Builder().url(first.entry.url).header("Range", "bytes=0-99").build()
        session.execute(rangeRequest).use { response ->
            println("WEBDAV_LIVE range code=${response.code} contentRange=${response.header("Content-Range")}")
            assertEquals(206, response.code)
            assertTrue(response.header("Content-Range")!!.startsWith("bytes 0-99/"))
            assertEquals(100, response.body!!.bytes().size)
        }
        val lyricSong = tree.songs.firstOrNull { session.lyrics(session.relativePath(it.entry.url)) != null }
        println("WEBDAV_LIVE lyric found=${lyricSong != null} cover=${tree.songs.any { it.cover != null }}")
        assertNotNull(lyricSong)
        assertTrue(tree.songs.any { it.cover != null })
        println("WEBDAV_LIVE first=$relative")
    }
}
