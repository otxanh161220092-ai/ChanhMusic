package com.metrolist.shared.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily

/**
 * Typeface key for a song title. Faces ending in _VI have Vietnamese glyphs and are the only ones
 * used for titles with Vietnamese letters; the rest are Latin-only.
 */
enum class SongTitleFace {
    SANS_VI, ROMANTIC_VI, CURSIVE_VI,
    DREAMY_VI, ROUND_VI, MONO_VI,
    SERIF_VI, DISPLAY_VI, GROTESQUE_VI,
    MONO_BOLD_VI, TECH_VI, SMOOTH_VI,
    CRIMSON_VI, WIDE_VI, ARSENAL_VI,
    BIG_VI, PLEX_MONO_VI, PLEX_SERIF_VI,
    TEKTUR_VI, PARK_VI, JURA_LIGHT_VI,
    GROTESQUE_REG_VI, PLEX_SERIF_ITALIC_VI, JBMONO_VI,
    PLEX_MONO_BOLD_VI, TEKTUR_MED_VI, WORK_ITALIC_VI,
    CRIMSON_BOLD_VI, OI_VI, SPLASH_VI,
    GLUTEN_VI, KABLAMMO_VI, BANGERS_VI,
    CHERRY_BOMB_VI, LOBSTER_VI, BUNGEE_SHADE_VI,
    SEDGWICK_VI, TOURNEY_VI, OJUJU_VI,
    VT323_VI, PANGOLIN_VI, FRAUNCES_VI,
    FRAUNCES_ITALIC_VI, TECH, CAPS,
    HANDWRITTEN, PLAYFUL, ROUND,
    FUN, ELEGANT, BOLDONSE,
    ERICA, GLOOCK, ITALIANA,
    SILKSCREEN, PIXEL, HAND,
    DECO, YOUNG_SERIF, INSTRUMENT_ITALIC,
    OUTFIT, DM_MONO, GEIST_MONO,
    REDHAT_MONO, REDHAT_MONO_REG, INSTRUMENT_SANS_BI,
    INSTRUMENT_SERIF, MONOTON, RUBIK_GLITCH,
    NOSIFER, SHRIKHAND, RIGHTEOUS,
    AUDIOWIDE, ORBITRON, FASCINATE,
    GALINDO, RYE, SANCREEK,
    CHICLE, MODAK, RIBEYE,
    RUBIK_BURNED, SARINA, SHOJUMARU,
    UNIFRAKTUR, VAST_SHADOW, WORKBENCH,
    GRIFFY, FRECKLE, RUBIK_DIRT,
    RUBIK_MOONROCKS, BUBBLER, RANCHERS,
    EWERT, BAGEL, VIDALOKA,
    PIRATA, NOTABLE, LACQUER,
    DYNAPUFF,
}

/** Platform font for a title face. Android ships the bundled OFL fonts; other platforms fall back to system fonts. */
expect fun songTitleFontFamily(face: SongTitleFace): FontFamily

/** Characters of Vietnamese diacritics (Latin Extended Additional and the extra Ă Â Đ Ê Ô Ơ Ư letters). */
private fun hasVietnamese(title: String): Boolean =
    title.any { c -> c.code in 0x1EA0..0x1EF9 || c in "ăâđêôơưĂÂĐÊÔƠƯ" }

/** Position-sensitive hash so similar titles do not land on the same face. */
private fun titleHash(title: String): Int {
    var h = 17
    for (c in title) h = h * 31 + c.code
    return (h xor (h ushr 16)) and Int.MAX_VALUE
}

/**
 * Mood of a song, guessed from words in its title and artist name. Matching is per whole word,
 * so "ma" does not match "mama". Songs with no matching word use the full pool.
 */
private enum class TitleVibe(val words: Set<String>, val faces: List<SongTitleFace>) {
    DARK(
        setOf("dark", "devil", "blood", "hell", "death", "ghost", "kill", "sin", "demon", "den", "đen", "mau", "máu", "quy", "quỷ", "chet", "chết", "ma"),
        listOf(
            SongTitleFace.NOSIFER, SongTitleFace.SANCREEK, SongTitleFace.RUBIK_BURNED, SongTitleFace.VAST_SHADOW,
            SongTitleFace.UNIFRAKTUR, SongTitleFace.PIRATA, SongTitleFace.RUBIK_DIRT, SongTitleFace.BOLDONSE,
            SongTitleFace.GLOOCK, SongTitleFace.DISPLAY_VI, SongTitleFace.BIG_VI,
        ),
    ),
    ROMANTIC(
        setOf("love", "heart", "kiss", "dream", "moon", "night", "star", "sky", "miss", "tinh", "tình", "yeu", "yêu", "tim", "trang", "trăng", "dem", "đêm", "sao", "mo", "mơ", "nho", "nhớ", "anh", "em"),
        listOf(
            SongTitleFace.LOBSTER_VI, SongTitleFace.DREAMY_VI, SongTitleFace.ROMANTIC_VI, SongTitleFace.CURSIVE_VI,
            SongTitleFace.FRAUNCES_ITALIC_VI, SongTitleFace.FRAUNCES_VI, SongTitleFace.VIDALOKA, SongTitleFace.EWERT,
            SongTitleFace.ITALIANA, SongTitleFace.DECO, SongTitleFace.INSTRUMENT_ITALIC, SongTitleFace.CRIMSON_VI,
            SongTitleFace.PLEX_SERIF_ITALIC_VI,
        ),
    ),
    TECH(
        setOf("robot", "digital", "neon", "cyber", "electric", "machine", "system", "code", "laser", "may", "máy", "dien", "điện"),
        listOf(
            SongTitleFace.ORBITRON, SongTitleFace.AUDIOWIDE, SongTitleFace.VT323_VI, SongTitleFace.TEKTUR_VI,
            SongTitleFace.TEKTUR_MED_VI, SongTitleFace.TECH_VI, SongTitleFace.TECH, SongTitleFace.PIXEL,
            SongTitleFace.SILKSCREEN, SongTitleFace.WORKBENCH, SongTitleFace.PLEX_MONO_VI, SongTitleFace.JBMONO_VI,
            SongTitleFace.GEIST_MONO, SongTitleFace.DM_MONO, SongTitleFace.MONO_VI,
        ),
    ),
    RETRO(
        setOf("old", "retro", "vintage", "memory", "memories", "nostalgia", "summer", "cu", "cũ", "hoai", "hoài", "ky", "ký", "mua", "mùa", "thoi", "thời"),
        listOf(
            SongTitleFace.RYE, SongTitleFace.GALINDO, SongTitleFace.RIBEYE, SongTitleFace.CHICLE, SongTitleFace.MODAK,
            SongTitleFace.FASCINATE, SongTitleFace.RANCHERS, SongTitleFace.LACQUER, SongTitleFace.SARINA,
            SongTitleFace.SHOJUMARU, SongTitleFace.ARSENAL_VI, SongTitleFace.PARK_VI, SongTitleFace.SERIF_VI,
            SongTitleFace.PLEX_SERIF_VI, SongTitleFace.YOUNG_SERIF,
        ),
    ),
    PLAYFUL(
        setOf("party", "dance", "fun", "happy", "yeah", "hey", "boom", "crazy", "vui", "nhay", "nhảy", "cuoi", "cười", "quay", "quẩy"),
        listOf(
            SongTitleFace.BANGERS_VI, SongTitleFace.CHERRY_BOMB_VI, SongTitleFace.OI_VI, SongTitleFace.SPLASH_VI,
            SongTitleFace.GLUTEN_VI, SongTitleFace.KABLAMMO_VI, SongTitleFace.ROUND_VI, SongTitleFace.PLAYFUL,
            SongTitleFace.FUN, SongTitleFace.BUBBLER, SongTitleFace.FRECKLE, SongTitleFace.GRIFFY, SongTitleFace.BAGEL,
            SongTitleFace.DYNAPUFF,
        ),
    ),
}

private val VIETNAMESE_FACES: List<SongTitleFace> =
    listOf(
        SongTitleFace.SANS_VI, SongTitleFace.ROMANTIC_VI, SongTitleFace.CURSIVE_VI,
        SongTitleFace.DREAMY_VI, SongTitleFace.ROUND_VI, SongTitleFace.MONO_VI,
        SongTitleFace.SERIF_VI, SongTitleFace.DISPLAY_VI, SongTitleFace.GROTESQUE_VI,
        SongTitleFace.MONO_BOLD_VI, SongTitleFace.TECH_VI, SongTitleFace.SMOOTH_VI,
        SongTitleFace.CRIMSON_VI, SongTitleFace.WIDE_VI, SongTitleFace.ARSENAL_VI,
        SongTitleFace.BIG_VI, SongTitleFace.PLEX_MONO_VI, SongTitleFace.PLEX_SERIF_VI,
        SongTitleFace.TEKTUR_VI, SongTitleFace.PARK_VI, SongTitleFace.JURA_LIGHT_VI,
        SongTitleFace.GROTESQUE_REG_VI, SongTitleFace.PLEX_SERIF_ITALIC_VI, SongTitleFace.JBMONO_VI,
        SongTitleFace.PLEX_MONO_BOLD_VI, SongTitleFace.TEKTUR_MED_VI, SongTitleFace.WORK_ITALIC_VI,
        SongTitleFace.CRIMSON_BOLD_VI, SongTitleFace.OI_VI, SongTitleFace.SPLASH_VI,
        SongTitleFace.GLUTEN_VI, SongTitleFace.KABLAMMO_VI, SongTitleFace.BANGERS_VI,
        SongTitleFace.CHERRY_BOMB_VI, SongTitleFace.LOBSTER_VI, SongTitleFace.BUNGEE_SHADE_VI,
        SongTitleFace.SEDGWICK_VI, SongTitleFace.TOURNEY_VI, SongTitleFace.OJUJU_VI,
        SongTitleFace.VT323_VI, SongTitleFace.PANGOLIN_VI, SongTitleFace.FRAUNCES_VI,
        SongTitleFace.FRAUNCES_ITALIC_VI,
    )

/** Latin titles can use every face: Vietnamese-capable ones plus Latin-only display, pixel and script faces. */
private val LATIN_FACES: List<SongTitleFace> =
    VIETNAMESE_FACES +
        listOf(
            SongTitleFace.TECH, SongTitleFace.CAPS, SongTitleFace.HANDWRITTEN,
            SongTitleFace.PLAYFUL, SongTitleFace.ROUND, SongTitleFace.FUN,
            SongTitleFace.ELEGANT, SongTitleFace.BOLDONSE, SongTitleFace.ERICA,
            SongTitleFace.GLOOCK, SongTitleFace.ITALIANA, SongTitleFace.SILKSCREEN,
            SongTitleFace.PIXEL, SongTitleFace.HAND, SongTitleFace.DECO,
            SongTitleFace.YOUNG_SERIF, SongTitleFace.INSTRUMENT_ITALIC, SongTitleFace.OUTFIT,
            SongTitleFace.DM_MONO, SongTitleFace.GEIST_MONO, SongTitleFace.REDHAT_MONO,
            SongTitleFace.REDHAT_MONO_REG, SongTitleFace.INSTRUMENT_SANS_BI, SongTitleFace.INSTRUMENT_SERIF,
            SongTitleFace.MONOTON, SongTitleFace.RUBIK_GLITCH, SongTitleFace.NOSIFER,
            SongTitleFace.SHRIKHAND, SongTitleFace.RIGHTEOUS, SongTitleFace.AUDIOWIDE,
            SongTitleFace.ORBITRON, SongTitleFace.FASCINATE, SongTitleFace.GALINDO,
            SongTitleFace.RYE, SongTitleFace.SANCREEK, SongTitleFace.CHICLE,
            SongTitleFace.MODAK, SongTitleFace.RIBEYE, SongTitleFace.RUBIK_BURNED,
            SongTitleFace.SARINA, SongTitleFace.SHOJUMARU, SongTitleFace.UNIFRAKTUR,
            SongTitleFace.VAST_SHADOW, SongTitleFace.WORKBENCH, SongTitleFace.GRIFFY,
            SongTitleFace.FRECKLE, SongTitleFace.RUBIK_DIRT, SongTitleFace.RUBIK_MOONROCKS,
            SongTitleFace.BUBBLER, SongTitleFace.RANCHERS, SongTitleFace.EWERT,
            SongTitleFace.BAGEL, SongTitleFace.VIDALOKA, SongTitleFace.PIRATA,
            SongTitleFace.NOTABLE, SongTitleFace.LACQUER, SongTitleFace.DYNAPUFF,
        )

/** Psychedelic/liquid faces for the default pool of Latin titles. */
private val PSYCHEDELIC_FACES: List<SongTitleFace> =
    listOf(
        SongTitleFace.MONOTON, SongTitleFace.RUBIK_GLITCH, SongTitleFace.SHRIKHAND, SongTitleFace.LOBSTER_VI,
        SongTitleFace.BUNGEE_SHADE_VI, SongTitleFace.SEDGWICK_VI, SongTitleFace.KABLAMMO_VI, SongTitleFace.GLUTEN_VI,
        SongTitleFace.SPLASH_VI, SongTitleFace.OJUJU_VI, SongTitleFace.TOURNEY_VI, SongTitleFace.WIDE_VI,
    )

private fun pickFace(title: String, artist: String, vietnamese: Boolean): SongTitleFace {
    val words = "$title $artist".lowercase().split(Regex("[^\\p{L}]+")).filter { it.isNotEmpty() }.toSet()
    val vibe = TitleVibe.entries.firstOrNull { v -> v.words.any { it in words } }
    val allowed = if (vietnamese) VIETNAMESE_FACES else LATIN_FACES
    val vibePool = vibe?.faces?.filter { it in allowed }.orEmpty()
    val pool = vibePool.ifEmpty { if (vibe == null && !vietnamese) PSYCHEDELIC_FACES.filter { it in allowed } else allowed }
    return pool[titleHash(title) % pool.size]
}

/**
 * Style for a song title: the face is chosen from the title and artist mood, and the size shrinks
 * for long titles so they fit the single-line title slot.
 */
@Composable
fun songTitleStyle(title: String, base: TextStyle, artist: String = ""): TextStyle {
    val face = pickFace(title, artist, hasVietnamese(title))
    val family = remember(face) { songTitleFontFamily(face) }
    val lengthScale =
        when {
            title.length <= 10 -> 1f
            title.length <= 20 -> 0.9f
            else -> 0.78f
        }
    return base.copy(
        fontFamily = family,
        fontSize = base.fontSize * lengthScale,
        lineHeight = base.fontSize * lengthScale * 1.2f,
    )
}
