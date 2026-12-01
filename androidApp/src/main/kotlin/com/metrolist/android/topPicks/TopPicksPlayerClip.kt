package com.metrolist.android.topPicks

import com.metrolist.android.bcmix.canvas.CanvasArtwork as PlayerCanvasArtwork
import com.metrolist.android.bcmix.canvas.CanvasSource as PlayerCanvasSource

/**
 * The Top Picks clip in the player's own type. Metrolist's canvas player takes its own
 * CanvasArtwork and a CanvasSource with only SPOTIFY and OTHER, so an Apple clip is passed as OTHER.
 * (Ported verbatim from fork ui/screens/TopPicksSupport.kt, package and type names only.)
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
        portraitUrl = portraitUrl,
    )
