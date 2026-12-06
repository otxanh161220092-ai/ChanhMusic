/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.automix

/**
 * Pure analysis pipeline: 22050 Hz mono PCM -> log-mel -> Beat This! logits -> beat grid.
 * The runner (ONNX on Android) is injected, so this stays platform-free.
 */
fun analyzeBeatGrid(pcm22050Mono: FloatArray, runner: OnnxRunner): BeatGrid? {
    if (pcm22050Mono.size < 22050 * 4) return null
    val (mel, frames) = logMelSpectrogram(pcm22050Mono)
    val (beatLogits, downbeatLogits) = inferLogits(mel, frames, runner)
    return beatGridFromLogits(beatLogits, downbeatLogits)
}
