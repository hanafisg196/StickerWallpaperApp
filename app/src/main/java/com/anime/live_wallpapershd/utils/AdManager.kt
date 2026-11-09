package com.anime.live_wallpapershd.utils

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.ViewGroup
import android.widget.FrameLayout
import com.google.android.libraries.ads.mobile.sdk.MobileAds
import com.google.android.libraries.ads.mobile.sdk.banner.AdSize
import com.google.android.libraries.ads.mobile.sdk.banner.AdView
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAd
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
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Duration.Companion.milliseconds
import java.util.Collections
import java.util.WeakHashMap

object AdManager {
    private fun interstitialClickThreshold(): Int {
        val value = Prefs.getInt("ADMIN_INTERSTITIAL_CLICKS", 0)
        return if (value <= 0) 3 else value
    }
    private fun checkSubscribe(): Boolean = Prefs.getBoolean("SUBSCRIBE", false)
    private const val TAG = "AdManager"
    private fun adUnitInterstitial() = Prefs.getString("ADMIN_INTERSTITIAL_ADMOB_ID", "")
    private fun adUnitRewarded() = Prefs.getString("ADMIN_REWARDED_ADMOB_ID", "")
    private fun adUnitNative() = Prefs.getString("ADMIN_NATIVE_ADMOB_ID", "")
    private fun adUnitBanner() = Prefs.getString("ADMIN_BANNER_ADMOB_ID", "")

    private var isSdkInitialized = false
    private var clickCounter = 0

    // Helper: pastikan blok kode jalan di main thread, meskipun dipanggil
    // dari callback SDK yang mungkin datang dari background thread.
    // GMA Next-Gen SDK (ads_mobile_sdk) TIDAK menjamin fullscreen content
    // callback (onAdDismissedFullScreenContent, onAdFailedToShowFullScreenContent)
    // selalu di-deliver di main thread -- beda dari Mobile Ads SDK legacy.
    // Tanpa ini, consumer callback (onDismissed/onFailedToShow) yang
    // menyentuh UI (Toast, Compose state, dsb) bisa crash dengan
    // "Can't toast on a thread that has not called Looper.prepare()".
    private val mainHandler = Handler(Looper.getMainLooper())
    private fun runOnMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            block()
        } else {
            mainHandler.post(block)
        }
    }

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

    fun startPreloading() {
        if (!isSdkInitialized) {
            Log.e(TAG, "The SDK has not been initialized. Call initSdkOnly() first.")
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

    private fun startPreloadInterstitial() {
        val unitId = adUnitInterstitial()
        if (unitId.isBlank()) {
            Log.e(TAG, "Interstitial ad unit ID is empty; preload cancelled.")
            return
        }
        val adRequest = AdRequest.Builder(unitId).build()
        val preloadConfig = PreloadConfiguration(adRequest, bufferSize = 2)

        val preloadCallback = object : PreloadCallback {
            override fun onAdFailedToPreload(preloadId: String, adError: LoadAdError) {
                Log.e(TAG, "Interstitial preload failed: ${adError.message}")
            }

            override fun onAdsExhausted(preloadId: String) {
                Log.i(TAG, "Interstitial: preload stock is out for $preloadId")
            }

            override fun onAdPreloaded(preloadId: String, responseInfo: ResponseInfo) {
                Log.i(TAG, "Interstitial successfully preloaded: $preloadId")
            }
        }
        InterstitialAdPreloader.start(unitId, preloadConfig, preloadCallback)
    }

    fun registerClickAndMaybeShowInterstitial(activity: Activity) {
        if (checkSubscribe()) {
            return
        }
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
            Log.e(TAG, "Interstitial ad unit ID is empty.")
            onFailedToShow?.invoke("Ad unit ID is not yet available.")
            return
        }

        if (activity.isFinishing || activity.isDestroyed) {
            Log.w(TAG, "The activity is no longer valid; the interstitial will not be displayed.")
            return
        }

        val ad = InterstitialAdPreloader.pollAd(unitId)
        if (ad == null) {
            Log.e(TAG, "The interstitial is not yet ready to be displayed.")
            onFailedToShow?.invoke("Ads are not yet available.")
            return
        }

        ad.adEventCallback = object : InterstitialAdEventCallback {
            override fun onAdShowedFullScreenContent() {
                Log.d(TAG, "An interstitial appears.")
            }

            override fun onAdDismissedFullScreenContent() {
                Log.d(TAG, "The interstitial was closed.")
                runOnMain { onDismissed?.invoke() }
            }

            override fun onAdFailedToShowFullScreenContent(
                fullScreenContentError: FullScreenContentError
            ) {
                Log.e(TAG, "Interstitial failed to display: ${fullScreenContentError.message}")
                runOnMain { onFailedToShow?.invoke(fullScreenContentError.message) }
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

    fun resetClickCounter() {
        clickCounter = 0
    }

    fun isInterstitialAvailable(): Boolean {
        val unitId = adUnitInterstitial()
        if (unitId.isBlank()) return false
        return InterstitialAdPreloader.isAdAvailable(unitId)
    }

    private fun startPreloadRewarded() {
        val unitId = adUnitRewarded()
        if (unitId.isBlank()) {
            Log.e(TAG, "Rewarded ad unit ID is empty; preload cancelled.")
            return
        }

        val adRequest = AdRequest.Builder(unitId).build()
        val preloadConfig = PreloadConfiguration(adRequest, bufferSize = 2)

        val preloadCallback = object : PreloadCallback {
            override fun onAdFailedToPreload(preloadId: String, adError: LoadAdError) {
                Log.e(TAG, "Rewarded preload failed: ${adError.message}")
            }

            override fun onAdsExhausted(preloadId: String) {
                Log.i(TAG, "Rewarded: preload stock is out for$preloadId")
            }

            override fun onAdPreloaded(preloadId: String, responseInfo: ResponseInfo) {
                Log.i(TAG, "Rewarded successfully preloaded: $preloadId")
            }
        }

        RewardedAdPreloader.start(unitId, preloadConfig, preloadCallback)
    }

    fun showRewarded(
        activity: Activity,
        onUserEarnedReward: (amount: Int, type: String) -> Unit,
        onDismissed: (() -> Unit)? = null,
        onFailedToShow: ((String) -> Unit)? = null
    ) {
        val unitId = adUnitRewarded()
        if (unitId.isBlank()) {
            Log.e(TAG, "Rewarded ad unit ID is empty.")
            onFailedToShow?.invoke("Ad unit ID is not yet available.")
            return
        }

        if (activity.isFinishing || activity.isDestroyed) {
            Log.w(TAG, "The activity is no longer valid; the rewarded ad will not be shown.")
            return
        }

        val ad = RewardedAdPreloader.pollAd(unitId)
        if (ad == null) {
            Log.e(TAG, "The rewarded ad is not yet ready to be displayed.")
            onFailedToShow?.invoke("Ads are not yet available.")
            return
        }

        ad.adEventCallback = object : RewardedAdEventCallback {
            override fun onAdShowedFullScreenContent() {
                Log.d(TAG, "Rewarded Ad Displayed.")
            }

            override fun onAdDismissedFullScreenContent() {
                Log.d(TAG, "Rewarded has closed..")
                runOnMain { onDismissed?.invoke() }
            }

            override fun onAdFailedToShowFullScreenContent(
                fullScreenContentError: FullScreenContentError
            ) {
                Log.e(TAG, "Rewarded failed to appear.: ${fullScreenContentError.message}")
                runOnMain { onFailedToShow?.invoke(fullScreenContentError.message) }
            }

            override fun onAdImpression() {
                Log.d(TAG, "Rewarded ads record impressions.")
            }

            override fun onAdClicked() {
                Log.d(TAG, "Rewarded is clicked.")
            }
        }

        ad.show(activity) { rewardItem ->
            Log.d(TAG, "The user receives a reward.: ${rewardItem.amount} ${rewardItem.type}")
            runOnMain { onUserEarnedReward(rewardItem.amount, rewardItem.type) }
        }
    }

    fun isRewardedAvailable(): Boolean {
        val unitId = adUnitRewarded()
        if (unitId.isBlank()) return false
        return RewardedAdPreloader.isAdAvailable(unitId)
    }

    fun loadNativeAd(
        onLoaded: (NativeAd) -> Unit,
        onFailed: (LoadAdError) -> Unit
    ) {
        val unitId = adUnitNative()
        if (unitId.isBlank()) {
            Log.e(TAG, "Native ad unit ID is empty, load cancelled.")
            return
        }

        val adRequest = NativeAdRequest
            .Builder(unitId, listOf(NativeAd.NativeAdType.NATIVE))
            .build()

        val adCallback = object : NativeAdLoaderCallback {
            override fun onNativeAdLoaded(nativeAd: NativeAd) {
                Log.d(TAG, "The native ad loaded successfully.")

                nativeAd.adEventCallback = object : NativeAdEventCallback {
                    override fun onAdShowedFullScreenContent() {}
                    override fun onAdDismissedFullScreenContent() {}
                    override fun onAdFailedToShowFullScreenContent(fullScreenContentError: FullScreenContentError) {}
                    override fun onAdImpression() {
                        Log.d(TAG, "Native ad records impressions.")
                    }
                    override fun onAdClicked() {
                        Log.d(TAG, "The native ad is clicked.")
                    }
                }

                onLoaded(nativeAd)
            }

            override fun onAdFailedToLoad(adError: LoadAdError) {
                Log.e(TAG, "Native ad failed to load: ${adError.message}")
                onFailed(adError)
            }
        }

        NativeAdLoader.load(adRequest, adCallback)
    }

    fun destroyNativeAd(nativeAd: NativeAd?) {
        nativeAd?.destroy()
    }

    // ---------------------------------------------------------------------
    // BANNER - dioptimasi dengan state tracking per container.
    //
    // Kenapa ini penting: sebelumnya, setiap panggilan loadBannerAd() akan
    // SELALU destroy banner lama + request baru dari nol, walau containernya
    // sama dan bannernya sudah tayang. Kalau loadBannerAd() ke-trigger
    // berulang (mis. onResume(), recomposition, rebind item di list),
    // banner yang baru saja "fill" bisa dibuang sebelum sempat viewable
    // ≥1 detik untuk dihitung sebagai impression oleh AdMob -> request
    // numpuk, impression dikit.
    //
    // Solusi: simpan status per-container (job yang sedang berjalan +
    // ad unit/size yang sudah ter-load). Kalau slot sudah punya banner
    // valid dengan konfigurasi yang sama, reuse saja. Kalau ada request
    // lama yang belum selesai untuk slot yang sama, cancel dulu sebelum
    // mulai yang baru (hindari race 2 request bersamaan di 1 slot).
    // ---------------------------------------------------------------------

    private data class BannerSlotState(
        var job: Job? = null,
        var loadedUnitId: String? = null,
        var loadedAdSize: AdSize? = null,
        var loadedAdView: AdView? = null
    )

    private val bannerSlotStates: MutableMap<FrameLayout, BannerSlotState> =
        Collections.synchronizedMap(WeakHashMap())

    private fun slotStateFor(container: FrameLayout): BannerSlotState =
        bannerSlotStates.getOrPut(container) { BannerSlotState() }

    private val bannerRequestMutex = Mutex()
    private var lastBannerRequestAtMs = 0L
    private const val MIN_BANNER_REQUEST_INTERVAL_MS = 1200L
    private val BANNER_RETRY_DELAYS_MS = listOf(30_000L, 60_000L, 120_000L)

    // Helper untuk mapping BannerSize enum app ke SDK AdSize
    private fun BannerSize?.toSdkAdSize(activity: Activity, widthDp: Int): AdSize {
        return when (this) {
            BannerSize.STANDARD -> AdSize.BANNER
            BannerSize.LARGE -> AdSize.LARGE_BANNER
            BannerSize.MEDIUM_RECTANGLE -> AdSize.MEDIUM_RECTANGLE
            BannerSize.ADAPTIVE_LARGE -> AdSize.getLargeAnchoredAdaptiveBannerAdSize(activity, widthDp)
            BannerSize.ADAPTIVE_NORMAL, null -> AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(activity, widthDp)
        }
    }

    /**
     * Muat banner ke [adViewContainer]. Aman dipanggil berkali-kali untuk
     * container yang sama (mis. dari onResume/rebind) — kalau banner dengan
     * konfigurasi yang sama sudah ter-load & masih valid, request baru TIDAK
     * akan dikirim, cukup reuse yang sudah ada.
     */
    fun loadBannerAd(
        activity: Activity,
        adViewContainer: FrameLayout,
        widthDp: Int,
        adSize: BannerSize? = null,
        onLoaded: ((AdView) -> Unit)? = null,
        onFailed: ((LoadAdError) -> Unit)? = null,
        isCancelled: () -> Boolean = { false }
    ) {
        val sdkAdSize = adSize.toSdkAdSize(activity, widthDp)
        val unitId = adUnitBanner()
        if (unitId.isBlank()) {
            Log.e(TAG, "Banner ad unit ID is empty; load cancelled.")
            return
        }

        val state = slotStateFor(adViewContainer)

        // Reuse: slot ini sudah punya banner valid dengan konfigurasi sama,
        // dan view-nya masih benar-benar attached ke container -> jangan
        // buang & request ulang, cukup panggil onLoaded lagi.
        val existingAdView = state.loadedAdView
        if (existingAdView != null &&
            state.loadedUnitId == unitId &&
            state.loadedAdSize == sdkAdSize &&
            existingAdView.parent == adViewContainer
        ) {
            Log.d(TAG, "Banner slot ini sudah punya banner aktif, reuse (skip request baru).")
            onLoaded?.invoke(existingAdView)
            return
        }

        // Ada load sebelumnya yang belum kelar untuk slot yang sama ->
        // cancel dulu, supaya tidak ada 2 request bersaing di 1 slot.
        state.job?.cancel()

        val job = CoroutineScope(Dispatchers.Main).launch {
            loadBannerAdInternal(
                activity = activity,
                adViewContainer = adViewContainer,
                widthDp = widthDp,
                adSize = sdkAdSize,
                unitId = unitId,
                onLoaded = { adView ->
                    state.loadedUnitId = unitId
                    state.loadedAdSize = sdkAdSize
                    state.loadedAdView = adView
                    onLoaded?.invoke(adView)
                },
                onFailed = onFailed,
                retryAttempt = 0,
                isCancelled = isCancelled
            )
        }
        state.job = job
    }

    private suspend fun loadBannerAdInternal(
        activity: Activity,
        adViewContainer: FrameLayout,
        widthDp: Int,
        adSize: AdSize?,
        unitId: String,
        onLoaded: ((AdView) -> Unit)?,
        onFailed: ((LoadAdError) -> Unit)?,
        retryAttempt: Int,
        isCancelled: () -> Boolean
    ) {
        if (isCancelled()) {
            Log.w(TAG, "The slot has been disposed of, and the load/retry banner has been cancelled.")
            return
        }
        if (activity.isFinishing || activity.isDestroyed) {
            Log.w(TAG, "The activity is no longer valid; the banner load/retry has been cancelled.")
            return
        }

        // Hanya buang banner lama pada percobaan pertama (retryAttempt == 0);
        // saat retry setelah gagal load, tidak ada banner baru untuk dibuang.
        if (retryAttempt == 0) {
            destroyExistingBannerInContainer(adViewContainer)
        }
        val adView = AdView(activity)
        adViewContainer.addView(adView)
        val finalAdSize = adSize ?: AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(activity, widthDp)

        bannerRequestMutex.withLock {
            if (isCancelled() || activity.isFinishing || activity.isDestroyed) {
                Log.w(TAG, "Cancelled before the banner request was submitted.")
                return
            }

            val now = System.currentTimeMillis()
            val elapsed = now - lastBannerRequestAtMs
            if (elapsed < MIN_BANNER_REQUEST_INTERVAL_MS) {
                delay((MIN_BANNER_REQUEST_INTERVAL_MS - elapsed).milliseconds)
            }
            if (adView.parent != adViewContainer || isCancelled()) {
                Log.w(TAG, "Banner container is no longer valid; request cancelled.")
                return
            }

            lastBannerRequestAtMs = System.currentTimeMillis()

            val adRequest = BannerAdRequest.Builder(unitId, finalAdSize).build()
            adView.loadAd(
                adRequest,
                object : AdLoadCallback<BannerAd> {
                    override fun onAdLoaded(ad: BannerAd) {
                        if (isCancelled() || activity.isFinishing || activity.isDestroyed) {
                            Log.w(TAG, "Banner loaded successfully, but the slot is no longer valid, it was discarded.")
                            adView.destroy()
                            return
                        }
                        Log.d(TAG, "The banner ad loaded successfully.")
                        ad.adEventCallback = object : BannerAdEventCallback {
                            override fun onAdImpression() {
                                Log.d(TAG, "Banner ads record impressions.")
                            }
                            override fun onAdClicked() {
                                Log.d(TAG, "The banner ad is clicked.")
                            }
                            override fun onAdShowedFullScreenContent() {}
                            override fun onAdDismissedFullScreenContent() {}
                            override fun onAdFailedToShowFullScreenContent(
                                fullScreenContentError: FullScreenContentError
                            ) {
                                Log.e(TAG, "Banner failed to display: ${fullScreenContentError.message}")
                            }
                        }
                        onLoaded?.invoke(adView)
                    }

                    override fun onAdFailedToLoad(adError: LoadAdError) {
                        Log.e(TAG, "Banner ad failed to load (attempt ${retryAttempt + 1}): $adError")

                        if (isCancelled() || activity.isFinishing || activity.isDestroyed) {
                            Log.w(TAG, "Banner failed to load and the slot is no longer valid; retry cancelled")
                            return
                        }

                        if (retryAttempt < BANNER_RETRY_DELAYS_MS.size) {
                            val delayMs = BANNER_RETRY_DELAYS_MS[retryAttempt]
                            Log.d(TAG, "Retry internal banner ${delayMs / 1000}s...")
                            adViewContainer.postDelayed({
                                if (!isCancelled() && !activity.isFinishing && !activity.isDestroyed) {
                                    CoroutineScope(Dispatchers.Main).launch {
                                        loadBannerAdInternal(
                                            activity, adViewContainer, widthDp, adSize, unitId,
                                            onLoaded, onFailed, retryAttempt + 1, isCancelled
                                        )
                                    }
                                }
                            }, delayMs)
                        } else {
                            Log.e(TAG, "The banner still failed after... ${BANNER_RETRY_DELAYS_MS.size} retry count.")
                            onFailed?.invoke(adError)
                        }
                    }
                }
            )
        }
    }

    private fun destroyExistingBannerInContainer(adViewContainer: FrameLayout) {
        for (i in adViewContainer.childCount - 1 downTo 0) {
            val child = adViewContainer.getChildAt(i)
            if (child is AdView) {
                child.destroy()
            }
        }
        adViewContainer.removeAllViews()
    }

    /**
     * Panggil ini saat slot benar-benar tidak dipakai lagi (mis. di
     * onDestroyView / onDestroy), BUKAN setiap kali layar di-resume.
     */
    fun destroyBannerAd(adView: AdView?) {
        if (adView == null) return
        val parent = adView.parent
        if (parent is ViewGroup) {
            parent.removeView(adView)
        }
        adView.destroy()
    }

    /**
     * Bersihkan state & cancel job untuk sebuah container. Panggil ini di
     * lifecycle cleanup (onDestroyView/onDestroy) supaya tidak ada job
     * banner yang jalan di background untuk slot yang sudah tidak ada.
     */
    fun clearBannerSlot(adViewContainer: FrameLayout) {
        val state = bannerSlotStates.remove(adViewContainer) ?: return
        state.job?.cancel()
        destroyBannerAd(state.loadedAdView)
    }
}