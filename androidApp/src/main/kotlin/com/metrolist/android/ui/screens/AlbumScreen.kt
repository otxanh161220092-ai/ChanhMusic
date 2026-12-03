/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.ui.screens

import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import com.metrolist.android.ui.component.appleSubtitleColor
import androidx.compose.material3.LocalContentColor
import androidx.compose.foundation.clickable
import com.metrolist.android.ui.component.GradientTopAppBar

import com.metrolist.android.ui.component.smoothCornerShape

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.background
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEachReversed
import androidx.media3.exoplayer.offline.Download
import coil3.compose.AsyncImage
import com.metrolist.shared.db.MusicDatabase
import com.metrolist.shared.state.GlobalYouTubeRepository
import com.metrolist.shared.state.AlbumLikeState
import com.metrolist.shared.listentogether.ListenTogetherRoomRole
import com.metrolist.android.bcmix.canvas.CanvasArtwork
import com.metrolist.android.topPicks.AppleAlbumCanvas
import com.metrolist.android.topPicks.toPlayerClip
import com.metrolist.android.topPicks.AppleAlbumDetails
import com.metrolist.android.playback.SongDownloadManager
import com.metrolist.android.ui.download.rememberDownloadPermissionGate
import com.metrolist.shared.api.playlistPageForPlayback
import org.koin.compose.koinInject
import androidx.compose.runtime.produceState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import com.metrolist.android.LocalListenTogetherManager
import com.metrolist.android.playback.LocalPlayerConnection
import com.metrolist.android.R
import com.metrolist.android.ui.component.AppleCollectionContainer
import com.metrolist.android.ui.component.appleCollectionContentPadding
import com.metrolist.android.ui.component.appleTopBarColors
import com.metrolist.android.ui.component.AppleCollectionHeader
import com.metrolist.android.ui.component.LocalMenuState
import com.metrolist.android.ui.component.NavigationTitle
import com.metrolist.android.ui.component.AppleTrackRow
import com.metrolist.android.ui.component.ClickableArtistText
import com.metrolist.android.ui.component.SongListItem
import com.metrolist.android.ui.component.YouTubeGridItem
import com.metrolist.android.ui.component.OriginalBackSlot
import com.metrolist.android.ui.menu.AlbumMenu
import com.metrolist.android.ui.menu.SongMenu
import com.metrolist.android.ui.utils.resize
import com.metrolist.android.LocalMiniPlayerBottomInset
import androidx.compose.runtime.collectAsState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.asPaddingValues
import com.metrolist.android.ui.screens.toAlbumItem
import com.metrolist.android.utils.makeTimeString
import com.metrolist.android.ui.component.AppleTopBarActionButtons
import com.metrolist.android.ui.component.FloatingBackState
import com.metrolist.android.viewmodels.AlbumViewModel

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AlbumScreen(
    albumId: String,
    viewModel: AlbumViewModel =
        koinViewModel(
            key = albumId,
            parameters = { parametersOf(albumId) },
        ),
    onBackClick: () -> Unit = {},
    onArtistClick: (String) -> Unit = {},
    onAlbumClick: (String) -> Unit = {},
    onAlbumArtworkClick: ((String, String) -> Unit)? = null,
) {
    val context = LocalContext.current
    val menuState = LocalMenuState.current
    val database: MusicDatabase = koinInject()
    val appleStyle = true
    val haptic = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()
    val playerConnection = LocalPlayerConnection.current ?: return
    val listenTogetherManager = LocalListenTogetherManager.current
    val listenTogetherInRoom by listenTogetherManager?.isInRoom?.collectAsState() ?: remember { mutableStateOf(false) }
    val listenTogetherRole by listenTogetherManager?.role?.collectAsState() ?: remember { mutableStateOf(ListenTogetherRoomRole.HOST) }
    val isListenTogetherGuest = listenTogetherInRoom && listenTogetherRole != ListenTogetherRoomRole.HOST

    val scope = rememberCoroutineScope()

    val isPlaying by playerConnection.isPlaying.collectAsStateWithLifecycle()
    val currentSong by playerConnection.currentSong.collectAsStateWithLifecycle()

    val albumWithSongs by database.albumWithSongs(albumId).collectAsStateWithLifecycle(initialValue = null)
    var albumLogo by remember(albumId) { mutableStateOf<com.metrolist.android.signature.AlbumLogo?>(null) }
    val logoAlbumTitle = albumWithSongs?.album?.title
    val logoArtist = albumWithSongs?.artists?.firstOrNull()?.name
    LaunchedEffect(logoAlbumTitle, logoArtist) {
        if (logoAlbumTitle != null && logoArtist != null) {
            albumLogo = com.metrolist.android.signature.SignatureApi.cachedLogo(logoAlbumTitle, logoArtist)
                ?: com.metrolist.android.signature.SignatureApi.logoFor(logoAlbumTitle, logoArtist)
        }
    }
    val playlistId = albumWithSongs?.album?.playlistId
    val albumPage by viewModel.albumPage
    val otherVersions = albumPage?.otherVersions.orEmpty()
    val hideExplicit = false  // TODO wire to v14 setting
    val hideVideoSongs = false  // TODO wire to v14 setting

    val filteredSongs =
        remember(albumWithSongs, hideExplicit, hideVideoSongs) {
            var songs = albumWithSongs?.songs ?: emptyList()
            if (hideExplicit) {
                songs = songs.filter { !it.song.explicit }
            }
            if (hideVideoSongs) {
                songs = songs.filter { !it.song.isVideo }
            }
            songs
        }

    var inSelectMode by rememberSaveable { mutableStateOf(false) }
    val selection =
        rememberSaveable(
            saver =
                listSaver<MutableList<String>, String>(
                    save = { it.toList() },
                    restore = { it.toMutableStateList() },
                ),
        ) { mutableStateListOf() }
    val onExitSelectionMode = {
        inSelectMode = false
        selection.clear()
    }
    if (inSelectMode) {
        BackHandler(onBack = onExitSelectionMode)
    }

    LaunchedEffect(filteredSongs) {
        selection.fastForEachReversed { songId ->
            if (filteredSongs.find { it.id == songId } == null) {
                selection.remove(songId)
            }
        }
    }

    val songDownloadManager: SongDownloadManager = koinInject()
    val requireDownloadNotifications = rememberDownloadPermissionGate()
    val albumDownloadedFlow = remember(albumId) { database.dao().isAlbumDownloaded(albumId) }
    val isAlbumDownloaded by albumDownloadedFlow.collectAsStateWithLifecycle(initialValue = false)

    // Apple's album motion artwork, looked up once per album. Its 3:4 rendition
    // fills the same portrait frame the still cover does; null keeps the still.
    val albumMotion by produceState<CanvasArtwork?>(null, albumWithSongs?.album?.title, appleStyle) {
        value = null
        val current = albumWithSongs ?: return@produceState
        if (!appleStyle) return@produceState
        val artist = current.artists.joinToString(", ") { it.name }
        val clip = withContext(Dispatchers.IO) {
            AppleAlbumCanvas.searchAlbum(current.album.title, artist)
        } ?: return@produceState
        value = clip.toPlayerClip().let { player ->
            clip.portraitUrl?.let { player.copy(url = it, fallbackUrl = clip.url) } ?: player
        }
    }

    // Genre, year, lossless and the editorial description from Apple, looked up once per album.
    val albumDetails by produceState<AppleAlbumDetails?>(null, albumWithSongs?.album?.title, appleStyle) {
        value = null
        val current = albumWithSongs ?: return@produceState
        if (!appleStyle) return@produceState
        val artist = current.artists.joinToString(", ") { it.name }
        value = withContext(Dispatchers.IO) { AppleAlbumCanvas.albumDetails(current.album.title, artist) }
    }

    // Apple-style footer: the artist's music videos and more albums by the same artist.
    val footerArtistId = albumWithSongs?.artists?.firstOrNull()?.id
    val footerArtistName = albumWithSongs?.artists?.firstOrNull()?.name
    val footerVideoTileWidth = (LocalConfiguration.current.screenWidthDp * 0.82f).dp
    val artistPage by produceState<com.metrolist.shared.model.ArtistPageResult?>(null, footerArtistId, appleStyle) {
        value = null
        val artistId = footerArtistId ?: return@produceState
        if (!appleStyle) return@produceState
        value = withContext(Dispatchers.IO) { runCatching { GlobalYouTubeRepository.instance.getArtist(artistId) }.getOrNull() }
    }

    AppleCollectionContainer(thumbnailUrl = albumWithSongs?.album?.thumbnailUrl, enabled = appleStyle) {
    LazyColumn(
        contentPadding = appleCollectionContentPadding(PaddingValues(bottom = LocalMiniPlayerBottomInset.current + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()), appleStyle),
    ) {
        val albumWithSongs = albumWithSongs
        if (albumWithSongs != null && albumWithSongs.songs.isNotEmpty() && appleStyle) {
            item(key = "album_header_apple") {
                val totalDuration = albumWithSongs.songs.sumOf { it.song.duration }
                val songCount =
                    pluralStringResource(
                        R.plurals.n_song,
                        albumWithSongs.songs.size,
                        albumWithSongs.songs.size,
                    )
                val metaText =
                    if (totalDuration > 0) "$songCount ${makeTimeString(totalDuration * 1000L)}" else songCount
                run {
                    AppleCollectionHeader(
                        title = albumWithSongs.album.title,
                        albumLogo = albumLogo,
                        thumbnailUrl = albumWithSongs.album.thumbnailUrl,
                        motion = albumMotion,
                        artistText = albumWithSongs.artists.joinToString(", ") { it.name },
                        metaText = metaText,
                        detailsText =
                            listOfNotNull(albumDetails?.genre, albumDetails?.year ?: albumWithSongs.album.year?.toString())
                                .joinToString(" • ")
                                .ifBlank { null },
                        lossless = albumDetails?.lossless == true,
                        description = albumDetails?.description,
                        onPlay = {
                            if (!isListenTogetherGuest) {
                                playerConnection.playQueue(albumWithSongs.songs.map { it.toPlaybackSongItem() }, 0, albumWithSongs.album.title, finite = true, playlistPage = albumPage?.playlistPageForPlayback(false))
                            }
                        },
                        onDownload = {
                            requireDownloadNotifications {
                                coroutineScope.launch {
                                    songDownloadManager.downloadAll(albumWithSongs.songs.map { it.toPlaybackSongItem() })
                                }
                            }
                        },
                        onShuffle = {
                            playerConnection.playQueue(
                                albumWithSongs.songs.shuffled().map { it.toPlaybackSongItem() },
                                0,
                                albumWithSongs.album.title,
                                finite = true,
                            )
                        },
                        onMore = {
                            menuState.show {
                                AlbumMenu(album = albumWithSongs.toAlbumItem(), onDismiss = menuState::dismiss)
                            }
                        },
                    )
                }
            }
        }

        if (albumWithSongs != null && albumWithSongs.songs.isNotEmpty()) {
            if (!appleStyle) item(key = "album_header") {
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp, bottom = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Album Thumbnail - Large centered with shadow
                    Surface(
                        modifier =
                            Modifier
                                .size(240.dp)
                                .shadow(
                                    elevation = 24.dp,
                                    shape = smoothCornerShape(3.dp),
                                    spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                                ),
                        shape = smoothCornerShape(3.dp),
                    ) {
                        AsyncImage(
                            model = albumWithSongs.album.thumbnailUrl?.resize(1080, 1080),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Album Name
                    Text(
                        text = albumWithSongs.album.title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 32.dp),
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Artist Names - Below the album name
                    ClickableArtistText(
                        artists = albumWithSongs.artists,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Normal,
                            textAlign = TextAlign.Center,
                        ),
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = Int.MAX_VALUE,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Metadata - Year first, then song count • duration
                    val totalDuration = albumWithSongs.songs.sumOf { it.song.duration }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        // Year
                        if (albumWithSongs.album.year != null) {
                            Text(
                                text = albumWithSongs.album.year.toString(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                            )
                        }

                        // Song Count • Duration
                        Text(
                            text =
                                buildString {
                                    append(
                                        pluralStringResource(
                                            R.plurals.n_song,
                                            albumWithSongs.songs.size,
                                            albumWithSongs.songs.size,
                                        ),
                                    )
                                    if (totalDuration > 0) {
                                        append(" ")
                                        append(makeTimeString(totalDuration * 1000L))
                                    }
                                },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Action Buttons Row
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // Like Button - Smaller secondary button
                        Surface(
                            onClick = {
                                albumPage?.let { AlbumLikeState.toggleAlbumLike(it.album, it.songs) {} }
                            },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.size(48.dp),
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    painter =
                                        painterResource(
                                            if (albumWithSongs.album.bookmarkedAt !=
                                                null
                                            ) {
                                                R.drawable.favorite
                                            } else {
                                                R.drawable.favorite_border
                                            },
                                        ),
                                    contentDescription = null,
                                    tint =
                                        if (albumWithSongs.album.bookmarkedAt != null) {
                                            MaterialTheme.colorScheme.error
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }

                        // Play Button - Larger primary circular button
                        Surface(
                            onClick = {
                                if (!isListenTogetherGuest) {
                                    playerConnection.playQueue(
                                        albumWithSongs.songs.map { it.toPlaybackSongItem() }, 0, albumWithSongs.album.title, finite = true, playlistPage = albumPage?.playlistPageForPlayback(false),
                                    )
                                }
                            },
                            color = MaterialTheme.colorScheme.primary,
                            shape = CircleShape,
                            modifier = Modifier.size(72.dp),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.fillMaxSize(),
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.play),
                                    contentDescription = stringResource(R.string.play),
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(32.dp),
                                )
                            }
                        }

                        // Menu Button - Smaller secondary button
                        Surface(
                            onClick = {
                                menuState.show {
                                    AlbumMenu(album = albumWithSongs.toAlbumItem(), onDismiss = menuState::dismiss)
                                }
                            },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.size(48.dp),
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.more_vert),
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                    }
                }
            }

            if (filteredSongs.isNotEmpty()) {
                itemsIndexed(
                    items = filteredSongs,
                    key = { index, song -> "${song.id}_$index" },
                ) { index, song ->
                    val onCheckedChange: (Boolean) -> Unit = {
                        if (it) {
                            selection.add(song.id)
                        } else {
                            selection.remove(song.id)
                        }
                    }

                    val rowModifier =
                            Modifier
                                .fillMaxWidth()
                                .animateItem()
                                .combinedClickable(
                                    onClick = {
                                        if (inSelectMode) {
                                            onCheckedChange(song.id !in selection)
                                        } else if (!isListenTogetherGuest) {
                                            if (song.id == currentSong?.id) {
                                                playerConnection.togglePlayPause()
                                            } else {
                                                playerConnection.playQueue(
                                                    albumWithSongs.songs.map { it.toPlaybackSongItem() }, index, albumWithSongs.album.title, finite = true, playlistPage = albumPage?.playlistPageForPlayback(false),
                                                )
                                            }
                                        }
                                    },
                                    onLongClick = {
                                        if (!inSelectMode) {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            inSelectMode = true
                                            onCheckedChange(true)
                                        }
                                    },
                                )
                    val rowTrailing: @Composable () -> Unit = {
                            if (inSelectMode) {
                                Checkbox(
                                    checked = song.id in selection,
                                    onCheckedChange = onCheckedChange,
                                )
                            } else {
                                IconButton(
                                    onClick = {
                                        menuState.show {
                                            SongMenu(song = song.toPlaybackSongItem(), isLiked = song.song.liked, onDismiss = menuState::dismiss)
                                        }
                                    },
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.more_vert),
                                        contentDescription = null,
                                    )
                                }
                            }
                    }
                    if (appleStyle) {
                        AppleTrackRow(
                            index = index + 1,
                            song = song,
                            isActive = song.id == currentSong?.id,
                            popular = albumDetails?.popular?.contains(AppleAlbumCanvas.trackKey(song.song.title)) == true,
                            modifier = rowModifier,
                            trailingContent = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = makeTimeString(song.song.duration.toLong() * 1000L),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.7f),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.End,
                                        modifier = Modifier.width(44.dp),
                                    )
                                    rowTrailing()
                                }
                            },
                        )
                    } else {
                        SongListItem(
                            song = song,
                            albumIndex = index + 1,
                            isActive = song.id == currentSong?.id,
                            isPlaying = isPlaying,
                            showInLibraryIcon = true,
                            trailingContent = { rowTrailing() },
                            modifier = rowModifier,
                        )
                    }
                }
            }

            if (appleStyle && albumWithSongs != null && albumDetails != null) {
                val details = albumDetails!!
                val totalSeconds = albumWithSongs.songs.sumOf { it.song.duration }
                val hours = totalSeconds / 3600
                val minutes = (totalSeconds % 3600) / 60
                val durationText = if (hours > 0) "$hours hour${if (hours > 1) "s" else ""} $minutes minutes" else "$minutes minutes"
                val dateText = details.releaseDateIso?.let { iso ->
                    runCatching {
                        java.time.LocalDate.parse(iso).format(
                            java.time.format.DateTimeFormatter.ofPattern("MMMM d, yyyy", java.util.Locale.ENGLISH),
                        )
                    }.getOrNull()
                }
                item(key = "apple_album_info") {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        if (details.masteredForItunes) {
                            Text(
                                text = "Apple Digital Master",
                                style = MaterialTheme.typography.bodyMedium,
                                color = appleSubtitleColor(),
                            )
                        }
                        dateText?.let {
                            Text(text = it, style = MaterialTheme.typography.bodyMedium, color = appleSubtitleColor())
                        }
                        Text(
                            text = "${albumWithSongs.songs.size} songs, $durationText",
                            style = MaterialTheme.typography.bodyMedium,
                            color = appleSubtitleColor(),
                        )
                        details.copyright?.let { line ->
                            Text(
                                text = if (line.startsWith("℗") || line.startsWith("©")) line else "℗ $line",
                                style = MaterialTheme.typography.bodyMedium,
                                color = appleSubtitleColor(),
                            )
                        }
                    }
                }
            }
            if (appleStyle && albumWithSongs != null) {
                val pageItems = artistPage?.sections?.values?.flatten().orEmpty()
                val videos = pageItems.filterIsInstance<com.metrolist.shared.model.SongItem>()
                    .filter { it.musicVideoType != null }
                    .distinctBy { it.id }
                val moreAlbums = pageItems.filterIsInstance<com.metrolist.shared.model.AlbumItem>()
                    .filter { it.id != albumWithSongs.album.id }
                    .distinctBy { it.id }
                if (videos.isNotEmpty()) {
                    item(key = "apple_footer_videos") {
                        Column(modifier = Modifier.padding(top = 24.dp)) {
                            Text(
                                text = "Music Videos",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = LocalContentColor.current,
                                modifier = Modifier.padding(horizontal = 20.dp),
                            )
                            val snapState1 = rememberLazyListState()
                            LazyRow(
                                state = snapState1,
                                flingBehavior = rememberSnapFlingBehavior(lazyListState = snapState1, snapPosition = SnapPosition.Start),
    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
) {
                                items(items = videos, key = { "footer_video_${it.id}" }) { video ->
                                    Column(
                                        modifier = Modifier
                                            .width(footerVideoTileWidth)
                                            .clickable {
                                                playerConnection.playQueue(listOf(video), 0, null)
                                            },
                                    ) {
                                        AsyncImage(
                                            model = video.thumbnail,
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .aspectRatio(16f / 9f)
                                                .clip(smoothCornerShape(10.dp)),
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = video.title,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = video.artists.joinToString(" & ") { it.name },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = appleSubtitleColor(),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                if (moreAlbums.isNotEmpty()) {
                    item(key = "apple_footer_more") {
                        Column(modifier = Modifier.padding(top = 24.dp)) {
                            Text(
                                text = "More by ${footerArtistName.orEmpty()}",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = LocalContentColor.current,
                                modifier = Modifier.padding(horizontal = 20.dp),
                            )
                            val snapState2 = rememberLazyListState()
                            LazyRow(
                                state = snapState2,
                                flingBehavior = rememberSnapFlingBehavior(lazyListState = snapState2, snapPosition = SnapPosition.Start),
    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
    horizontalArrangement = Arrangement.spacedBy(0.dp),
) {
                                items(items = moreAlbums, key = { "footer_album_${it.id}" }) { other ->
                                    YouTubeGridItem(
                                        item = other,
                                        isActive = false,
                                        isPlaying = false,
                                        thumbnailRatio = 1f,
                                        modifier = Modifier
                                            .clickable { onAlbumClick(other.id) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
            if (otherVersions.any { v -> !appleStyle || v.artists?.any { a -> a.id == footerArtistId } == true }) {
                item(key = "other_versions_title") {
                    NavigationTitle(
                        title = stringResource(R.string.other_versions),
                        modifier = Modifier.animateItem(),
                    )
                }
                item(key = "other_versions_list") {
                    val snapState3 = rememberLazyListState()
                    LazyRow(
                        state = snapState3,
                        flingBehavior = rememberSnapFlingBehavior(lazyListState = snapState3, snapPosition = SnapPosition.Start),
                        contentPadding = PaddingValues(horizontal = 14.dp),
                    ) {
                        items(
                            items = otherVersions.filter { v -> !appleStyle || v.artists?.any { a -> a.id == footerArtistId } == true }.distinctBy { it.id },
                            key = { "album_other_${it.id}" },
                        ) { item ->
                            YouTubeGridItem(
                                item = item,
                                isActive = currentSong?.album?.id == item.id,
                                isPlaying = isPlaying,
                                coroutineScope = scope,
                                modifier =
                                    Modifier
                                        .combinedClickable(
                                            onClick = { onAlbumClick(item.id) },
                                            onLongClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                menuState.show {
                                                    AlbumMenu(album = item, onDismiss = menuState::dismiss)
                                                }
                                            },
                                        ).animateItem(),
                            )
                        }
                    }
                }
            }
        } else {
            item(key = "loading") {
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    ContainedLoadingIndicator()
                }
            }
        }
    }
    }

    val appleActionsReady = appleStyle && !inSelectMode && albumWithSongs != null
    SideEffect {
        FloatingBackState.floatingActions =
            if (appleActionsReady) {
                {
                    AppleTopBarActionButtons(
                        isInLibrary = albumWithSongs?.album?.bookmarkedAt != null,
                        onAdd = {
                            albumPage?.let { AlbumLikeState.toggleAlbumLike(it.album, it.songs) {} }
                        },
                        onMore = {
                            albumWithSongs?.let { current ->
                                menuState.show {
                                    AlbumMenu(album = current.toAlbumItem(), onDismiss = menuState::dismiss)
                                }
                            }
                        },
                    )
                }
            } else {
                null
            }
    }
    DisposableEffect(Unit) {
        onDispose { FloatingBackState.floatingActions = null }
    }

    GradientTopAppBar(
        title = {
            if (inSelectMode) {
                Text(pluralStringResource(R.plurals.n_selected, selection.size, selection.size))
            } else if (!appleStyle) {
                Text(
                    text = albumWithSongs?.album?.title.orEmpty(),
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
        navigationIcon = {
            OriginalBackSlot {
            if (inSelectMode) {
                IconButton(onClick = onExitSelectionMode) {
                    Icon(
                        painter = painterResource(R.drawable.close),
                        contentDescription = null,
                    )
                }
            } else {
                IconButton(onClick = onBackClick) {
                    Icon(
                        painter = painterResource(R.drawable.arrow_back),
                        contentDescription = null,
                    )
                }
            }
        }
            },
        actions = {
            if (inSelectMode) {
                Checkbox(
                    checked = selection.size == filteredSongs.size && selection.isNotEmpty(),
                    onCheckedChange = {
                        if (selection.size == filteredSongs.size) {
                            selection.clear()
                        } else {
                            selection.clear()
                            selection.addAll(filteredSongs.map { it.id })
                        }
                    },
                )
                IconButton(
                    enabled = selection.isNotEmpty(),
                    onClick = {
                        menuState.show {
                            AlbumSelectionMenu(
                                songSelection =
                                    selection.mapNotNull { songId ->
                                        filteredSongs.find { it.id == songId }
                                    },
                                onDismiss = menuState::dismiss,
                                clearAction = onExitSelectionMode,
                            )
                        }
                    },
                ) {
                    Icon(
                        painter = painterResource(R.drawable.more_vert),
                        contentDescription = null,
                    )
                }
            }
        },
        colors = appleTopBarColors(appleStyle, albumWithSongs?.album?.thumbnailUrl),
    )
}


@Composable
private fun AlbumSelectionMenu(
    songSelection: List<com.metrolist.shared.db.entities.Song>,
    onDismiss: () -> Unit,
    clearAction: () -> Unit,
) {
    // TODO: port the full v14 selection-songs menu; for now Play / Queue the selected songs.
    val playerConnection = LocalPlayerConnection.current ?: return
    val items = songSelection.map { it.toPlaybackSongItem() }
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Text(text = stringResource(R.string.play), style = MaterialTheme.typography.titleMedium)
        Surface(onClick = {
            playerConnection.playQueue(items, 0, null, finite = true)
            clearAction()
            onDismiss()
        }) { Text(text = stringResource(R.string.play), modifier = Modifier.padding(12.dp)) }
    }
}
