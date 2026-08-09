package com.animestickerappforwhatsapp.anime_sticker.utils

import android.app.Activity
import android.content.Context
import android.util.Log
import android.view.ViewGroup
import android.widget.FrameLayout
import com.google.android.libraries.ads.mobile.sdk.MobileAds
import com.google.android.libraries.ads.mobile.sdk.banner.AdSize
import com.google.android.libraries.ads.mobile.sdk.banner.AdView
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAdEventCallback
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAdRequest
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.common.AdRequest
import com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.google.android.libraries.ads.mobile.sdk.common.PreloadCallback
import com.google.android.libraries.ads.mobile.sdk.common.PreloadConfiguration
import com.google.android.libraries.ads.mobile.sdk.common.ResponseInfo
import com.google.android.libraries.ads.mobile.sdk.initialization.InitializationConfig
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAdEventCallback
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAdPreloader
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAd
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdEventCallback
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdLoader
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdLoaderCallback
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdRequest
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardedAdEventCallback
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardedAdPreloader
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * AdManager — Pusat pengaturan semua unit iklan AdMob menggunakan GMA Next-Gen SDK.
 *
 * Fitur:
 *  - Inisialisasi SDK sekali di awal aplikasi (Application class / MainActivity)
 *  - Preload otomatis untuk Interstitial & Rewarded (pola preloader Next-Gen)
 *  - Interstitial otomatis tampil setiap 3x klik (counter global)
 *  - Native ad loader
 *  - Banner AdView helper
 *
 * PENTING: Ganti semua ID di bawah dengan Ad Unit ID asli Anda sebelum rilis.
 * ID di bawah ini adalah ID TEST resmi dari Google.
 */
object AdManager {

    private const val TAG = "AdManager"

    // ==================== AD UNIT ID (GANTI SEBELUM PRODUCTION) ====================
    // App ID (untuk AndroidManifest.xml): ca-app-pub-3940256099942544~3347511713
    private const val AD_UNIT_INTERSTITIAL = "ca-app-pub-3940256099942544/1033173712"
    private const val AD_UNIT_REWARDED = "ca-app-pub-3940256099942544/5224354917"
    private const val AD_UNIT_NATIVE = "ca-app-pub-3940256099942544/2247696110"
    private const val AD_UNIT_BANNER = "ca-app-pub-3940256099942544/9214589741"

    // ==================== STATE ====================
    private var isInitialized = false

    // Counter untuk aturan "interstitial tampil setiap 3x klik"
    private var clickCounter = 0
    private const val INTERSTITIAL_CLICK_THRESHOLD = 3

    // CATATAN COMPOSE: sengaja TIDAK menyimpan currentNativeAd/currentBannerAdView
    // sebagai singleton tunggal, karena di Compose bisa ada beberapa banner/native ad
    // aktif sekaligus di layar berbeda (mis. LazyColumn berisi banyak native ad).
    // Setiap pemanggil bertanggung jawab menyimpan & men-destroy instance miliknya
    // sendiri lewat DisposableEffect. Lihat contoh Compose di bagian bawah file ini.

    // ==================== INISIALISASI ====================

    /**
     * Panggil SEKALI saat aplikasi start, misalnya di Application.onCreate()
     * atau MainActivity.onCreate().
     *
     * Catatan: kalau kamu memilih memanggil MobileAds.initialize() sendiri
     * (mis. langsung di Application class agar bisa custom callback-nya),
     * JANGAN panggil fungsi initialize() ini juga — cukup panggil
     * AdManager.startPreloading() di dalam callback initialize completion kamu.
     */

    fun initialize(context: Context, onComplete: (() -> Unit)? = null) {
        if (isInitialized) {
            onComplete?.invoke()
            return
        }

        // Inisialisasi WAJIB dilakukan di background thread.
        CoroutineScope(Dispatchers.IO).launch {
            MobileAds.initialize(
                context,
                InitializationConfig.Builder(getAppId(context)).build()
            ) {
                Log.d(TAG, "GMA Next-Gen SDK selesai diinisialisasi.")
                isInitialized = true
                startPreloading()
                onComplete?.invoke()
            }
        }
    }

    /**
     * Mulai preload Interstitial & Rewarded.
     * Panggil ini di dalam callback completion dari MobileAds.initialize(),
     * baik yang dipanggil lewat AdManager.initialize() maupun yang kamu panggil
     * manual sendiri (mis. di MyApplication.onCreate()).
     */
    fun startPreloading() {
        isInitialized = true
        startPreloadInterstitial()
        startPreloadRewarded()
    }

    /**
     * Ambil App ID dari AndroidManifest.xml (meta-data com.google.android.gms.ads.APPLICATION_ID)
     * atau fallback ke App ID test.
     */
    private fun getAppId(context: Context): String {
        return try {
            val appInfo = context.packageManager.getApplicationInfo(
                context.packageName,
                android.content.pm.PackageManager.GET_META_DATA
            )
            appInfo.metaData?.getString("com.google.android.gms.ads.APPLICATION_ID")
                ?: "ca-app-pub-3940256099942544~3347511713"
        } catch (e: Exception) {
            "ca-app-pub-3940256099942544~3347511713"
        }
    }

    // ==================== INTERSTITIAL (dengan aturan 3x klik) ====================

    private fun startPreloadInterstitial() {
        val adRequest = AdRequest.Builder(AD_UNIT_INTERSTITIAL).build()
        val preloadConfig = PreloadConfiguration(adRequest, bufferSize = 2)

        val preloadCallback = object : PreloadCallback {
            override fun onAdFailedToPreload(preloadId: String, adError: LoadAdError) {
                Log.e(TAG, "Interstitial preload gagal: ${adError.message}")
            }

            override fun onAdsExhausted(preloadId: String) {
                Log.i(TAG, "Interstitial: stok preload habis untuk $preloadId")
            }

            override fun onAdPreloaded(preloadId: String, responseInfo: ResponseInfo) {
                Log.i(TAG, "Interstitial berhasil di-preload: $preloadId")
            }
        }

        InterstitialAdPreloader.start(AD_UNIT_INTERSTITIAL, preloadConfig, preloadCallback)
    }

    /**
     * Panggil fungsi ini di SETIAP titik yang dianggap "klik" oleh user
     * (misalnya tombol next, tombol aksi tertentu, dsb).
     * Interstitial akan otomatis tampil setiap kelipatan ke-3.
     */
    fun registerClickAndMaybeShowInterstitial(activity: Activity) {
        clickCounter++
        Log.d(TAG, "Klik ke-$clickCounter terdaftar.")

        if (clickCounter % INTERSTITIAL_CLICK_THRESHOLD == 0) {
            showInterstitial(activity)
        }
    }

    /** Tampilkan interstitial secara manual (tanpa menunggu counter klik). */
    fun showInterstitial(
        activity: Activity,
        onDismissed: (() -> Unit)? = null,
        onFailedToShow: ((String) -> Unit)? = null
    ) {
        val ad = InterstitialAdPreloader.pollAd(AD_UNIT_INTERSTITIAL)
        if (ad == null) {
            Log.e(TAG, "Interstitial belum siap ditampilkan.")
            onFailedToShow?.invoke("Iklan belum tersedia")
            return
        }

        ad.adEventCallback = object : InterstitialAdEventCallback {
            override fun onAdShowedFullScreenContent() {
                Log.d(TAG, "Interstitial tampil.")
            }

            override fun onAdDismissedFullScreenContent() {
                Log.d(TAG, "Interstitial ditutup.")
                onDismissed?.invoke()
            }

            override fun onAdFailedToShowFullScreenContent(
                fullScreenContentError: FullScreenContentError
            ) {
                Log.e(TAG, "Interstitial gagal tampil: ${fullScreenContentError.message}")
                onFailedToShow?.invoke(fullScreenContentError.message)
            }

            override fun onAdImpression() {
                Log.d(TAG, "Interstitial mencatat impression.")
            }

            override fun onAdClicked() {
                Log.d(TAG, "Interstitial diklik.")
            }
        }

        ad.show(activity)
    }

    /** Reset counter klik manual jika diperlukan (misalnya saat masuk layar baru). */
    fun resetClickCounter() {
        clickCounter = 0
    }

    fun isInterstitialAvailable(): Boolean =
        InterstitialAdPreloader.isAdAvailable(AD_UNIT_INTERSTITIAL)

    // ==================== REWARDED ====================

    private fun startPreloadRewarded() {
        val adRequest = AdRequest.Builder(AD_UNIT_REWARDED).build()
        val preloadConfig = PreloadConfiguration(adRequest, bufferSize = 2)

        val preloadCallback = object : PreloadCallback {
            override fun onAdFailedToPreload(preloadId: String, adError: LoadAdError) {
                Log.e(TAG, "Rewarded preload gagal: ${adError.message}")
            }

            override fun onAdsExhausted(preloadId: String) {
                Log.i(TAG, "Rewarded: stok preload habis untuk $preloadId")
            }

            override fun onAdPreloaded(preloadId: String, responseInfo: ResponseInfo) {
                Log.i(TAG, "Rewarded berhasil di-preload: $preloadId")
            }
        }

        RewardedAdPreloader.start(AD_UNIT_REWARDED, preloadConfig, preloadCallback)
    }

    /**
     * Tampilkan rewarded ad.
     * @param onUserEarnedReward dipanggil saat user berhasil mendapatkan reward
     * @param onDismissed dipanggil saat iklan ditutup (baik dapat reward atau tidak)
     * @param onFailedToShow dipanggil jika iklan gagal tampil atau belum tersedia
     */
    fun showRewarded(
        activity: Activity,
        onUserEarnedReward: (amount: Int, type: String) -> Unit,
        onDismissed: (() -> Unit)? = null,
        onFailedToShow: ((String) -> Unit)? = null
    ) {
        val ad = RewardedAdPreloader.pollAd(AD_UNIT_REWARDED)
        if (ad == null) {
            Log.e(TAG, "Rewarded belum siap ditampilkan.")
            onFailedToShow?.invoke("Iklan belum tersedia")
            return
        }

        ad.adEventCallback = object : RewardedAdEventCallback {
            override fun onAdShowedFullScreenContent() {
                Log.d(TAG, "Rewarded tampil.")
            }

            override fun onAdDismissedFullScreenContent() {
                Log.d(TAG, "Rewarded ditutup.")
                onDismissed?.invoke()
            }

            override fun onAdFailedToShowFullScreenContent(
                fullScreenContentError: FullScreenContentError
            ) {
                Log.e(TAG, "Rewarded gagal tampil: ${fullScreenContentError.message}")
                onFailedToShow?.invoke(fullScreenContentError.message)
            }

            override fun onAdImpression() {
                Log.d(TAG, "Rewarded mencatat impression.")
            }

            override fun onAdClicked() {
                Log.d(TAG, "Rewarded diklik.")
            }
        }

        ad.show(activity) { rewardItem ->
            Log.d(TAG, "User mendapat reward: ${rewardItem.amount} ${rewardItem.type}")
            onUserEarnedReward(rewardItem.amount, rewardItem.type)
        }
    }

    fun isRewardedAvailable(): Boolean =
        RewardedAdPreloader.isAdAvailable(AD_UNIT_REWARDED)

    // ==================== NATIVE ====================

    /**
     * Muat satu native ad.
     * @param onLoaded dipanggil saat native ad berhasil dimuat, gunakan objek NativeAd
     *                 untuk mem-bind data ke layout Anda (lihat NativeAdView Advanced guide).
     */
    fun loadNativeAd(
        onLoaded: (NativeAd) -> Unit,
        onFailed: (LoadAdError) -> Unit
    ) {
        val adRequest = NativeAdRequest
            .Builder(AD_UNIT_NATIVE, listOf(NativeAd.NativeAdType.NATIVE))
            .build()

        val adCallback = object : NativeAdLoaderCallback {
            override fun onNativeAdLoaded(nativeAd: NativeAd) {
                Log.d(TAG, "Native ad berhasil dimuat.")

                nativeAd.adEventCallback = object : NativeAdEventCallback {
                    override fun onAdShowedFullScreenContent() {}
                    override fun onAdDismissedFullScreenContent() {}
                    override fun onAdFailedToShowFullScreenContent(fullScreenContentError: FullScreenContentError) {}
                    override fun onAdImpression() {
                        Log.d(TAG, "Native ad mencatat impression.")
                    }
                    override fun onAdClicked() {
                        Log.d(TAG, "Native ad diklik.")
                    }
                }

                onLoaded(nativeAd)
            }

            override fun onAdFailedToLoad(adError: LoadAdError) {
                Log.e(TAG, "Native ad gagal dimuat: ${adError.message}")
                onFailed(adError)
            }
        }

        NativeAdLoader.load(adRequest, adCallback)
    }

    /** Hancurkan instance native ad tertentu (dipanggil oleh pemanggil, mis. DisposableEffect). */
    fun destroyNativeAd(nativeAd: NativeAd?) {
        nativeAd?.destroy()
    }

    // ==================== BANNER ====================

    /**
     * Buat, pasang, dan muat banner adaptive anchored ke dalam container yang diberikan.
     * @param widthDp lebar banner dalam dp, biasanya lebar layar (mis. hasil dari
     *                resources.displayMetrics atau container.width dikonversi ke dp).
     */
    fun loadBannerAd(
        activity: Activity,
        adViewContainer: FrameLayout,
        widthDp: Int,
        adSize: AdSize? = null, // kalau null, pakai adaptive Large (default lama)
        onLoaded: ((AdView) -> Unit)? = null,
        onFailed: ((LoadAdError) -> Unit)? = null
    ) {
        val adView = AdView(activity)
        adViewContainer.removeAllViews()
        adViewContainer.addView(adView)

        val finalAdSize = adSize ?: AdSize.getLargeAnchoredAdaptiveBannerAdSize(activity, widthDp)
        val adRequest = BannerAdRequest.Builder(AD_UNIT_BANNER, finalAdSize).build()

        adView.loadAd(
            adRequest,
            object : AdLoadCallback<com.google.android.libraries.ads.mobile.sdk.banner.BannerAd> {
                override fun onAdLoaded(
                    ad: com.google.android.libraries.ads.mobile.sdk.banner.BannerAd
                ) {
                    Log.d(TAG, "Banner ad berhasil dimuat.")
                    ad.adEventCallback = object : BannerAdEventCallback {
                        override fun onAdImpression() {
                            Log.d(TAG, "Banner ad mencatat impression.")
                        }
                        override fun onAdClicked() {
                            Log.d(TAG, "Banner ad diklik.")
                        }
                        override fun onAdShowedFullScreenContent() {}
                        override fun onAdDismissedFullScreenContent() {}
                        override fun onAdFailedToShowFullScreenContent(
                            fullScreenContentError: FullScreenContentError
                        ) {
                            Log.e(TAG, "Banner gagal tampil: ${fullScreenContentError.message}")
                        }
                    }
                    onLoaded?.invoke(adView)
                }

                override fun onAdFailedToLoad(adError: LoadAdError) {
                    Log.e(TAG, "Banner ad gagal dimuat: $adError")
                    onFailed?.invoke(adError)
                }
            }
        )
    }
    /** Lepaskan resource satu instance banner tertentu. */
    fun destroyBannerAd(adView: AdView?) {
        if (adView == null) return
        val parent = adView.parent
        if (parent is ViewGroup) {
            parent.removeView(adView)
        }
        adView.destroy()
    }
}