package com.songguomusic.app.data.remote.catalog

import com.songguomusic.app.data.model.*
import com.songguomusic.app.data.sources.*
import javax.inject.Inject

/** Shared catalog navigation carries an opaque server/account identity, never the current tab. */
class NavidromeCatalogProvider @Inject constructor(private val repository: NavidromeRepository) : CatalogProvider {
    override val source = MusicSource.NAVIDROME
    private suspend fun identity(id: String): List<String> = decodeNavidromeCatalogId(id).also {
        repository.verifyCatalogOwner(it[0], it[1])
    }
    override suspend fun searchArtists(query: String, offset: Int, limit: Int): CatalogPage<CatalogArtist> {
        val server = repository.activeId()
        val owner = repository.owner(server)
        val rows = repository.search3(server, query, offset, limit).artists
        return CatalogPage(rows.map { repository.artistReference(server, owner, it) },
            (offset + rows.size).takeIf { rows.size == limit })
    }
    override suspend fun searchAlbums(query: String, offset: Int, limit: Int): CatalogPage<CatalogAlbum> {
        val server = repository.activeId()
        val owner = repository.owner(server)
        val rows = repository.search3(server, query, offset, limit).albums
        return CatalogPage(rows.map { repository.albumReference(server, owner, it) },
            (offset + rows.size).takeIf { rows.size == limit })
    }
    override suspend fun getArtist(artist: CatalogArtist): CatalogArtistDetail {
        val (server, _, remote) = identity(artist.id)
        val detail = repository.getArtist(server, remote)
        return CatalogArtistDetail(artist.copy(name = detail.title, albumCount = detail.albums.size))
    }
    override suspend fun getArtistAlbums(artist: CatalogArtist, offset: Int, limit: Int): CatalogPage<CatalogAlbum> {
        val (server, owner, remote) = identity(artist.id)
        val albums = repository.getArtist(server, remote).albums.map {
            CatalogAlbum(source, navidromeCatalogId(server, owner, it.id), it.name, it.artist, it.coverUrl,
                artists = listOf(artist))
        }
        return page(albums, offset, limit)
    }
    override suspend fun getArtistSongs(artist: CatalogArtist, offset: Int, limit: Int): CatalogPage<Song> {
        val (server, _, remote) = identity(artist.id)
        val songs = repository.getArtist(server, remote).albums.flatMap { repository.getAlbum(server, it.id).songs }
            .distinctBy(Song::stableKey)
        return page(songs, offset, limit)
    }
    override suspend fun getAlbum(album: CatalogAlbum): CatalogAlbumDetail {
        val (server, _, remote) = identity(album.id)
        val detail = repository.getAlbum(server, remote)
        return CatalogAlbumDetail(album.copy(name = detail.title, songCount = detail.songs.size), CatalogPage(detail.songs))
    }
    override suspend fun getAlbumSongs(album: CatalogAlbum, offset: Int, limit: Int): CatalogPage<Song> =
        page(getAlbum(album).songs.items, offset, limit)
    override suspend fun resolveSongReferences(song: Song): SongCatalogReferences {
        val refreshed = repository.getSong(song)
        return SongCatalogReferences(refreshed.catalogArtists, refreshed.catalogAlbum)
    }
    private fun <T> page(values: List<T>, offset: Int, limit: Int): CatalogPage<T> {
        val items = values.drop(offset).take(limit)
        return CatalogPage(items, (offset + items.size).takeIf { it < values.size }, values.size)
    }
}
