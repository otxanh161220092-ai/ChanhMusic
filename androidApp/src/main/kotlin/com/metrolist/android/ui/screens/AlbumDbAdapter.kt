package com.metrolist.android.ui.screens

import com.metrolist.shared.db.MusicDatabase
import com.metrolist.shared.db.entities.AlbumEntity
import com.metrolist.shared.db.entities.ArtistEntity
import com.metrolist.shared.db.entities.Song
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/**
 * Local-database view of an album, shaped like the fork's AlbumWithSongs so the
 * ported album screen reads the same fields (album header, artists, songs).
 */
data class AlbumWithSongs(
    val album: AlbumEntity,
    val artists: List<ArtistEntity>,
    val songs: List<Song>,
)

/** Combines the stored album header with its songs. Emits null while the album is not stored. */
fun MusicDatabase.albumWithSongs(albumId: String): Flow<AlbumWithSongs?> =
    combine(dao().album(albumId), dao().albumSongs(albumId)) { stored, songs ->
        stored?.let { AlbumWithSongs(it.album, it.artists, songs) }
    }
