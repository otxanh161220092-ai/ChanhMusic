/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.automix

/** Length of the mix, in beats of the outgoing track at its own tempo. */
const val AUTOMIX_FADE_BEATS = 16

/**
 * Plan for one transition. All times are media seconds on each track's own timeline.
 * [phaseOffsetSec] is computed but not applied yet: beat phase alignment needs a seek on the incoming track.
 */
data class AutoMixPlan(
    val outgoingBpm: Double,
    val incomingBpm: Double,
    val targetBpm: Double,
    val syncEnabled: Boolean,
    val outgoingSpeed: Double,
    val incomingSpeed: Double,
    val fadeStartSec: Double,
    val fadeDurationSec: Double,
    val incomingStartSec: Double,
    val phaseOffsetSec: Double,
) {
    val fadeEndSec: Double get() = fadeStartSec + fadeDurationSec
}

/**
 * Builds the mix from two beat grids, following Mixxx Auto DJ:
 * the fade starts on a downbeat of the outgoing track, lasts [AUTOMIX_FADE_BEATS] beats, and the
 * incoming track starts on its first downbeat. Tempos meet at the average of the two BPMs.
 * Returns null when there is no usable downbeat before the fade would have to start.
 */
fun buildAutoMixPlan(
    outgoing: BeatGrid,
    outgoingDurationSec: Double,
    incoming: BeatGrid,
): AutoMixPlan? {
    if (outgoing.bpm <= 0.0 || incoming.bpm <= 0.0) return null
    val sync = planSync(outgoing.bpm, incoming.bpm, outgoingConfidence = 1.0, incomingConfidence = 1.0)
    // Fade length in media time: the outgoing track is sped up or slowed down, so its media beat is 60/bpm.
    val fadeMedia = AUTOMIX_FADE_BEATS * 60.0 / outgoing.bpm
    val limit = outgoingDurationSec - fadeMedia
    val fadeStart = outgoing.downbeatsSec.filter { it >= 0.0 && it <= limit }.maxOrNull() ?: return null
    val incomingStart = incoming.downbeatsSec.firstOrNull() ?: incoming.beatsSec.firstOrNull() ?: 0.0
    val phase =
        phaseOffsetSeconds(
            outDownbeatAtFade = fadeStart,
            inFirstDownbeat = incomingStart,
            inBeatInterval = 60.0 / incoming.bpm,
            inSpeed = sync.incomingSpeed,
        )
    return AutoMixPlan(
        outgoingBpm = outgoing.bpm,
        incomingBpm = incoming.bpm,
        targetBpm = sync.targetBpm,
        syncEnabled = sync.syncEnabled,
        outgoingSpeed = sync.outgoingSpeed,
        incomingSpeed = sync.incomingSpeed,
        fadeStartSec = fadeStart,
        fadeDurationSec = fadeMedia,
        incomingStartSec = incomingStart,
        phaseOffsetSec = phase,
    )
}
