package com.songguomusic.app.data.sources

import com.songguomusic.app.data.model.CatalogArtist
import com.songguomusic.app.data.model.CatalogAlbum
import com.songguomusic.app.data.model.MusicSource
import com.songguomusic.app.data.model.Song
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.songguomusic.app.data.model.NavidromeStreamQuality
import com.songguomusic.app.data.prefs.SettingsRepository
import com.songguomusic.app.data.cache.PlaylistSongDiskCache
import com.songguomusic.app.data.cache.NavidromeRecommendationSnapshot
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

internal data class NavidromePlaylist(val id: String, val name: String, val count: Int)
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
    layout: com.songguomusic.app.data.prefs.MineLayoutRepository,
    private val settingsRepository: SettingsRepository,
    private val playlistSongDiskCache: PlaylistSongDiskCache,
    @ApplicationContext private val context: Context,
) {
    internal val activeSource = kotlinx.coroutines.flow.combine(layout.sourceSwitcherSelection, sources.sources) { key, saved ->
        val id = com.songguomusic.app.data.prefs.browsingNavidromeId(key)
        saved.firstOrNull { it.id == id && it.protocolId == "navidrome" }
    }.stateIn(kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob() + Dispatchers.IO),
        kotlinx.coroutines.flow.SharingStarted.Eagerly, null)
    internal val sourceChanges = sources.sources
    internal suspend fun activeId(): String = activeSource.first { it != null }!!.id
    internal suspend fun owner(id: String): String = session(id).let {
        accountHash("$id:${it.source.address}:${it.source.credentialCiphertext}:${it.credentials.username}")
    }
    private val extensionCache = java.util.concurrent.ConcurrentHashMap<String, Set<String>>()
    private suspend fun extensions(session: Session): Set<String> {
        val key = session.source.id + session.source.credentialCiphertext + session.source.address
        extensionCache[key]?.let { return it }
        val result = try {
            protocol.request(session.source.address, session.credentials, "getOpenSubsonicExtensions")
                .objects("openSubsonicExtensions").map { it.text("name") }.toSet()
        } catch (e: SourceConnectionException) {
            // Subsonic servers may explicitly report that extension discovery is unsupported.
            if (e.reason.contains("70")) emptySet() else throw e
        }
        extensionCache[key] = result
        return result
    }
    val likedKeys = kotlinx.coroutines.flow.MutableStateFlow<Set<String>>(emptySet())
    private val favoriteLock = kotlinx.coroutines.sync.Mutex()
    private val scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob() + Dispatchers.IO)
    init {
        scope.launch {
            var previous = emptyMap<String, Pair<String, String>>()
            sources.sources.collect { saved ->
                val current = saved.associate { it.id to (it.address to it.credentialCiphertext) }
                val changed = previous.keys.filter { previous[it] != current[it] }.toSet()
                if (changed.isNotEmpty()) likedKeys.update { keys ->
                    keys.filterNot { key -> changed.any { key.startsWith("NAVIDROME:$it:") } }.toSet()
                }
                previous = current
            }
        }
    }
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
        return Session(source, credentials).also { extensions(it) }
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
        navidromeArtistRecords(folderId) { endpoint, params -> session.get(endpoint, params) }
            .map { session.artist(it) }
    }
    internal suspend fun getArtist(sourceId: String, id: String): NavidromeArtistDetail = withContext(Dispatchers.IO) {
        val session = session(sourceId)
        val artist = session.get("getArtist", mapOf("id" to id)).obj("artist")
        NavidromeArtistDetail(artist.text("name"), artist.objects("album").map { session.album(it) })
    }
    internal suspend fun getAlbumList2(sourceId: String, folderId: String?, offset: Int, type: String = "alphabeticalByName"): List<NavidromeAlbum> = withContext(Dispatchers.IO) {
        val session = session(sourceId)
        session.get("getAlbumList2", folder(folderId) + mapOf("type" to type, "size" to "50", "offset" to offset.toString()))
            .obj("albumList2").objects("album").map { session.album(it) }
    }
    internal suspend fun getAlbum(sourceId: String, id: String): NavidromeAlbumDetail = withContext(Dispatchers.IO) {
        val session = session(sourceId)
        val album = session.get("getAlbum", mapOf("id" to id)).obj("album")
        NavidromeAlbumDetail(album.text("name"), album.objects("song").map { session.song(it) })
    }
    internal suspend fun search3(sourceId: String, folderId: String?, query: String, offset: Int = 0, limit: Int = 50): NavidromeSearch = withContext(Dispatchers.IO) {
        val session = session(sourceId)
        val result = session.get("search3", folder(folderId) + mapOf("query" to query,
            "artistCount" to limit.toString(), "albumCount" to limit.toString(), "songCount" to limit.toString(),
            "artistOffset" to offset.toString(), "albumOffset" to offset.toString(), "songOffset" to offset.toString()))
            .obj("searchResult3")
        NavidromeSearch(result.objects("artist").map { session.artist(it) },
            result.objects("album").map { session.album(it) }, result.objects("song").map { session.song(it) })
    }
    /**
     * Today's recommendation for one collection. A transient failure (cold start, dropped
     * connection, first-request timeout) is retried once. A failed load is never written to the
     * disk cache, and an empty result is not cached either, so neither can become the day's
     * final answer.
     */
    internal suspend fun recommendations(sourceId: String, kind: NavidromeRecommendation, force: Boolean = false): List<Song> =
        withContext(Dispatchers.IO) { withNavidromeRetry { loadRecommendations(sourceId, kind, force) } }

    private val dailyCache = DailyRecommendationCache<Song>()

    private suspend fun loadRecommendations(sourceId: String, kind: NavidromeRecommendation, force: Boolean): List<Song> {
        val session = session(sourceId)
        // Reuse this authenticated session; owner(sourceId) would resolve/decrypt/discover again.
        val owner = accountHash("$sourceId:${session.source.address}:${session.source.credentialCiphertext}:${session.credentials.username}")
        val collection = kind.name.lowercase()
        val today = java.time.LocalDate.now().toString()
        return dailyCache.load("$owner:$collection", today, force,
            read = { playlistSongDiskCache.readNavidromeRecommendation(owner, collection)?.value?.let { it.date to it.songs } },
            write = { date, songs -> playlistSongDiskCache.writeNavidromeRecommendation(owner, collection,
                NavidromeRecommendationSnapshot(date, songs)) },
            fetch = { navidromeRecommendationRecords(kind) { endpoint, params -> session.get(endpoint, params) }
                .map { session.song(it) } })
    }

    internal suspend fun playlists(sourceId: String): List<NavidromePlaylist> = withContext(Dispatchers.IO) {
        session(sourceId).get("getPlaylists").obj("playlists").objects("playlist").map {
            NavidromePlaylist(it.text("id"), it.text("name"), it.text("songCount").toIntOrNull() ?: 0)
        }
    }
    internal suspend fun playlist(sourceId: String, id: String): List<Song> = withContext(Dispatchers.IO) {
        val session = session(sourceId)
        session.get("getPlaylist", mapOf("id" to id)).obj("playlist").objects("entry").map { session.song(it) }
    }
    internal suspend fun radarPlaylist(sourceId: String): List<Song> = recommendations(sourceId, NavidromeRecommendation.RADAR)
    internal suspend fun starred(sourceId: String): List<Song> = withContext(Dispatchers.IO) {
        val session = session(sourceId)
        val songs = session.get("getStarred2").obj("starred2").objects("song").map { session.song(it) }
        val prefix = "NAVIDROME:$sourceId:"
        likedKeys.update { keys -> keys.filterNot { it.startsWith(prefix) }.toSet() + songs.map(Song::stableKey) }
        songs
    }
    internal fun restoreLiked(sourceId: String, songs: List<Song>) {
        val prefix = "NAVIDROME:$sourceId:"
        likedKeys.update { keys -> keys.filterNot { it.startsWith(prefix) }.toSet() + songs.map(Song::stableKey) }
    }
    suspend fun setLiked(song: Song, liked: Boolean): Boolean = withContext(Dispatchers.IO) {
        favoriteLock.lock()
        try {
            val session = session(checkNotNull(song.dataSourceId))
            checkSongOwner(session, song)
            session.get(if (liked) "star" else "unstar", mapOf("id" to checkNotNull(song.remoteId)))
            likedKeys.update { keys -> if (liked) keys + song.stableKey else keys - song.stableKey }
            liked
        } finally { favoriteLock.unlock() }
    }
    internal suspend fun addToPlaylist(sourceId: String, playlistId: String, song: Song) = withContext(Dispatchers.IO) {
        check(song.dataSourceId == sourceId) { "歌曲来源与目标歌单不一致" }
        val session = session(sourceId)
        checkSongOwner(session, song)
        session.get("updatePlaylist", mapOf("playlistId" to playlistId, "songIdToAdd" to checkNotNull(song.remoteId)))
        Unit
    }
    private fun checkSongOwner(session: Session, song: Song) {
        check(song.platformData["dataSourceAccount"] == accountHash(session.credentials.username)) {
            "音乐源账号已切换，请重新打开歌曲"
        }
    }
    internal suspend fun verifyCatalogOwner(sourceId: String, owner: String) {
        val current = session(sourceId)
        check(accountHash(current.credentials.username) == owner) { "音乐源账号已切换，请重新打开" }
    }

    internal suspend fun getSong(song: Song): Song = withContext(Dispatchers.IO) {
        val session = session(checkNotNull(song.dataSourceId))
        checkSongOwner(session, song)
        val detail = session.get("getSong", mapOf("id" to checkNotNull(song.remoteId))).obj("song")
        if (detail.text("id") != song.remoteId) throw SourceConnectionException("服务器返回的歌曲 ID 不匹配")
        session.song(detail)
    }
    /** Refresh metadata and auth under the current saved account for each actual queue selection. */
    suspend fun resolvePlayback(song: Song): Song = withContext(Dispatchers.IO) {
        val sourceId = song.dataSourceId ?: throw SourceConnectionException("歌曲缺少音乐源标识")
        val id = song.remoteId ?: throw SourceConnectionException("歌曲缺少服务器 ID")
        val session = session(sourceId)
        checkSongOwner(session, song)
        val detail = session.get("getSong", mapOf("id" to id)).obj("song")
        if (detail.text("id") != id) throw SourceConnectionException("服务器返回的歌曲 ID 不匹配")
        val connectivity = context.getSystemService(ConnectivityManager::class.java)
        val caps = connectivity?.getNetworkCapabilities(connectivity.activeNetwork)
        val wifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        val quality = if (wifi) settingsRepository.navidromeWifiQuality.first()
            else settingsRepository.navidromeMobileQuality.first()
        val params = buildMap {
            put("id", id)
            quality.maxBitRateKbps?.let { put("maxBitRate", it.toString()) }
        }
        session.song(detail).copy(remoteStreamUrl =
            protocol.authenticatedUrl(session.source.address, session.credentials, "stream", params))
    }
    private fun Session.artist(value: JsonObject) = NavidromeArtist(value.text("id"), value.text("name"), cover(value.optional("coverArt")))
    private fun Session.album(value: JsonObject) = NavidromeAlbum(value.text("id"), value.text("name"), value.text("artist"), cover(value.optional("coverArt")))
    private fun Session.song(value: JsonObject): Song {
        val id = value.text("id").takeIf(String::isNotBlank) ?: throw SourceConnectionException("歌曲响应缺少 ID")
        val song = Song(id = navidromeLocalId(source.id, id), title = value.text("title"), artist = value.text("artist"),
            album = value.text("album"), albumId = navidromeLocalId(source.id, value.text("albumId")),
            durationMs = ((value.optional("duration")?.toDoubleOrNull() ?: 0.0) * 1000).toLong(),
            path = null, dateAddedSec = 0, track = value.text("track").toIntOrNull() ?: 0,
            source = MusicSource.NAVIDROME, remoteId = id, dataSourceId = source.id,
            remoteArtworkUrl = cover(value.optional("coverArt")),
            catalogArtists = value.optional("artistId")?.takeIf(String::isNotBlank)?.let {
                listOf(CatalogArtist(MusicSource.NAVIDROME,
                    navidromeCatalogId(source.id, accountHash(credentials.username), it), value.text("artist")))
            }.orEmpty(),
            catalogAlbum = value.optional("albumId")?.takeIf(String::isNotBlank)?.let {
                CatalogAlbum(MusicSource.NAVIDROME, navidromeCatalogId(source.id, accountHash(credentials.username), it),
                    value.text("album"), value.text("artist"), cover(value.optional("coverArt")))
            },
            platformData = navidromeAudioFields(value) + mapOf("dataSourceName" to source.name, "dataSourceAccount" to
                accountHash(credentials.username)))
        if (value.optional("starred") != null) likedKeys.update { it + song.stableKey }
        return song
    }
    internal fun playlistKey(server: String, remote: String) = "server:$server:$remote"
    internal fun playlistIdentity(key: String): Pair<String, String> {
        require(key.startsWith("server:")) { "音乐源歌单标识无效" }
        return key.removePrefix("server:").substringBefore(':') to key.removePrefix("server:").substringAfter(':')
    }
    internal suspend fun platformPlaylists(server: String): List<com.songguomusic.app.data.remote.PlatformPlaylist> {
        val rows = playlists(server).map {
            val cover = runCatching { playlist(server, it.id).firstOrNull()?.remoteArtworkUrl.orEmpty() }.getOrDefault("")
            com.songguomusic.app.data.remote.PlatformPlaylist(MusicSource.NAVIDROME, playlistKey(server, it.id),
                it.name, it.count, artworkUrl = cover, platformData = mapOf("dataSourceId" to server))
        }
        val starredCover = runCatching { starred(server).firstOrNull()?.remoteArtworkUrl.orEmpty() }.getOrDefault("")
        return rows + com.songguomusic.app.data.remote.PlatformPlaylist(MusicSource.NAVIDROME, playlistKey(server, "__starred__"),
            "我喜欢的音乐", artworkUrl = starredCover, writable = false, owned = false, favorite = true,
            platformData = mapOf("dataSourceId" to server))
    }
    internal fun syntheticRadarPlaylist(server: String) =
        com.songguomusic.app.data.remote.PlatformPlaylist(
            MusicSource.NAVIDROME, playlistKey(server, "__radar__"), "私人雷达", 35,
            writable = false, owned = false, platformData = mapOf("dataSourceId" to server, "synthetic" to "radar"),
        )
    internal suspend fun createPlaylist(server: String, name: String) {
        session(server).get("createPlaylist", mapOf("name" to name))
    }
    internal suspend fun deletePlaylist(key: String) {
        val (server, remote) = playlistIdentity(key)
        require(remote != "__starred__")
        session(server).get("deletePlaylist", mapOf("id" to remote))
    }
    internal suspend fun removeFromPlaylist(key: String, song: Song) {
        val (server, remote) = playlistIdentity(key)
        if (remote == "__starred__") { setLiked(song, false); return }
        val session = session(server)
        checkSongOwner(session, song)
        val entries = session.get("getPlaylist", mapOf("id" to remote)).obj("playlist").objects("entry")
        val index = entries.indexOfFirst { it.text("id") == song.remoteId }
        check(index >= 0) { "歌曲已不在歌单中，请刷新" }
        session.get("updatePlaylist", mapOf("playlistId" to remote, "songIndexToRemove" to index.toString()))
    }
    internal suspend fun collectionPage(server: String, artists: Boolean, offset: Int): com.songguomusic.app.data.model.AccountCollectionPage {
        return if (artists) {
            val rows = getArtists(server, null).drop(offset).take(50)
            com.songguomusic.app.data.model.AccountCollectionPage(artists = rows.map { artistReference(server, it) },
                nextOffset = (offset + rows.size).takeIf { rows.size == 50 })
        } else {
            val rows = getAlbumList2(server, null, offset)
            com.songguomusic.app.data.model.AccountCollectionPage(albums = rows.map { albumReference(server, it) },
                nextOffset = (offset + rows.size).takeIf { rows.size == 50 })
        }
    }

    internal suspend fun artistReference(server: String, artist: NavidromeArtist): CatalogArtist =
        CatalogArtist(MusicSource.NAVIDROME, navidromeCatalogId(server, owner(server), artist.id), artist.name, artist.coverUrl)
    internal suspend fun albumReference(server: String, album: NavidromeAlbum): CatalogAlbum =
        CatalogAlbum(MusicSource.NAVIDROME, navidromeCatalogId(server, owner(server), album.id), album.name, album.artist, album.coverUrl)

    internal suspend fun lyrics(song: Song): String? = withContext(Dispatchers.IO) {
        val session = session(checkNotNull(song.dataSourceId))
        checkSongOwner(session, song)
        if ("songLyrics" !in extensions(session)) return@withContext null
        val root = session.get("getLyricsBySongId", mapOf("id" to checkNotNull(song.remoteId)))
        structuredLyricsLrc(root)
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

/** Preserve server-returned fields; sampleRate takes precedence over Navidrome samplingRate (Hz). */
internal fun navidromeAudioFields(value: JsonObject): Map<String, String> = buildMap {
    for ((wire, local) in listOf("bitRate" to "audioBitRateKbps",
        "size" to "audioSizeBytes", "suffix" to "audioFormat")) {
        value.optional(wire)?.takeIf(String::isNotBlank)?.let { put(local, it) }
    }
    fun positiveRate(key: String) = value.optional(key)?.takeIf {
        it.toDoubleOrNull()?.let { rate -> rate.isFinite() && rate > 0.0 } == true
    }
    (positiveRate("sampleRate") ?: positiveRate("samplingRate"))
        ?.let { put("audioSampleRate", it) }
}

private fun accountHash(username: String): String = MessageDigest.getInstance("SHA-256")
    .digest(username.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it.toInt() and 0xff) }

/** Opaque server + account + remote ID; catalog caches must never mix instances. */
internal fun navidromeCatalogId(sourceId: String, owner: String, remoteId: String): String =
    listOf(sourceId, owner, remoteId).joinToString(".") {
        java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(it.toByteArray(Charsets.UTF_8))
    }
internal fun decodeNavidromeCatalogId(id: String): List<String> {
    val parts = id.split('.').map { String(java.util.Base64.getUrlDecoder().decode(it), Charsets.UTF_8) }
    require(parts.size == 3 && parts.all(String::isNotBlank)) { "音乐库标识无效" }
    return parts
}
