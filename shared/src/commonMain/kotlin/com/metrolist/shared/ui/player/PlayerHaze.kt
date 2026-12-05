package com.metrolist.shared.ui.player

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.matchParentSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.hazeBlur

private val PlayerBlurStyle =
    HazeBlurStyle {
        blurEnabled(true)
        blurRadius(16.dp)
    }

/**
 * Blurred backdrop visible only inside the glyphs of [text].
 *
 * The blur fills the whole box, then a white copy of the text is drawn with [BlendMode.DstIn],
 * which keeps the blur only where the glyphs are. The caller draws the real text on top, in the
 * same box, with the same style and constraints.
 */
@Composable
fun PlayerGlyphBlur(
    text: String,
    hazeState: HazeState,
    style: TextStyle,
    modifier: Modifier = Modifier,
    maxLines: Int = 1,
    overflow: TextOverflow = TextOverflow.Ellipsis,
) {
    Box(
        modifier =
            modifier.graphicsLayer {
                compositingStrategy = CompositingStrategy.Offscreen
            },
    ) {
        Box(
            Modifier
                .matchParentSize()
                .hazeBlur(input = HazeInput.Sources(hazeState), style = PlayerBlurStyle),
        )
        Text(
            text = text,
            style = style,
            color = Color.White,
            maxLines = maxLines,
            softWrap = false,
            overflow = overflow,
            modifier = Modifier.graphicsLayer { blendMode = BlendMode.DstIn },
        )
    }
}
