package com.metrolist.shared.ui.components

import androidx.compose.ui.text.font.FontFamily

actual fun songTitleFontFamily(face: SongTitleFace): FontFamily =
    when (face) {
        SongTitleFace.ROMANTIC_VI, SongTitleFace.DREAMY_VI -> FontFamily.Serif
        SongTitleFace.CURSIVE_VI, SongTitleFace.PLAYFUL, SongTitleFace.HANDWRITTEN -> FontFamily.Cursive
        SongTitleFace.TECH, SongTitleFace.CAPS -> FontFamily.SansSerif
        else -> FontFamily.Default
    }
