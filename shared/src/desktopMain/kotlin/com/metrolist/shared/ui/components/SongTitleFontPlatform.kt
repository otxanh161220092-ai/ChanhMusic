package com.metrolist.shared.ui.components

import androidx.compose.ui.text.font.FontFamily

actual fun songTitleFontFamily(face: SongTitleFace): FontFamily =
    when (face) {
        SongTitleFace.ROMANTIC_VI, SongTitleFace.DREAMY_VI, SongTitleFace.ELEGANT -> FontFamily.Serif
        SongTitleFace.CURSIVE_VI, SongTitleFace.PLAYFUL, SongTitleFace.HANDWRITTEN, SongTitleFace.FUN -> FontFamily.Cursive
        SongTitleFace.MONO_VI -> FontFamily.Monospace
        SongTitleFace.TECH, SongTitleFace.CAPS, SongTitleFace.ROUND, SongTitleFace.ROUND_VI -> FontFamily.SansSerif
        else -> FontFamily.Default
    }
