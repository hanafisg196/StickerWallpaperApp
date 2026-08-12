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
import com.pixplicity.easyprefs.library.Prefs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.coroutines.resume
import kotlin.time.Duration.Companion.milliseconds

/**
 * AdManager — Pusat pengaturan semua unit iklan AdMob menggunakan GMA Next-Gen SDK.
 *
 * ALUR PEMAKAIAN YANG BENAR (PENTING):
 *  1. Panggil [initSdkOnly] sedini mungkin (mis. Application.onCreate()).
 *     Fungsi ini TIDAK butuh Ad Unit ID, cuma App ID dari manifest.
 *  2. Ambil konfigurasi Ad Unit ID dari backend (mis. lewat receiveAdsIds()
 *     di ViewModel) dan simpan ke Prefs.
 *  3. SETELAH Prefs berisi Ad Unit ID yang valid, baru panggil [startPreloading].
 *
 * Kalau [startPreloading] dipanggil sebelum Ad Unit ID tersimpan di Prefs,
 * preload akan gagal karena request dengan ID kosong.
 *
 * CATATAN BANNER:
 *  - Beda dengan interstitial/rewarded, banner tidak punya Preloader bawaan SDK,
 *    jadi loadBannerAd() di sini menangani sendiri: retry dengan backoff kalau
 *    gagal, dan throttle (jeda minimum antar request) supaya tidak kena error
 *    AdMob "Too many recently failed requests ... wait a few seconds" saat
 *    banyak slot banner dimuat hampir bersamaan (mis. saat scroll cepat).
 */
object AdManager {
    private fun interstitialClickThreshold(): Int {
        val value = Prefs.getInt("ADMIN_INTERSTITIAL_CLICKS", 0)
        return if (value <= 0) 3 else value // guard: cegah divide-by-zero kalau belum di-set backend
    }
    private const val TAG = "AdManager"

    // PENTING: fungsi (bukan val) — supaya selalu baca nilai TERBARU dari Prefs,
    // bukan nilai beku dari saat AdManager pertama kali diakses.
    private fun adUnitInterstitial() = Prefs.getString("ADMIN_INTERSTITIAL_ADMOB_ID", "")
    private fun adUnitRewarded() = Prefs.getString("ADMIN_REWARDED_ADMOB_ID", "")
    private fun adUnitNative() = Prefs.getString("ADMIN_NATIVE_ADMOB_ID", "")
    private fun adUnitBanner() = Prefs.getString("ADMIN_BANNER_ADMOB_ID", "")

    private var isSdkInitialized = false
    private var clickCounter = 0


    /**
     * Inisialisasi GMA SDK saja. Aman dipanggil paling awal (Application.onCreate()),
     * karena tidak bergantung pada Ad Unit ID dari backend.
     */
    fun initSdkOnly(context: Context, onComplete: (() -> Unit)? = null) {
        if (isSdkInitialized) {
            onComplete?.invoke()
            return
        }
        CoroutineScope(Dispatchers.IO).launch {
            MobileAds.initialize(
                context,
                InitializationConfig.Builder(getAppId(context)).build()
            ) {
                Log.d(TAG, "GMA Next-Gen SDK initialization complete.")
                isSdkInitialized = true
                onComplete?.invoke()
            }
        }
    }

    /**
     * Mulai preload Interstitial & Rewarded.
     * WAJIB dipanggil SETELAH Ad Unit ID tersimpan di Prefs (mis. setelah
     * receiveAdsIds() sukses), dan setelah [initSdkOnly] selesai.
     */
    fun startPreloading() {
        if (!isSdkInitialized) {
            Log.e(TAG, "SDK belum diinisialisasi. Panggil initSdkOnly() dulu.")
            return
        }
        startPreloadInterstitial()
        startPreloadRewarded()
    }

    private fun getAppId(context: Context): String {
        return try {
            val appInfo = context.packageManager.getApplicationInfo(
                context.packageName,
                android.content.pm.PackageManager.GET_META_DATA
            )
            appInfo.metaData?.getString("com.google.android.gms.ads.APPLICATION_ID")
                ?: "ca-app-pub-3792678969480513~5249357094"
        } catch (e: Exception) {
            "ca-app-pub-3792678969480513~5249357094"
        }
    }

    // ==================== INTERSTITIAL (dengan aturan 3x klik) ====================

    private fun startPreloadInterstitial() {
        val unitId = adUnitInterstitial()
        if (unitId.isBlank()) {
            Log.e(TAG, "Interstitial ad unit ID kosong, preload dibatalkan.")
            return
        }

        val adRequest = AdRequest.Builder(unitId).build()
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

        InterstitialAdPreloader.start(unitId, preloadConfig, preloadCallback)
    }

    /**
     * Panggil fungsi ini di SETIAP titik yang dianggap "klik" oleh user
     * (misalnya tombol next, tombol aksi tertentu, dsb).
     * Interstitial akan otomatis tampil setiap kelipatan ke-3.
     */
    fun registerClickAndMaybeShowInterstitial(activity: Activity) {
        clickCounter++
        Log.d(TAG, "Klik ke-$clickCounter terdaftar.")

        val threshold = interstitialClickThreshold()
        if (clickCounter % threshold == 0) {
            showInterstitial(activity)
        }
    }

    fun showInterstitial(
        activity: Activity,
        onDismissed: (() -> Unit)? = null,
        onFailedToShow: ((String) -> Unit)? = null
    ) {
        val unitId = adUnitInterstitial()
        if (unitId.isBlank()) {
            Log.e(TAG, "Interstitial ad unit ID kosong.")
            onFailedToShow?.invoke("Ad unit ID belum tersedia")
            return
        }

        val ad = InterstitialAdPreloader.pollAd(unitId)
        if (ad == null) {
            Log.e(TAG, "The interstitial is not yet ready to be displayed.")
            onFailedToShow?.invoke("Iklan belum tersedia")
            return
        }

        ad.adEventCallback = object : InterstitialAdEventCallback {
            override fun onAdShowedFullScreenContent() {
                Log.d(TAG, "An interstitial appears.")
            }

            override fun onAdDismissedFullScreenContent() {
                Log.d(TAG, "The interstitial was closed.")
                onDismissed?.invoke()
            }

            override fun onAdFailedToShowFullScreenContent(
                fullScreenContentError: FullScreenContentError
            ) {
                Log.e(TAG, "Interstitial failed to display: ${fullScreenContentError.message}")
                onFailedToShow?.invoke(fullScreenContentError.message)
            }

            override fun onAdImpression() {
                Log.d(TAG, "Interstitials record impressions.")
            }

            override fun onAdClicked() {
                Log.d(TAG, "The interstitial was clicked.")
            }
        }

        ad.show(activity)
    }

    /** Reset counter klik manual jika diperlukan (misalnya saat masuk layar baru). */
    fun resetClickCounter() {
        clickCounter = 0
    }

    fun isInterstitialAvailable(): Boolean {
        val unitId = adUnitInterstitial()
        if (unitId.isBlank()) return false
        return InterstitialAdPreloader.isAdAvailable(unitId)
    }

    // ==================== REWARDED ====================

    private fun startPreloadRewarded() {
        val unitId = adUnitRewarded()
        if (unitId.isBlank()) {
            Log.e(TAG, "Rewarded ad unit ID kosong, preload dibatalkan.")
            return
        }

        val adRequest = AdRequest.Builder(unitId).build()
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

        RewardedAdPreloader.start(unitId, preloadConfig, preloadCallback)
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
        val unitId = adUnitRewarded()
        if (unitId.isBlank()) {
            Log.e(TAG, "Rewarded ad unit ID kosong.")
            onFailedToShow?.invoke("Ad unit ID belum tersedia")
            return
        }

        val ad = RewardedAdPreloader.pollAd(unitId)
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

    fun isRewardedAvailable(): Boolean {
        val unitId = adUnitRewarded()
        if (unitId.isBlank()) return false
        return RewardedAdPreloader.isAdAvailable(unitId)
    }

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
        val unitId = adUnitNative()
        if (unitId.isBlank()) {
            Log.e(TAG, "Native ad unit ID kosong, load dibatalkan.")
            return
        }

        val adRequest = NativeAdRequest
            .Builder(unitId, listOf(NativeAd.NativeAdType.NATIVE))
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

    // Antrian & throttle: pastikan request loadAd() untuk banner tidak ditembak
    // beruntun tanpa jeda (penyebab error AdMob "Too many recently failed requests").
    private val bannerRequestMutex = Mutex()
    private var lastBannerRequestAtMs = 0L
    private const val MIN_BANNER_REQUEST_INTERVAL_MS = 1200L

    // Retry dengan backoff kalau load gagal (termasuk NO_FILL / rate limit).
    private val BANNER_RETRY_DELAYS_MS = listOf(30_000L, 60_000L, 120_000L)

    /**
     * Buat, pasang, dan muat banner adaptive anchored ke dalam container yang diberikan.
     * @param widthDp lebar banner dalam dp, biasanya lebar layar (mis. hasil dari
     *                resources.displayMetrics atau container.width dikonversi ke dp).
     */
    fun loadBannerAd(
        activity: Activity,
        adViewContainer: FrameLayout,
        widthDp: Int,
        adSize: AdSize? = null,
        onLoaded: ((AdView) -> Unit)? = null,
        onFailed: ((LoadAdError) -> Unit)? = null,
        isCancelled: (() -> Boolean) = { false } // <-- baru
    ) {
        loadBannerAdInternal(
            activity, adViewContainer, widthDp, adSize,
            onLoaded, onFailed, retryAttempt = 0, isCancelled
        )
    }

    private fun loadBannerAdInternal(
        activity: Activity,
        adViewContainer: FrameLayout,
        widthDp: Int,
        adSize: AdSize?,
        onLoaded: ((AdView) -> Unit)?,
        onFailed: ((LoadAdError) -> Unit)?,
        retryAttempt: Int,
        isCancelled: () -> Boolean
    ) {
        if (isCancelled()) {
            Log.w(TAG, "Slot sudah di-dispose, load/retry banner dibatalkan.")
            return
        }
        val unitId = adUnitBanner()
        if (unitId.isBlank()) {
            Log.e(TAG, "Banner ad unit ID kosong, load dibatalkan.")
            return
        }

        if (activity.isFinishing || activity.isDestroyed) {
            Log.w(TAG, "Activity sudah tidak valid, load/retry banner dibatalkan.")
            return
        }
        if (retryAttempt < BANNER_RETRY_DELAYS_MS.size) {
            val delayMs = BANNER_RETRY_DELAYS_MS[retryAttempt]
            adViewContainer.postDelayed({
                if (!isCancelled()) {
                    loadBannerAdInternal(
                        activity, adViewContainer, widthDp, adSize,
                        onLoaded, onFailed, retryAttempt + 1, isCancelled
                    )
                }
            }, delayMs)
        }

        val adView = AdView(activity)
        adViewContainer.removeAllViews()
        adViewContainer.addView(adView)

        val finalAdSize = adSize ?: AdSize.getLargeAnchoredAdaptiveBannerAdSize(activity, widthDp)

        CoroutineScope(Dispatchers.Main).launch {
            bannerRequestMutex.withLock {
                val now = System.currentTimeMillis()
                val elapsed = now - lastBannerRequestAtMs
                if (elapsed < MIN_BANNER_REQUEST_INTERVAL_MS) {
                    delay((MIN_BANNER_REQUEST_INTERVAL_MS - elapsed).milliseconds)
                }
                if (adView.parent != adViewContainer) {
                    Log.w(TAG, "Banner container sudah tidak valid, request dibatalkan.")
                    return@withLock
                }

                val adRequest = BannerAdRequest.Builder(unitId, finalAdSize).build()
                suspendCancellableCoroutine<Unit> { cont ->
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
                                if (cont.isActive) cont.resume(Unit)
                            }

                            override fun onAdFailedToLoad(adError: LoadAdError) {
                                Log.e(TAG, "Banner ad gagal dimuat (percobaan ke-${retryAttempt + 1}): $adError")

                                if (retryAttempt < BANNER_RETRY_DELAYS_MS.size) {
                                    val delayMs = BANNER_RETRY_DELAYS_MS[retryAttempt]
                                    Log.d(TAG, "Retry banner dalam ${delayMs / 1000}s...")
                                    adViewContainer.postDelayed({
                                        loadBannerAdInternal(
                                            activity, adViewContainer, widthDp, adSize,
                                            onLoaded, onFailed, retryAttempt + 1, isCancelled
                                        )
                                    }, delayMs)
                                } else {
                                    Log.e(TAG, "Banner tetap gagal setelah ${BANNER_RETRY_DELAYS_MS.size} kali retry.")
                                    onFailed?.invoke(adError)
                                }
                                if (cont.isActive) cont.resume(Unit)
                            }
                        }
                    )
                }

                lastBannerRequestAtMs = System.currentTimeMillis()
            }
        }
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