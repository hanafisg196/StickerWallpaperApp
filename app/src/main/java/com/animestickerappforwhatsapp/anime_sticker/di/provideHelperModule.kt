package com.animestickerappforwhatsapp.anime_sticker.di

import com.animestickerappforwhatsapp.anime_sticker.helper.GoogleAuthClient
import com.animestickerappforwhatsapp.anime_sticker.helper.PrefManagerCompat
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel.MainViewModel
import com.animestickerappforwhatsapp.anime_sticker.utils.BillingManager
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val provideHelperModule = module {
    single { PrefManagerCompat(androidContext()) }
    single { BillingManager(androidContext()) }
    viewModelOf(::MainViewModel)
    single { GoogleAuthClient() }
}