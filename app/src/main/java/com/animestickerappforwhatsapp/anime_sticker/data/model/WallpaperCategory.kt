package com.animestickerappforwhatsapp.anime_sticker.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class WallpaperCategories(
    val data: List<WallpaperCategory>,
)


@Serializable
data class WallpaperCategory(
    @SerialName("id")
    val id: Int,

    @SerialName("name")
    val name: String,

    @SerialName("tagline")
    val tagline: String? = null,

    @SerialName("preview_url")
    val previewUrl: String,

    @SerialName("product_id")
    val productId: String? = null,

    @SerialName("featured")
    val featured: Int = 0,

    @SerialName("type")
    val type: String,

    @SerialName("status")
    val status: Int = 1,

    @SerialName("storage_type")
    val storageType: String,

    @SerialName("created_at")
    val createdAt: String,

    @SerialName("updated_at")
    val updatedAt: String,

    @SerialName("is_owned")
    val isOwned: Boolean = false
) {
    val isFeatured: Boolean get() = featured == 1
    val isActive: Boolean get() = status == 1
    val isPremium: Boolean get() = type == "premium"
}