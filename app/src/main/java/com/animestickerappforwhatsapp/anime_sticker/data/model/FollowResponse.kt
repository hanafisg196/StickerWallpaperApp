package com.animestickerappforwhatsapp.anime_sticker.data.model

import kotlinx.serialization.Serializable

@Serializable
data class FollowResponse(
    val code: Int,
    val message: String,
    val values: List<String> = emptyList()
)