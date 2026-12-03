/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.signature

import android.util.Log
import com.metrolist.shared.network.sharedOkHttpClient
import com.metrolist.shared.settings.Settings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.text.Normalizer
import java.util.Locale

/** Artist signature image from a user-configured signature API. */
data class ArtistSignature(
    val imageUrl: String,
    val aspect: Float,
    val format: String = "",
)

/** Album title logo from the same user-configured API. */
data class AlbumLogo(
    val imageUrl: String,
    val aspect: Float,
    val format: String = "",
)

/**
 * Lookups against the base URL and key the user enters in settings. Nothing here is
 * built in: without a configured URL every call returns null.
 */
object SignatureApi {
    private const val TAG = "SignatureApi"
    private const val CACHE_SIZE = 64
    private const val MISS_TTL_MS = 3 * 60 * 1000L
    private const val KEY_HEADER = "x-app-key"

    private class Entry<T>(val value: T?, val at: Long = System.currentTimeMillis()) {
        fun fresh(): Boolean = value != null || System.currentTimeMillis() - at < MISS_TTL_MS
    }

    private val signatureCache = lruCache<ArtistSignature>()
    private val logoCache = lruCache<AlbumLogo>()

    private fun <T> lruCache() =
        object : LinkedHashMap<String, Entry<T>>(CACHE_SIZE, 0.75f, true) {
            override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Entry<T>>) = size > CACHE_SIZE
        }

    /** Base URL without trailing slash, or null when the feature is off or the URL is not http(s). */
    fun baseUrl(): String? {
        if (!Settings.shared.signatureApiEnabled) return null
        val base = Settings.shared.signatureApiUrl.trim().trimEnd('/').take(500)
        return base.takeIf { it.startsWith("http://") || it.startsWith("https://") }
    }

    private fun key(): String = Settings.shared.signatureApiKey.trim()

    private fun String.folded(): String =
        Normalizer.normalize(lowercase(Locale.ROOT), Normalizer.Form.NFD).filter { it.isLetterOrDigit() }

    /** Cached signature for [artist], or null if not looked up yet. */
    fun cachedSignature(artist: String): ArtistSignature? {
        val base = baseUrl() ?: return null
        val k = "$base\n${artist.folded()}"
        return synchronized(signatureCache) { signatureCache[k] }?.takeIf { it.fresh() }?.value
    }

    suspend fun signatureFor(artist: String): ArtistSignature? {
        val base = baseUrl() ?: return null
        val name = artist.folded()
        if (name.isEmpty()) return null
        val k = "$base\n$name"
        synchronized(signatureCache) { signatureCache[k] }?.takeIf { it.fresh() }?.let { return it.value }
        val value =
            withContext(Dispatchers.IO) {
                runCatching {
                    val url = "$base/v1/signatures?artist=${URLEncoder.encode(artist, "UTF-8")}"
                    get(url)?.let { parseSignature(it) }
                }.onFailure { Log.d(TAG, "signature lookup failed: $it") }.getOrNull()
            }
        synchronized(signatureCache) { signatureCache[k] = Entry(value) }
        return value
    }

    fun cachedLogo(album: String, artist: String): AlbumLogo? {
        val base = baseUrl() ?: return null
        val k = "$base\n${album.folded()}\n${artist.folded()}"
        return synchronized(logoCache) { logoCache[k] }?.takeIf { it.fresh() }?.value
    }

    suspend fun logoFor(album: String, artist: String): AlbumLogo? {
        val base = baseUrl() ?: return null
        val k = "$base\n${album.folded()}\n${artist.folded()}"
        synchronized(logoCache) { logoCache[k] }?.takeIf { it.fresh() }?.let { return it.value }
        val value =
            withContext(Dispatchers.IO) {
                runCatching {
                    val url =
                        "$base/v1/albums?album=${URLEncoder.encode(album, "UTF-8")}" +
                            "&artist=${URLEncoder.encode(artist, "UTF-8")}"
                    get(url)?.let { parseLogo(it) }
                }.onFailure { Log.d(TAG, "logo lookup failed: $it") }.getOrNull()
            }
        synchronized(logoCache) { logoCache[k] = Entry(value) }
        return value
    }

    /** `true` when `GET base/v1/health` answers 2xx. */
    suspend fun checkHealth(baseUrl: String): Boolean =
        withContext(Dispatchers.IO) {
            runCatching {
                val request =
                    Request.Builder()
                        .url("${baseUrl.trim().trimEnd('/')}/v1/health")
                        .header(KEY_HEADER, key())
                        .get()
                        .build()
                sharedOkHttpClient.newCall(request).execute().use { it.isSuccessful }
            }.getOrDefault(false)
        }

    private fun get(url: String): String? {
        val request = Request.Builder().url(url).header(KEY_HEADER, key()).get().build()
        sharedOkHttpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return null
            return response.body?.string()
        }
    }

    /** Best signature by licence, format, verification, then panoramic shape (as in the reference app). */
    internal fun parseSignature(body: String): ArtistSignature? {
        val root = runCatching { JSONObject(body) }.getOrNull() ?: return null
        if (!root.has("signatures") && root.has("matches")) return null
        val list = root.optJSONArray("signatures") ?: return null
        var best: ArtistSignature? = null
        var bestScore = Int.MIN_VALUE
        var bestArea = -1L
        for (i in 0 until list.length()) {
            val sig = list.optJSONObject(i) ?: continue
            val url = extractUrl(sig) ?: continue
            val aspect = extractAspect(sig)
            val format = extractFormat(sig, url)
            val score = rank(sig, format, aspect)
            val area = extractArea(sig)
            if (best == null || score > bestScore || (score == bestScore && area > bestArea)) {
                bestScore = score
                bestArea = area
                best = ArtistSignature(url, aspect, format)
            }
        }
        return best
    }

    internal fun parseLogo(body: String): AlbumLogo? {
        val root = runCatching { JSONObject(body) }.getOrNull() ?: return null
        val logos = root.optJSONArray("logos") ?: return null
        for (i in 0 until logos.length()) {
            val item = logos.optJSONObject(i) ?: continue
            val url = extractUrl(item) ?: continue
            return AlbumLogo(url, extractAspect(item), extractFormat(item, url))
        }
        return null
    }

    private fun extractUrl(sig: JSONObject): String? {
        sig.optJSONObject("asset")?.optString("url")?.takeIf { it.startsWith("http") }?.let { return it }
        sig.optString("asset").takeIf { it.startsWith("http") }?.let { return it }
        sig.optString("url").takeIf { it.startsWith("http") }?.let { return it }
        sig.optString("original_url").takeIf { it.startsWith("http") }?.let { return it }
        return null
    }

    private fun extractFormat(sig: JSONObject, url: String): String {
        sig.optJSONObject("asset")?.optString("format")?.lowercase(Locale.ROOT)?.takeIf { it.isNotBlank() }?.let { return it }
        sig.optString("format").lowercase(Locale.ROOT).takeIf { it.isNotBlank() }?.let { return it }
        return url.substringBefore('?').substringAfterLast('.', "").lowercase(Locale.ROOT)
    }

    private fun extractAspect(sig: JSONObject): Float {
        val asset = sig.optJSONObject("asset")
        val w = sig.optInt("width").takeIf { it > 0 } ?: asset?.optInt("width")?.takeIf { it > 0 }
        val h = sig.optInt("height").takeIf { it > 0 } ?: asset?.optInt("height")?.takeIf { it > 0 }
        return if (w != null && h != null) w.toFloat() / h else 2.5f
    }

    private fun extractArea(sig: JSONObject): Long {
        val asset = sig.optJSONObject("asset")
        val w = sig.optInt("width").takeIf { it > 0 } ?: asset?.optInt("width")?.takeIf { it > 0 } ?: return 0
        val h = sig.optInt("height").takeIf { it > 0 } ?: asset?.optInt("height")?.takeIf { it > 0 } ?: return 0
        return w.toLong() * h
    }

    private fun rank(sig: JSONObject, format: String, aspect: Float): Int {
        val license =
            when (sig.optJSONObject("license")?.optString("status").orEmpty().lowercase(Locale.ROOT)) {
                "known" -> 2
                "requires_review" -> 1
                else -> 0
            }
        val formatScore = when (format) { "svg" -> 2; "png" -> 1; else -> 0 }
        val verification =
            when (sig.optString("verification").lowercase(Locale.ROOT)) {
                "artist_verified" -> 3
                "verified" -> 2
                "unverified" -> 1
                else -> 0
            }
        val panoramic = if (aspect >= 1.4f) 1 else 0
        return license * 1000 + formatScore * 100 + verification * 10 + panoramic
    }
}
