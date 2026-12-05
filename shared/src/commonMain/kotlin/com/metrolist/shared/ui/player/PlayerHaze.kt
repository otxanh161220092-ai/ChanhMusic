package com.metrolist.shared.ui.player

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.hazeBlur

/** Blur that is strong at the bottom and fades out toward the top edge of the panel. */
private val PlayerPanelBlurStyle =
    HazeBlurStyle {
        blurEnabled(true)
        blurRadius(20.dp)
        mask(Brush.verticalGradient(listOf(Color.Transparent, Color.Black)))
    }

/**
 * One blur panel behind the player controls. It samples the player background only, and the
 * controls are drawn on top of it.
 */
@Composable
fun PlayerBottomBlurPanel(
    hazeState: HazeState,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.hazeBlur(input = HazeInput.Sources(hazeState), style = PlayerPanelBlurStyle),
    )
}
