package com.anime.live_wallpapershd.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.anime.live_wallpapershd.BuildConfig
import com.anime.live_wallpapershd.screens.dashboard.viewmodel.MainViewModel

@Composable
fun AdsIdsHandler(
    viewModel: MainViewModel
) {
    LaunchedEffect(Unit) {
        viewModel.receiveAdsIds(
            code = BuildConfig.VERSION_CODE,
            onComplete = {
                AdManager.startPreloading()
            }
        )
    }
}