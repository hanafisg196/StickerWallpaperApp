package com.animestickerappforwhatsapp.anime_sticker.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Slide(
    val id: Int,
    val title: String,
    val type: String,
    val image: String,
    val url: String? = null,
    val category: Category? = null
)

