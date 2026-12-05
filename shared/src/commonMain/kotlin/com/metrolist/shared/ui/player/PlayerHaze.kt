package com.metrolist.shared.ui.player

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.hazeSource

/** Haze state shared by the player: the background is the only source, and every blurred element samples it. */
val LocalPlayerHazeState = staticCompositionLocalOf<HazeState?> { null }

private val PlayerBlurStyle =
    HazeBlurStyle {
        blurEnabled(true)
        blurRadius(16.dp)
    }

/** Marks the player background as the blur source. Foreground content must not carry this modifier. */
@Composable
fun Modifier.playerHazeSource(): Modifier {
    val state = LocalPlayerHazeState.current ?: return this
    return this.hazeSource(state)
}

/**
 * Blurs whatever sits behind this element, clipped to [shape]. Colour and overlay blend stay
 * in the caller's own modifiers, placed after this one.
 */
@Composable
fun Modifier.playerBackdropSurface(shape: Shape): Modifier {
    val state = LocalPlayerHazeState.current ?: return this
    return this.clip(shape).hazeBlur(input = HazeInput.Sources(state), style = PlayerBlurStyle)
}

/** A shape made of the glyph outlines of laid-out text. */
private class GlyphPathShape(
    private val path: Path,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline = Outline.Generic(path)
}

/**
 * Text drawn normally, with the player blur showing only inside its glyphs.
 * Stays a plain single-line label, so the caller's overlay blend still applies to it.
 */
@Composable
fun PlayerGlyphText(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    maxLines: Int = Int.MAX_VALUE,
    softWrap: Boolean = true,
    overflow: TextOverflow = TextOverflow.Clip,
) {
    var layoutKey by remember { mutableStateOf<Pair<String, IntSize>?>(null) }
    var glyphShape by remember { mutableStateOf<Shape?>(null) }
    val state = LocalPlayerHazeState.current
    Box(modifier) {
        if (state != null) {
            glyphShape?.let { shape ->
                Box(
                    Modifier
                        .fillMaxSize()
                        .clip(shape)
                        .hazeBlur(input = HazeInput.Sources(state), style = PlayerBlurStyle),
                )
            }
        }
        Text(
            text = text,
            style = style,
            color = color,
            maxLines = maxLines,
            softWrap = softWrap,
            overflow = overflow,
            onTextLayout = { layout: TextLayoutResult ->
                val key = layout.layoutInput.text.text to layout.size
                if (key != layoutKey) {
                    layoutKey = key
                    glyphShape = GlyphPathShape(layout.getPathForRange(0, layout.layoutInput.text.length))
                }
            },
        )
    }
}
