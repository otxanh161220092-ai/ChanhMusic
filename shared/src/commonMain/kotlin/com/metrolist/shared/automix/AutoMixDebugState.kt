package com.metrolist.shared.automix

import kotlinx.coroutines.flow.MutableStateFlow

/** The loop-mix window on the track, as fractions of its length (0..1). */
data class AutoMixMixWindow(val start: Float, val end: Float)

/**
 * What the player shows about Automix: the window the loop mix is drawn in on the
 * progress slider, and a status line. Filled from the bcmix engine, never with demo values.
 */
object AutoMixDebugState {
    val mixWindow = MutableStateFlow<AutoMixMixWindow?>(null)

    /** Null while Automix is off; otherwise a line describing what the engine is doing. */
    val status = MutableStateFlow<String?>(null)
}
