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

/**
 * Converts a stored song to the SongItem the player queue takes. Duration is stored in
 * seconds and SongItem.duration is milliseconds, so it is multiplied by 1000.
 */
fun Song.toPlaybackSongItem(): com.metrolist.shared.model.SongItem =
    com.metrolist.shared.model.SongItem(
        id = song.id,
        title = song.title,
        thumbnail = song.thumbnailUrl,
        artists = artists.map { com.metrolist.shared.model.ArtistTiny(id = it.id, name = it.name, thumbnail = it.thumbnailUrl) },
        album = song.albumId?.let { com.metrolist.shared.model.AlbumTiny(id = it, name = song.albumName.orEmpty()) },
        duration = if (song.duration >= 0) song.duration * 1000L else null,
        isExplicit = song.explicit,
        year = song.year,
    )

fun AlbumWithSongs.toAlbumItem(): com.metrolist.shared.model.AlbumItem =
    com.metrolist.shared.model.AlbumItem(
        id = album.id,
        title = album.title,
        thumbnail = album.thumbnailUrl,
        artists = artists.map { com.metrolist.shared.model.ArtistTiny(id = it.id, name = it.name) },
        year = album.year?.toString(),
        playlistId = album.playlistId,
    )
