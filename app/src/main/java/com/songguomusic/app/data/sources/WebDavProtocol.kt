package com.songguomusic.app.data.sources

import com.songguomusic.app.network.SongHttpClients
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Singleton
internal class WebDavProtocol @Inject constructor(private val clients: SongHttpClients) : MusicSourceProtocol {
    override val id: String = "webdav"
    override val title: String = "WebDAV"

    override fun normalizeAddress(address: String): String = normalizeWebDavAddress(address)

    override suspend fun checkConnection(address: String, username: String, password: String) { withContext(Dispatchers.IO) {
        val normalized = runCatching { normalizeWebDavAddress(address) }
            .getOrElse { throw SourceConnectionException(it.message ?: "服务器地址格式不正确") }
        val session = WebDavSession("check", normalized, username.trim(), password, clients.api)
        runCatching { session.list("") }.getOrElse { error ->
            val reason = when (error) {
                is WebDavHttpException -> when (error.code) {
                    401, 403 -> "用户名或密码不正确（HTTP ${error.code}）"
                    404 -> "服务器地址或路径不存在（HTTP 404）"
                    405 -> "该地址不是 WebDAV 服务（HTTP 405）"
                    else -> "服务器返回 HTTP ${error.code}"
                }
                else -> error.message?.takeIf { it.isNotBlank() } ?: "无法连接服务器"
            }
            throw SourceConnectionException(reason)
        }
    } }
}
