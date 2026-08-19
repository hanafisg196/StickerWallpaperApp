package com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel

import android.annotation.SuppressLint
import android.app.Activity
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.animestickerappforwhatsapp.anime_sticker.data.networking.Result
import com.animestickerappforwhatsapp.anime_sticker.data.repository.NetworkRepository
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.PlanType
import com.animestickerappforwhatsapp.anime_sticker.utils.BillingManager
import com.pixplicity.easyprefs.library.Prefs
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(
    private val networkRepository: NetworkRepository,
    private val billingManager: BillingManager
) : ViewModel() {

    private val _isLoggedIn = MutableStateFlow(Prefs.getBoolean("LOGGED", false))
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    val isPremium: StateFlow<Boolean> = billingManager.isPremium
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    // Gunakan SharingStarted.Eagerly agar combine SELALU aktif di background
    val isSubscribed: StateFlow<Boolean> = combine(
        billingManager.isPremium,
        _isLoggedIn
    ) { googlePlayPremium, loggedIn ->
        val finalStatus = loggedIn && googlePlayPremium

        // Simpan ke Prefs secara realtime
        Prefs.putBoolean("SUBSCRIBE", finalStatus)
        Log.d(
            "MainViewModel",
            "Realtime SUBSCRIBE: $finalStatus (LoggedIn: $loggedIn, PlayPremium: $googlePlayPremium)"
        )
        finalStatus
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = Prefs.getBoolean("LOGGED", false) && billingManager.isPremium.value
    )

    val prices: StateFlow<Map<PlanType, String?>> = billingManager.prices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val isLoadingProducts: StateFlow<Boolean> = billingManager.isLoadingProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val purchaseError: StateFlow<String?> = billingManager.purchaseError
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        billingManager.startConnection()
        viewModelScope.launch {
            isSubscribed.collect { status ->
                Log.d("MainViewModel", "Observed isSubscribed change: $status")
            }
        }
    }

    fun onLoginSuccess() {
        Prefs.putBoolean("LOGGED", true)
        _isLoggedIn.value = true
        billingManager.startConnection()
    }

    fun onLogout() {
        Prefs.putBoolean("LOGGED", false)
        Prefs.putBoolean("SUBSCRIBE", false)
        Prefs.remove("ID_USER")
        Prefs.remove("SALT_USER")
        Prefs.remove("TOKEN_USER")
        Prefs.remove("NAME_USER")
        Prefs.remove("TYPE_USER")
        Prefs.remove("USERNAME")
        Prefs.remove("IMAGE_USER")
        _isLoggedIn.value = false
    }

    fun buyPlan(activity: Activity, plan: PlanType) {
        billingManager.launchPurchase(activity, plan)
    }

    fun clearError() {
        billingManager.clearPurchaseError()
    }

    @SuppressLint("EmptySuperCall")
    override fun onCleared() {
        super.onCleared()
        billingManager.endConnection()
    }
    fun downloadCounter(id: Int) {
        viewModelScope.launch {
            when (val result = networkRepository.downloadWallpaperCounter(id)) {
                is Result.Success -> {
                    Log.d(
                        "Download Counter",
                        "✅ Wallpaper download counter successfully updated: ${result.value}"
                    )
                }

                is Result.Loading -> {
                    Log.d(
                        "Download Counter",
                        "⏳ Updating wallpaper download counter..."
                    )
                }

                is Result.Error -> {
                    Log.e(
                        "Download Counter",
                        "❌ Failed to update wallpaper download counter: $result"
                    )
                }
            }
        }
    }


    fun sendTokenToBackend(token: String) {
        viewModelScope.launch {
            when (val result = networkRepository.addDevice(token)) {
                is Result.Success -> {
                    Log.d("FCM_BACKEND", "✅ The FCM token was successfully saved to the backend.: ${result.value}")
                }
                is Result.Loading -> {
                    Log.d("FCM_BACKEND", "⏳ Registering the device with the backend...")
                }
                is Result.Error -> {
                    Log.e("FCM_BACKEND", "❌ Failed to register the device with the backend.: $result")
                }
            }
        }
    }

    data class AdsConfig(
        // General
        val rewardedAdType: String = "ADMOB",
        val interstitialType: String = "ADMOB",
        val bannerType: String = "ADMOB",
        val nativeType: String = "ADMOB",

        // Admin / Publisher
        val appId: String = "",
        val publisherId: String = "",

        // AdMob IDs
        val rewardedAdmobId: String = "",
        val interstitialAdmobId: String = "",
        val bannerAdmobId: String = "",
        val nativeAdmobId: String = "",

        // Facebook IDs
        val nativeBannerFacebookId: String = "",
        val interstitialFacebookId: String = "",
        val bannerFacebookId: String = "",
        val nativeFacebookId: String = "",

        // Numeric config
        val interstitialClicks: Int = 0,
        val nativeLines: Int = 0
    )

    fun receiveAdsIds(
        code: Int,
        onComplete: (() -> Unit)? = null,
        onError: (() -> Unit)? = null
    ) {
        viewModelScope.launch {
            when (val result = networkRepository.checkVersion(code)) {
                is Result.Success -> {
                    val values = result.value.values

                    fun get(name: String) = values.firstOrNull { it.name == name }

                    val config = AdsConfig(
                        rewardedAdType         = get("ADMIN_REWARDED_AD_TYPE")?.asString ?: "ADMOB",
                        interstitialType       = get("ADMIN_INTERSTITIAL_TYPE")?.asString ?: "ADMOB",
                        bannerType             = get("ADMIN_BANNER_TYPE")?.asString ?: "ADMOB",
                        nativeType             = get("ADMIN_NATIVE_TYPE")?.asString ?: "ADMOB",

                        appId                  = get("ADMIN_APP_ID")?.asString ?: "",
                        publisherId            = get("ADMIN_PUBLISHER_ID")?.asString ?: "",

                        rewardedAdmobId        = get("ADMIN_REWARDED_ADMOB_ID")?.asString ?: "",
                        interstitialAdmobId    = get("ADMIN_INTERSTITIAL_ADMOB_ID")?.asString ?: "",
                        bannerAdmobId          = get("ADMIN_BANNER_ADMOB_ID")?.asString ?: "",
                        nativeAdmobId          = get("ADMIN_NATIVE_ADMOB_ID")?.asString ?: "",

                        nativeBannerFacebookId = get("ADMIN_NATIVE_BANNER_FACEBOOK_ID")?.asString ?: "",
                        interstitialFacebookId = get("ADMIN_INTERSTITIAL_FACEBOOK_ID")?.asString ?: "",
                        bannerFacebookId       = get("ADMIN_BANNER_FACEBOOK_ID")?.asString ?: "",
                        nativeFacebookId       = get("ADMIN_NATIVE_FACEBOOK_ID")?.asString ?: "",

                        interstitialClicks     = get("ADMIN_INTERSTITIAL_CLICKS")?.asInt ?: 0,
                        nativeLines            = get("ADMIN_NATIVE_LINES")?.asInt ?: 0
                    )

                    saveAdsConfigToPrefs(config)

                    Log.d("RECEIVE_ADS", "✅ Ad configuration successfully retrieved and saved.")
                    onComplete?.invoke()
                }
                is Result.Loading -> { }
                is Result.Error -> {
                    Log.e("RECEIVE_ADS", "❌ Failed to receive Ad ID: $result")
                    onError?.invoke()
                }
            }
        }
    }

    fun saveAdsConfigToPrefs(config: AdsConfig) {
        Prefs.putString("ADMIN_REWARDED_AD_TYPE", config.rewardedAdType)
        Prefs.putString("ADMIN_INTERSTITIAL_TYPE", config.interstitialType)
        Prefs.putString("ADMIN_BANNER_TYPE", config.bannerType)
        Prefs.putString("ADMIN_NATIVE_TYPE", config.nativeType)

        Prefs.putString("ADMIN_APP_ID", config.appId)
        Prefs.putString("ADMIN_PUBLISHER_ID", config.publisherId)

        Prefs.putString("ADMIN_REWARDED_ADMOB_ID", config.rewardedAdmobId)
        Prefs.putString("ADMIN_INTERSTITIAL_ADMOB_ID", config.interstitialAdmobId)
        Prefs.putString("ADMIN_BANNER_ADMOB_ID", config.bannerAdmobId)
        Prefs.putString("ADMIN_NATIVE_ADMOB_ID", config.nativeAdmobId)

        Prefs.putString("ADMIN_NATIVE_BANNER_FACEBOOK_ID", config.nativeBannerFacebookId)
        Prefs.putString("ADMIN_INTERSTITIAL_FACEBOOK_ID", config.interstitialFacebookId)
        Prefs.putString("ADMIN_BANNER_FACEBOOK_ID", config.bannerFacebookId)
        Prefs.putString("ADMIN_NATIVE_FACEBOOK_ID", config.nativeFacebookId)

        Prefs.putInt("ADMIN_INTERSTITIAL_CLICKS", config.interstitialClicks)
        Prefs.putInt("ADMIN_NATIVE_LINES", config.nativeLines)
    }
}