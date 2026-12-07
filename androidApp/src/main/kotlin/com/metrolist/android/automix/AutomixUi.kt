package com.metrolist.android.automix

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.metrolist.android.bcmix.settings.AppSettings
import com.metrolist.android.bcmix.settings.AutomixPerformanceMode
import com.metrolist.android.bcmix.settings.BitPerfectMode
import com.metrolist.android.bcmix.ui.BcAutomixStatus
import com.metrolist.android.bcmix.ui.BcScrubber
import com.metrolist.android.bcmix.ui.MixViewOverlay
import com.metrolist.shared.automix.AutomixPlayerHooks
import com.metrolist.shared.settings.Settings

/** Connects the Automix UI from the source app to the shared player and settings. */
object AutomixUi {
    private var settingsReady = false

    /** The source app's settings read SharedPreferences and need this before first use. */
    fun ensureSettings(context: android.content.Context) {
        if (settingsReady) return
        AppSettings.init(context.applicationContext, com.metrolist.android.bcmix.auth.AuthStore())
        settingsReady = true
    }

    fun install(context: android.content.Context) {
        ensureSettings(context)
        AutomixPlayerHooks.enabled = { Settings.shared.automixEnabled }
        AutomixPlayerHooks.statusLine = { color -> BcAutomixStatus(color = color) }
        AutomixPlayerHooks.scrubber = { positionMs, durationMs, onScrub, onScrubFinished, modifier ->
            BcScrubber(
                positionMs = positionMs,
                durationMs = durationMs,
                onScrub = onScrub,
                onScrubFinished = onScrubFinished,
                modifier = modifier,
            )
        }
        AutomixPlayerHooks.mixPopup = { _ -> MixViewOverlay(hazeState = com.metrolist.android.bcmix.ui.HazeState()) }
        AutomixPlayerHooks.settingsSection = { AutomixSettingsSection() }
    }
}

/** The Automix options from the source app: spatial audio, bit-perfect output, performance. */
@Composable
private fun AutomixSettingsSection() {
    AutomixUi.ensureSettings(androidx.compose.ui.platform.LocalContext.current)
    val spatial by AppSettings.spatialAudio.collectAsStateWithLifecycle()
    val bitPerfect by AppSettings.bitPerfectMode.collectAsStateWithLifecycle()
    val performance by AppSettings.automixPerformanceMode.collectAsStateWithLifecycle()
    Column(modifier = Modifier.fillMaxWidth()) {
        OptionRow(
            title = "Spatial audio",
            description = "Widens stereo output. Stereo tracks only; no effect on Dolby Atmos.",
            checked = spatial,
            onToggle = { AppSettings.setSpatialAudio(!spatial) },
        )
        CycleRow(
            title = "Bit-perfect output",
            description = when (bitPerfect) {
                BitPerfectMode.OFF -> "Off: normal Android output"
                BitPerfectMode.USB_DIRECT -> "USB direct: BitChord's own USB driver. Needs USB permission"
                BitPerfectMode.DAP_EXCLUSIVE -> "DAP exclusive: for devices that expose it"
                BitPerfectMode.USB_ANDROID -> "USB via Android: any Android version"
            },
            onClick = {
                val all = BitPerfectMode.entries
                AppSettings.setBitPerfectMode(all[(all.indexOf(bitPerfect) + 1) % all.size])
            },
        )
        CycleRow(
            title = "Automix performance",
            description = when (performance) {
                AutomixPerformanceMode.EFFICIENT -> "Efficient: 1 thread, lowest heat and battery use"
                AutomixPerformanceMode.BALANCED -> "Balanced: 2 threads, recommended"
                AutomixPerformanceMode.PERFORMANCE -> "Performance: 4 threads, fastest analysis"
            },
            onClick = {
                val all = AutomixPerformanceMode.entries
                AppSettings.setAutomixPerformanceMode(all[(all.indexOf(performance) + 1) % all.size])
            },
        )
    }
}

@Composable
private fun OptionRow(title: String, description: String, checked: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onToggle).padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth(0.8f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(description, style = MaterialTheme.typography.bodySmall)
        }
        Switch(checked = checked, onCheckedChange = { onToggle() })
    }
}

@Composable
private fun CycleRow(title: String, description: String, onClick: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(title, style = MaterialTheme.typography.bodyLarge)
        Text(description, style = MaterialTheme.typography.bodySmall)
    }
}
