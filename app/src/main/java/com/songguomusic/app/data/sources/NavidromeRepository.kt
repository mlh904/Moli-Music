package com.songguomusic.app.data.sources

import com.songguomusic.app.data.model.MusicSource
import com.songguomusic.app.data.model.Song
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

internal data class NavidromeFolder(val id: String, val name: String)
internal data class NavidromeArtist(val id: String, val name: String, val coverUrl: String?)
internal data class NavidromeAlbum(val id: String, val name: String, val artist: String, val coverUrl: String?)
internal data class NavidromeSearch(val artists: List<NavidromeArtist>, val albums: List<NavidromeAlbum>, val songs: List<Song>)
internal data class NavidromeAlbumDetail(val title: String, val songs: List<Song>)
internal data class NavidromeArtistDetail(val title: String, val albums: List<NavidromeAlbum>)

/** Native server adapter. No URLs or credentials are logged or used as persistent identities. */
@Singleton
class NavidromeRepository @Inject internal constructor(
    private val sources: MusicDataSourceRepository,
    private val protocol: NavidromeProtocol,
) {
    private class Session(val source: MusicDataSource, val credentials: MusicSourceCredentials) {
        override fun toString() = "NavidromeSession(redacted)"
    }
    private suspend fun session(id: String): Session {
        val source = sources.sources.first().firstOrNull { it.id == id && it.protocolId == "navidrome" }
            ?: throw SourceConnectionException("音乐源已删除或不可用，请到音乐数据源设置重新添加")
        val credentials = try { sources.credentials(source) } catch (e: Exception) {
            if (e is CancellationException) throw e
            throw SourceConnectionException("无法解密音乐源凭证，请重新编辑并检测连接")
        }
        return Session(source, credentials)
    }
    private suspend fun Session.get(endpoint: String, params: Map<String, String> = emptyMap()): JsonObject =
        protocol.request(source.address, credentials, endpoint, params)
    private fun Session.cover(id: String?): String? = id?.takeIf(String::isNotBlank)?.let {
        protocol.authenticatedUrl(source.address, credentials, "getCoverArt", mapOf("id" to it, "size" to "300"))
    }

    internal suspend fun getMusicFolders(sourceId: String): List<NavidromeFolder> = withContext(Dispatchers.IO) {
        val session = session(sourceId)
        session.get("getMusicFolders").obj("musicFolders").objects("musicFolder").map {
            NavidromeFolder(it.text("id"), it.text("name"))
        }
    }
    internal suspend fun getArtists(sourceId: String, folderId: String?): List<NavidromeArtist> = withContext(Dispatchers.IO) {
        val session = session(sourceId)
        session.get("getArtists", folder(folderId)).obj("artists").objects("index")
            .flatMap { it.objects("artist") }.map { session.artist(it) }
    }
    internal suspend fun getArtist(sourceId: String, id: String): NavidromeArtistDetail = withContext(Dispatchers.IO) {
        val session = session(sourceId)
        val artist = session.get("getArtist", mapOf("id" to id)).obj("artist")
        NavidromeArtistDetail(artist.text("name"), artist.objects("album").map { session.album(it) })
    }
    internal suspend fun getAlbumList2(sourceId: String, folderId: String?, offset: Int): List<NavidromeAlbum> = withContext(Dispatchers.IO) {
        val session = session(sourceId)
        session.get("getAlbumList2", folder(folderId) + mapOf("type" to "alphabeticalByName", "size" to "50", "offset" to offset.toString()))
            .obj("albumList2").objects("album").map { session.album(it) }
    }
    internal suspend fun getAlbum(sourceId: String, id: String): NavidromeAlbumDetail = withContext(Dispatchers.IO) {
        val session = session(sourceId)
        val album = session.get("getAlbum", mapOf("id" to id)).obj("album")
        NavidromeAlbumDetail(album.text("name"), album.objects("song").map { session.song(it) })
    }
    internal suspend fun search3(sourceId: String, folderId: String?, query: String, offset: Int = 0): NavidromeSearch = withContext(Dispatchers.IO) {
        val session = session(sourceId)
        val result = session.get("search3", folder(folderId) + mapOf("query" to query,
            "artistCount" to "50", "albumCount" to "50", "songCount" to "50",
            "artistOffset" to offset.toString(), "albumOffset" to offset.toString(), "songOffset" to offset.toString()))
            .obj("searchResult3")
        NavidromeSearch(result.objects("artist").map { session.artist(it) },
            result.objects("album").map { session.album(it) }, result.objects("song").map { session.song(it) })
    }
    internal suspend fun recommendations(sourceId: String, kind: NavidromeRecommendation): List<Song> = withContext(Dispatchers.IO) {
        val session = session(sourceId)
        navidromeRecommendationRecords(kind) { endpoint, params -> session.get(endpoint, params) }
            .map { session.song(it) }
    }

    /** Refresh metadata and auth under the current saved account for each actual queue selection. */
    suspend fun resolvePlayback(song: Song): Song = withContext(Dispatchers.IO) {
        val sourceId = song.dataSourceId ?: throw SourceConnectionException("歌曲缺少音乐源标识")
        val id = song.remoteId ?: throw SourceConnectionException("歌曲缺少服务器 ID")
        val session = session(sourceId)
        val detail = session.get("getSong", mapOf("id" to id)).obj("song")
        if (detail.text("id") != id) throw SourceConnectionException("服务器返回的歌曲 ID 不匹配")
        session.song(detail).copy(remoteStreamUrl =
            protocol.authenticatedUrl(session.source.address, session.credentials, "stream", mapOf("id" to id)))
    }
    private fun Session.artist(value: JsonObject) = NavidromeArtist(value.text("id"), value.text("name"), cover(value.optional("coverArt")))
    private fun Session.album(value: JsonObject) = NavidromeAlbum(value.text("id"), value.text("name"), value.text("artist"), cover(value.optional("coverArt")))
    private fun Session.song(value: JsonObject): Song {
        val id = value.text("id").takeIf(String::isNotBlank) ?: throw SourceConnectionException("歌曲响应缺少 ID")
        return Song(id = navidromeLocalId(source.id, id), title = value.text("title"), artist = value.text("artist"),
            album = value.text("album"), albumId = navidromeLocalId(source.id, value.text("albumId")),
            durationMs = ((value.optional("duration")?.toDoubleOrNull() ?: 0.0) * 1000).toLong(),
            path = null, dateAddedSec = 0, track = value.text("track").toIntOrNull() ?: 0,
            source = MusicSource.NAVIDROME, remoteId = id, dataSourceId = source.id,
            remoteArtworkUrl = cover(value.optional("coverArt")),
            platformData = navidromeAudioFields(value) + mapOf("dataSourceName" to source.name, "dataSourceAccount" to
                MessageDigest.getInstance("SHA-256").digest(credentials.username.toByteArray(Charsets.UTF_8))
                    .joinToString("") { "%02x".format(it.toInt() and 0xff) }))
    }
    private fun folder(id: String?) = id?.let { mapOf("musicFolderId" to it) }.orEmpty()
}

private fun JsonObject.text(key: String): String = (get(key) as? JsonPrimitive)?.contentOrNull.orEmpty()
private fun JsonObject.optional(key: String): String? = (get(key) as? JsonPrimitive)?.contentOrNull
private fun JsonObject.obj(key: String): JsonObject = get(key) as? JsonObject
    ?: throw SourceConnectionException("Subsonic 响应缺少 $key 数据")
private fun JsonObject.objects(key: String): List<JsonObject> = (get(key) as? JsonArray)?.mapNotNull { it as? JsonObject }.orEmpty()
private fun navidromeLocalId(sourceId: String, id: String): Long =
    java.nio.ByteBuffer.wrap(MessageDigest.getInstance("SHA-256").digest("$sourceId:$id".toByteArray(Charsets.UTF_8))).getLong() and Long.MAX_VALUE

/** Preserve only fields actually returned by Subsonic; absent sampleRate stays absent. */
internal fun navidromeAudioFields(value: JsonObject): Map<String, String> = buildMap {
    for ((wire, local) in listOf("bitRate" to "audioBitRateKbps", "sampleRate" to "audioSampleRate",
        "size" to "audioSizeBytes", "suffix" to "audioFormat")) {
        value.optional(wire)?.takeIf(String::isNotBlank)?.let { put(local, it) }
    }
}
