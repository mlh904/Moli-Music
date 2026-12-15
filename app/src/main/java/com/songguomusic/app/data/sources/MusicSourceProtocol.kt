package com.songguomusic.app.data.sources

import java.io.IOException
import java.io.InterruptedIOException
import java.net.ConnectException
import java.net.UnknownHostException
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import javax.net.ssl.SSLException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import okhttp3.Call
import okhttp3.Callback
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import kotlin.coroutines.resumeWithException

/** Protocol implementations own transport and validation; settings only enumerates this registry. */
internal interface MusicSourceProtocol {
    val id: String
    val title: String
    fun normalizeAddress(address: String): String
    suspend fun checkConnection(address: String, username: String, password: String)
}

@Singleton
internal class MusicSourceProtocolRegistry @Inject constructor(navidrome: NavidromeProtocol, emby: EmbyProtocol, webdav: WebDavProtocol) {
    val protocols: List<MusicSourceProtocol> = listOf(navidrome, emby, webdav)
    fun find(id: String): MusicSourceProtocol = protocols.firstOrNull { it.id == id }
        ?: throw SourceConnectionException("不支持的音乐源协议")
}

/** Only curated messages reach UI; HTTP URLs, credentials and server bodies are never echoed. */
internal class SourceConnectionException(val reason: String) : Exception(reason)

internal fun normalizeSubsonicAddress(address: String): String {
    val clean = address.filterNot(Char::isWhitespace).trimEnd('/')
    val url = clean.toHttpUrlOrNull() ?: throw SourceConnectionException("API 地址无效，请填写完整的 HTTP 或 HTTPS 地址")
    if (url.username.isNotEmpty() || url.password.isNotEmpty() || url.query != null || url.fragment != null) {
        throw SourceConnectionException("API 地址不能包含账号、密码、查询参数或片段")
    }
    // Work with encoded paths so reverse-proxy prefixes retain their exact encoding.
    var path = url.encodedPath.trimEnd('/')
    while (path.substringAfterLast('/').equals("rest", ignoreCase = true)) {
        path = path.substringBeforeLast('/').trimEnd('/')
    }
    val base = url.newBuilder().encodedPath(path.ifEmpty { "/" }).build()
    return base.toString().trimEnd('/')
}

internal fun subsonicPingUrl(address: String, username: String, password: String, salt: String): HttpUrl =
    subsonicUrl(address, username, password, salt, "ping")

internal fun subsonicUrl(
    address: String, username: String, password: String, salt: String, endpoint: String,
    parameters: Map<String, String> = emptyMap(),
): HttpUrl {
    require(salt.length >= 6)
    val token = MessageDigest.getInstance("MD5").digest((password + salt).toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it.toInt() and 0xff) }
    return normalizeSubsonicAddress(address).toHttpUrlOrNull()!!.newBuilder()
        .addPathSegment("rest").addPathSegment("$endpoint.view")
        .addQueryParameter("u", username).addQueryParameter("t", token).addQueryParameter("s", salt)
        .addQueryParameter("v", "1.16.1").addQueryParameter("c", "MoliMusic").addQueryParameter("f", "json")
        .apply { parameters.forEach { (key, value) -> addQueryParameter(key, value) } }.build()
}

internal fun validateSubsonicPing(body: String) { subsonicResponse(body) }

internal fun subsonicResponse(body: String): JsonObject {
    val root = try { Json.parseToJsonElement(body) as? JsonObject } catch (_: Exception) { null }
    val response = root?.get("subsonic-response") as? JsonObject
        ?: throw SourceConnectionException("返回不是 Subsonic 响应，请检查 API 地址")
    when ((response["status"] as? JsonPrimitive)?.contentOrNull) {
        "ok" -> return response
        "failed" -> {
            val error = response["error"] as? JsonObject
            val code = (error?.get("code") as? JsonPrimitive)?.contentOrNull?.toIntOrNull()
            throw SourceConnectionException(when (code) {
                40, 41 -> "鉴权失败，用户名或密码不正确（错误码 $code）"
                42, 43, 44 -> "鉴权失败，服务器不支持当前令牌方式或需要其他认证（错误码 $code）"
                50 -> "鉴权失败，当前用户没有访问权限（错误码 50）"
                20, 30 -> "Subsonic API 版本不兼容（错误码 $code）"
                null -> "Subsonic 服务器拒绝请求，未提供错误码"
                else -> "Subsonic 服务器拒绝请求（错误码 $code）"
            })
        }
        else -> throw SourceConnectionException("Subsonic 响应缺少有效的 status 状态")
    }
}

@Singleton
internal class NavidromeProtocol internal constructor(private val client: OkHttpClient) : MusicSourceProtocol {
    override val id = "navidrome"
    override val title = "Navidrome (Subsonic)"
    // No platform cookies, logging interceptors or automatic credential-bearing redirects.
    @Inject constructor() : this(OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS).readTimeout(15, TimeUnit.SECONDS)
        .callTimeout(20, TimeUnit.SECONDS).followRedirects(false).followSslRedirects(false).build())
    private val random = SecureRandom()
    override fun normalizeAddress(address: String): String = normalizeSubsonicAddress(address)

    fun authenticatedUrl(address: String, credentials: MusicSourceCredentials, endpoint: String,
        parameters: Map<String, String> = emptyMap()): String {
        val salt = ByteArray(16).also(random::nextBytes).joinToString("") { "%02x".format(it.toInt() and 0xff) }
        return subsonicUrl(address, credentials.username, credentials.password, salt, endpoint, parameters).toString()
    }

    override suspend fun checkConnection(address: String, username: String, password: String) {
        request(address, MusicSourceCredentials(username, password), "ping")
    }

    suspend fun request(address: String, credentials: MusicSourceCredentials, endpoint: String,
        parameters: Map<String, String> = emptyMap()): JsonObject = withContext(Dispatchers.IO) {
        val request = Request.Builder().url(authenticatedUrl(address, credentials, endpoint, parameters))
            .header("Cache-Control", "no-store").get().build()
        try {
            val response = suspendCancellableCoroutine<Response> { continuation ->
                val call = client.newCall(request)
                continuation.invokeOnCancellation { call.cancel() }
                call.enqueue(object : Callback {
                    override fun onFailure(call: Call, e: IOException) {
                        if (continuation.isActive) continuation.resumeWithException(e)
                    }
                    override fun onResponse(call: Call, response: Response) {
                        continuation.resume(response) { _, value, _ -> value.close() }
                    }
                })
            }
            // Own and close the response even if cancellation happens before switching threads.
            response.use {
                    if (!it.isSuccessful) {
                        val auth = if (it.code == 401 || it.code == 403) "，鉴权失败" else ""
                        throw SourceConnectionException("HTTP ${it.code}$auth")
                    }
                    val body = it.peekBody(16L * 1024 * 1024 + 1)
                    if (body.contentLength() > 16L * 1024 * 1024) throw SourceConnectionException("服务器响应过大，请缩小音乐库范围")
                    subsonicResponse(body.string())
            }
        } catch (e: IOException) {
            throw SourceConnectionException(when (e) {
                is UnknownHostException -> "网络不通，无法解析服务器地址"
                is InterruptedIOException -> "连接或读取超时"
                is ConnectException -> "网络不通，无法连接服务器，请检查地址与端口"
                is SSLException -> "TLS 连接失败，请检查服务器证书"
                else -> "网络不通或连接中断，请检查网络与 API 地址"
            })
        }
    }
}
