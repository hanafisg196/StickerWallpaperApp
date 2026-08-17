package com.animestickerappforwhatsapp.anime_sticker

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.animestickerappforwhatsapp.anime_sticker.navigation.NavigationStack
import com.animestickerappforwhatsapp.anime_sticker.navigation.Screen
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel.MainViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel
import androidx.core.net.toUri
import androidx.lifecycle.lifecycleScope
import com.animestickerappforwhatsapp.anime_sticker.utils.AdManager
import com.animestickerappforwhatsapp.anime_sticker.utils.AdsIdsHandler
import com.animestickerappforwhatsapp.anime_sticker.utils.CheckPremiumUser
import com.animestickerappforwhatsapp.anime_sticker.utils.ConsentManager
import com.animestickerappforwhatsapp.anime_sticker.utils.FCMTokenHandler
import com.animestickerappforwhatsapp.anime_sticker.utils.RequestNotificationPermissionDialog
import com.google.android.libraries.ads.mobile.sdk.MobileAds
import com.google.android.libraries.ads.mobile.sdk.initialization.InitializationConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModel()
    private var pendingDeepLinkScreen by mutableStateOf<Screen?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleNotificationIntent(intent)
        val consentManager = ConsentManager(this)
        consentManager.gatherConsent { canRequestAds ->
            if (canRequestAds) {
                lifecycleScope.launch(Dispatchers.IO) {
                    MobileAds.initialize(
                        this@MainActivity,
                        InitializationConfig.Builder("ca-app-pub-3792678969480513~5249357094").build()
                    ) {
                        AdManager.startPreloading()
                    }
                }
            }
        }
        setContent {
            RequestNotificationPermissionDialog()
            AdsIdsHandler(viewModel = viewModel)
            FCMTokenHandler(viewModel = viewModel)
            CheckPremiumUser(viewModel = viewModel)
            NavigationStack(
                pendingDeepLink = pendingDeepLinkScreen,
                onDeepLinkHandled = { pendingDeepLinkScreen = null }
            )
        }
    }
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNotificationIntent(intent)
    }

    private fun handleNotificationIntent(intent: Intent?) {
        if (intent == null) return
        val extras = intent.extras
        if (extras != null) {
            for (key in extras.keySet()) {
                Log.d("FCM_INTENT", "Key: $key -> Value: ${extras.get(key)}")
            }
        }
        val fromNotification = intent.getStringExtra("from") == "notification" || extras?.containsKey("type") == true

        if (fromNotification) {
            val type = intent.getStringExtra("type") ?: ""
            val safeId = when (val rawId = extras?.get("id")) {
                is Int -> rawId
                is String -> rawId.toIntOrNull() ?: 0
                else -> 0
            }

            pendingDeepLinkScreen = when (type) {
                "pack" -> {
                    Screen.DetailStickerScreen(
                      identifier = safeId
                    )
                }
                "category" -> {
                    val title = intent.getStringExtra("title_category")
                        ?: intent.getStringExtra("category_title")
                        ?: ""
                    Screen.PackDetailScreen(
                        category = safeId,
                        title = title
                    )
                }
                "user" -> {
                    val name = intent.getStringExtra("name_user")
                        ?: intent.getStringExtra("name")
                        ?: ""
                    val image = intent.getStringExtra("image_user")
                        ?: intent.getStringExtra("image")
                        ?: ""
                    Screen.ProfilePackScreen(
                        userId = safeId,
                        userName = name,
                        avatar = image,
                        publisher = name
                    )
                }
                "wallpaper" -> {
                    val thumbnail = intent.getStringExtra("image") ?: ""
                    Screen.WallpaperDetailScreen(
                        id = safeId,
                        thumbnailUrl = thumbnail
                    )
                }
                "link" -> {
                    val url = intent.getStringExtra("link")
                    if (!url.isNullOrEmpty()) {
                        try {
                            val openBrowserIntent = Intent(Intent.ACTION_VIEW, url.toUri())
                            startActivity(openBrowserIntent)
                        } catch (e: Exception) {
                            Log.e("FCM_INTENT", "Gagal membuka URL: $url", e)
                        }
                    }
                    null
                }

                else -> null
            }
        }
    }
}