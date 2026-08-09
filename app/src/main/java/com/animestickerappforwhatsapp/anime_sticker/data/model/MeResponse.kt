package com.animestickerappforwhatsapp.anime_sticker.data.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive

@Serializable
data class MeResponse(
    val code: Int,
    val message: String,
    val values: List<MeValueItem> = emptyList()
)

@Serializable
data class MeValueItem(
    val name: String,
    val value: JsonElement? = null
)


fun MeValueItem.asStringOrNull(): String? =
    value?.jsonPrimitive?.contentOrNull

fun MeResponse.valueOf(name: String): String? =
    values.find { it.name == name }?.asStringOrNull()


fun MeResponse.allValues(): Map<String, String?> =
    values.associate {
        it.name to it.asStringOrNull()
    }

fun MeResponse.isFollowing(): Boolean =
    valueOf("follow") == "true"