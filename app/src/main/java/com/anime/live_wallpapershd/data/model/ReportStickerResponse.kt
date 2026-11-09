package com.anime.live_wallpapershd.data.model

import kotlinx.serialization.Serializable

@Serializable
data class ReportStickerResponse(
    val code: Int,
    val message: String?
)