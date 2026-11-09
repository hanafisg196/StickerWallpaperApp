package com.anime.live_wallpapershd.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.anime.live_wallpapershd.screens.dashboard.viewmodel.MainViewModel
import com.pixplicity.easyprefs.library.Prefs

@Composable
fun CheckPremiumUser(viewModel: MainViewModel) {
    val isPremium by viewModel.isPremium.collectAsStateWithLifecycle()
    LaunchedEffect(isPremium) {
        Prefs.putBoolean("SUBSCRIBE", isPremium)
    }
}