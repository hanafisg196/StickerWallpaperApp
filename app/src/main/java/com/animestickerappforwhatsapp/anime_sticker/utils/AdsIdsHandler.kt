package com.animestickerappforwhatsapp.anime_sticker.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.animestickerappforwhatsapp.anime_sticker.BuildConfig
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel.MainViewModel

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