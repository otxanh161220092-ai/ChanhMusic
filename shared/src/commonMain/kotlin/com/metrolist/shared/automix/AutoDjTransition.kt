package com.metrolist.shared.automix

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/*
 * Port of the transition-point logic from Mixxx Auto DJ
 * (src/library/autodj/autodjprocessor.cpp: calculateTransition, useFixedFadeTime,
 * getIntroStartSecond/getIntroEndSecond/getOutroStartSecond/getOutroEndSecond,
 * getFirstSoundSecond/getLastSoundSecond). Mixxx is licensed GPL-2.0-or-later.
 * Rewritten in Kotlin, operating on seconds instead of Mixxx's frame positions.
 */

const val MIN_TRACK_DURATION_SEC = 0.2

enum class TransitionMode { FULL_INTRO_OUTRO, FADE_AT_OUTRO_START, FIXED_FULL_TRACK, FIXED_SKIP_SILENCE }

/** Cue points of one track, in seconds. Null means the cue is not set. */
data class TrackCues(
    val durationSec: Double,
    val introStartSec: Double? = null,
    val introEndSec: Double? = null,
    val outroStartSec: Double? = null,
    val outroEndSec: Double? = null,
    val firstSoundSec: Double? = null,
    val lastSoundSec: Double? = null,
) {
    /** Mixxx getOutroEndSecond: fallback to last sound, then to the transition time. */
    fun outroEnd(transitionTime: Double): Double {
        val last = lastSoundSec ?: durationSec
        if (outroEndSec != null && outroEndSec <= durationSec) return outroEndSec
        if (outroStartSec == null || outroStartSec > durationSec) return last
        if (transitionTime >= 0 && last > outroStartSec) {
            val fromTime = outroStartSec + transitionTime
            return if (fromTime < last) fromTime else last
        }
        return outroStartSec
    }

    /** Mixxx getOutroStartSecond: falls back to outroEnd when not set. */
    fun outroStart(transitionTime: Double): Double {
        if (outroStartSec == null || outroStartSec > durationSec) return outroEnd(transitionTime)
        return outroStartSec
    }

    /** Mixxx getIntroStartSecond. */
    fun introStart(transitionTime: Double): Double {
        if (introStartSec == null || introStartSec > durationSec) {
            val first = firstSoundSec ?: 0.0
            if (introEndSec == null || introEndSec > durationSec) return first
            return if (transitionTime >= 0) introEndSec - transitionTime else introEndSec
        }
        return introStartSec
    }

    /** Mixxx getIntroEndSecond: zero-length intro if not set. */
    fun introEnd(transitionTime: Double): Double {
        if (introEndSec == null || introEndSec > durationSec) return introStart(transitionTime)
        return introEndSec
    }
}

data class Transition(
    val fromFadeBeginSec: Double,
    val fromFadeEndSec: Double,
    val toStartSec: Double,
)

/**
 * Chooses where the outgoing track starts fading and where the incoming track starts playing.
 * Simplified from Mixxx: the "already passed outro" and seek-recue branches are handled by the caller.
 */
fun calculateTransition(
    from: TrackCues,
    to: TrackCues,
    mode: TransitionMode,
    transitionTime: Double,
    fromPositionSec: Double,
    toPositionSec: Double,
): Transition? {
    if (from.durationSec < MIN_TRACK_DURATION_SEC || to.durationSec < MIN_TRACK_DURATION_SEC) return null

    var outroEnd = from.outroEnd(transitionTime)
    var outroStart = from.outroStart(transitionTime)
    if (fromPositionSec > outroStart) {
        outroStart = fromPositionSec
        if (fromPositionSec > outroEnd) outroEnd = min(outroStart + abs(transitionTime), from.durationSec)
    }
    val outroLength = outroEnd - outroStart

    val toOutroStart = to.outroStart(transitionTime).let { if (to.outroEnd(transitionTime) == it) it - transitionTime else it }
    var toStart = toPositionSec
    if (toPositionSec >= toOutroStart) toStart = to.introStart(transitionTime)

    var introLength = 0.0
    val introStart = to.introStart(transitionTime)
    val introEnd = to.introEnd(transitionTime)
    if (toStart < introEnd && introStart < introEnd) {
        introLength = introEnd - toStart
        if (introLength > (introEnd - introStart) * 2 &&
            introLength > (introEnd - introStart) + transitionTime &&
            introLength > outroLength
        ) {
            introLength = 0.0
        }
    }

    return when (mode) {
        TransitionMode.FULL_INTRO_OUTRO -> {
            var len = introLength
            if (outroLength > 0 && (len <= 0 || len > outroLength)) len = outroLength
            if (len > 0) {
                var end = toStart + len
                if (end > toOutroStart) {
                    len = toOutroStart - toStart
                    if (len <= 0) len = 1.0
                }
                Transition(outroEnd - len, outroEnd, toStart)
            } else {
                fixedFadeTime(from, to, fromPositionSec, outroEnd, toStart, transitionTime)
            }
        }
        TransitionMode.FADE_AT_OUTRO_START -> {
            var len = outroLength
            if (len > 0) {
                if (introLength > 0 && outroLength > introLength) len = introLength
                val end = toStart + len
                if (end > toOutroStart) {
                    len = toOutroStart - toStart
                    if (len <= 0) len = 1.0
                }
                Transition(outroStart, outroStart + len, toStart)
            } else if (introLength > 0) {
                Transition(outroEnd - introLength, outroEnd, toStart)
            } else {
                fixedFadeTime(from, to, fromPositionSec, outroEnd, toStart, transitionTime)
            }
        }
        TransitionMode.FIXED_FULL_TRACK,
        TransitionMode.FIXED_SKIP_SILENCE -> {
            val fromEnd = if (mode == TransitionMode.FIXED_SKIP_SILENCE) (from.lastSoundSec ?: from.durationSec) else from.durationSec
            fixedFadeTime(from, to, fromPositionSec, fromEnd, toStart, transitionTime)
        }
    }
}

/** Mixxx useFixedFadeTime: fade of length transitionTime that must end before the incoming outro. */
private fun fixedFadeTime(
    from: TrackCues,
    to: TrackCues,
    fromSec: Double,
    fadeEndSec: Double,
    toStartSec: Double,
    transitionTime: Double,
): Transition {
    if (transitionTime > 0.0) {
        val toOutroStart = to.outroStart(transitionTime).let { if (to.outroEnd(transitionTime) == it) it - transitionTime else it }
        var outroStartSec = toOutroStart
        var start = toStartSec
        if (outroStartSec <= start + MIN_TRACK_DURATION_SEC) {
            var end = to.outroEnd(transitionTime)
            if (end <= start + MIN_TRACK_DURATION_SEC) {
                end = to.durationSec
                if (end <= start + MIN_TRACK_DURATION_SEC) start = end - MIN_TRACK_DURATION_SEC
            }
            outroStartSec = (end - start) / 2 + start
        }
        val time = max(min(outroStartSec - start, transitionTime), MIN_TRACK_DURATION_SEC / 2)
        return Transition(max(fadeEndSec - time, fromSec), fadeEndSec, start)
    }
    return Transition(fadeEndSec, fadeEndSec, toStartSec + transitionTime)
}
