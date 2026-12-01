/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.ui.screens.artist

import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import com.metrolist.android.ui.theme.subtitleGrayColor

import com.metrolist.android.ui.component.GradientTopAppBar

import com.metrolist.android.ui.component.smoothCornerShape

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.produceState
import kotlinx.coroutines.Dispatchers
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.metrolist.shared.state.GlobalYouTubeRepository
import com.metrolist.shared.model.AlbumItem
import com.metrolist.shared.model.ArtistItem
import com.metrolist.shared.model.EpisodeItem
import com.metrolist.shared.model.PlaylistItem
import com.metrolist.shared.model.PodcastItem
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.WatchEndpoint
import com.metrolist.android.LocalDatabase
import com.metrolist.shared.db.entities.AlbumEntity
import kotlinx.coroutines.flow.flowOf
import com.metrolist.android.LocalArtistNameAliases
import com.metrolist.android.LocalListenTogetherManager
import com.metrolist.android.LocalPlayerAwareWindowInsets
import com.metrolist.android.LocalPlayerConnection
import com.metrolist.android.R
import com.metrolist.android.constants.AppBarHeight
import com.metrolist.android.constants.HideExplicitKey
import com.metrolist.android.constants.ShowArtistDescriptionKey
import com.metrolist.android.constants.ShowArtistSubscriberCountKey
import com.metrolist.android.constants.ShowMonthlyListenersKey
import com.metrolist.android.extensions.toMediaItem
import com.metrolist.android.models.toMediaMetadata
import com.metrolist.android.playback.queues.ListQueue
import com.metrolist.android.playback.queues.YouTubeQueue
import com.metrolist.android.ui.component.AlbumGridItem
import com.metrolist.android.ui.component.AppleCollectionContainer
import com.metrolist.android.ui.component.appleCollectionContentPadding
import com.metrolist.android.ui.component.appleTopBarColors
import com.metrolist.android.ui.component.ExpandableText
import com.metrolist.android.ui.component.HideOnScrollFAB
import com.metrolist.android.ui.component.IconButton
import com.metrolist.android.ui.component.LinkSegment
import com.metrolist.android.ui.component.LocalMenuState
import com.metrolist.android.ui.component.NavigationTitle
import com.metrolist.android.ui.component.SongListItem
import com.metrolist.android.ui.component.YouTubeGridItem
import com.metrolist.android.ui.component.YouTubeListItem
import com.metrolist.android.ui.component.shimmer.ButtonPlaceholder
import com.metrolist.android.ui.component.shimmer.ListItemPlaceHolder
import com.metrolist.android.ui.component.shimmer.ShimmerHost
import com.metrolist.android.ui.component.shimmer.TextPlaceholder
import com.metrolist.android.ui.menu.AlbumMenu
import com.metrolist.android.ui.menu.SongMenu
import com.metrolist.android.ui.menu.YouTubeAlbumMenu
import com.metrolist.android.ui.menu.YouTubeArtistMenu
import com.metrolist.android.ui.menu.YouTubePlaylistMenu
import com.metrolist.android.ui.menu.YouTubeSongMenu
import com.metrolist.android.ui.utils.backToMain
import com.metrolist.android.ui.utils.fadingEdge
import com.metrolist.android.ui.utils.isScrollingUp
import com.metrolist.android.ui.utils.resize
import com.metrolist.android.utils.ArtistNameAliases
import com.metrolist.android.utils.rememberPreference
import com.metrolist.android.viewmodels.ArtistViewModel
import com.valentinilk.shimmer.shimmer
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


private const val CUSTOM_LOGO_ARTIST_ID = "UCfF_G4dUT_TNA_I_FEa6R2Q"
private const val CUSTOM_LOGO_ARTIST_NAME = "Armpit Hydrangea"

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ArtistScreen(
    navController: NavController,
    viewModel: ArtistViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val database = LocalDatabase.current
    val menuState = LocalMenuState.current
    val haptic = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()
    val playerConnection = LocalPlayerConnection.current ?: return
    val listenTogetherManager = LocalListenTogetherManager.current
    val isGuest = listenTogetherManager?.isInRoom == true && !listenTogetherManager.isHost
    val isPlaying by playerConnection.isEffectivelyPlaying.collectAsStateWithLifecycle()
    val mediaMetadata by playerConnection.mediaMetadata.collectAsStateWithLifecycle()
    val artistPage = viewModel.artistPage
    val libraryArtist by viewModel.libraryArtist.collectAsStateWithLifecycle()
    val artistNameAliases = LocalArtistNameAliases.current
    val displayArtistName =
        ArtistNameAliases.resolve(
            artistNameAliases,
            viewModel.artistId,
            artistPage?.artist?.title ?: libraryArtist?.artist?.name.orEmpty(),
        ).ifEmpty { null }
    val librarySongs by viewModel.librarySongs.collectAsStateWithLifecycle()
    val libraryAlbums by viewModel.libraryAlbums.collectAsStateWithLifecycle()
    val isChannelSubscribed by viewModel.isChannelSubscribed.collectAsStateWithLifecycle()
    val hideExplicit by rememberPreference(key = HideExplicitKey, defaultValue = false)
    val showArtistDescription by rememberPreference(key = ShowArtistDescriptionKey, defaultValue = true)
    val showArtistSubscriberCount by rememberPreference(key = ShowArtistSubscriberCountKey, defaultValue = true)
    val showMonthlyListeners by rememberPreference(key = ShowMonthlyListenersKey, defaultValue = true)

    val lazyListState = rememberLazyListState()
    val snackbarHostState = remember { SnackbarHostState() }
    var showLocal by rememberSaveable { mutableStateOf(false) }
    val density = LocalDensity.current

    // Calculate the offset value outside of the offset lambda
    val systemBarsTopPadding = WindowInsets.systemBars.asPaddingValues().calculateTopPadding()
    val headerOffset =
        with(density) {
            -(systemBarsTopPadding + AppBarHeight).roundToPx()
        }

    val transparentAppBar by remember {
        derivedStateOf {
            lazyListState.firstVisibleItemIndex == 0 && lazyListState.firstVisibleItemScrollOffset < 100
        }
    }

    val distinctItemsBySection = remember(artistPage?.sections) {
        artistPage?.sections?.map { section ->
            section.items.distinctBy { it.id }
        } ?: emptyList()
    }

    LaunchedEffect(libraryArtist) {
        // always show local page for local artists. Show local page remote artist when offline
        showLocal = libraryArtist?.artist?.isLocal == true
    }

    val artistThumbnail = artistPage?.artist?.thumbnail ?: libraryArtist?.artist?.thumbnailUrl
    val appleStyle = true
    val browseId = viewModel.artistId
    // Apple Music's hero, logo, clip and Play colour for this artist, confirmed
    // against the page's own album and song titles (see AppleArtistArtRepository).
    var appleArt by remember(browseId) {
        mutableStateOf(browseId?.let { AppleArtistArtRepository.cached(it) })
    }
    val artistTitles = remember(artistPage) {
        artistPage?.sections?.flatMap { it.items }.orEmpty().mapNotNull { item ->
            when (item) {
                is AlbumItem -> item.title
                is SongItem -> item.title
                else -> null
            }
        }
    }
    LaunchedEffect(browseId, displayArtistName, artistTitles, showLocal) {
        if (browseId != null && artistPage != null && !showLocal && !isGuest) {
            appleArt = AppleArtistArtRepository.artFor(browseId, displayArtistName.orEmpty(), artistTitles) ?: appleArt
        }
    }
    val latestAlbum =
        remember(artistPage?.sections) {
            artistPage?.sections?.flatMap { it.items }?.filterIsInstance<AlbumItem>()?.maxByOrNull { it.year ?: Int.MIN_VALUE }
        }
    val latestAlbumFlow = remember(latestAlbum?.id) {
        latestAlbum?.id?.let { database.album(it) } ?: flowOf(null)
    }
    val latestAlbumInLibrary by latestAlbumFlow.collectAsStateWithLifecycle(initialValue = null)
    val allSectionItems = artistPage?.sections?.flatMap { it.items }.orEmpty()
    val isChannel =
        allSectionItems.isNotEmpty() &&
            allSectionItems.none { it is AlbumItem } &&
            allSectionItems.filterIsInstance<SongItem>().all { it.musicVideoType == "MUSIC_VIDEO_TYPE_UGC" }
    val channelLatestVideo = if (isChannel) allSectionItems.filterIsInstance<SongItem>().firstOrNull() else null
    val channelHasPlaylists = isChannel && artistPage?.sections?.any { it.items.firstOrNull() is PlaylistItem } == true
    val latestAlbumDetails by produceState<com.metrolist.android.topPicks.AppleAlbumDetails?>(null, latestAlbum?.id, appleStyle, isChannel) {
        value = null
        val album = latestAlbum ?: return@produceState
        if (!appleStyle || isChannel) return@produceState
        val artist = album.artists?.firstOrNull()?.name ?: displayArtistName.orEmpty()
        value = withContext(Dispatchers.IO) {
            com.metrolist.android.topPicks.AppleAlbumCanvas.albumDetails(album.title, artist)
        }
    }
    val playEndpoint = artistPage?.artist?.let { it.shuffleEndpoint ?: it.radioEndpoint }

    AppleCollectionContainer(thumbnailUrl = artistThumbnail, enabled = appleStyle) {
        LazyColumn(
            state = lazyListState,
            contentPadding = appleCollectionContentPadding(LocalPlayerAwareWindowInsets.current.asPaddingValues(), appleStyle),
        ) {
            if (artistPage == null && !showLocal) {
                item(key = "shimmer") {
                    ShimmerHost(
                        modifier =
                            Modifier
                                .offset {
                                    IntOffset(x = 0, y = headerOffset)
                                },
                    ) {
                        // Artist Image Placeholder
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(3f / 4f),
                        ) {
                            Spacer(
                                modifier =
                                    Modifier
                                        .fillMaxSize()
                                        .shimmer()
                                        .background(MaterialTheme.colorScheme.onSurface)
                                        .fadingEdge(
                                            top = systemBarsTopPadding + AppBarHeight,
                                            bottom = 200.dp,
                                        ),
                            )
                        }
                        // Artist Name and Controls Section
                        Column(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                        ) {
                            // Artist Name Placeholder
                            TextPlaceholder(
                                height = 36.dp,
                                modifier =
                                    Modifier
                                        .fillMaxWidth(0.7f)
                                        .padding(bottom = 16.dp),
                            )

                            // Buttons Row Placeholder
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                // Subscribe Button Placeholder
                                ButtonPlaceholder(
                                    modifier =
                                        Modifier
                                            .width(120.dp)
                                            .height(40.dp),
                                )

                                Spacer(modifier = Modifier.weight(1f))

                                // Right side buttons
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    // Radio Button Placeholder
                                    ButtonPlaceholder(
                                        modifier =
                                            Modifier
                                                .width(100.dp)
                                                .height(40.dp),
                                    )

                                    // Shuffle Button Placeholder
                                    Box(
                                        modifier =
                                            Modifier
                                                .size(48.dp)
                                                .shimmer()
                                                .background(
                                                    MaterialTheme.colorScheme.onSurface,
                                                    smoothCornerShape(24.dp),
                                                ),
                                    )
                                }
                            }
                        }
                        // Songs List Placeholder
                        repeat(6) {
                            ListItemPlaceHolder()
                        }
                    }
                }
            } else {
                if (appleStyle) {
                item(key = "apple_header") {
                    AppleArtistHeader(
                        name = displayArtistName ?: "Unknown",
                        thumbnailUrl = artistThumbnail,
                        description = artistPage?.description,
                        isSubscribed = isChannelSubscribed,
                        latestAlbum = if (isChannel) null else latestAlbum,
                        latestVideo = channelLatestVideo,
                        logoRes = channelLogoFor(viewModel.artistId, displayArtistName),
                        appleArt = appleArt,
                        onPlay =
                            playEndpoint?.takeIf { !showLocal && !isGuest }?.let { endpoint ->
                                { playerConnection.playQueue(YouTubeQueue(endpoint)) }
                            },
                        onToggleSubscribe = if (showLocal) null else ({ viewModel.toggleChannelSubscription() }),
                        latestAlbumDetails = latestAlbumDetails,
                        latestAlbumSaved = latestAlbumInLibrary?.album?.bookmarkedAt != null,
                        onToggleLatestAlbumSave =
                            latestAlbum?.takeIf { !isChannel && !showLocal && !isGuest }?.let { album ->
                                {
                                    database.transaction {
                                        val existing = latestAlbumInLibrary?.album
                                        if (existing != null) {
                                            update(existing.toggleLike())
                                        } else {
                                            insert(
                                                AlbumEntity(
                                                    id = album.id,
                                                    title = album.title,
                                                    year = album.year,
                                                    thumbnailUrl = album.thumbnail,
                                                    songCount = 0,
                                                    duration = 0,
                                                ).toggleLike(),
                                            )
                                        }
                                    }
                                }
                            },
                        onLatestAlbumClick = { navController.navigate("album/${it.id}") },
                        onLatestVideoClick = { video ->
                            if (!isGuest) {
                                playerConnection.playQueue(
                                    YouTubeQueue(WatchEndpoint(videoId = video.id), video.toMediaMetadata()),
                                )
                            }
                        },
                    )
                }
                } else {
                item(key = "header") {
                    val thumbnail = artistPage?.artist?.thumbnail ?: libraryArtist?.artist?.thumbnailUrl

                    Box {
                        // Artist Image with offset
                        if (thumbnail != null) {
                            Box(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(1f)
                                        .offset {
                                            IntOffset(x = 0, y = headerOffset)
                                        },
                            ) {
                                AsyncImage(
                                    model = thumbnail.resize(1200, 1200),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .align(Alignment.TopCenter)
                                            .fadingEdge(
                                                bottom = 200.dp,
                                            ),
                                )
                            }
                        }

                        // Artist Name and Controls Section - positioned at bottom of image
                        Column(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        top =
                                            if (thumbnail != null) {
                                                // Position content at the bottom part of the image
                                                // Using screen width to calculate aspect ratio height minus overlap
                                                LocalResources.current.displayMetrics.widthPixels.let { screenWidth ->
                                                    with(density) {
                                                        ((screenWidth / 1.2f) - 144).toDp()
                                                    }
                                                }
                                            } else {
                                                16.dp
                                            },
                                    ),
                        ) {
                            Column(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp),
                            ) {
                                // Artist Name (this channel shows its logo instead of the text)
                                if (viewModel.artistId == CUSTOM_LOGO_ARTIST_ID || displayArtistName.equals(CUSTOM_LOGO_ARTIST_NAME, ignoreCase = true)) {
                                    Image(
                                        painter = painterResource(R.drawable.artist_logo_custom),
                                        contentDescription = displayArtistName ?: "Unknown",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .fillMaxWidth(0.85f)
                                            .height(96.dp)
                                            .padding(bottom = 16.dp),
                                    )
                                } else {
                                    Text(
                                        text = displayArtistName ?: "Unknown",
                                        style = MaterialTheme.typography.headlineLarge,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        fontSize = 32.sp,
                                        modifier = Modifier.padding(bottom = 16.dp),
                                    )
                                }

                                // Buttons Row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    // Subscribe Button
                                    OutlinedButton(
                                        onClick = {
                                            viewModel.toggleChannelSubscription()
                                        },
                                        colors =
                                            ButtonDefaults.outlinedButtonColors(
                                                containerColor =
                                                    if (isChannelSubscribed) {
                                                        MaterialTheme.colorScheme.surface
                                                    } else {
                                                        Color.Transparent
                                                    },
                                            ),
                                        shape = smoothCornerShape(50),
                                        modifier = Modifier.height(40.dp),
                                    ) {
                                        Text(
                                            text = stringResource(if (isChannelSubscribed) R.string.subscribed else R.string.subscribe),
                                            fontSize = 14.sp,
                                            color = if (!isChannelSubscribed) MaterialTheme.colorScheme.error else LocalContentColor.current,
                                        )
                                    }

                                    Spacer(modifier = Modifier.weight(1f))

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        // Radio Button
                                        if (!showLocal && !isGuest) {
                                            artistPage?.artist?.radioEndpoint?.let { radioEndpoint ->
                                                OutlinedButton(
                                                    onClick = {
                                                        playerConnection.playQueue(YouTubeQueue(radioEndpoint))
                                                    },
                                                    shape = smoothCornerShape(50),
                                                    modifier = Modifier.height(40.dp),
                                                ) {
                                                    Icon(
                                                        painter = painterResource(R.drawable.radio),
                                                        contentDescription = null,
                                                        modifier = Modifier.size(20.dp),
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text(
                                                        text = stringResource(R.string.radio),
                                                        fontSize = 14.sp,
                                                    )
                                                }
                                            }
                                        }

                                        // Shuffle Button
                                        if (!showLocal && !isGuest) {
                                            artistPage?.artist?.shuffleEndpoint?.let { shuffleEndpoint ->
                                                IconButton(
                                                    onClick = {
                                                        playerConnection.playQueue(YouTubeQueue(shuffleEndpoint))
                                                    },
                                                    modifier =
                                                        Modifier
                                                            .size(48.dp)
                                                            .background(
                                                                MaterialTheme.colorScheme.primary,
                                                                smoothCornerShape(24.dp),
                                                            ),
                                                ) {
                                                    Icon(
                                                        painter = painterResource(R.drawable.shuffle),
                                                        contentDescription = "Shuffle",
                                                        tint = MaterialTheme.colorScheme.onPrimary,
                                                        modifier = Modifier.size(20.dp),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
                }

                // About Artist Section
                if (!showLocal && (showArtistDescription || showArtistSubscriberCount || showMonthlyListeners)) {
                    val description = artistPage?.description
                    val descriptionRuns = artistPage?.descriptionRuns
                    val subscriberCount = artistPage?.subscriberCountText
                    val monthlyListeners = artistPage?.monthlyListenerCount

                    if ((showArtistDescription && !description.isNullOrEmpty()) ||
                        (showArtistSubscriberCount && !subscriberCount.isNullOrEmpty()) ||
                        (showMonthlyListeners && !monthlyListeners.isNullOrEmpty())
                    ) {
                        item(key = "about_artist") {
                            Column(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp)
                                        .padding(bottom = 16.dp)
                                        .animateItem(),
                            ) {
                                if (showArtistDescription && (!description.isNullOrEmpty() || !descriptionRuns.isNullOrEmpty())) {
                                    Text(
                                        text = stringResource(R.string.about_artist),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(bottom = 8.dp),
                                    )
                                }

                                if (showArtistSubscriberCount && !subscriberCount.isNullOrEmpty()) {
                                    Text(
                                        text = subscriberCount,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = subtitleGrayColor(),
                                        modifier = Modifier.padding(bottom = 4.dp),
                                    )
                                }

                                if (showMonthlyListeners && !monthlyListeners.isNullOrEmpty()) {
                                    Text(
                                        text = monthlyListeners,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = subtitleGrayColor(),
                                        modifier =
                                            Modifier.padding(
                                                bottom =
                                                    if (showArtistDescription &&
                                                        !description.isNullOrEmpty()
                                                    ) {
                                                        8.dp
                                                    } else {
                                                        0.dp
                                                    },
                                            ),
                                    )
                                }

                                if (showArtistDescription && (!description.isNullOrEmpty() || !descriptionRuns.isNullOrEmpty())) {
                                    ExpandableText(
                                        text = description.orEmpty(),
                                        runs =
                                            descriptionRuns?.map {
                                                LinkSegment(
                                                    text = it.text,
                                                    url = it.navigationEndpoint?.urlEndpoint?.url,
                                                )
                                            },
                                        collapsedMaxLines = 3,
                                    )
                                }
                            }
                        }
                    }
                }

                // Show loading shimmer for sections when API hasn't returned yet
                if (artistPage == null && !showLocal) {
                    item(key = "section_shimmer") {
                        ShimmerHost {
                            repeat(4) { ListItemPlaceHolder() }
                        }
                    }
                }

                if (showLocal) {
                    if (librarySongs.isNotEmpty()) {
                        item(key = "local_songs_title") {
                            NavigationTitle(
                                title = stringResource(R.string.songs),
                                modifier = Modifier.animateItem(),
                                onClick = {
                                    navController.navigate("artist/${viewModel.artistId}/songs")
                                },
                            )
                        }

                        val filteredLibrarySongs =
                            if (hideExplicit) {
                                librarySongs.filter { !it.song.explicit }
                            } else {
                                librarySongs
                            }
                        itemsIndexed(
                            items = filteredLibrarySongs,
                            key = { index, item -> "local_song_${item.id}_$index" },
                        ) { index, song ->
                            SongListItem(
                                song = song,
                                showInLibraryIcon = true,
                                isActive = song.id == mediaMetadata?.id,
                                isPlaying = isPlaying,
                                trailingContent = {
                                    IconButton(
                                        onClick = {
                                            menuState.show {
                                                SongMenu(
                                                    originalSong = song,
                                                    onDismiss = menuState::dismiss,
                                                )
                                            }
                                        },
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.more_vert),
                                            contentDescription = null,
                                        )
                                    }
                                },
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .combinedClickable(
                                            onClick = {
                                                if (!isGuest) {
                                                    if (song.id == mediaMetadata?.id) {
                                                        playerConnection.togglePlayPause()
                                                    } else {
                                                        playerConnection.playQueue(
                                                            ListQueue(
                                                                title = displayArtistName ?: "Unknown Artist",
                                                                items = librarySongs.map { it.toMediaItem() },
                                                                startIndex = index,
                                                            ),
                                                        )
                                                    }
                                                }
                                            },
                                            onLongClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                menuState.show {
                                                    SongMenu(
                                                        originalSong = song,
                                                        onDismiss = menuState::dismiss,
                                                    )
                                                }
                                            },
                                        ).animateItem(),
                            )
                        }
                    }

                    if (libraryAlbums.isNotEmpty()) {
                        item(key = "local_albums_title") {
                            NavigationTitle(
                                title = stringResource(R.string.albums),
                                modifier = Modifier.animateItem(),
                                onClick = {
                                    navController.navigate("artist/${viewModel.artistId}/albums")
                                },
                            )
                        }

                        item(key = "local_albums_list") {
                            val filteredLibraryAlbums =
                                if (hideExplicit) {
                                    libraryAlbums.filter { !it.album.explicit }
                                } else {
                                    libraryAlbums
                                }
                            val snapState33 = rememberLazyListState()
                            LazyRow(
                                state = snapState33,
                                flingBehavior = rememberSnapFlingBehavior(lazyListState = snapState33, snapPosition = SnapPosition.Start),
                                
                                contentPadding = PaddingValues(horizontal = 14.dp),
                            ) {
                                items(
                                    items = filteredLibraryAlbums,
                                    key = { "local_album_${it.id}_${filteredLibraryAlbums.indexOf(it)}" },
                                ) { album ->
                                    AlbumGridItem(
                                        album = album,
                                        isActive = mediaMetadata?.album?.id == album.id,
                                        isPlaying = isPlaying,
                                        coroutineScope = coroutineScope,
                                        modifier =
                                            Modifier
                                                .combinedClickable(
                                                    onClick = {
                                                        navController.navigate("album/${album.id}")
                                                    },
                                                    onLongClick = {
                                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        menuState.show {
                                                            AlbumMenu(
                                                                originalAlbum = album,
                                                                onDismiss = menuState::dismiss,
                                                            )
                                                        }
                                                    },
                                                ).animateItem(),
                                    )
                                }
                            }
                        }
                    }
                } else {
                    artistPage?.sections?.forEachIndexed { index, section ->
                        if (isChannel && section.items.firstOrNull() is SongItem) {
                            val videos = section.items.filterIsInstance<SongItem>()
                            val playVideo: (SongItem) -> Unit = { video ->
                                if (!isGuest) {
                                    playerConnection.playQueue(
                                        YouTubeQueue(WatchEndpoint(videoId = video.id), video.toMediaMetadata()),
                                    )
                                }
                            }
                            val openVideos: (() -> Unit)? =
                                section.moreEndpoint?.let { endpoint ->
                                    {
                                        navController.navigate(
                                            "artist/${viewModel.artistId}/items?browseId=${endpoint.browseId}?params=${endpoint.params}",
                                        )
                                    }
                                }
                            item(key = "channel_popular_${section.title}") {
                                NavigationTitle(title = "Video phổ biến", modifier = Modifier.animateItem(), onClick = openVideos)
                                ChannelVideoPager(videos = videos, onPlay = playVideo)
                            }
                            if (!channelHasPlaylists) {
                                item(key = "channel_all_videos_${section.title}") {
                                    NavigationTitle(title = "Video", modifier = Modifier.animateItem(), onClick = openVideos)
                                    ChannelVideoCarousel(videos = videos, onPlay = playVideo)
                                }
                            }
                            return@forEachIndexed
                        }
                        if (section.items.isNotEmpty()) {
                            item(key = "section_${section.title}") {
                                NavigationTitle(
                                    title = if (isChannel) channelSectionTitle(section) else section.title,
                                    modifier = Modifier.animateItem(),
                                    onClick =
                                        section.moreEndpoint?.let {
                                            {
                                                navController.navigate(
                                                    "artist/${viewModel.artistId}/items?browseId=${it.browseId}?params=${it.params}",
                                                )
                                            }
                                        },
                                )
                            }
                        }

                        if ((section.items.firstOrNull() as? SongItem)?.album != null) {
                            items(
                                items = distinctItemsBySection.getOrNull(index) ?: section.items,
                                key = { "youtube_song_${it.id}" },
                            ) { song ->
                                YouTubeListItem(
                                    item = song as SongItem,
                                    isActive = mediaMetadata?.id == song.id,
                                    isPlaying = isPlaying,
                                    trailingContent = {
                                        IconButton(
                                            onClick = {
                                                menuState.show {
                                                    YouTubeSongMenu(
                                                        song = song,
                                                        onDismiss = menuState::dismiss,
                                                    )
                                                }
                                            },
                                        ) {
                                            Icon(
                                                painter = painterResource(R.drawable.more_vert),
                                                contentDescription = null,
                                            )
                                        }
                                    },
                                    modifier =
                                        Modifier
                                            .padding(horizontal = 6.dp)
                                            .combinedClickable(
                                                onClick = {
                                                    if (!isGuest) {
                                                        if (song.id == mediaMetadata?.id) {
                                                            playerConnection.togglePlayPause()
                                                        } else {
                                                            playerConnection.playQueue(
                                                                YouTubeQueue(
                                                                    WatchEndpoint(videoId = song.id),
                                                                    song.toMediaMetadata(),
                                                                ),
                                                            )
                                                        }
                                                    }
                                                },
                                                onLongClick = {
                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    menuState.show {
                                                        YouTubeSongMenu(
                                                            song = song,
                                                            onDismiss = menuState::dismiss,
                                                        )
                                                    }
                                                },
                                            ).animateItem(),
                                )
                            }
                        } else {
                            item(key = "section_list_${section.title}") {
                                val snapState34 = rememberLazyListState()
                                LazyRow(
                                    state = snapState34,
                                    flingBehavior = rememberSnapFlingBehavior(lazyListState = snapState34, snapPosition = SnapPosition.Start),
                                    
                                    contentPadding = PaddingValues(horizontal = 14.dp),
                                ) {
                                    items(
                                        items = distinctItemsBySection.getOrNull(index) ?: section.items,
                                        key = { "youtube_album_${it.id}" },
                                    ) { item ->
                                        YouTubeGridItem(
                                            item = item,
                                            isActive =
                                                when (item) {
                                                    is SongItem -> mediaMetadata?.id == item.id
                                                    is AlbumItem -> mediaMetadata?.album?.id == item.id
                                                    else -> false
                                                },
                                            isPlaying = isPlaying,
                                            coroutineScope = coroutineScope,
                                            thumbnailRatio = 1f, // Use square thumbnails for all items in horizontal scroll
                                            modifier =
                                                Modifier
                                                    .combinedClickable(
                                                        onClick = {
                                                            when (item) {
                                                                is SongItem -> {
                                                                    if (!isGuest) {
                                                                        playerConnection.playQueue(
                                                                            YouTubeQueue(
                                                                                WatchEndpoint(videoId = item.id),
                                                                                item.toMediaMetadata(),
                                                                            ),
                                                                        )
                                                                    }
                                                                }

                                                                is AlbumItem -> {
                                                                    navController.navigate("album/${item.id}")
                                                                }

                                                                is ArtistItem -> {
                                                                    navController.navigate("artist/${item.id}")
                                                                }

                                                                is PlaylistItem -> {
                                                                    navController.navigate("online_playlist/${item.id}")
                                                                }

                                                                is PodcastItem -> {
                                                                    navController.navigate("online_podcast/${item.id}")
                                                                }

                                                                is EpisodeItem -> {
                                                                    if (!isGuest) {
                                                                        playerConnection.playQueue(
                                                                            YouTubeQueue(
                                                                                WatchEndpoint(videoId = item.id),
                                                                                item.toMediaMetadata(),
                                                                            ),
                                                                        )
                                                                    }
                                                                }
                                                            }
                                                        },
                                                        onLongClick = {
                                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                            menuState.show {
                                                                when (item) {
                                                                    is SongItem -> {
                                                                        YouTubeSongMenu(
                                                                            song = item,
                                                                            onDismiss = menuState::dismiss,
                                                                        )
                                                                    }

                                                                    is AlbumItem -> {
                                                                        YouTubeAlbumMenu(
                                                                            albumItem = item,
                                                                            onDismiss = menuState::dismiss,
                                                                        )
                                                                    }

                                                                    is ArtistItem -> {
                                                                        YouTubeArtistMenu(
                                                                            artist = item,
                                                                            onDismiss = menuState::dismiss,
                                                                        )
                                                                    }

                                                                    is PlaylistItem -> {
                                                                        YouTubePlaylistMenu(
                                                                            playlist = item,
                                                                            coroutineScope = coroutineScope,
                                                                            onDismiss = menuState::dismiss,
                                                                        )
                                                                    }

                                                                    is PodcastItem -> {
                                                                        YouTubePlaylistMenu(
                                                                            playlist = item.asPlaylistItem(),
                                                                            coroutineScope = coroutineScope,
                                                                            onDismiss = menuState::dismiss,
                                                                        )
                                                                    }

                                                                    is EpisodeItem -> {
                                                                        YouTubeSongMenu(
                                                                            song = item.asSongItem(),
                                                                            onDismiss = menuState::dismiss,
                                                                        )
                                                                    }
                                                                }
                                                            }
                                                        },
                                                    ).animateItem(),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        val isScrollingUp = lazyListState.isScrollingUp()
        val showLocalFab = librarySongs.isNotEmpty() && libraryArtist?.artist?.isLocal != true

        // Library/Local Toggle FAB
        HideOnScrollFAB(
            visible = showLocalFab && !appleStyle,
            lazyListState = lazyListState,
            icon = if (showLocal) R.drawable.language else R.drawable.library_music,
            onClick = {
                showLocal = showLocal.not()
                if (!showLocal && artistPage == null) viewModel.fetchArtistsFromYTM()
            },
        )

        // Play All FAB (Stacked above Library/Local FAB if visible)
        val canPlayAll =
            !isGuest && (
                (showLocal && librarySongs.isNotEmpty()) ||
                    (
                        !showLocal && artistPage?.sections?.any {
                            (it.items.firstOrNull() as? SongItem)?.album != null
                        } == true
                    )
            )

        if (canPlayAll) {
            androidx.compose.animation.AnimatedVisibility(
                visible = isScrollingUp,
                enter = androidx.compose.animation.slideInVertically { it * 2 },
                exit = androidx.compose.animation.slideOutVertically { it * 2 },
                modifier =
                    Modifier
                        .align(Alignment.BottomEnd)
                        .windowInsetsPadding(
                            LocalPlayerAwareWindowInsets.current
                                .only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal),
                        )
                        // Add padding to position it above the other FAB (56dp height + 16dp padding + 8dp spacing)
                        // If the other FAB is visible.
                        .padding(bottom = if (showLocalFab) 64.dp else 0.dp),
            ) {
                val onPlayAllClick: () -> Unit = {
                    if (!isGuest) {
                        if (showLocal) {
                            if (librarySongs.isNotEmpty()) {
                                playerConnection.playQueue(
                                    ListQueue(
                                        title = displayArtistName ?: "Unknown Artist",
                                        items = librarySongs.map { it.toMediaItem() },
                                    ),
                                )
                            }
                        } else if (artistPage != null) {
                            val songSection =
                                artistPage.sections.find { section ->
                                    (section.items.firstOrNull() as? SongItem)?.album != null
                                }

                            val moreEndpoint = songSection?.moreEndpoint
                            if (moreEndpoint != null) {
                                coroutineScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                                    val result = GlobalYouTubeRepository.instance.artistItems(moreEndpoint).getOrNull()
                                    withContext(kotlinx.coroutines.Dispatchers.Main) {
                                        if (result != null && result.items.isNotEmpty()) {
                                            val songs = result.items.filterIsInstance<SongItem>().map { it.toMediaItem() }
                                            playerConnection.playQueue(
                                                ListQueue(
                                                    title = displayArtistName ?: artistPage.artist.title,
                                                    items = songs,
                                                ),
                                            )
                                        } else {
                                            // Fallback to loaded items
                                            val songs = songSection.items.filterIsInstance<SongItem>().map { it.toMediaItem() }
                                            if (songs.isNotEmpty()) {
                                                playerConnection.playQueue(
                                                    ListQueue(
                                                        title = displayArtistName ?: artistPage.artist.title,
                                                        items = songs,
                                                    ),
                                                )
                                            }
                                        }
                                    }
                                }
                            } else if (songSection != null) {
                                // Use loaded items if no more endpoint
                                val songs = songSection.items.filterIsInstance<SongItem>().map { it.toMediaItem() }
                                playerConnection.playQueue(
                                    ListQueue(
                                        title = displayArtistName ?: artistPage.artist.title,
                                        items = songs,
                                    ),
                                )
                            } else {
                                // Fallback to shuffle endpoint (stripped) if no song section found
                                val shuffleEndpoint = artistPage.artist.shuffleEndpoint
                                if (shuffleEndpoint != null) {
                                    val endpoint =
                                        if (shuffleEndpoint.playlistId != null) {
                                            WatchEndpoint(
                                                playlistId = shuffleEndpoint.playlistId,
                                                params = null, // Remove shuffle params to play in order
                                                videoId = null, // Ensure videoId is null to start from beginning of playlist
                                            )
                                        } else {
                                            shuffleEndpoint
                                        }
                                    playerConnection.playQueue(YouTubeQueue(endpoint))
                                }
                            }
                        }
                    }
                }

                if (!appleStyle && showLocalFab) {
                    androidx.compose.material3.SmallFloatingActionButton(
                        modifier = Modifier.padding(16.dp).offset(x = (-4).dp), // Align center with standard FAB (56dp vs 48dp)
                        onClick = onPlayAllClick,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.play),
                            contentDescription = "Play All",
                        )
                    }
                } else if (!appleStyle) {
                    androidx.compose.material3.FloatingActionButton(
                        modifier = Modifier.padding(16.dp),
                        onClick = onPlayAllClick,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.play),
                            contentDescription = "Play All",
                            modifier = Modifier.size(32.dp),
                        )
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier =
                Modifier
                    .windowInsetsPadding(LocalPlayerAwareWindowInsets.current)
                    .align(Alignment.BottomCenter),
        )
    }

    GradientTopAppBar(
        title = { if (!transparentAppBar) Text(displayArtistName.orEmpty()) },
        navigationIcon = {
                com.metrolist.android.ui.component.OriginalBackSlot {
            IconButton(
                onClick = navController::navigateUp,
                onLongClick = navController::backToMain,
            ) {
                Icon(
                    painterResource(R.drawable.arrow_back),
                    contentDescription = null,
                )
            }
        }
            },
        actions = {
            IconButton(
                onClick = {
                    viewModel.artistPage?.artist?.shareLink?.let { link ->
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("Artist Link", link)
                        clipboard.setPrimaryClip(clip)
                        Toast.makeText(context, R.string.link_copied, Toast.LENGTH_SHORT).show()
                    }
                },
            ) {
                Icon(
                    painterResource(R.drawable.link),
                    contentDescription = null,
                )
            }
        },
        colors =
            when {
                appleStyle -> appleTopBarColors(enabled = true, thumbnailUrl = artistThumbnail)
                transparentAppBar -> TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                else -> TopAppBarDefaults.topAppBarColors()
            },
    )
}
