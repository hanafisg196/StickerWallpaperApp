package com.animestickerappforwhatsapp.anime_sticker.data.model

import kotlinx.serialization.Serializable

@Serializable
data class UploadPackResponse(
    val success: Boolean = false,
    val message: String? = null,
)