package com.animestickerappforwhatsapp.anime_sticker.navigation

import kotlinx.serialization.Serializable

sealed interface Screen {

    @Serializable
    object WallpaperDetailScrollAbleScreen : Screen
    @Serializable
    object SplashScreen : Screen
    @Serializable
    data class WallpaperByTagScreen(
        val tagName : String
    ) : Screen
    @Serializable
    data class WallpaperByCategoryScreen(
        val id: Int,
        val page  : String
    ) : Screen
    @Serializable
    data class WallpaperDetailScreen(
        val id: Int,
        val thumbnailUrl  : String
    ) : Screen
    @Serializable
    data object SearchWallpaperScreen : Screen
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
    @Serializable
    data class ProfilePackScreen(
        val userId: Int,
        val userName: String,
        val avatar: String,
        val publisher: String? = null
    ) : Screen
}