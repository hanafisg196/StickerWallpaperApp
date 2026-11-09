package com.anime.live_wallpapershd.data.model

import kotlinx.serialization.Serializable

@Serializable
data class UploadPackResponse(
    val success: Boolean = false,
    val message: String? = null,
)