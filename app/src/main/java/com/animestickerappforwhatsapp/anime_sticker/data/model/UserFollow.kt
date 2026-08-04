package com.animestickerappforwhatsapp.anime_sticker.data.model

import kotlinx.serialization.Serializable

@Serializable
data class UserFollow(
    val id: Int,
    val name: String,
    val image: String,
)