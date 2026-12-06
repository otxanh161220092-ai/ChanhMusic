package com.metrolist.shared.automix

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/*
 * Runner for the Beat This! beat/downbeat model (ONNX export).
 * Written from the specification in the CPJKU/beat_this repository (MIT License,
 * Copyright (c) 2024 Institute of Computational Perception, JKU Linz):
 *   inference.py (chunking, border handling, keep_first overlap),
 *   model/postprocessor.py (minimal postprocessing: max-pool over +/-3 frames, logit > 0,
 *   adjacent-peak deduplication).
 * This file does not reuse code from any other project.
 *
 * Input contract: log-mel spectrogram, frames x 128 bins, 50 frames per second
 * (22050 Hz, hop 441). Model output: two logit arrays (beat, downbeat) per frame.
 *
 * Inference itself is delegated to [OnnxRunner] so this file has no Android dependency.
 */

const val BEAT_THIS_FPS = 50
const val BEAT_THIS_MELS = 128
private const val CHUNK_FRAMES = 1500
private const val BORDER_FRAMES = 6

/** Implemented with ONNX Runtime on Android. Input is shape [1, frames, 128], outputs are [1, frames] x2. */
fun interface OnnxRunner {
    fun run(mel: FloatArray, frames: Int): Pair<FloatArray, FloatArray>
}

data class BeatGrid(
    val beatsSec: List<Double>,
    val downbeatsSec: List<Double>,
    val bpm: Double,
)

/** Runs the model over the spectrogram in overlapping chunks, keeping the centre of each chunk. */
fun inferLogits(mel: FloatArray, frames: Int, runner: OnnxRunner): Pair<FloatArray, FloatArray> {
    val beat = FloatArray(frames)
    val downbeat = FloatArray(frames)
    val stride = CHUNK_FRAMES - 2 * BORDER_FRAMES
    var start = 0
    while (start < frames) {
        val length = min(CHUNK_FRAMES, frames - start)
        if (length <= 2 * BORDER_FRAMES && start > 0) break
        val chunk = mel.copyOfRange(start * BEAT_THIS_MELS, (start + length) * BEAT_THIS_MELS)
        val (b, d) = runner.run(chunk, length)
        val keepFrom = if (start == 0) 0 else BORDER_FRAMES
        val keepTo = if (start + length >= frames) length else length - BORDER_FRAMES
        for (i in keepFrom until keepTo) {
            beat[start + i] = b[i]
            downbeat[start + i] = d[i]
        }
        if (start + length >= frames) break
        start += stride
    }
    return beat to downbeat
}

/** Minimal postprocessing: local maxima within +/-3 frames (70 ms), logit > 0, adjacent peaks merged. */
fun pickPeakFrames(logits: FloatArray): List<Double> {
    val peaks = ArrayList<Int>()
    for (i in logits.indices) {
        val v = logits[i]
        if (v <= 0f) continue
        val lo = max(0, i - 3)
        val hi = min(logits.size - 1, i + 3)
        var isMax = true
        for (j in lo..hi) if (logits[j] > v) { isMax = false; break }
        if (isMax) peaks.add(i)
    }
    return deduplicatePeaks(peaks)
}

/** Merges runs of peaks at most one frame apart into their mean position. */
internal fun deduplicatePeaks(peaks: List<Int>): List<Double> {
    if (peaks.isEmpty()) return emptyList()
    val result = ArrayList<Double>()
    var p = peaks[0].toDouble()
    var c = 1
    for (k in 1 until peaks.size) {
        val p2 = peaks[k]
        if (p2 - p <= 1.0) {
            c += 1
            p += (p2 - p) / c
        } else {
            result.add(p)
            p = p2.toDouble()
            c = 1
        }
    }
    result.add(p)
    return result
}

/** Full pass: logits to beat and downbeat times in seconds, plus BPM from the median beat interval. */
fun beatGridFromLogits(beatLogits: FloatArray, downbeatLogits: FloatArray): BeatGrid? {
    val beats = pickPeakFrames(beatLogits).map { it / BEAT_THIS_FPS }
    if (beats.size < 4) return null
    val intervals = beats.zipWithNext { a, b -> b - a }.filter { it > 0.0 }.sorted()
    if (intervals.isEmpty()) return null
    val median = intervals[intervals.size / 2]
    val bpm = 60.0 / median
    val downbeats = pickPeakFrames(downbeatLogits).map { it / BEAT_THIS_FPS }
        .map { t -> beats.minByOrNull { abs(it - t) } ?: t }
        .distinct()
        .sorted()
    return BeatGrid(beats, downbeats, bpm)
}
