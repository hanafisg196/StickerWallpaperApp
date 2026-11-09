package com.anime.live_wallpapershd.screens.dashboard.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.anime.live_wallpapershd.data.repository.NetworkRepository
import com.pixplicity.easyprefs.library.Prefs

class UserProfileViewModel(
    private val networkRepository: NetworkRepository,
): ViewModel() {
    val userId = Prefs.getInt("USER_ID")
    val myPacks = networkRepository.getPacksByMe(userId)
        .cachedIn(viewModelScope)

}