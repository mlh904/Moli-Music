package com.songguomusic.app.data.sources

import android.media.MediaMetadataRetriever
import java.io.ByteArrayInputStream
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Base64
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import javax.xml.parsers.DocumentBuilderFactory
import okhttp3.Credentials
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.w3c.dom.Element
import org.w3c.dom.Node

internal data class WebDavEntry(
    val url: HttpUrl,
    val name: String,
    val isDirectory: Boolean,
    val sizeBytes: Long? = null,
    val modifiedMs: Long? = null,
    val contentType: String? = null,
) {
    val extension: String get() = name.substringAfterLast('.', "").lowercase(Locale.ROOT)
    val isAudio: Boolean get() = !isDirectory && (extension in WebDavFiles.audioExtensions || contentType?.startsWith("audio/") == true)
}

internal object WebDavFiles {
    val audioExtensions = setOf("mp3", "flac", "m4a", "aac", "ogg", "oga", "opus", "wav", "wma", "ape", "alac", "aif", "aiff", "mka")
    private val coverBaseNames = listOf("cover", "folder", "front", "album", "albumart", "artwork")
    private val imageExtensions = setOf("jpg", "jpeg", "png", "webp")

    fun coverIn(entries: List<WebDavEntry>): WebDavEntry? {
        val images = entries.filter { !it.isDirectory && it.extension in imageExtensions }
        for (base in coverBaseNames) {
            images.firstOrNull { it.name.substringBeforeLast('.').equals(base, ignoreCase = true) }?.let { return it }
        }
        return images.firstOrNull { image ->
            val stem = image.name.substringBeforeLast('.').lowercase(Locale.ROOT)
            coverBaseNames.any { stem.startsWith(it) }
        }
    }

    fun lyricFor(entries: List<WebDavEntry>, audio: WebDavEntry): WebDavEntry? {
        val stem = audio.name.substringBeforeLast('.')
        return entries.firstOrNull {
            !it.isDirectory && it.extension == "lrc" && it.name.substringBeforeLast('.').equals(stem, ignoreCase = true)
        }
    }

    fun naturalCompare(a: String, b: String): Int {
        var i = 0; var j = 0
        while (i < a.length && j < b.length) {
            val ca = a[i]; val cb = b[j]
            if (ca.isDigit() && cb.isDigit()) {
                var ea = i; while (ea < a.length && a[ea].isDigit()) ea++
                var eb = j; while (eb < b.length && b[eb].isDigit()) eb++
                val na = a.substring(i, ea).trimStart('0'); val nb = b.substring(j, eb).trimStart('0')
                if (na.length != nb.length) return na.length - nb.length
                val byNumber = na.compareTo(nb); if (byNumber != 0) return byNumber
                i = ea; j = eb
            } else {
                val byChar = ca.lowercaseChar().compareTo(cb.lowercaseChar())
                if (byChar != 0) return byChar
                i++; j++
            }
        }
        return (a.length - i) - (b.length - j)
    }
}

internal object WebDavIds {
    fun encode(prefix: String, relativePath: String): String =
        prefix + Base64.getUrlEncoder().withoutPadding().encodeToString(relativePath.toByteArray(Charsets.UTF_8))
    fun decode(id: String, prefix: String): String? {
        if (!id.startsWith(prefix)) return null
        val raw = id.removePrefix(prefix)
        if (raw.isEmpty()) return ""
        return runCatching { String(Base64.getUrlDecoder().decode(raw), Charsets.UTF_8) }.getOrNull()
    }
}

internal fun normalizeWebDavAddress(address: String): String {
    var value = address.trim()
    require(value.isNotEmpty()) { "服务器地址不能为空" }
    if (!value.contains("://")) value = "http://$value"
    val parsed = value.toHttpUrlOrNull() ?: throw IllegalArgumentException("服务器地址格式不正确")
    require(parsed.scheme == "http" || parsed.scheme == "https") { "服务器地址仅支持 http 或 https" }
    require(parsed.host.isNotBlank()) { "服务器地址格式不正确" }
    val path = parsed.encodedPath.ifEmpty { "/" }.let { if (it.endsWith("/")) it else "$it/" }
    return parsed.newBuilder().username("").password("").encodedPath(path).query(null).fragment(null).build().toString()
}

internal class WebDavHttpException(val code: Int, message: String) : Exception(message)

/** Answers Basic/Digest challenges. Credentials never enter URLs or logs. */
internal class WebDavAuth(private val username: String, private val password: String) {
    private val nonceCounts = ConcurrentHashMap<String, AtomicInteger>()
    private val random = SecureRandom()

    fun authorization(request: Request, challenges: List<String>): String? {
        if (username.isEmpty() && password.isEmpty()) return null
        val split = challenges.flatMap { it.split(Regex("(?i),\\s*(?=(Basic|Digest)\\s)")) }
        val digest = split.firstOrNull { it.trimStart().startsWith("Digest", ignoreCase = true) }
        if (digest != null) digestAuthorization(request, digest)?.let { return it }
        val basic = split.firstOrNull { it.trimStart().startsWith("Basic", ignoreCase = true) }
        if (basic != null) return Credentials.basic(username, password, Charsets.UTF_8)
        return null
    }

    internal fun digestAuthorization(request: Request, challenge: String, cnonceOverride: String? = null, ncOverride: Int? = null): String? {
        val params = parseChallengeParams(challenge.substringAfter(' ', ""))
        val realm = params["realm"] ?: return null
        val nonce = params["nonce"] ?: return null
        val algorithm = (params["algorithm"] ?: "MD5").uppercase(Locale.ROOT)
        val hashName = when (algorithm.removeSuffix("-SESS")) {
            "MD5" -> "MD5"
            "SHA-256" -> "SHA-256"
            "SHA-512-256" -> "SHA-512/256"
            else -> return null
        }
        val qop = params["qop"]?.split(',')?.map { it.trim() }?.firstOrNull { it == "auth" }
        if (params["qop"] != null && qop == null) return null
        val uri = request.url.encodedPath + (request.url.encodedQuery?.let { "?$it" } ?: "")
        val cnonce = cnonceOverride ?: ByteArray(8).also(random::nextBytes).joinToString("") { "%02x".format(it) }
        val nc = ncOverride ?: nonceCounts.getOrPut(nonce) { AtomicInteger(0) }.incrementAndGet()
        val ncText = "%08x".format(nc)
        fun hash(value: String): String = MessageDigest.getInstance(hashName)
            .digest(value.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
        var ha1 = hash("$username:$realm:$password")
        if (algorithm.endsWith("-SESS")) ha1 = hash("$ha1:$nonce:$cnonce")
        val ha2 = hash("${request.method}:$uri")
        val response = if (qop != null) hash("$ha1:$nonce:$ncText:$cnonce:$qop:$ha2") else hash("$ha1:$nonce:$ha2")
        fun quoted(name: String, value: String) = "$name=\"${value.replace("\\", "\\\\").replace("\"", "\\\"")}\""
        val parts = mutableListOf(quoted("username", username), quoted("realm", realm), quoted("nonce", nonce), quoted("uri", uri), quoted("response", response))
        params["opaque"]?.let { parts += quoted("opaque", it) }
        if (params["algorithm"] != null) parts += "algorithm=$algorithm"
        if (qop != null) { parts += "qop=$qop"; parts += "nc=$ncText"; parts += quoted("cnonce", cnonce) }
        return "Digest " + parts.joinToString(", ")
    }

    companion object {
        internal fun parseChallengeParams(value: String): Map<String, String> {
            val result = mutableMapOf<String, String>()
            var i = 0
            while (i < value.length) {
                while (i < value.length && (value[i].isWhitespace() || value[i] == ',')) i++
                if (i >= value.length) break
                val keyStart = i
                while (i < value.length && value[i] != '=' && value[i] != ',') i++
                if (i >= value.length || value[i] != '=') break
                val key = value.substring(keyStart, i).trim().lowercase(Locale.ROOT); i++
                while (i < value.length && value[i].isWhitespace()) i++
                val parsed: String
                if (i < value.length && value[i] == '"') {
                    i++; val builder = StringBuilder()
                    while (i < value.length) {
                        val c = value[i++]
                        if (c == '\\' && i < value.length) builder.append(value[i++])
                        else if (c == '"') break else builder.append(c)
                    }
                    parsed = builder.toString()
                } else {
                    val start = i
                    while (i < value.length && value[i] != ',') i++
                    parsed = value.substring(start, i).trim()
                }
                if (key.isNotEmpty()) result[key] = parsed
            }
            return result
        }
    }
}

internal data class WebDavSongRef(val entry: WebDavEntry, val folderRelative: String, val cover: WebDavEntry?)
internal data class WebDavFolderRef(val relativePath: String, val name: String, val cover: WebDavEntry?, val songCount: Int, val modifiedMs: Long?)
internal data class WebDavTree(val folders: List<WebDavFolderRef>, val songs: List<WebDavSongRef>)

internal class WebDavSession(
    val dataSourceId: String,
    address: String,
    username: String,
    password: String,
    private val httpClient: OkHttpClient,
) {
    val baseUrl: HttpUrl = normalizeWebDavAddress(address).toHttpUrlOrNull()!!
    internal val auth = WebDavAuth(username, password)
    private val hasCredentials = username.isNotEmpty() || password.isNotEmpty()
    @Volatile private var cachedTree: Pair<Long, WebDavTree>? = null

    fun execute(request: Request): Response {
        var current = request
        var lastAuthorization: String? = null
        repeat(3) {
            val response = httpClient.newCall(current).execute()
            if (response.code != 401 || !hasCredentials) return response
            val challenges = response.headers("WWW-Authenticate")
            val authorization = auth.authorization(current, challenges)
            if (authorization == null || authorization == lastAuthorization) return response
            lastAuthorization = authorization
            response.close()
            current = current.newBuilder().header("Authorization", authorization).build()
        }
        return httpClient.newCall(current).execute()
    }

    fun urlFor(relativePath: String, directory: Boolean = false): HttpUrl {
        val clean = relativePath.trim('/')
        if (clean.isEmpty()) return baseUrl
        val builder = baseUrl.newBuilder()
        clean.split('/').filter { it.isNotEmpty() }.forEach { builder.addEncodedPathSegment(it) }
        if (directory) builder.addEncodedPathSegment("")
        return builder.build()
    }

    fun relativePath(url: HttpUrl): String {
        val basePath = baseUrl.encodedPath
        val path = url.encodedPath
        val relative = if (path.startsWith(basePath)) path.removePrefix(basePath) else path.trimStart('/')
        return relative.trim('/')
    }

    fun list(relativeDir: String = ""): List<WebDavEntry> {
        val url = urlFor(relativeDir, directory = true)
        val body = """<?xml version="1.0" encoding="utf-8"?><propfind xmlns="DAV:"><prop><displayname/><resourcetype/><getcontentlength/><getlastmodified/><getcontenttype/></prop></propfind>"""
        val request = Request.Builder().url(url).header("Depth", "1")
            .method("PROPFIND", body.toRequestBody("application/xml; charset=utf-8".toMediaType())).build()
        execute(request).use { response ->
            if (response.code != 207) throw WebDavHttpException(response.code, "WebDAV PROPFIND failed: HTTP ${response.code}")
            val xml = response.body?.string().orEmpty()
            val entries = parsePropfind(xml, url)
            val selfPath = url.encodedPath.trimEnd('/')
            return entries.filter { it.url.encodedPath.trimEnd('/') != selfPath }
                .sortedWith(compareByDescending<WebDavEntry> { it.isDirectory }.thenComparator { a, b -> WebDavFiles.naturalCompare(a.name, b.name) })
        }
    }

    fun tree(force: Boolean = false): WebDavTree {
        val now = System.currentTimeMillis()
        cachedTree?.let { if (!force && now - it.first < 60_000) return it.second }
        val songs = mutableListOf<WebDavSongRef>()
        val folderCovers = linkedMapOf<String, WebDavEntry?>()
        val folderModified = mutableMapOf<String, Long?>()
        val queue = ArrayDeque<Pair<String, Int>>()
        val visited = mutableSetOf<String>()
        queue.add("" to 0)
        folderCovers[""] = null
        while (queue.isNotEmpty() && songs.size < 5000 && visited.size < 1000) {
            val (dir, depth) = queue.removeFirst()
            if (!visited.add(dir)) continue
            val entries = runCatching { list(dir) }.getOrElse { if (dir.isEmpty()) throw it else emptyList() }
            val cover = WebDavFiles.coverIn(entries)
            folderCovers[dir] = cover
            entries.filter { it.isAudio }.forEach { songs += WebDavSongRef(it, dir, cover) }
            if (depth < 10) entries.filter { it.isDirectory }.forEach { child ->
                val childRelative = relativePath(child.url)
                if (childRelative.isNotEmpty() && childRelative !in visited) {
                    folderModified[childRelative] = child.modifiedMs
                    if (childRelative !in folderCovers) folderCovers[childRelative] = null
                    queue.add(childRelative to depth + 1)
                }
            }
        }
        val folders = folderCovers.keys.map { relative ->
            val count = songs.count { song -> relative.isEmpty() || song.folderRelative == relative || song.folderRelative.startsWith("$relative/") }
            val name = if (relative.isEmpty()) "全部音乐" else decodePathSegment(relative.substringAfterLast('/'))
            WebDavFolderRef(relative, name, folderCovers[relative], count, folderModified[relative])
        }.sortedWith(compareBy<WebDavFolderRef> { it.relativePath.count { c -> c == '/' } }
            .thenComparator { a, b -> WebDavFiles.naturalCompare(a.name, b.name) })
        val sortedSongs = songs.sortedWith(compareBy<WebDavSongRef> { it.folderRelative }
            .thenComparator { a, b -> WebDavFiles.naturalCompare(a.entry.name, b.entry.name) })
        return WebDavTree(folders, sortedSongs).also { cachedTree = now to it }
    }

    fun search(query: String, limit: Int): List<WebDavSongRef> {
        val needle = query.trim().lowercase(Locale.ROOT)
        if (needle.isEmpty()) return emptyList()
        return tree().songs.filter { song ->
            song.entry.name.lowercase(Locale.ROOT).contains(needle) ||
                decodePathSegment(song.folderRelative).lowercase(Locale.ROOT).contains(needle)
        }.take(limit)
    }

    fun songByRelative(relativePath: String): WebDavSongRef? =
        tree().songs.firstOrNull { relativePath(it.entry.url) == relativePath.trim('/') }

    fun lyrics(relativePath: String): String? = runCatching {
        val clean = relativePath.trim('/')
        val dir = clean.substringBeforeLast('/', "")
        val entries = list(dir)
        val audio = entries.firstOrNull { !it.isDirectory && relativePath(it.url) == clean } ?: return null
        val lyric = WebDavFiles.lyricFor(entries, audio) ?: return null
        val request = Request.Builder().url(lyric.url).get().build()
        execute(request).use { response ->
            if (!response.isSuccessful) return null
            val bytes = response.body?.bytes() ?: return null
            decodeText(bytes)
        }
    }.getOrNull()

    /** Embedded lyrics from the audio file itself, via bounded Range reads. */
    fun embeddedLyrics(relativePath: String): String? = runCatching {
        EmbeddedLyrics.fetch { start, end ->
            val request = Request.Builder().url(urlFor(relativePath.trim('/')))
                .header("Range", "bytes=$start-$end").get().build()
            execute(request).use { response -> embeddedRangeChunk(response, start, end) }
        }
    }.getOrNull()

    fun mediaUrl(relativePath: String, embeddedCover: Boolean = false): String {
        val builder = urlFor(relativePath).newBuilder().addQueryParameter(WebDavMedia.marker, dataSourceId)
        if (embeddedCover) builder.addQueryParameter(WebDavMedia.embeddedMarker, "1")
        return builder.build().toString()
    }

    fun coverUrl(coverId: String?): String? {
        if (coverId.isNullOrBlank()) return null
        WebDavIds.decode(coverId, "wdc:")?.let { return mediaUrl(it) }
        WebDavIds.decode(coverId, "wde:")?.let { return mediaUrl(it, embeddedCover = true) }
        return null
    }

    internal fun basicHeader(): String? = if (hasCredentials) auth.authorization(
        Request.Builder().url(baseUrl).build(), listOf("Basic realm=\"webdav\"")
    ) else null

    internal fun challengeHeader(url: HttpUrl): String? {
        if (!hasCredentials) return null
        val probe = Request.Builder().url(url).header("Range", "bytes=0-0").get().build()
        return runCatching {
            httpClient.newCall(probe).execute().use { response ->
                if (response.code == 401) auth.authorization(probe, response.headers("WWW-Authenticate")) else basicHeader()
            }
        }.getOrNull()
    }

    companion object {
        internal fun decodePathSegment(value: String): String =
            runCatching { java.net.URLDecoder.decode(value.replace("+", "%2B"), "UTF-8") }.getOrDefault(value)

        internal fun decodeText(bytes: ByteArray): String {
            val utf8 = String(bytes, Charsets.UTF_8)
            if (!utf8.contains('\uFFFD')) return utf8.trimStart('\uFEFF')
            return runCatching { String(bytes, java.nio.charset.Charset.forName("GB18030")) }.getOrDefault(utf8).trimStart('\uFEFF')
        }

        internal fun parsePropfind(xml: String, requestUrl: HttpUrl): List<WebDavEntry> {
            val factory = DocumentBuilderFactory.newInstance().apply {
                isNamespaceAware = true
                runCatching { setFeature("http://apache.org/xml/features/disallow-doctype-decl", true) }
                runCatching { setFeature("http://xml.org/sax/features/external-general-entities", false) }
                runCatching { setFeature("http://xml.org/sax/features/external-parameter-entities", false) }
                isExpandEntityReferences = false
            }
            val document = factory.newDocumentBuilder().parse(ByteArrayInputStream(xml.toByteArray(Charsets.UTF_8)))
            val responses = document.getElementsByTagNameNS("*", "response")
            val entries = mutableListOf<WebDavEntry>()
            for (index in 0 until responses.length) {
                val response = responses.item(index) as? Element ?: continue
                val href = childText(response, "href")?.trim().orEmpty()
                if (href.isEmpty()) continue
                val url = requestUrl.resolve(href) ?: continue
                var displayName: String? = null
                var isDirectory = false
                var size: Long? = null
                var modified: Long? = null
                var contentType: String? = null
                val propstats = response.getElementsByTagNameNS("*", "propstat")
                for (p in 0 until propstats.length) {
                    val propstat = propstats.item(p) as? Element ?: continue
                    val status = childText(propstat, "status").orEmpty()
                    if (status.isNotEmpty() && !status.contains(" 200")) continue
                    val props = propstat.getElementsByTagNameNS("*", "prop")
                    for (q in 0 until props.length) {
                        val prop = props.item(q) as? Element ?: continue
                        displayName = childText(prop, "displayname")?.trim()?.takeIf { it.isNotEmpty() } ?: displayName
                        val resourceTypes = prop.getElementsByTagNameNS("*", "resourcetype")
                        for (r in 0 until resourceTypes.length) {
                            val rt = resourceTypes.item(r) as? Element ?: continue
                            if (rt.getElementsByTagNameNS("*", "collection").length > 0) isDirectory = true
                        }
                        size = childText(prop, "getcontentlength")?.trim()?.toLongOrNull() ?: size
                        modified = parseDate(childText(prop, "getlastmodified")) ?: modified
                        contentType = childText(prop, "getcontenttype")?.trim()?.takeIf { it.isNotEmpty() } ?: contentType
                    }
                }
                if (url.encodedPath.endsWith("/")) isDirectory = true
                val fallbackName = decodePathSegment(url.encodedPath.trimEnd('/').substringAfterLast('/'))
                entries += WebDavEntry(url, displayName ?: fallbackName, isDirectory, size, modified, contentType)
            }
            return entries
        }

        private fun childText(parent: Element, localName: String): String? {
            val nodes = parent.childNodes
            for (i in 0 until nodes.length) {
                val node = nodes.item(i)
                if (node.nodeType == Node.ELEMENT_NODE && (node.localName == localName || node.nodeName.substringAfter(':') == localName)) {
                    return node.textContent
                }
            }
            return null
        }

        private fun parseDate(value: String?): Long? {
            val text = value?.trim().orEmpty(); if (text.isEmpty()) return null
            val patterns = listOf("EEE, dd MMM yyyy HH:mm:ss zzz", "yyyy-MM-dd'T'HH:mm:ss.SSSXXX", "yyyy-MM-dd'T'HH:mm:ssXXX", "yyyy-MM-dd'T'HH:mm:ss'Z'")
            for (pattern in patterns) {
                val parsed = runCatching {
                    SimpleDateFormat(pattern, Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }.parse(text)?.time
                }.getOrNull()
                if (parsed != null) return parsed
            }
            return null
        }
    }
}

/** Media (playback/artwork) requests carry only the data-source id; credentials stay in memory here. */
internal object WebDavMedia {
    const val marker = "moliWebDav"
    const val embeddedMarker = "moliWebDavEmbedded"
    private val sessions = ConcurrentHashMap<String, WebDavSession>()
    private val embeddedCache = ConcurrentHashMap<String, ByteArray>()

    fun register(session: WebDavSession) { sessions[session.dataSourceId] = session }
    fun remove(dataSourceId: String) {
        sessions.remove(dataSourceId)
        embeddedCache.keys.removeIf { it.startsWith("$dataSourceId|") }
    }
    fun session(dataSourceId: String): WebDavSession? = sessions[dataSourceId]

    val interceptor = Interceptor { chain ->
        val request = chain.request()
        val owner = request.url.queryParameter(marker) ?: return@Interceptor chain.proceed(request)
        val embedded = request.url.queryParameter(embeddedMarker) == "1"
        val cleanUrl = request.url.newBuilder().removeAllQueryParameters(marker).removeAllQueryParameters(embeddedMarker).build()
        val cleanRequest = request.newBuilder().url(cleanUrl).build()
        val session = sessions[owner] ?: return@Interceptor notFound(cleanRequest)
        if (embedded) {
            val bytes = embeddedCover(session, cleanUrl)
            return@Interceptor if (bytes != null && bytes.isNotEmpty()) {
                Response.Builder().request(cleanRequest).protocol(okhttp3.Protocol.HTTP_1_1).code(200).message("OK")
                    .header("Content-Type", "image/jpeg").body(bytes.toResponseBody("image/jpeg".toMediaType())).build()
            } else notFound(cleanRequest)
        }
        var current = cleanRequest
        var lastAuthorization: String? = null
        repeat(3) {
            val response = chain.proceed(current)
            if (response.code != 401) return@Interceptor response
            val authorization = session.auth.authorization(current, response.headers("WWW-Authenticate"))
            if (authorization == null || authorization == lastAuthorization) return@Interceptor response
            lastAuthorization = authorization
            response.close()
            current = current.newBuilder().header("Authorization", authorization).build()
        }
        chain.proceed(current)
    }

    private fun notFound(request: Request): Response = Response.Builder().request(request)
        .protocol(okhttp3.Protocol.HTTP_1_1).code(404).message("Not Found")
        .body(ByteArray(0).toResponseBody("text/plain".toMediaType())).build()

    private fun embeddedCover(session: WebDavSession, url: HttpUrl): ByteArray? {
        val key = "${session.dataSourceId}|$url"
        embeddedCache[key]?.let { return it }
        val headers = listOfNotNull(session.basicHeader(), session.challengeHeader(url)).distinct()
        val attempts: List<Map<String, String>> = if (headers.isEmpty()) listOf(emptyMap()) else headers.map { mapOf("Authorization" to it) }
        for (attempt in attempts) {
            val retriever = MediaMetadataRetriever()
            val picture = runCatching {
                retriever.setDataSource(url.toString(), attempt)
                retriever.embeddedPicture
            }.getOrNull()
            runCatching { retriever.release() }
            if (picture != null && picture.isNotEmpty()) {
                if (embeddedCache.size > 64) embeddedCache.clear()
                embeddedCache[key] = picture
                return picture
            }
        }
        return null
    }
}
