package com.anime.live_wallpapershd

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.anime.live_wallpapershd.navigation.NavigationStack
import com.anime.live_wallpapershd.navigation.Screen
import com.anime.live_wallpapershd.screens.dashboard.viewmodel.MainViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel
import androidx.core.net.toUri
import androidx.lifecycle.lifecycleScope
import com.anime.live_wallpapershd.ui.theme.AnimeStickerTheme
import com.anime.live_wallpapershd.ui.theme.isAppInDarkTheme
import com.anime.live_wallpapershd.utils.AdManager
import com.anime.live_wallpapershd.utils.AdsIdsHandler
import com.anime.live_wallpapershd.utils.CheckPremiumUser
import com.anime.live_wallpapershd.utils.ConsentManager
import com.anime.live_wallpapershd.utils.FCMTokenHandler
import com.anime.live_wallpapershd.utils.RequestNotificationPermissionDialog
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
                        InitializationConfig.Builder("ca-app-pub-3792678969480513~8335040268").build()
                    ) {
                        AdManager.startPreloading()
                    }
                }
            }
        }
        setContent {
            AnimeStickerTheme(darkTheme = isAppInDarkTheme()) {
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