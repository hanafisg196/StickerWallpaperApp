package com.anime.live_wallpapershd.di

fun appModule() = listOf(
    provideHttpClientModule,
    provideRepositoryModule,
    provideViewModelModule,
    provideHelperModule,
    provideViewModelModule,
)