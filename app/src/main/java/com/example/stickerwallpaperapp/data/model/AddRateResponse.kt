package com.example.stickerwallpaperapp.data.model

import kotlinx.serialization.Serializable


@Serializable
data class AddRateResponse(
    val code: String,
    val message: String,
    val values: List<RateValue>
)