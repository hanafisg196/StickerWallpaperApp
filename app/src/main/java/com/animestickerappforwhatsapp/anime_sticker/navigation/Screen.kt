package com.animestickerappforwhatsapp.anime_sticker.navigation

import kotlinx.serialization.Serializable

sealed interface Screen {

    @Serializable
    data object UploadScreen : Screen
    @Serializable
    data class DetailStickerScreen(
        val identifier: Int
    ) : Screen

    @Serializable
    data class PackDetailScreen(
        val category: Int,
        val title: String? = null
    ) : Screen
    @Serializable
    data object DashboardScreen : Screen

}