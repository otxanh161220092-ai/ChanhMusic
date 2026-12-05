package com.metrolist.shared.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily

/** Typeface key picked from a song title's vibe. Vietnamese titles only use faces with Vietnamese glyphs. */
enum class SongTitleFace {
    SANS_VI, ROMANTIC_VI, CURSIVE_VI, DREAMY_VI, ROUND_VI, MONO_VI,
    SERIF_VI, DISPLAY_VI, GROTESQUE_VI, MONO_BOLD_VI, TECH_VI, SMOOTH_VI, CRIMSON_VI, WIDE_VI,
    ARSENAL_VI, BIG_VI, PLEX_MONO_VI, PLEX_SERIF_VI, TEKTUR_VI, PARK_VI, JURA_LIGHT_VI,
    TECH, CAPS, HANDWRITTEN, PLAYFUL, ROUND, FUN, ELEGANT,
    BOLDONSE, ERICA, GLOOCK, ITALIANA, SILKSCREEN, PIXEL, HAND, DECO, YOUNG_SERIF, INSTRUMENT_ITALIC,
}

/** Platform font for a title face. Android ships the bundled OFL fonts; other platforms fall back to system fonts. */
expect fun songTitleFontFamily(face: SongTitleFace): FontFamily

/** Characters of Vietnamese diacritics (Latin Extended Additional and the extra Ă Â Đ Ê Ô Ơ Ư letters). */
private fun hasVietnamese(title: String): Boolean =
    title.any { c -> c.code in 0x1EA0..0x1EF9 || c in "ăâđêôơưĂÂĐÊÔƠƯ" }

private fun pickFace(title: String, vietnamese: Boolean): SongTitleFace {
    val lower = title.lowercase()
    val seed = title.sumOf { it.code }
    if (vietnamese) {
        return VIETNAMESE_FACES[seed % VIETNAMESE_FACES.size]
    }
    return when {
        listOf("love", "heart", "kiss", "baby", "sweet", "honey", "darling", "cute").any { lower.contains(it) } -> SongTitleFace.PLAYFUL
        listOf("night", "dark", "cult", "death", "blood", "grudge", "devil", "hell", "sin", "dream", "sky", "angel", "heaven")
            .any { lower.contains(it) } -> SongTitleFace.DREAMY_VI
        listOf("royal", "queen", "king", "gold", "elegant", "rich").any { lower.contains(it) } -> SongTitleFace.ELEGANT
        listOf("tech", "cyber", "robot", "digital", "neon", "code", "system").any { lower.contains(it) } -> SongTitleFace.TECH
        title.length >= 3 && title.count { it.isUpperCase() } * 2 >= title.count { it.isLetter() } -> SongTitleFace.CAPS
        listOf("happy", "summer", "fun", "party", "dance", "day").any { lower.contains(it) } -> SongTitleFace.HANDWRITTEN
        else -> LATIN_FALLBACK_FACES[seed % LATIN_FALLBACK_FACES.size]
    }
}

private val VIETNAMESE_FACES =
    listOf(
        SongTitleFace.SANS_VI,
        SongTitleFace.ROMANTIC_VI,
        SongTitleFace.CURSIVE_VI,
        SongTitleFace.DREAMY_VI,
        SongTitleFace.ROUND_VI,
        SongTitleFace.MONO_VI,
        SongTitleFace.SERIF_VI,
        SongTitleFace.DISPLAY_VI,
        SongTitleFace.GROTESQUE_VI,
        SongTitleFace.MONO_BOLD_VI,
        SongTitleFace.TECH_VI,
        SongTitleFace.SMOOTH_VI,
        SongTitleFace.CRIMSON_VI,
        SongTitleFace.WIDE_VI,
        SongTitleFace.ARSENAL_VI,
        SongTitleFace.BIG_VI,
        SongTitleFace.PLEX_MONO_VI,
        SongTitleFace.PLEX_SERIF_VI,
        SongTitleFace.TEKTUR_VI,
        SongTitleFace.PARK_VI,
        SongTitleFace.JURA_LIGHT_VI,
    )

/** Latin-only faces (no Vietnamese glyphs) are used only for titles without Vietnamese letters. */
private val LATIN_FALLBACK_FACES =
    VIETNAMESE_FACES +
        listOf(
            SongTitleFace.ROUND,
            SongTitleFace.FUN,
            SongTitleFace.ELEGANT,
            SongTitleFace.TECH,
            SongTitleFace.CAPS,
            SongTitleFace.PLAYFUL,
            SongTitleFace.BOLDONSE,
            SongTitleFace.ERICA,
            SongTitleFace.GLOOCK,
            SongTitleFace.ITALIANA,
            SongTitleFace.SILKSCREEN,
            SongTitleFace.PIXEL,
            SongTitleFace.HAND,
            SongTitleFace.DECO,
            SongTitleFace.YOUNG_SERIF,
            SongTitleFace.INSTRUMENT_ITALIC,
        )

/**
 * Style for a song title: the face follows the title's vibe, and the size shrinks for long titles
 * so they fit the single-line title slot.
 */
@Composable
fun songTitleStyle(title: String, base: TextStyle): TextStyle {
    val face = pickFace(title, hasVietnamese(title))
    val family = remember(face) { songTitleFontFamily(face) }
    val lengthScale =
        when {
            title.length <= 10 -> 1f
            title.length <= 20 -> 0.9f
            else -> 0.78f
        }
    val faceScale = if (face == SongTitleFace.CAPS) 1.15f else 1f
    val scale = lengthScale * faceScale
    return base.copy(
        fontFamily = family,
        fontSize = base.fontSize * scale,
        lineHeight = base.fontSize * scale * 1.2f,
    )
}
