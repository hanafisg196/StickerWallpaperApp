package com.animestickerappforwhatsapp.anime_sticker.di

import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel.DashboardViewModel
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel.CategoryViewModel
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel.ExploreViewModel
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel.LoginViewModel
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel.MainViewModel
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel.PackDetailViewModel
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel.ProfilePackViewModel
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel.StickerDetailViewModel
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel.UserProfileViewModel
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel.WallpaperViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val provideViewModelModule = module {
    viewModel {
        DashboardViewModel(get())
    }
    viewModel {
        StickerDetailViewModel(get())
    }
    viewModel {
        PackDetailViewModel(get())
    }
    viewModel {
        CategoryViewModel(get())
    }
    viewModel {
        ExploreViewModel(get())
    }
    viewModel {
        LoginViewModel(get(),get(),get())
    }
    viewModel {
        UserProfileViewModel(get())
    }
    viewModel {
        ProfilePackViewModel(get())
    }
    viewModel {
        WallpaperViewModel(get())
    }
    viewModel {
        MainViewModel(get())
    }
}