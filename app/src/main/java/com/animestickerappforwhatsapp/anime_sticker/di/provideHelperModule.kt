package com.animestickerappforwhatsapp.anime_sticker.di

import com.animestickerappforwhatsapp.anime_sticker.helper.GoogleAuthClient
import com.animestickerappforwhatsapp.anime_sticker.helper.PrefManagerCompat
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val provideHelperModule = module {
    single { PrefManagerCompat(androidContext()) }
    single { GoogleAuthClient() }
}