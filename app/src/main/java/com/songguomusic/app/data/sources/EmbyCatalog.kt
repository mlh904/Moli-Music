package com.songguomusic.app.data.sources

import kotlinx.serialization.json.*
import java.util.Locale

internal fun embyRecord(item: JsonObject): JsonObject = buildJsonObject {
    val id = embyId(item.field("Id"))
    val artist = item.rowsOf("ArtistItems").firstOrNull()
    val album = item.field("AlbumId")
    val title = item.field("Name")
    put("id", id); put("name", title); put("title", title)
    put("album", item.field("Album")); put("albumId", album)
    put("artistId", artist?.field("Id").orEmpty())
    put("artist", (item["Artists"] as? JsonArray).orEmpty().mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
        .joinToString(" / ").ifBlank { artist?.field("Name").orEmpty().ifBlank { item.field("AlbumArtist") } })
    put("coverArt", if ((item["ImageTags"] as? JsonObject)?.containsKey("Primary") == true) id else album.ifBlank { id })
    put("track", item.field("IndexNumber")); put("songCount", item.field("ChildCount"))
    put("duration", (item.field("RunTimeTicks").toLongOrNull() ?: 0L) / 10000000.0)
    put("suffix", item.field("Container"))
    if ((item["UserData"] as? JsonObject)?.field("IsFavorite") == "true") put("starred", true)
}

internal fun embyLyrics(result: JsonObject): String? {
    val lines = result.rowsOf("Lyrics").ifEmpty { result.rowsOf("Lines") }
    return lines.joinToString("\n") { line ->
        val ticks = line.field("Start").toLongOrNull() ?: line.field("StartPositionTicks").toLongOrNull()
        val centis = ticks?.div(100000)
        val prefix = if (centis == null) "" else String.format(Locale.ROOT, "[%02d:%02d.%02d]", centis / 6000, centis / 100 % 60, centis % 100)
        prefix + line.field("Text")
    }.ifBlank { result.field("Lyrics") }.takeIf { it.isNotBlank() }
}

private fun EmbySession.records(path: String, params: Map<String,String>, all: Boolean = true): List<JsonObject> {
    val result = mutableListOf<JsonObject>()
    do {
        val page = api(path, mapOf("UserId" to user, "Fields" to "ChildCount,Artists,Album,AlbumId,UserData", "Limit" to "200") + params +
            ("StartIndex" to ((params["StartIndex"]?.toIntOrNull() ?: 0) + result.size).toString()))
        if (page["Items"] !is JsonArray) embyFailure()
        val rows = page.rowsOf("Items")
        result.addAll(rows)
        if (!all || rows.isEmpty()) break
    } while (result.size < (page.field("TotalRecordCount").toIntOrNull() ?: 0))
    return result
}

internal fun EmbySession.catalog(endpoint: String, params: Map<String,String>): JsonObject {
    val root = "Users/$user"
    val items = "$root/Items"
    fun id(key: String = "id") = embyId(params.getValue(key))
    fun list(type: String, options: Map<String,String> = emptyMap(), all: Boolean = true): JsonArray {
        val path = if (type == "MusicArtist") "Artists" else items
        return JsonArray(records(path, mapOf("Recursive" to "true", "IncludeItemTypes" to type, "SortBy" to "SortName") + options, all).map(::embyRecord))
    }
    fun wrap(name: String, value: JsonElement) = JsonObject(mapOf(name to value))
    fun group(name: String, key: String, value: JsonArray) = wrap(name, wrap(key, value))
    fun playlist(key: String) = records("Playlists/$key/Items", emptyMap())
    fun write(path: String, query: Map<String,String> = emptyMap(), method: String = "POST") = api(path, query, method)
    return when (endpoint) {
        "getArtists" -> group("artists", "index", JsonArray(listOf(wrap("artist", list("MusicArtist")))))
        "getArtist" -> wrap("artist", JsonObject(embyRecord(api("$items/${id()}")) + ("album" to list("MusicAlbum", mapOf("ArtistIds" to id())))))
        "getAlbumList2" -> group("albumList2", "album", list("MusicAlbum", mapOf(
            "SortBy" to when (params["type"]) { "newest" -> "DateCreated"; "frequent" -> "PlayCount"; else -> "SortName" },
            "SortOrder" to if (params["type"] in listOf("newest", "frequent")) "Descending" else "Ascending",
            "Limit" to params.getValue("size"), "StartIndex" to (params["offset"] ?: "0")), false))
        "getAlbum" -> wrap("album", JsonObject(embyRecord(api("$items/${id()}")) + ("song" to list("Audio", mapOf("ParentId" to id(), "SortBy" to "ParentIndexNumber,IndexNumber")))))
        "getRandomSongs" -> group("randomSongs", "song", list("Audio", mapOf("SortBy" to "Random", "Limit" to params.getValue("size")), false))
        "getSong" -> wrap("song", embyRecord(api("$items/${id()}")))
        "search3" -> wrap("searchResult3", buildJsonObject {
            for ((key,type) in mapOf("song" to "Audio", "artist" to "MusicArtist", "album" to "MusicAlbum")) {
                put(key, list(type, mapOf("SearchTerm" to params.getValue("query"), "StartIndex" to params.getValue("${key}Offset"), "Limit" to params.getValue("${key}Count")), false))
            }
        })
        "getPlaylists" -> {
            val views = api("$root/Views").rowsOf("Items").filter { it.field("CollectionType") == "music" }.map { view ->
                buildJsonObject { put("id", "view:${embyId(view.field("Id"))}"); put("name", view.field("Name")) }
            }
            group("playlists", "playlist", JsonArray(views + list("Playlist")))
        }
        "getPlaylist" -> {
            val key = params.getValue("id")
            group("playlist", "entry", if (key.startsWith("view:")) list("Audio", mapOf("ParentId" to embyId(key.removePrefix("view:"))))
                else JsonArray(playlist(id()).filter { it.field("Type") == "Audio" }.map(::embyRecord)))
        }
        "getStarred2" -> group("starred2", "song", list("Audio", mapOf("Filters" to "IsFavorite")))
        "star", "unstar" -> write("$root/FavoriteItems/${id()}", method = if (endpoint == "star") "POST" else "DELETE")
        "createPlaylist" -> write("Playlists", mapOf("Name" to params.getValue("name"), "UserId" to user, "MediaType" to "Audio"))
        "deletePlaylist" -> write("Items/${id()}", method = "DELETE")
        "updatePlaylist" -> {
            val key = id("playlistId")
            if ("songIdToAdd" in params) write("Playlists/$key/Items", mapOf("Ids" to id("songIdToAdd"), "UserId" to user))
            else {
                val row = playlist(key).filter { it.field("Type") == "Audio" }.getOrNull(params.getValue("songIndexToRemove").toInt()) ?: embyFailure()
                write("Playlists/$key/Items", mapOf("EntryIds" to embyId(row.field("PlaylistItemId"))), "DELETE")
            }
        }
        else -> embyFailure()
    }
}
