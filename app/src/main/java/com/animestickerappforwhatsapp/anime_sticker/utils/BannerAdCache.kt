package com.animestickerappforwhatsapp.anime_sticker.utils

import com.google.android.libraries.ads.mobile.sdk.banner.AdView

object BannerAdCache {
    private const val MAX_AGE_MS = 30 * 60 * 1000L

    private data class Entry(val adView: AdView, val loadedAtMs: Long)

    private val cache = mutableMapOf<String, Entry>()
    fun get(key: String): AdView? {
        val entry = cache[key] ?: return null
        val age = System.currentTimeMillis() - entry.loadedAtMs
        if (age > MAX_AGE_MS) {
            AdManager.destroyBannerAd(entry.adView)
            cache.remove(key)
            return null
        }
        return entry.adView
    }

    fun put(key: String, adView: AdView) {
        cache[key]?.let { old ->
            if (old.adView !== adView) {
                AdManager.destroyBannerAd(old.adView)
            }
        }
        cache[key] = Entry(adView, System.currentTimeMillis())
    }

    fun remove(key: String) {
        cache.remove(key)?.let { AdManager.destroyBannerAd(it.adView) }
    }

    fun clearAll() {
        cache.values.forEach { AdManager.destroyBannerAd(it.adView) }
        cache.clear()
    }
}