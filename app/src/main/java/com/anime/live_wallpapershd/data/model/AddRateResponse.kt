package com.anime.live_wallpapershd.data.model

import kotlinx.serialization.Serializable


@Serializable
data class AddRateResponse(
    val code: String,
    val message: String,
    val values: List<RateValue>
)