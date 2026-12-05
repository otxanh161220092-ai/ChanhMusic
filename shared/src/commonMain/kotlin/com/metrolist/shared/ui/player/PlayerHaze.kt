package com.metrolist.shared.ui.player

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.hazeBlur

/**
 * Live progressive blur: the blur radius is largest at the bottom of the panel and falls to zero
 * at its top edge. Samples the player background, not the controls.
 */
private val PlayerPanelBlurStyle =
    HazeBlurStyle {
        blurEnabled(true)
        blurRadius(20.dp)
        progressive(
            HazeProgressive.verticalGradient(
                startIntensity = 0f,
                endIntensity = 1f,
            ),
        )
    }

@Composable
fun PlayerBottomBlurPanel(
    hazeState: HazeState,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.hazeBlur(input = HazeInput.Sources(hazeState), style = PlayerPanelBlurStyle),
    )
}
