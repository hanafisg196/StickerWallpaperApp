package com.example.stickerwallpaperapp

import android.app.Application
import com.example.stickerwallpaperapp.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@MyApplication)
            modules(appModule())
        }
    }
}