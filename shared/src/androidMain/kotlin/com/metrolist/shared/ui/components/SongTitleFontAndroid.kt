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
        SongTitleFace.ROUND_VI -> FontFamily(Font(R.font.baloo2_bold, FontWeight.Bold))
        SongTitleFace.MONO_VI -> FontFamily(Font(R.font.maplemono_regular, FontWeight.Normal))
        SongTitleFace.TECH -> FontFamily(Font(R.font.tektur_semibold, FontWeight.SemiBold))
        SongTitleFace.CAPS -> FontFamily(Font(R.font.bungee_regular, FontWeight.Normal))
        SongTitleFace.HANDWRITTEN -> FontFamily(Font(R.font.borel, FontWeight.Normal))
        SongTitleFace.PLAYFUL -> FontFamily(Font(R.font.bahianita, FontWeight.Normal))
        SongTitleFace.ROUND -> FontFamily(Font(R.font.baloo2_bold, FontWeight.Bold))
        SongTitleFace.FUN -> FontFamily(Font(R.font.borel, FontWeight.Normal))
        SongTitleFace.ELEGANT -> FontFamily(Font(R.font.redrose_bold, FontWeight.Bold))
        SongTitleFace.SERIF_VI -> FontFamily(Font(R.font.lora_bolditalic, FontWeight.Bold, FontStyle.Italic))
        SongTitleFace.DISPLAY_VI -> FontFamily(Font(R.font.bigshoulders_bold, FontWeight.Bold))
        SongTitleFace.GROTESQUE_VI -> FontFamily(Font(R.font.bricolagegrotesque_bold, FontWeight.Bold))
        SongTitleFace.MONO_BOLD_VI -> FontFamily(Font(R.font.jetbrainsmono_bold, FontWeight.Bold))
        SongTitleFace.TECH_VI -> FontFamily(Font(R.font.jura_medium, FontWeight.Medium))
        SongTitleFace.SMOOTH_VI -> FontFamily(Font(R.font.smoochsans_medium, FontWeight.Medium))
        SongTitleFace.CRIMSON_VI -> FontFamily(Font(R.font.crimsonpro_italic, FontWeight.Normal, FontStyle.Italic))
        SongTitleFace.WIDE_VI -> FontFamily(Font(R.font.worksans_bolditalic, FontWeight.Bold, FontStyle.Italic))
        SongTitleFace.ARSENAL_VI -> FontFamily(Font(R.font.arsenalsc_regular, FontWeight.Normal))
        SongTitleFace.BIG_VI -> FontFamily(Font(R.font.bigshoulders_regular, FontWeight.Normal))
        SongTitleFace.PLEX_MONO_VI -> FontFamily(Font(R.font.ibmplexmono_regular, FontWeight.Normal))
        SongTitleFace.PLEX_SERIF_VI -> FontFamily(Font(R.font.ibmplexserif_bolditalic, FontWeight.Bold, FontStyle.Italic))
        SongTitleFace.TEKTUR_VI -> FontFamily(Font(R.font.tektur_regular, FontWeight.Normal))
        SongTitleFace.PARK_VI -> FontFamily(Font(R.font.nationalpark_bold, FontWeight.Bold))
        SongTitleFace.JURA_LIGHT_VI -> FontFamily(Font(R.font.jura_light, FontWeight.Light))
        SongTitleFace.BOLDONSE -> FontFamily(Font(R.font.boldonse_regular, FontWeight.Normal))
        SongTitleFace.ERICA -> FontFamily(Font(R.font.ericaone_regular, FontWeight.Normal))
        SongTitleFace.GLOOCK -> FontFamily(Font(R.font.gloock_regular, FontWeight.Normal))
        SongTitleFace.ITALIANA -> FontFamily(Font(R.font.italiana_regular, FontWeight.Normal))
        SongTitleFace.SILKSCREEN -> FontFamily(Font(R.font.silkscreen_regular, FontWeight.Normal))
        SongTitleFace.PIXEL -> FontFamily(Font(R.font.pixelifysans_medium, FontWeight.Medium))
        SongTitleFace.HAND -> FontFamily(Font(R.font.nothingyoucoulddo_regular, FontWeight.Normal))
        SongTitleFace.DECO -> FontFamily(Font(R.font.poiretone_regular, FontWeight.Normal))
        SongTitleFace.YOUNG_SERIF -> FontFamily(Font(R.font.youngserif_regular, FontWeight.Normal))
        SongTitleFace.INSTRUMENT_ITALIC -> FontFamily(Font(R.font.instrumentserif_italic, FontWeight.Normal, FontStyle.Italic))
    }
