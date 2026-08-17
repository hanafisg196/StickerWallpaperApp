package com.animestickerappforwhatsapp.anime_sticker

import android.app.Application
import android.content.ComponentCallbacks2
import android.os.Build
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.gif.AnimatedImageDecoder
import coil3.gif.GifDecoder
import com.animestickerappforwhatsapp.anime_sticker.di.appModule
import com.animestickerappforwhatsapp.anime_sticker.utils.AdManager
import com.animestickerappforwhatsapp.anime_sticker.utils.BannerAdCache
import com.google.firebase.FirebaseApp
import com.pixplicity.easyprefs.library.Prefs
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class MyApplication : Application(), SingletonImageLoader.Factory {

    override fun onCreate() {
        super.onCreate()
        AdManager.initSdkOnly(this)
        Prefs.Builder()
            .setContext(this)
            .setMode(MODE_PRIVATE)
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

    override fun onLowMemory() {
        super.onLowMemory()
        BannerAdCache.clearAll()
    }
    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW) {
            BannerAdCache.clearAll()
        }
    }
}