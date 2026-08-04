package com.animestickerappforwhatsapp.anime_sticker.data.model

import kotlinx.serialization.Serializable

@Serializable
data class TokenResponse(
    val code: Int,
    val message: String?
)