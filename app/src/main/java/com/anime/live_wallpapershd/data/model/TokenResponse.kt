package com.anime.live_wallpapershd.data.model

import kotlinx.serialization.Serializable

@Serializable
data class TokenResponse(
    val code: Int,
    val message: String?
)