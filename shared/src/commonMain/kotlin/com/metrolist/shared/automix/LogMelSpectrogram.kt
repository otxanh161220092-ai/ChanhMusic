package com.metrolist.shared.automix

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/*
 * Log-mel spectrogram matching the Beat This! preprocessing (torchaudio MelSpectrogram +
 * log1p(1000 * x)): 22050 Hz mono, n_fft 1024, hop 441, periodic Hann window, centred with
 * reflect padding, magnitude (power 1), 128 Slaney-scale mel bins from 30 Hz to 11000 Hz.
 * Specification from the CPJKU/beat_this repository (MIT). No code reused from other projects.
 */

const val MEL_SAMPLE_RATE = 22050
private const val N_FFT = 1024
private const val HOP = 441
private const val N_BINS = N_FFT / 2 + 1
private const val N_MELS = 128
private const val F_MIN = 30.0
private const val F_MAX = 11000.0
private const val LOG_MULTIPLIER = 1000.0

private fun hzToMelSlaney(f: Double): Double {
    val fSp = 200.0 / 3
    val minLogHz = 1000.0
    val minLogMel = minLogHz / fSp
    val logStep = ln(6.4) / 27.0
    return if (f >= minLogHz) minLogMel + ln(max(f, 1e-10) / minLogHz) / logStep else f / fSp
}

private fun melToHzSlaney(m: Double): Double {
    val fSp = 200.0 / 3
    val minLogHz = 1000.0
    val minLogMel = minLogHz / fSp
    val logStep = ln(6.4) / 27.0
    return if (m >= minLogMel) minLogHz * exp(logStep * (m - minLogMel)) else fSp * m
}

/** Filterbank laid out as [bin][mel], N_BINS x N_MELS. */
internal fun melFilterbank(): Array<DoubleArray> {
    val allFreqs = DoubleArray(N_BINS) { it * (MEL_SAMPLE_RATE / 2.0) / (N_BINS - 1) }
    val mLo = hzToMelSlaney(F_MIN)
    val mHi = hzToMelSlaney(F_MAX)
    val fPts = DoubleArray(N_MELS + 2) { melToHzSlaney(mLo + (mHi - mLo) * it / (N_MELS + 1)) }
    val fDiff = DoubleArray(N_MELS + 1) { fPts[it + 1] - fPts[it] }
    return Array(N_BINS) { b ->
        DoubleArray(N_MELS) { m ->
            val slopeDown = fPts[m] - allFreqs[b]
            val slopeUp = fPts[m + 2] - allFreqs[b]
            val down = -slopeDown / fDiff[m]
            val up = slopeUp / fDiff[m + 1]
            max(0.0, min(down, up))
        }
    }
}

/** In-place iterative radix-2 FFT. Length must be a power of two. */
internal fun fftInPlace(re: DoubleArray, im: DoubleArray) {
    val n = re.size
    var j = 0
    for (i in 1 until n) {
        var bit = n shr 1
        while (j and bit != 0) {
            j = j xor bit
            bit = bit shr 1
        }
        j = j xor bit
        if (i < j) {
            var t = re[i]; re[i] = re[j]; re[j] = t
            t = im[i]; im[i] = im[j]; im[j] = t
        }
    }
    var len = 2
    while (len <= n) {
        val ang = -2.0 * PI / len
        val wRe = cos(ang)
        val wIm = sin(ang)
        var i = 0
        while (i < n) {
            var curRe = 1.0
            var curIm = 0.0
            for (k in 0 until len / 2) {
                val a = i + k
                val b = a + len / 2
                val tRe = re[b] * curRe - im[b] * curIm
                val tIm = re[b] * curIm + im[b] * curRe
                re[b] = re[a] - tRe
                im[b] = im[a] - tIm
                re[a] += tRe
                im[a] += tIm
                val nRe = curRe * wRe - curIm * wIm
                curIm = curRe * wIm + curIm * wRe
                curRe = nRe
            }
            i += len
        }
        len = len shl 1
    }
}

/** Reflect index as in numpy/torch "reflect" padding (edge sample not repeated). */
private fun reflectIndex(i: Int, n: Int): Int {
    if (n == 1) return 0
    val period = 2 * (n - 1)
    var k = abs(i) % period
    if (k >= n) k = period - k
    return k
}

/** Returns frames x 128 log-mel values as a flat array, row-major (frame, mel). */
fun logMelSpectrogram(pcm: FloatArray): Pair<FloatArray, Int> {
    val pad = N_FFT / 2
    val paddedLen = pcm.size + 2 * pad
    val frames = 1 + (paddedLen - N_FFT) / HOP
    val window = DoubleArray(N_FFT) { 0.5 - 0.5 * cos(2.0 * PI * it / N_FFT) }
    val fb = melFilterbank()
    val out = FloatArray(frames * N_MELS)
    val re = DoubleArray(N_FFT)
    val im = DoubleArray(N_FFT)
    for (f in 0 until frames) {
        val start = f * HOP - pad
        for (i in 0 until N_FFT) {
            val idx = reflectIndex(start + i, pcm.size)
            re[i] = pcm[idx] * window[i]
            im[i] = 0.0
        }
        fftInPlace(re, im)
        for (m in 0 until N_MELS) {
            var acc = 0.0
            for (b in 0 until N_BINS) {
                val mag = sqrt(re[b] * re[b] + im[b] * im[b])
                acc += mag * fb[b][m]
            }
            out[f * N_MELS + m] = kotlin.math.ln(1.0 + LOG_MULTIPLIER * acc).toFloat()
        }
    }
    return out to frames
}
