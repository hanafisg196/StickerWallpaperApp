package com.animestickerappforwhatsapp.anime_sticker.utils

import com.google.android.libraries.ads.mobile.sdk.banner.AdView

/**
 * Cache AdView banner supaya tidak perlu request baru tiap kali slot ad
 * keluar-masuk viewport saat scroll (LazyColumn/LazyGrid dispose & recompose
 * ulang composable yang jauh di luar layar).
 *
 * PENTING soal kebijakan AdMob: reuse AdView yang sudah loaded itu diperbolehkan,
 * tapi jangan menyimpan iklan yang sudah di-load terlalu lama tanpa ditampilkan.
 * Karena itu ada [MAX_AGE_MS] — kalau AdView sudah lebih tua dari batas ini,
 * dia dianggap kadaluarsa dan sebaiknya di-load ulang, bukan dipakai lagi.
 *
 * Setiap key HARUS unik per konteks (screen + posisi), misalnya:
 *   "latest_packs_ad_3", "search_packs_ad_6", "wallpaper_grid_ad_12"
 * Jangan pakai key generik seperti "ad_3" saja kalau dipakai di banyak screen,
 * karena bisa saling bentrok/reuse AdView yang salah.
 */
object BannerAdCache {

    private const val MAX_AGE_MS = 30 * 60 * 1000L // 30 menit

    private data class Entry(val adView: AdView, val loadedAtMs: Long)

    private val cache = mutableMapOf<String, Entry>()

    /**
     * Ambil AdView yang sudah di-cache untuk key ini, kalau ada dan belum kadaluarsa.
     * Return null kalau tidak ada / sudah expired (entry expired otomatis dibuang & di-destroy).
     */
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
        // Kalau sebelumnya ada entry lama di key yang sama, destroy dulu biar gak leak.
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

    /** Panggil saat benar-benar keluar dari screen (bukan cuma scroll), mis. di onDispose level screen. */
    fun clearAll() {
        cache.values.forEach { AdManager.destroyBannerAd(it.adView) }
        cache.clear()
    }
}