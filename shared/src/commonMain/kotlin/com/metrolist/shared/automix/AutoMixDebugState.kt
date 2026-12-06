/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.automix

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * TEMPORARY debug info for the automix work. The player shows it so the mix can be followed.
 * Remove this file and its uses in PlayerProgressSlider once the automix engine is connected.
 */
data class AutoMixDebugInfo(
    val stateLabel: String,
    val outgoingBpm: Double,
    val incomingBpm: Double,
    val targetBpm: Double,
    val syncEnabled: Boolean,
    val mixStartSec: Double,
    val mixEndSec: Double,
)

object AutoMixDebugState {
    // DEMO values so the indicator can be checked before the engine exists. The engine replaces them.
    private val _info = MutableStateFlow<AutoMixDebugInfo?>(
        AutoMixDebugInfo(
            stateLabel = "DEMO",
            outgoingBpm = 115.4,
            incomingBpm = 117.0,
            targetBpm = 116.2,
            syncEnabled = true,
            mixStartSec = 180.0,
            mixEndSec = 195.0,
        ),
    )
    val info: StateFlow<AutoMixDebugInfo?> = _info.asStateFlow()

    fun publish(value: AutoMixDebugInfo?) {
        _info.value = value
    }
}
