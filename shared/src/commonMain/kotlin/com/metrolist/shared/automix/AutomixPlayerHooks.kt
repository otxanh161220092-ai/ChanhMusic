package com.metrolist.shared.automix

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import dev.chrisbanes.haze.HazeState

/**
 * The BitChord Automix UI, supplied by the Android app (its engine and settings live there).
 * Each slot stays null until the app installs it; the player shows nothing extra then.
 */
object AutomixPlayerHooks {
    /** Whether the Automix engine is the transition in use. */
    var enabled: () -> Boolean = { false }

    /** The analysis line under the artist, and the "Mixing" state. */
    var statusLine: (@Composable (color: Color) -> Unit)? = null

    /** The scrubber used in place of the progress slider while Automix is on (shows the mix window). */
    var scrubber: (@Composable (positionMs: Long, durationMs: Long, onScrub: (Long) -> Unit, onScrubFinished: () -> Unit, modifier: Modifier) -> Unit)? = null

    /** The mix view popup, drawn over the whole player. */
    var mixPopup: (@Composable (hazeState: HazeState, modifier: Modifier) -> Unit)? = null

    /** The Automix options in the playback settings (spatial audio, bit-perfect, performance). */
    var settingsSection: (@Composable () -> Unit)? = null
}
