package com.anime.live_wallpapershd.data.model

import kotlinx.serialization.Serializable

@Serializable
data class UserFollow(
    val id: Int,
    val name: String,
    val image: String,
)