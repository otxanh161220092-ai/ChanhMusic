package com.metrolist.shared.ui.player

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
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

private class GlyphPathShape(
    private val path: Path,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline = Outline.Generic(path)
}

/** Holds the glyph outline of one laid-out text line. Only rewrites the shape when the text or size changes. */
@Stable
class GlyphShapeState {
    var shape: Shape? by mutableStateOf(null)
        private set

    private var key: Pair<String, IntSize>? = null

    fun update(layout: TextLayoutResult) {
        val k = layout.layoutInput.text.text to layout.size
        if (k == key) return
        key = k
        shape = GlyphPathShape(layout.getPathForRange(0, layout.layoutInput.text.length))
    }
}

/**
 * Blurs the backdrop only inside the glyphs of a text whose outline is [glyphShape].
 * Put this before the caller's overlay blend in the modifier chain, so the blend still applies on top.
 */
fun Modifier.playerGlyphBlur(
    hazeState: HazeState?,
    glyphShape: Shape?,
): Modifier {
    if (hazeState == null || glyphShape == null) return this
    return this.clip(glyphShape).hazeBlur(input = HazeInput.Sources(hazeState), style = PlayerBlurStyle)
}
