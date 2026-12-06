/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.automix

import com.metrolist.shared.settings.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * TEMPORARY debug info for the automix work. The player shows it so the mix can be followed.
 * Remove this file and its uses in PlayerProgressSlider once the automix engine is connected.
 */
data class AutoMixDebugInfo(
    val stateLabel: String,
    val outgoingBpm: Double?,
    val incomingBpm: Double?,
    val targetBpm: Double?,
    val syncEnabled: Boolean,
    val mixStartSec: Double?,
    val mixEndSec: Double?,
)

object AutoMixDebugState {
    // No engine yet, so nothing is published. Demo values were removed on purpose.
    private val _info = MutableStateFlow<AutoMixDebugInfo?>(
        if (Settings.shared.automixEnabled) enabledInfo() else null,
    )
    val info: StateFlow<AutoMixDebugInfo?> = _info.asStateFlow()

    /** Called from the settings switch until the engine publishes real analysis. */
    fun setEnabled(enabled: Boolean) {
        _info.value = if (enabled) enabledInfo() else null
    }

    private fun enabledInfo() =
        AutoMixDebugInfo(
            stateLabel = "on, no analysis yet",
            outgoingBpm = null,
            incomingBpm = null,
            targetBpm = null,
            syncEnabled = false,
            mixStartSec = null,
            mixEndSec = null,
        )

    fun publish(value: AutoMixDebugInfo?) {
        _info.value = value
    }
}
