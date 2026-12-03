/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.ui.screens.artist

import com.metrolist.android.ui.component.smoothCornerShape

import com.metrolist.android.ui.component.GlassAlertDialog
import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.luminance
import com.metrolist.android.bcmix.canvas.CanvasArtwork
import com.metrolist.android.bcmix.canvas.CanvasArtworkPlayer
import com.metrolist.android.bcmix.canvas.CanvasContentMode
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.metrolist.shared.model.AlbumItem
import com.metrolist.shared.model.PlaylistItem
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.YTItem
import com.metrolist.android.R
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.artist_latest_release
import com.metrolist.android.ui.component.LocalAppleCollectionTextColor
import com.metrolist.android.ui.component.LocalAppleHeroColor
import com.metrolist.android.ui.component.appleSubtitleColor
import com.metrolist.android.ui.utils.resize

/**
 * Apple Music style artist header: a square portrait fading into the blurred backdrop, with the
 * name and round controls on the fade, followed by the latest album as a card.
 */
@Composable
fun AppleArtistHeader(
    name: String,
    thumbnailUrl: String?,
    description: String?,
    isSubscribed: Boolean,
    latestAlbum: AlbumItem?,
    latestVideo: SongItem?,
    logoRes: Int?,
    appleArt: AppleArtistArt?,
    onPlay: (() -> Unit)?,
    onToggleSubscribe: (() -> Unit)?,
    onLatestAlbumClick: (AlbumItem) -> Unit,
    onLatestVideoClick: (SongItem) -> Unit,
    latestAlbumDetails: com.metrolist.android.topPicks.AppleAlbumDetails? = null,
    latestAlbumSaved: Boolean = false,
    onToggleLatestAlbumSave: (() -> Unit)? = null,
    onInfoClick: (() -> Unit)? = null,
    /** Artist signature from the signature API; shown after the Apple logo, before the name text. */
    signature: com.metrolist.android.signature.ArtistSignature? = null,
    modifier: Modifier = Modifier,
) {
    val onColor = LocalAppleCollectionTextColor.current.takeIf { it != Color.Unspecified } ?: Color.White
    val playBackground = appleArt?.keyColor?.let { Color(it) } ?: onColor
    val onPlayColor = if (playBackground.luminance() > 0.5f) Color.Black else Color.White
    var showInfo by rememberSaveable { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        Box(modifier = Modifier.fillMaxWidth().aspectRatio(3f / 4f)) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    .drawWithContent {
                        drawContent()
                        drawRect(
                            brush = Brush.verticalGradient(
                                0f to Color.Black,
                                0.5f to Color.Black,
                                1f to Color.Transparent,
                            ),
                            blendMode = BlendMode.DstIn,
                        )
                    },
            ) {
                AsyncImage(
                    model = (appleArt?.heroUrl ?: thumbnailUrl)?.resize(1080, 1440),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                )
                // Apple's looping clip, when the artist has one, plays where the photograph is.
                appleArt?.videoUrl?.let { url ->
                    CanvasArtworkPlayer(
                        canvas = CanvasArtwork(url = url),
                        isPlaying = true,
                        modifier = Modifier.matchParentSize(),
                        contentMode = CanvasContentMode.CROP,
                    )
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .offset(y = 64.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (logoRes != null) {
                    Image(
                        painter = painterResource(logoRes),
                        contentDescription = name,
                        colorFilter = ColorFilter.tint(onColor),
                        modifier = Modifier.requiredWidth(if (logoRes == R.drawable.channel_logo_ereus) 520.dp else 300.dp),
                    )
                } else if (appleArt?.logoUrl != null) {
                    AsyncImage(
                        model = appleArt.logoUrl,
                        contentDescription = name,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.requiredWidth(260.dp).heightIn(max = 130.dp),
                    )
                } else if (signature != null) {
                    AsyncImage(
                        model = signature.imageUrl,
                        contentDescription = name,
                        contentScale = ContentScale.Fit,
                        colorFilter = ColorFilter.tint(onColor),
                        modifier = Modifier.requiredWidth(260.dp).heightIn(max = 130.dp),
                    )
                } else {
                Text(
                    text = name,
                    fontSize = 40.sp,
                    lineHeight = 44.sp,
                    fontWeight = FontWeight.Bold,
                    color = onColor,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (onInfoClick != null || !description.isNullOrBlank()) {
                        RoundControl(size = 52.dp, onClick = { if (onInfoClick != null) onInfoClick() else showInfo = true }) {
                            Icon(
                                painter = painterResource(R.drawable.info),
                                contentDescription = null,
                                tint = onColor,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }

                    if (onPlay != null) {
                        Surface(
                            onClick = onPlay,
                            shape = CircleShape,
                            color = playBackground,
                            modifier = Modifier.size(64.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                Icon(
                                    painter = painterResource(R.drawable.bc_player_play),
                                    contentDescription = null,
                                    tint = LocalAppleHeroColor.current ?: onPlayColor,
                                    modifier = Modifier.size(40.dp),
                                )
                            }
                        }
                    }

                    if (onToggleSubscribe != null) {
                        RoundControl(size = 52.dp, onClick = onToggleSubscribe) {
                            Icon(
                                painter = painterResource(
                                    if (isSubscribed) R.drawable.star_filled else R.drawable.star_outline,
                                ),
                                contentDescription = null,
                                tint = onColor,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(72.dp))

        val cardModifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp)
        if (latestAlbum != null) {
            LatestCard(
                label = org.jetbrains.compose.resources.stringResource(com.metrolist.shared.generated.resources.Res.string.artist_latest_release),
                title = latestAlbum.title,
                explicit = latestAlbum.isExplicit || latestAlbumDetails?.explicit == true,
                subtitle = listOfNotNull(latestAlbum.year?.toString(), latestAlbumDetails?.trackCount?.let { "$it songs" }).joinToString(" • ").ifEmpty { null },
                thumbnail = latestAlbum.thumbnail,
                onColor = onColor,
                saved = latestAlbumSaved,
                onToggleSave = onToggleLatestAlbumSave,
                onClick = { onLatestAlbumClick(latestAlbum) },
                modifier = cardModifier,
            )
        } else if (latestVideo != null) {
            LatestCard(
                label = "Video mới nhất",
                title = latestVideo.title,
                explicit = latestVideo.isExplicit,
                subtitle = null,
                thumbnail = latestVideo.thumbnail,
                onColor = onColor,
                saved = false,
                onToggleSave = null,
                onClick = { onLatestVideoClick(latestVideo) },
                modifier = cardModifier,
            )
        }
    }

    if (onInfoClick == null && showInfo && !description.isNullOrBlank()) {
        GlassAlertDialog(
            onDismissRequest = { showInfo = false },
            confirmButton = {
                TextButton(onClick = { showInfo = false }) {
                    Text(stringResource(R.string.close))
                }
            },
            title = { Text(name, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = description,
                    modifier = Modifier
                        .heightIn(max = 400.dp)
                        .verticalScroll(rememberScrollState()),
                )
            },
        )
    }
}

@Composable
private fun RoundControl(
    size: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = Color.Transparent,
        modifier = Modifier.size(size).highlight(0.25f),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            content()
        }
    }
}

@Composable
private fun LatestCard(
    label: String?,
    title: String,
    explicit: Boolean,
    subtitle: String?,
    thumbnail: String?,
    onColor: Color,
    saved: Boolean,
    onToggleSave: (() -> Unit)?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = smoothCornerShape(26.dp),
        color = onColor.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, onColor.copy(alpha = 0.12f)),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                model = thumbnail?.resize(200, 200),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(104.dp).clip(smoothCornerShape(18.dp)),
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                label?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = appleSubtitleColor(),
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = onColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (explicit) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            painter = painterResource(R.drawable.ic_explicit),
                            contentDescription = null,
                            tint = onColor,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
                subtitle?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = appleSubtitleColor(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            if (onToggleSave != null) {
                // BitChord's round button: "+" to add the album to the library, a check once it is saved.
                Surface(
                    onClick = onToggleSave,
                    shape = CircleShape,
                    color = onColor.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, onColor.copy(alpha = 0.2f)),
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Icon(
                            painter = painterResource(if (saved) R.drawable.check else R.drawable.add),
                            contentDescription = null,
                            tint = onColor,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            } else {
                Surface(
                    shape = CircleShape,
                    color = onColor.copy(alpha = 0.15f),
                    modifier = Modifier.size(36.dp),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Icon(
                            painter = painterResource(R.drawable.download),
                            contentDescription = null,
                            tint = onColor,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

/** Channel pages have no albums: their sections are relabelled as popular videos and playlists. */
fun channelSectionTitle(title: String, items: List<YTItem>): String =
    when (items.firstOrNull()) {
        is PlaylistItem -> "Playlist"
        is SongItem -> "Video phổ biến"
        else -> title
    }

fun channelLogoFor(artistId: String?, name: String?): Int? {
    val id = artistId?.removePrefix("MPLA")
    return when {
        id == "UC9EnTDbvIsouypHkAhVRVmw" || name.equalsName("Jasmine Lemon") -> R.drawable.channel_logo_jasmine
        id == "UCwHrSL1grR1vatPkF8MW1hQ" || name.equalsName("ereusmixes") -> R.drawable.channel_logo_ereus
        id == "UCfF_G4dUT_TNA_I_FEa6R2Q" || name.equalsName("Armpit Hydrangea") -> R.drawable.artist_logo_custom
        else -> null
    }
}

private fun String?.equalsName(other: String): Boolean = this?.trim()?.equals(other, ignoreCase = true) == true

/** Overlay-blends a white layer over whatever is behind the control, like the Apple highlight. */
private fun Modifier.highlight(alpha: Float): Modifier = this.drawBehind {
    drawRoundRect(
        color = Color.White.copy(alpha = alpha),
        cornerRadius = CornerRadius(size.minDimension / 2f),
        blendMode = BlendMode.Overlay,
    )
}
