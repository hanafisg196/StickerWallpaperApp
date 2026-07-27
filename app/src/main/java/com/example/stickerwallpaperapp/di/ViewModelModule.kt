package com.example.stickerwallpaperapp.di

import com.example.stickerwallpaperapp.screens.dashboard.DashboardViewModel
import com.example.stickerwallpaperapp.screens.dashboard.sticker.StickerDetailViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val provideViewModelModule = module {
    viewModel {
        DashboardViewModel(get())
    }
    viewModel {
        StickerDetailViewModel(get())
    }
}