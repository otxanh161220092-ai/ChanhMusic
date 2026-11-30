package com.metrolist.shared.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import org.jetbrains.compose.resources.Font
import com.metrolist.shared.generated.resources.Res

/** Typeface picked from the song title's vibe. Vietnamese titles only use faces that carry Vietnamese glyphs. */
private enum class TitleFace { SANS_VI, ROMANTIC_VI, CURSIVE_VI, DREAMY_VI, TECH, CAPS, HANDWRITTEN, PLAYFUL }

/** Characters of Vietnamese diacritics (Latin Extended Additional and the extra Ă Â Đ Ê Ô Ơ Ư letters). */
private fun hasVietnamese(title: String): Boolean =
    title.any { c -> c.code in 0x1EA0..0x1EF9 || c in "ăâđêôơưĂÂĐÊÔƠƯ" }

private fun pickFace(title: String, vietnamese: Boolean): TitleFace {
    val lower = title.lowercase()
    val seed = title.sumOf { it.code }
    if (vietnamese) {
        return listOf(TitleFace.SANS_VI, TitleFace.ROMANTIC_VI, TitleFace.CURSIVE_VI, TitleFace.DREAMY_VI)[seed % 4]
    }
    return when {
        listOf("love", "heart", "kiss", "baby", "sweet", "honey", "darling", "cute").any { lower.contains(it) } -> TitleFace.PLAYFUL
        listOf("night", "dark", "cult", "death", "blood", "grudge", "devil", "hell", "sin", "dream", "sky", "angel", "heaven").any { lower.contains(it) } ->
            TitleFace.DREAMY_VI
        listOf("tech", "cyber", "robot", "digital", "neon", "code", "system").any { lower.contains(it) } -> TitleFace.TECH
        title.length >= 3 && title.count { it.isUpperCase() } * 2 >= title.count { it.isLetter() } -> TitleFace.CAPS
        listOf("happy", "summer", "fun", "party", "dance", "day").any { lower.contains(it) } -> TitleFace.HANDWRITTEN
        else -> listOf(TitleFace.SANS_VI, TitleFace.ROMANTIC_VI, TitleFace.TECH, TitleFace.CAPS)[seed % 4]
    }
}

/**
 * Style for a song title: the face follows the title's vibe, and the size shrinks for long titles
 * so they fit the single-line title slot.
 */
@Composable
fun songTitleStyle(title: String, base: TextStyle): TextStyle {
    val face = pickFace(title, hasVietnamese(title))
    val family =
        remember(face) {
            when (face) {
                TitleFace.SANS_VI -> FontFamily(Font(Res.font.bevietnampro_regular, FontWeight.Normal))
                TitleFace.ROMANTIC_VI -> FontFamily(Font(Res.font.playfairdisplay_italic, FontWeight.Normal, FontStyle.Italic))
                TitleFace.CURSIVE_VI -> FontFamily(Font(Res.font.pacifico_regular, FontWeight.Normal))
                TitleFace.DREAMY_VI -> FontFamily(Font(Res.font.cormorantgaramond_italic, FontWeight.Bold, FontStyle.Italic))
                TitleFace.TECH -> FontFamily(Font(Res.font.spacegrotesk, FontWeight.Bold))
                TitleFace.CAPS -> FontFamily(Font(Res.font.bebasneue_regular, FontWeight.Normal))
                TitleFace.HANDWRITTEN -> FontFamily(Font(Res.font.caveat, FontWeight.Bold))
                TitleFace.PLAYFUL -> FontFamily(Font(Res.font.pacifico_regular, FontWeight.Normal))
            }
        }
    val lengthScale =
        when {
            title.length <= 10 -> 1f
            title.length <= 20 -> 0.9f
            else -> 0.78f
        }
    val faceScale = if (face == TitleFace.CAPS) 1.2f else 1f
    return base.copy(
        fontFamily = family,
        fontSize = base.fontSize * lengthScale * faceScale,
        lineHeight = base.fontSize * lengthScale * faceScale * 1.2f,
    )
}
