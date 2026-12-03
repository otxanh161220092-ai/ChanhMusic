/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.statusBars
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp

/**
 * Top bar with no solid band: the screen background fades out downward behind the bar, and the
 * bar also covers the status bar area. Screens that pass their own [colors] (such as the Apple
 * collection headers over artwork) keep those colours and get no gradient.
 */
@Composable
fun GradientTopAppBar(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    expandedHeight: Dp = TopAppBarDefaults.TopAppBarExpandedHeight,
    windowInsets: WindowInsets = TopAppBarDefaults.windowInsets,
    colors: TopAppBarColors? = null,
    scrollBehavior: TopAppBarScrollBehavior? = null,
) {
    val background = MaterialTheme.colorScheme.background
    val resolvedColors = colors ?: TopAppBarDefaults.topAppBarColors(
        containerColor = Color.Transparent,
        scrolledContainerColor = Color.Transparent,
    )
    val resolvedModifier = if (colors == null) {
        // Theme background, so it is black in dark mode and white in light mode. Stronger and eased over more stops.
        modifier.background(
            Brush.verticalGradient(
                0f to background,
                0.45f to background.copy(alpha = 0.95f),
                0.7f to background.copy(alpha = 0.7f),
                0.85f to background.copy(alpha = 0.35f),
                1f to background.copy(alpha = 0f),
            ),
        )
    } else {
        modifier
    }
    TopAppBar(
        title = title,
        modifier = resolvedModifier,
        navigationIcon = navigationIcon,
        actions = actions,
        expandedHeight = expandedHeight,
        windowInsets = windowInsets,
        colors = resolvedColors,
        // Deliberately not collapsing: the fade stays full height while the page scrolls.
        scrollBehavior = null,
    )
}

/**
 * Fading page-colour backdrop for bars that cannot be swapped for [GradientTopAppBar] (large,
 * collapsing ones). The fade has a fixed height, so it never shortens while the page scrolls.
 */
@Composable
fun Modifier.fadingTopBarBackground(progress: Float = 1f): Modifier {
    val background = MaterialTheme.colorScheme.background
    val density = LocalDensity.current
    val statusTop = WindowInsets.statusBars.getTop(density)
    val fadeHeight = statusTop + with(density) { 88.dp.toPx() }
    return this.drawBehind {
        drawRect(
            brush =
                Brush.verticalGradient(
                    0f to background,
                    0.45f to background.copy(alpha = 0.95f),
                    0.7f to background.copy(alpha = 0.7f),
                    0.85f to background.copy(alpha = 0.35f),
                    1f to background.copy(alpha = 0f),
                    startY = 0f,
                    endY = fadeHeight,
                ),
            size = Size(size.width, fadeHeight),
            alpha = progress,
        )
    }
}
