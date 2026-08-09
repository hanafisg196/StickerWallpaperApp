package com.animestickerappforwhatsapp.anime_sticker.data.model

data class FavoritePack(
    val id: Int,
    val title: String,
    val username: String,
    val thumbnails: List<String>,
    val downloads: String = "",
    val size: String = "",
    val createdAgo: String = ""
)