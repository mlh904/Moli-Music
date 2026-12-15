package com.songguomusic.app.data.sources

import java.time.Instant
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject

/** Maps a WebDAV folder tree onto the same catalog records Navidrome/Emby feed the library UI.
 * Folders are albums (and top-level folders artists); an album's songs are its audio files,
 * recursively, so nested folders stay reachable and playable as one queue. */
internal class WebDavCatalog(private val session: WebDavSession, private val sourceName: String) {

    suspend fun catalog(endpoint: String, params: Map<String, String>): JsonObject = withContext(Dispatchers.IO) {
        when (endpoint) {
            "getArtists" -> artists()
            "getArtist" -> artist(params["id"].orEmpty())
            "getAlbumList2" -> albumList(params)
            "getAlbum" -> album(params["id"].orEmpty())
            "getSong" -> song(params["id"].orEmpty())
            "search3" -> search(params)
            "getRandomSongs" -> buildJsonObject {
                put("randomSongs", buildJsonObject {
                    put("song", JsonArray(session.tree().songs.shuffled().take(params["size"]?.toIntOrNull() ?: 50).map { songRecord(it) }))
                })
            }
            "getStarred2" -> buildJsonObject { put("starred2", buildJsonObject { put("song", JsonArray(emptyList())) }) }
            "getPlaylists" -> buildJsonObject { put("playlists", buildJsonObject { put("playlist", JsonArray(emptyList())) }) }
            "getPlaylist" -> buildJsonObject { put("playlist", buildJsonObject { put("entry", JsonArray(emptyList())) }) }
            "getLyricsBySongId" -> buildJsonObject { put("lyricsList", buildJsonObject { put("structuredLyrics", JsonArray(emptyList())) }) }
            "star", "unstar", "scrobble", "createPlaylist", "deletePlaylist", "updatePlaylist", "ping" -> JsonObject(emptyMap())
            else -> throw IllegalArgumentException("WebDAV 不支持的操作：$endpoint")
        }
    }

    private fun folderId(relative: String) = WebDavIds.encode("wdf:", relative)
    private fun coverId(folder: WebDavFolderRef): String? = folder.cover?.let { WebDavIds.encode("wdc:", session.relativePath(it.url)) }
    private fun parentOf(relative: String) = relative.substringBeforeLast('/', "")
    private fun folderName(relative: String): String =
        if (relative.isEmpty()) sourceName else WebDavSession.decodePathSegment(relative.substringAfterLast('/'))

    private fun artistRecord(folder: WebDavFolderRef, tree: WebDavTree): JsonObject = buildJsonObject {
        put("id", JsonPrimitive(folderId(folder.relativePath)))
        put("name", JsonPrimitive(folder.name))
        put("albumCount", JsonPrimitive(tree.folders.count { parentOf(it.relativePath) == folder.relativePath && it.relativePath.isNotEmpty() }.coerceAtLeast(1)))
        coverId(folder)?.let { put("coverArt", JsonPrimitive(it)) }
    }

    private fun albumRecord(folder: WebDavFolderRef): JsonObject = buildJsonObject {
        put("id", JsonPrimitive(folderId(folder.relativePath)))
        put("name", JsonPrimitive(folder.name))
        put("artist", JsonPrimitive(folderName(parentOf(folder.relativePath))))
        put("artistId", JsonPrimitive(folderId(parentOf(folder.relativePath))))
        put("songCount", JsonPrimitive(folder.songCount))
        coverId(folder)?.let { put("coverArt", JsonPrimitive(it)) }
        folder.modifiedMs?.let { put("created", JsonPrimitive(Instant.ofEpochMilli(it).toString())) }
    }

    private fun songRecord(ref: WebDavSongRef): JsonObject {
        val relative = session.relativePath(ref.entry.url)
        val cover = ref.cover?.let { WebDavIds.encode("wdc:", session.relativePath(it.url)) }
            ?: WebDavIds.encode("wde:", relative)
        return buildJsonObject {
            put("id", JsonPrimitive(WebDavIds.encode("wd:", relative)))
            put("title", JsonPrimitive(ref.entry.name.substringBeforeLast('.')))
            put("artist", JsonPrimitive(folderName(ref.folderRelative)))
            put("album", JsonPrimitive(folderName(ref.folderRelative)))
            put("albumId", JsonPrimitive(folderId(ref.folderRelative)))
            put("artistId", JsonPrimitive(folderId(parentOf(ref.folderRelative))))
            put("coverArt", JsonPrimitive(cover))
            put("suffix", JsonPrimitive(ref.entry.extension))
            ref.entry.sizeBytes?.let { put("size", JsonPrimitive(it)) }
            put("path", JsonPrimitive(WebDavSession.decodePathSegment(relative)))
            ref.entry.modifiedMs?.let { put("created", JsonPrimitive(Instant.ofEpochMilli(it).toString())) }
            val track = Regex("^\\s*(\\d{1,3})\\b").find(ref.entry.name)?.groupValues?.get(1)?.toIntOrNull()
            track?.let { put("track", JsonPrimitive(it)) }
        }
    }

    private fun topFolders(tree: WebDavTree): List<WebDavFolderRef> {
        val top = tree.folders.filter { it.relativePath.isNotEmpty() && '/' !in it.relativePath }
        return if (top.isNotEmpty()) top else tree.folders.filter { it.relativePath.isEmpty() }
    }

    private fun artists(): JsonObject {
        val tree = session.tree()
        val grouped = topFolders(tree).groupBy { folder ->
            folder.name.firstOrNull()?.uppercaseChar()?.takeIf { it in 'A'..'Z' }?.toString() ?: "#"
        }
        return buildJsonObject {
            put("artists", buildJsonObject {
                put("index", JsonArray(grouped.entries.sortedBy { it.key }.map { (letter, folders) ->
                    buildJsonObject {
                        put("name", JsonPrimitive(letter))
                        put("artist", JsonArray(folders.map { artistRecord(it, tree) }))
                    }
                }))
            })
        }
    }

    private fun artist(id: String): JsonObject {
        val relative = WebDavIds.decode(id, "wdf:") ?: ""
        val tree = session.tree()
        val folder = tree.folders.firstOrNull { it.relativePath == relative }
            ?: WebDavFolderRef(relative, folderName(relative), null, 0, null)
        val children = tree.folders.filter { it.relativePath.isNotEmpty() && parentOf(it.relativePath) == relative }
        val albums = if (children.isNotEmpty()) children else listOf(folder)
        return buildJsonObject {
            put("artist", buildJsonObject {
                artistRecord(folder, tree).forEach { (key, value) -> put(key, value) }
                put("album", JsonArray(albums.map { albumRecord(it) }))
            })
        }
    }

    private fun albumList(params: Map<String, String>): JsonObject {
        val tree = session.tree()
        val size = params["size"]?.toIntOrNull() ?: 50
        val offset = params["offset"]?.toIntOrNull() ?: 0
        val folders = when (params["type"]) {
            "newest", "recent" -> tree.folders.sortedByDescending { it.modifiedMs ?: 0L }
            "random" -> tree.folders.shuffled()
            "alphabeticalByName" -> tree.folders.sortedWith(compareBy<WebDavFolderRef> { it.relativePath.isNotEmpty() }
                .thenComparator { a, b -> WebDavFiles.naturalCompare(a.name, b.name) })
            else -> tree.folders
        }
        return buildJsonObject {
            put("albumList2", buildJsonObject {
                put("album", JsonArray(folders.drop(offset).take(size).map { albumRecord(it) }))
            })
        }
    }

    private fun album(id: String): JsonObject {
        val relative = WebDavIds.decode(id, "wdf:") ?: ""
        val tree = session.tree()
        val folder = tree.folders.firstOrNull { it.relativePath == relative }
            ?: WebDavFolderRef(relative, folderName(relative), null, 0, null)
        val songs = tree.songs.filter { song ->
            relative.isEmpty() || song.folderRelative == relative || song.folderRelative.startsWith("$relative/")
        }
        return buildJsonObject {
            put("album", buildJsonObject {
                albumRecord(folder).forEach { (key, value) -> put(key, value) }
                put("song", JsonArray(songs.map { songRecord(it) }))
            })
        }
    }

    private fun song(id: String): JsonObject {
        val relative = WebDavIds.decode(id, "wd:") ?: throw IllegalArgumentException("歌曲不存在")
        val ref = session.songByRelative(relative) ?: throw IllegalArgumentException("歌曲不存在")
        return buildJsonObject { put("song", songRecord(ref)) }
    }

    private fun search(params: Map<String, String>): JsonObject {
        val query = params["query"].orEmpty().trim()
        val songCount = params["songCount"]?.toIntOrNull() ?: 50
        val songOffset = params["songOffset"]?.toIntOrNull() ?: 0
        val tree = session.tree()
        val needle = query.lowercase(Locale.ROOT)
        val folders = if (needle.isEmpty()) emptyList() else tree.folders.filter {
            it.name.lowercase(Locale.ROOT).contains(needle) ||
                WebDavSession.decodePathSegment(it.relativePath).lowercase(Locale.ROOT).contains(needle)
        }
        val songs = session.search(query, songOffset + songCount).drop(songOffset)
        return buildJsonObject {
            put("searchResult3", buildJsonObject {
                put("artist", JsonArray(folders.take(20).map { artistRecord(it, tree) }))
                put("album", JsonArray(folders.take(20).map { albumRecord(it) }))
                put("song", JsonArray(songs.map { songRecord(it) }))
            })
        }
    }
}
