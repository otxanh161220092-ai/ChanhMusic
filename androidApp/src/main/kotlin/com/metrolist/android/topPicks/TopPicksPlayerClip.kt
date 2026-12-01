package com.metrolist.android.topPicks

import com.metrolist.android.bcmix.canvas.CanvasArtwork as PlayerCanvasArtwork
import com.metrolist.android.bcmix.canvas.CanvasSource as PlayerCanvasSource


/**
 * The Top Picks clip in the player's own type. Metrolist's canvas player (the one
 * the Now Playing and artist header already use) takes its own CanvasArtwork and a
 * CanvasSource with only SPOTIFY and OTHER, so an Apple clip is passed as OTHER.
 */
fun CanvasArtwork.toPlayerClip(): PlayerCanvasArtwork =
    PlayerCanvasArtwork(
        url = url,
        fallbackUrl = fallbackUrl,
        title = title,
        artist = artist,
        album = album,
        source = if (source == CanvasSource.SPOTIFY) {
            PlayerCanvasSource.SPOTIFY
        } else {
            PlayerCanvasSource.OTHER
        },
