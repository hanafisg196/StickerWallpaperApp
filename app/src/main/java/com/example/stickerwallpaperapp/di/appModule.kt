package com.example.stickerwallpaperapp.di

fun appModule() = listOf(
    provideHttpClientModule,
    provideRepositoryModule,
    provideViewModelModule,
)