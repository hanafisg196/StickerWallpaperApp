package com.animestickerappforwhatsapp.anime_sticker.di

fun appModule() = listOf(
    provideHttpClientModule,
    provideRepositoryModule,
    provideViewModelModule,
    provideHelperModule,
    provideViewModelModule,
)