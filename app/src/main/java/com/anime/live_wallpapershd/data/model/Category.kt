package com.anime.live_wallpapershd.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Category(
    val id: Int,
    val title: String,
    val image: String,
    val packs: Int? = 0
)