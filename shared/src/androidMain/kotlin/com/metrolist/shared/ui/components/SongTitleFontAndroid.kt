package com.metrolist.shared.ui.components

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import com.metrolist.shared.R

actual fun songTitleFontFamily(face: SongTitleFace): FontFamily =
    when (face) {
        SongTitleFace.SANS_VI -> FontFamily(Font(R.font.bevietnampro_regular, FontWeight.Normal))
        SongTitleFace.ROMANTIC_VI -> FontFamily(Font(R.font.playfairdisplay_italic, FontWeight.Normal, FontStyle.Italic))
        SongTitleFace.CURSIVE_VI -> FontFamily(Font(R.font.pacifico_regular, FontWeight.Normal))
        SongTitleFace.DREAMY_VI -> FontFamily(Font(R.font.cormorantgaramond_italic, FontWeight.Bold, FontStyle.Italic))
        SongTitleFace.TECH -> FontFamily(Font(R.font.spacegrotesk, FontWeight.Bold))
        SongTitleFace.CAPS -> FontFamily(Font(R.font.bebasneue_regular, FontWeight.Normal))
        SongTitleFace.HANDWRITTEN -> FontFamily(Font(R.font.caveat, FontWeight.Bold))
        SongTitleFace.PLAYFUL -> FontFamily(Font(R.font.pacifico_regular, FontWeight.Normal))
    }
