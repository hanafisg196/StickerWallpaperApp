package com.animestickerappforwhatsapp.anime_sticker.data.model

import kotlinx.serialization.Serializable


@Serializable
data class WallpaperTags(
    val data: List<WallpaperTag>,
)
@Serializable
class WallpaperTag (
    val id: Int,
    val name: String,
)