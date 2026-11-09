package com.anime.live_wallpapershd.di

import com.anime.live_wallpapershd.screens.dashboard.viewmodel.DashboardViewModel
import com.anime.live_wallpapershd.screens.dashboard.viewmodel.CategoryViewModel
import com.anime.live_wallpapershd.screens.dashboard.viewmodel.ExploreViewModel
import com.anime.live_wallpapershd.screens.dashboard.viewmodel.LoginViewModel
import com.anime.live_wallpapershd.screens.dashboard.viewmodel.PackDetailViewModel
import com.anime.live_wallpapershd.screens.dashboard.viewmodel.ProfilePackViewModel
import com.anime.live_wallpapershd.screens.dashboard.viewmodel.StickerDetailViewModel
import com.anime.live_wallpapershd.screens.dashboard.viewmodel.UserProfileViewModel
import com.anime.live_wallpapershd.screens.dashboard.viewmodel.WallpaperViewModel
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

}