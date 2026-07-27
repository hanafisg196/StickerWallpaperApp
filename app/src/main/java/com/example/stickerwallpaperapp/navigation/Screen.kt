package com.example.stickerwallpaperapp.navigation

import kotlinx.serialization.Serializable

sealed interface Screen {

    @Serializable
    data class DetailStickerScreen(
        val identifier: Int
    ) : Screen

    @Serializable
    data object DashboardScreen : Screen

}