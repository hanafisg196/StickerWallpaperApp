package com.animestickerappforwhatsapp.anime_sticker.data.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive

@Serializable
data class RateResponse(
    val code: String,
    val message: JsonElement,
    val values: List<RateValue> = emptyList()
)

@Serializable
data class RateValue(
    val name: String,
    val value: JsonPrimitive
)

// Helper buat ambil jumlah bintang tertentu (1-5)
fun RateResponse.starCount(star: Int): Int =
    values.firstOrNull { it.name == star.toString() }
        ?.value?.content?.toIntOrNull() ?: 0

// Helper buat ambil rata-rata rating
fun RateResponse.averageRate(): Double =
    values.firstOrNull { it.name == "rate" }
        ?.value?.content?.toDoubleOrNull() ?: 0.0

// Helper buat total semua review (jumlah semua star count)
fun RateResponse.totalReviews(): Int =
    (1..5).sumOf { starCount(it) }

// Helper ambil message sebagai Int (null kalau bukan angka / kosong)
fun RateResponse.messageAsInt(): Int? =
    message.jsonPrimitive.intOrNull

// Helper ambil message sebagai String
fun RateResponse.messageAsString(): String =
    message.jsonPrimitive.contentOrNull ?: ""