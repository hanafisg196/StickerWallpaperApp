package com.animestickerappforwhatsapp.anime_sticker.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WallpaperSlide(
    @SerialName("id")
    val id: Int,
    @SerialName("type")
    val type: String,
    @SerialName("collection_id")
    val collectionId: Int? = null,
    @SerialName("url")
    val url: String? = null,
    @SerialName("image")
    val image: String,
    @SerialName("name")
    val name: String,
    @SerialName("created_at")
    val createdAt: String,
    @SerialName("updated_at")
    val updatedAt: String
)