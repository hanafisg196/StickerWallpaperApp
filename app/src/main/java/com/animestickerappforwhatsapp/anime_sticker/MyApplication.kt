package com.animestickerappforwhatsapp.anime_sticker


import android.app.Application
import android.os.Build
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.gif.AnimatedImageDecoder
import coil3.gif.GifDecoder
import com.animestickerappforwhatsapp.anime_sticker.di.appModule
import com.animestickerappforwhatsapp.anime_sticker.utils.AdManager
import com.google.android.libraries.ads.mobile.sdk.MobileAds
import com.google.android.libraries.ads.mobile.sdk.common.RequestConfiguration
import com.google.android.libraries.ads.mobile.sdk.initialization.InitializationConfig
import com.google.firebase.FirebaseApp
import com.pixplicity.easyprefs.library.Prefs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class MyApplication : Application(), SingletonImageLoader.Factory {

    override fun onCreate() {
        super.onCreate()
        AdManager.initSdkOnly(this)
        val backgroundScope = CoroutineScope(Dispatchers.IO)
        backgroundScope.launch {
            MobileAds.initialize(
                this@MyApplication,
                InitializationConfig.Builder("ca-app-pub-3792678969480513~5249357094").build()
            ) {
//                val testDeviceIds = listOf("47d7f960-56fe-48de-b569-b195ad442817")
//                val configuration = RequestConfiguration.Builder()
//                    .setTestDeviceIds(testDeviceIds)
//                    .build()
//                MobileAds.setRequestConfiguration(configuration)
                AdManager.startPreloading()
            }
        }
        Prefs.Builder()
            .setContext(this)
            .setMode(android.content.Context.MODE_PRIVATE)
            .setPrefsName(packageName)
            .setUseDefaultSharedPreference(true)
            .build()

        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(this)
        }
        startKoin {
            androidContext(this@MyApplication)
            modules(appModule())
        }
    }

    override fun newImageLoader(context: PlatformContext): ImageLoader {
        return ImageLoader.Builder(context)
            .components {
                if (Build.VERSION.SDK_INT >= 28) {
                    add(AnimatedImageDecoder.Factory())
                } else {
                    add(GifDecoder.Factory())
                }
            }
            .build()
    }
}