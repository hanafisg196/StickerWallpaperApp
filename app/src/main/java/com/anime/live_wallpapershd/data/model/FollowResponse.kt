package com.anime.live_wallpapershd.data.model

import kotlinx.serialization.Serializable

@Serializable
data class FollowResponse(
    val code: Int,
    val message: String,
    val values: List<String> = emptyList()
)