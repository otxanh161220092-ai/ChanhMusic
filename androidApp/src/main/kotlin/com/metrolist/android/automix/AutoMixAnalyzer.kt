/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.automix

import android.content.Context
import com.metrolist.shared.automix.AndroidBeatThisRunner
import com.metrolist.shared.automix.BeatGrid
import com.metrolist.shared.automix.analyzeBeatGrid
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Beat-grid analysis for automix, with a model loaded once from assets and an in-memory cache per song.
 * Analysis is slow (seconds per song), so it runs off the main thread and is serialized.
 */
object AutoMixAnalyzer {
    private const val MODEL_ASSET = "automix/beat_this_final0_q8.onnx"
    private const val MODEL_FILE = "beat_this_final0_q8.onnx"
    private const val MAX_DECODE_SECONDS = 360.0

    private val mutex = Mutex()
    private var appContext: Context? = null
    private var runner: AndroidBeatThisRunner? = null
    private val cache = object : LinkedHashMap<String, BeatGrid?>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, BeatGrid?>?): Boolean = size > 32
    }

    fun attach(context: Context) {
        appContext = context.applicationContext
    }

    /** Returns the beat grid for [key] (usually the video id), decoding [url] when it is not cached. */
    suspend fun gridFor(key: String, url: String, headers: Map<String, String> = emptyMap()): BeatGrid? =
        withContext(Dispatchers.Default) {
            val context = appContext ?: return@withContext null
            mutex.withLock {
                if (cache.containsKey(key)) return@withLock cache[key]
                val grid = runCatching {
                    // Decode up to MAX_DECODE_SECONDS so the fade point near the end of longer songs is covered.
                    val pcm = AndroidPcmDecoder.decodeMono22050(url, headers, MAX_DECODE_SECONDS) ?: return@runCatching null
                    analyzeBeatGrid(pcm, ensureRunner(context))
                }.getOrNull()
                cache[key] = grid
                grid
            }
        }

    private fun ensureRunner(context: Context): AndroidBeatThisRunner {
        runner?.let { return it }
        val dir = File(context.filesDir, "automix").apply { mkdirs() }
        val modelFile = File(dir, MODEL_FILE)
        if (!modelFile.exists() || modelFile.length() == 0L) {
            context.assets.open(MODEL_ASSET).use { input ->
                modelFile.outputStream().use { input.copyTo(it) }
            }
        }
        return AndroidBeatThisRunner.load(modelFile.absolutePath).also { runner = it }
    }
}
