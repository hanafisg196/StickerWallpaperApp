package com.anime.live_wallpapershd.di

import com.anime.live_wallpapershd.helper.GoogleAuthClient
import com.anime.live_wallpapershd.helper.PrefManagerCompat
import com.anime.live_wallpapershd.screens.dashboard.viewmodel.MainViewModel
import com.anime.live_wallpapershd.utils.BillingManager
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val provideHelperModule = module {
    single { PrefManagerCompat(androidContext()) }
    single { BillingManager(androidContext()) }
    viewModelOf(::MainViewModel)
    single { GoogleAuthClient() }
}