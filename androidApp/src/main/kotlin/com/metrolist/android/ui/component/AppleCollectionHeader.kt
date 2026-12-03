/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.ui.component
import androidx.compose.ui.graphics.lerp
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width

import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.kyant.backdrop.backdrops.layerBackdrop
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.foundation.background
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.metrolist.android.R
import com.metrolist.android.ui.utils.resize

/** Text and icon color for the Apple collection content; [Color.Unspecified] outside that layout. */
val LocalAppleCollectionTextColor = compositionLocalOf { Color.Unspecified }

/** Shared "is the backdrop behind the collection light?" flag, written by the header's buttons and read by list rows. */
val LocalAppleBackdropIsLight = compositionLocalOf<androidx.compose.runtime.MutableState<Boolean>?> { null }

/** Page background color of the current Apple collection (artwork hero color), provided by [AppleCollectionContainer]. */
val LocalAppleHeroColor = compositionLocalOf<Color?> { null }

/** Black over bright artwork, white over dark, so text and icons stay readable on the backdrop. */
@Composable
fun rememberAppleTextColor(thumbnailUrl: String?, pageColorOverride: Color? = null): Color {
    val pageIsDark = (pageColorOverride ?: MaterialTheme.colorScheme.background).luminance() < 0.5f
    if (pageIsDark) return Color.White
    // Light pages: the background color pushed 80% toward black.
    return lerp(rememberAppleHeroColor(thumbnailUrl), Color.Black, 0.8f)
}

/** Secondary text color: the theme's secondary outside Apple collections, a softened text color inside. */
@Composable
fun appleSubtitleColor(): Color {
    val text = LocalAppleCollectionTextColor.current
    if (text == Color.Unspecified) return MaterialTheme.colorScheme.secondary
    // Small text takes the background color: pushed 90% toward white on dark pages, 80% toward black on light ones.
    LocalAppleHeroColor.current?.let { hero ->
        val pageIsDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
        return if (pageIsDark) lerp(hero, Color.White, 0.9f) else lerp(hero, Color.Black, 0.8f)
    }
    // Black on light backdrop, warm ivory on dark, sampled from the real pixels behind the list.
    val backdropIsLight = LocalAppleBackdropIsLight.current?.value ?: (text == Color.Black)
    return if (backdropIsLight) Color.Black else Color(0xFFF7F0E1)
}

/** Transparent top bar whose content follows the artwork brightness in Apple style. */
@Composable
fun appleTopBarColors(enabled: Boolean, thumbnailUrl: String?): TopAppBarColors {
    if (!enabled) return TopAppBarDefaults.topAppBarColors()
    val textColor = rememberAppleTextColor(thumbnailUrl)
    return TopAppBarDefaults.topAppBarColors(
        containerColor = Color.Transparent,
        scrolledContainerColor = Color.Transparent,
        navigationIconContentColor = textColor,
        titleContentColor = textColor,
        actionIconContentColor = textColor,
    )
}

/** Drops the top inset in Apple style so the artwork runs under the status bar and top bar. */
@Composable
fun appleCollectionContentPadding(base: PaddingValues, enabled: Boolean): PaddingValues {
    if (!enabled) return base
    val direction = LocalLayoutDirection.current
    return PaddingValues(
        start = base.calculateLeftPadding(direction),
        end = base.calculateRightPadding(direction),
        bottom = base.calculateBottomPadding(),
    )
}

/** Page background for Apple style collections: artwork color fading into the page background. */
/** Hero (page background) color for an Apple collection, derived from its artwork. */
@Composable
fun rememberAppleHeroColor(artworkUrl: String?, pageColorOverride: Color? = null): Color {
    val artColor by if (pageColorOverride != null) rememberArtistArtColor(artworkUrl?.resize(100, 100)) else rememberArtworkColor(artworkUrl?.resize(100, 100))
    // Fixed-page collections (artist) take the artwork colour itself, never the theme.
    if (pageColorOverride != null) return artColor ?: Color(0xFF2B2B2B)
    val dominant = false  // was CollectionDominantBackgroundKey (default false); wire to settings later
    val pageColor = pageColorOverride ?: MaterialTheme.colorScheme.background
    // Dark pages pull the cover colour toward black and light pages toward white, so it sits comfortably.
    val pageIsDark = pageColor.luminance() < 0.5f
    return when {
        artColor == null -> MaterialTheme.colorScheme.surfaceVariant
        !dominant -> if (pageIsDark) lerp(artColor!!, Color.White, 0.2f) else artColor!!
        pageIsDark -> lerp(artColor!!, Color.Black, 0.5f)
        else -> lerp(artColor!!, Color.White, 0.35f)
    }
}

@Composable
fun rememberAppleCollectionBrush(artworkUrl: String?, pageColorOverride: Color? = null): Brush {
    val heroColor = rememberAppleHeroColor(artworkUrl, pageColorOverride)
    val pageColor = pageColorOverride ?: MaterialTheme.colorScheme.background
    return remember(heroColor, pageColor) {
        Brush.verticalGradient(
            0f to heroColor,
            0.85f to heroColor,
            1f to pageColor,
        )
    }
}

/**
 * Full-screen container for an Apple style collection: blurred artwork over the collection
 * gradient, with [content] (usually the list) drawn on top in the same offscreen layer so
 * highlight buttons blend with it.
 */
@Composable
fun AppleCollectionContainer(
    thumbnailUrl: String?,
    /** Fixed page colour (e.g. artist pages), so the app theme never changes the background. */
    pageColor: Color? = null,
    /** Whether the blurred artwork photo is drawn over the colour gradient. */
    showArtwork: Boolean = true,
    /** Apple's motion artwork for the album, played in place of the still cover when found. */
    motion: com.metrolist.android.bcmix.canvas.CanvasArtwork? = null,
    enabled: Boolean,
    /** Records only the artwork background (never the top bar), so top buttons can sample it. */
    backdrop: com.kyant.backdrop.backdrops.LayerBackdrop? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val brush = rememberAppleCollectionBrush(thumbnailUrl, pageColor)
    Box(modifier = Modifier.fillMaxSize().then(if (enabled) Modifier.appleCollectionBackground(brush) else Modifier)) {
        if (enabled) {
            val textColor = rememberAppleTextColor(thumbnailUrl, pageColor)
            val backdropIsLight = remember { mutableStateOf(false) }
            val heroColor = rememberAppleHeroColor(thumbnailUrl, pageColor)
            CompositionLocalProvider(
                LocalAppleHeroColor provides heroColor,
                LocalAppleCollectionTextColor provides textColor,
                LocalContentColor provides textColor,
                LocalAppleBackdropIsLight provides backdropIsLight,
            ) {
                if (backdrop != null) {
                    Box(Modifier.fillMaxSize().layerBackdrop(backdrop)) { AppleCollectionBackdrop(thumbnailUrl) }
                } else if (showArtwork) {
                    AppleCollectionBackdrop(thumbnailUrl)
                }
                content()
            }
        } else {
            content()
        }
    }
}

/**
 * Background for an Apple style collection. The offscreen layer makes highlight buttons blend
 * with the artwork and gradient behind them instead of with the empty surface.
 */
fun Modifier.appleCollectionBackground(brush: Brush): Modifier =
    this.graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }.background(brush)

/** Overlay-blends a white layer over whatever is already drawn behind the control. */
private fun Modifier.screenHighlight(alpha: Float): Modifier = this.drawBehind {
    drawRoundRect(
        color = Color.White.copy(alpha = alpha),
        cornerRadius = CornerRadius(size.minDimension / 2f),
        blendMode = BlendMode.Overlay,
    )
}

/** Blurred artwork covering the whole collection screen, fading out toward the bottom. */
@Composable
fun BoxScope.AppleCollectionBackdrop(thumbnailUrl: String?) {
    val dominant = false  // was CollectionDominantBackgroundKey (default false); wire to settings later
    if (dominant) return
    AsyncImage(
        model = thumbnailUrl?.resize(200, 200),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .matchParentSize()
            .clipToBounds()
            .blur(130.dp, BlurredEdgeTreatment.Unbounded)
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                // Darkens the blurred artwork a little for every Apple style collection
                drawRect(color = Color.Black.copy(alpha = 0.25f))
                drawRect(
                    brush = Brush.verticalGradient(
                        0f to Color.Black,
                        0.45f to Color.Black,
                        1f to Color.Transparent,
                    ),
                    blendMode = BlendMode.DstIn,
                )
            },
    )
}

/**
 * Picks a title font from the artwork's mood and the title length. Each mood has a short list of
 * candidates; titles with Vietnamese diacritics skip any font whose glyphs don't cover them.
 */
/**
 * Bigger type for shorter titles, capped so the longest word still fits on one line. Breaking a word
 * across lines reads as a bug, so the word length matters as much as the total length.
 */
/**
 * Apple Music style collection header (album, playlist), replicating the reference layout: square
 * artwork fading into the page, centred bold title, grey artist and meta lines, a row of round
 * side buttons around a solid white Play pill, then the description.
 */
@Composable
fun AppleCollectionHeader(
    motion: com.metrolist.android.bcmix.canvas.CanvasArtwork? = null,
    title: String,
    thumbnailUrl: String?,
    artistText: String?,
    metaText: String?,
    onPlay: () -> Unit,
    onMore: () -> Unit,
    modifier: Modifier = Modifier,
    onDownload: (() -> Unit)? = null,
    description: String? = null,
    onShuffle: (() -> Unit)? = null,
    onArtistClick: (() -> Unit)? = null,
    /** "Genre • Year", shown above the song count and duration line. */
    detailsText: String? = null,
    /** Shows the lossless mark next to [detailsText]. */
    lossless: Boolean = false,
    /** Album title logo from the signature API; drawn in place of the title text when present. */
    albumLogo: com.metrolist.android.signature.AlbumLogo? = null,
) {
    val fill = Color.White.copy(alpha = 0.18f)
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(3f / 4f)
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    .drawWithContent {
                        drawContent()
                        drawRect(
                            brush = Brush.verticalGradient(0f to Color.Black, 0.7f to Color.Black, 1f to Color.Transparent),
                            blendMode = BlendMode.DstIn,
                        )
                    },
        ) {
            AsyncImage(
                model = thumbnailUrl?.resize(900, 1200),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
            motion?.let { clip ->
                com.metrolist.android.bcmix.canvas.CanvasArtworkPlayer(
                    canvas = clip,
                    isPlaying = true,
                    modifier = Modifier.matchParentSize(),
                    contentMode = com.metrolist.android.bcmix.canvas.CanvasContentMode.CROP,
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (albumLogo != null) {
            AsyncImage(
                model = albumLogo.imageUrl,
                contentDescription = title,
                contentScale = ContentScale.Fit,
                colorFilter = ColorFilter.tint(Color.White),
                modifier = Modifier.padding(horizontal = 24.dp).requiredWidth(280.dp).heightIn(max = 110.dp),
            )
        } else {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 24.dp),
            )
        }

        if (!artistText.isNullOrBlank()) {
            Text(
                text = artistText,
                style = MaterialTheme.typography.titleMedium,
                color = appleSubtitleColor(),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp).then(if (onArtistClick != null) Modifier.clickable(onClick = onArtistClick) else Modifier),
            )
        }

        if (!detailsText.isNullOrBlank() || lossless) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 24.dp),
            ) {
                if (!detailsText.isNullOrBlank()) {
                    Text(
                        text = detailsText,
                        style = MaterialTheme.typography.bodySmall,
                        color = appleSubtitleColor(),
                        textAlign = TextAlign.Center,
                    )
                }
                if (lossless) {
                    if (!detailsText.isNullOrBlank()) Spacer(modifier = Modifier.width(8.dp))
                    LosslessMark()
                }
            }
        }

        if (!metaText.isNullOrBlank()) {
            Text(
                text = metaText,
                style = MaterialTheme.typography.bodySmall,
                color = appleSubtitleColor(),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp),
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onShuffle != null) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(56.dp).clip(CircleShape).background(fill).clickable(onClick = onShuffle),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_shuffle),
                        contentDescription = stringResource(R.string.shuffle_home),
                        tint = Color.White,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.height(56.dp).width(180.dp).clip(CircleShape).background(Color.White).clickable(onClick = onPlay),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(R.drawable.play),
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.play),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(56.dp).clip(CircleShape).background(fill).clickable(onClick = onDownload ?: {}),
            ) {
                Icon(
                    painter = painterResource(R.drawable.download),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp),
                )
            }
        }

        if (!description.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(20.dp))
            ExpandableText(
                text = description,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                collapsedMaxLines = 3,
            )
        }
    }
}

/** Actions shown in the floating pill: add to library and more. Each slot is 48dp, same as the back button. */
@Composable
fun AppleTopBarActionButtons(
    isInLibrary: Boolean,
    onAdd: () -> Unit,
    onMore: () -> Unit,
) {
    FloatingGlassPill(backdrop = LocalGlassBackdrop.current) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(48.dp).clip(CircleShape).clickable(onClick = onAdd),
        ) {
            Icon(
                painter = painterResource(if (isInLibrary) R.drawable.check else R.drawable.add),
                contentDescription = null,
                tint = Color.Black,
                modifier = Modifier.size(26.dp),
            )
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(48.dp).clip(CircleShape).clickable(onClick = onMore),
        ) {
            Icon(
                painter = painterResource(R.drawable.more_horiz),
                contentDescription = null,
                tint = Color.Black,
                modifier = Modifier.size(26.dp),
            )
        }
    }
}

/** The lossless mark, tinted like the text beside it: the logo, then the word "Lossless". */
@Composable
private fun LosslessMark() {
    val tint = Color.White.copy(alpha = 0.7f)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Image(
            painter = painterResource(R.drawable.ic_lossless),
            contentDescription = null,
            colorFilter = ColorFilter.tint(tint),
            modifier = Modifier.height(10.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = "Lossless", style = MaterialTheme.typography.labelSmall, color = tint)
    }
}
