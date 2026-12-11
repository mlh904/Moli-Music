package com.songguomusic.app.ui.screens.library

import com.songguomusic.app.data.model.Album
import com.songguomusic.app.data.model.Artist
import com.songguomusic.app.data.model.Song
// These are the original library's grouping, first-row metadata and stable sorting rules.
internal fun localLibraryAlbums(songs: List<Song>): List<Album> =
    songs.groupBy { it.albumId }
        .map { (albumId, list) ->
            Album(
                albumId = albumId,
                name = list.first().album.ifBlank { Song.UNKNOWN_ALBUM },
                artist = list.first().displayArtist,
                songCount = list.size,
            )
        }
        .sortedWith(compareBy({ it.name.lowercase() }, { it.artist.lowercase() }))

internal fun localLibraryArtists(songs: List<Song>): List<Artist> =
    songs.groupBy { it.displayArtist }
        .map { (name, list) -> Artist(name = name, songCount = list.size) }
        .sortedBy { it.name.lowercase() }

internal fun localAlbumSongs(songs: List<Song>, albumId: Long): List<Song> =
    songs.filter { it.albumId == albumId }.sortedWith(compareBy({ it.track }, { it.title }))

internal fun localArtistSongs(songs: List<Song>, artist: String): List<Song> =
    songs.filter { it.displayArtist == artist }.sortedBy { it.title }

internal data class LocalLibraryContent(
    val songs: List<Song>,
    val album: com.songguomusic.app.data.model.CatalogAlbum? = null,
    val artist: com.songguomusic.app.data.model.CatalogArtist? = null,
)

internal fun isLocalAlbumKey(key: String?) = key?.startsWith("album:LOCAL:") == true

internal fun localCatalogAlbums(songs: List<Song>) = localLibraryAlbums(songs).map { album ->
    com.songguomusic.app.data.model.CatalogAlbum(
        source = com.songguomusic.app.data.model.MusicSource.LOCAL, id = album.albumId.toString(),
        name = album.name, artistName = album.artist, songCount = album.songCount,
        artworkUrl = songs.firstOrNull { it.albumId == album.albumId }?.let {
            it.remoteArtworkUrl ?: "content://media/external/audio/albumart/${it.albumId}"
        },
    )
}

internal fun localCatalogArtists(songs: List<Song>) = localLibraryArtists(songs).map { artist ->
    val tracks = localArtistSongs(songs, artist.name)
    com.songguomusic.app.data.model.CatalogArtist(
        source = com.songguomusic.app.data.model.MusicSource.LOCAL, id = artist.name,
        name = artist.name, songCount = artist.songCount, albumCount = tracks.map { it.albumId }.distinct().size,
        artworkUrl = tracks.firstOrNull()?.let {
            it.remoteArtworkUrl ?: "content://media/external/audio/albumart/${it.albumId}"
        },
    )
}

internal fun localLibraryContent(songs: List<Song>, catalogKey: String?): LocalLibraryContent = when {
    catalogKey == null -> LocalLibraryContent(songs)
    isLocalAlbumKey(catalogKey) -> {
        val id = catalogKey.removePrefix("album:LOCAL:")
        LocalLibraryContent(id.toLongOrNull()?.let { localAlbumSongs(songs, it) }.orEmpty(),
            album = localCatalogAlbums(songs).firstOrNull { it.id == id })
    }
    catalogKey.startsWith("artist:LOCAL:") -> {
        val id = catalogKey.removePrefix("artist:LOCAL:")
        LocalLibraryContent(localArtistSongs(songs, id), artist = localCatalogArtists(songs).firstOrNull { it.id == id })
    }
    else -> LocalLibraryContent(emptyList())
}
