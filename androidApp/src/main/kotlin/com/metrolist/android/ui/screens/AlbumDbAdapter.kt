package com.metrolist.android.ui.screens

import com.metrolist.shared.db.MusicDatabase
import com.metrolist.shared.db.entities.Album
import com.metrolist.shared.db.entities.Song
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/**
 * Local-database view of an album, shaped like the fork's AlbumWithSongs so the
 * ported album screen reads the same fields (album header, songs, like/download state).
 */
data class AlbumWithSongs(
    val album: Album,
    val songs: List<Song>,
)

/** Combines the stored album header with its songs. Emits null while the album is not stored. */
fun MusicDatabase.albumWithSongs(albumId: String): Flow<AlbumWithSongs?> =
    combine(dao().album(albumId), dao().albumSongs(albumId)) { album, songs ->
        album?.let { AlbumWithSongs(it, songs) }
    }
