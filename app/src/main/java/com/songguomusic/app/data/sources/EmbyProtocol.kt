package com.songguomusic.app.data.sources

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.*
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response

internal fun embyFailure(): Nothing = throw SourceConnectionException("连接服务器失败")
internal fun JsonObject.field(name: String) = (get(name) as? JsonPrimitive)?.contentOrNull.orEmpty()
internal fun JsonObject.rowsOf(name: String) = (get(name) as? JsonArray).orEmpty().filterIsInstance<JsonObject>()
internal fun embyId(value: String): String = value.takeIf { it.matches(Regex("[a-zA-Z0-9_-]+")) } ?: embyFailure()

internal class EmbyAuth(val user: String, val access: String, val session: String)

internal fun embyAuth(result: JsonObject): EmbyAuth {
    val user = (result["User"] as? JsonObject)?.field("Id").orEmpty().ifBlank { result.field("UserId") }
    val access = (result["AccessToken"] as? JsonPrimitive)?.takeIf { it.isString }?.content?.takeIf { it.isNotBlank() } ?: embyFailure()
    return EmbyAuth(embyId(user), access, (result["SessionInfo"] as? JsonObject)?.field("Id").orEmpty())
}

internal fun embyBase(address: String): String {
    val url = address.trim().toHttpUrlOrNull() ?: embyFailure()
    if (url.username.isNotEmpty() || url.password.isNotEmpty() || url.query != null || url.fragment != null) embyFailure()
    return url.toString().trimEnd('/')
}

internal fun embyMediaUrl(base: String, owner: String, item: String, audio: Boolean, album: String? = null, transcode: Boolean = false): String {
    val id = embyId(item)
    val path = when {
        !audio -> "Items/$id/Images/Primary?MaxWidth=600"
        transcode -> "Audio/$id/universal?MaxStreamingBitrate=192000&Container=aac&TranscodingContainer=mp3&TranscodingProtocol=http&AudioCodec=mp3"
        else -> "Audio/$id/stream?Static=true"
    }
    return "$base/$path&moliEmby=$owner" + (album?.let { "&moliAlbum=${embyId(it)}" } ?: "")
}

internal object EmbyMedia : Interceptor {
    val sessions = ConcurrentHashMap<String, EmbySession>()
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val owner = request.url.queryParameter("moliEmby") ?: return chain.proceed(request)
        val session = sessions[owner] ?: throw java.io.IOException("音乐源不可用")
        val parts = request.url.pathSegments
        val audio = parts.last() != "Primary"
        val transcode = parts.last() == "universal"
        val album = request.url.queryParameter("moliAlbum")?.takeUnless { audio }
        val item = parts.getOrNull(parts.size - if (audio) 2 else 3) ?: throw IOException("音乐资源地址无效")
        try {
            if (request.url.toString() != embyMediaUrl(session.base, owner, item, audio, album, transcode)) throw IOException("音乐资源地址无效")
            fun fetch(id: String): Response {
                val url = embyMediaUrl(session.base, owner, id, audio, transcode = transcode)
                    .substringBefore("&moliEmby=")
                return session.send(request.newBuilder().url(url).build(), transcode, chain::proceed)
                    .newBuilder().request(request).build()
            }
            val result = try { fetch(item) } catch (error: IOException) {
                if (album == null || chain.call().isCanceled()) throw error
                return fetch(album)
            }
            if (album == null || result.isSuccessful || result.code == 401) return result
            result.close()
            return fetch(album)
        } catch (_: SourceConnectionException) {
            throw IOException("连接服务器失败")
        }
    }
}

@Singleton
internal class EmbyProtocol @Inject constructor(@ApplicationContext private val context: Context) : MusicSourceProtocol {
    override val id = "emby"
    override val title = "Emby"
    private val client = OkHttpClient.Builder().followRedirects(false).followSslRedirects(false)
        .callTimeout(20, TimeUnit.SECONDS).build()
    override fun normalizeAddress(address: String) = embyBase(address)
    override suspend fun checkConnection(address: String, username: String, password: String) {
        withContext(Dispatchers.IO) { EmbySession(client, address, "check", MusicSourceCredentials(username, password), context.embyDeviceId()).login() }
    }
    suspend fun open(source: MusicDataSource, credentials: MusicSourceCredentials, owner: String): EmbySession {
        EmbyMedia.sessions[owner]?.let { return it }
        val device = context.embyDeviceId()
        return EmbyMedia.sessions.computeIfAbsent(owner) {
            EmbySession(client, source.address, source.id, credentials, device).also { it.login() }
        }
    }
}

internal class EmbySession(
    private val client: OkHttpClient, val base: String, val sourceId: String, private val credentials: MusicSourceCredentials,
    private val device: String,
) {
    private val identity = "MediaBrowser Client=\"Moli Music\", Device=\"Android\", DeviceId=\"$device\", Version=\"1.2.6\""
    @Volatile private lateinit var auth: EmbyAuth
    val user get() = auth.user
    fun send(request: Request, transcode: Boolean, perform: (Request) -> Response): Response {
        fun attempt(current: EmbyAuth): Response {
            val builder = request.newBuilder().header("X-Emby-Authorization", identity).header("X-Emby-Token", current.access)
            if (transcode) builder.url(request.url.newBuilder().addQueryParameter("UserId", current.user)
                .addQueryParameter("DeviceId", device).addQueryParameter("api_key", current.access).build())
            return perform(builder.build())
        }
        val before = auth
        val response = attempt(before)
        if (response.code != 401) return response
        response.close()
        synchronized(this) { if (auth === before) login() }
        return attempt(auth)
    }

    /** Embedded lyrics from the original stream file, via bounded Range reads. */
    fun embeddedLyrics(item: String): String? = runCatching {
        val url = embyMediaUrl(base, sourceId, item, audio = true).substringBefore("&moliEmby=")
        EmbeddedLyrics.fetch { start, end ->
            val request = Request.Builder().url(url)
                .header("Range", "bytes=$start-$end").get().build()
            send(request, false) { client.newCall(it).execute() }.use { response ->
                embeddedRangeChunk(response, start, end)
            }
        }
    }.getOrNull()

    private fun execute(request: Request, login: Boolean = false): JsonObject = try {
        val result = if (login) client.newCall(request).execute() else send(request, false) { client.newCall(it).execute() }
        result.use { response ->
            if (!response.isSuccessful) embyFailure()
            val text = response.body.string()
            if (text.isBlank()) JsonObject(emptyMap()) else Json.parseToJsonElement(text).jsonObject
        }
    } catch (_: Exception) { embyFailure() }

    private fun JsonObject.body() = toString().toRequestBody("application/json; charset=utf-8".toMediaType())

    fun login() {
        val body = buildJsonObject { put("Username", credentials.username); put("Pw", credentials.password) }
        val next = embyAuth(execute(Request.Builder().url("$base/Users/AuthenticateByName")
            .header("X-Emby-Authorization", identity).post(body.body()).build(), login = true))
        if (::auth.isInitialized && next.user != user) embyFailure()
        auth = next
    }

    fun api(path: String, query: Map<String, String> = emptyMap(), method: String = "GET", body: JsonObject = JsonObject(emptyMap())): JsonObject {
        val url = "$base/$path".toHttpUrlOrNull()?.newBuilder() ?: embyFailure()
        query.forEach { (key, value) -> url.addQueryParameter(key, value) }
        val request = Request.Builder().url(url.build()).method(method, if (method == "POST") body.body() else null)
        return execute(request.build())
    }

    fun report(event: String, item: String, position: Long, paused: Boolean) {
        api("Sessions/Playing$event", method = "POST", body = buildJsonObject {
            put("ItemId", item); put("MediaSourceId", item); put("PlaySessionId", auth.session)
            put("PositionTicks", position.coerceAtLeast(0) * 10000); put("PlayMethod", "DirectPlay")
            put("IsPaused", paused); put("CanSeek", true); put("PlaylistItemId", item)
            putJsonArray("QueueableMediaTypes") { add("Audio") }
            putJsonArray("NowPlayingQueue") { addJsonObject { put("Id", item); put("PlaylistItemId", item) } }
        })
    }
}
