package com.animestickerappforwhatsapp.anime_sticker.data.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull

@Serializable
data class VersionResponse(
    val code: String,
    val message: String,
    val values: List<VersionValueEntry>
) {
    fun toValueMap(): Map<String, JsonElement> =
        values.associate { it.name to it.value }
}

@Serializable
data class VersionValueEntry(
    val name: String,
    val value: JsonElement
) {
    val asString: String? get() = (value as? JsonPrimitive)?.content
    val asInt: Int? get() = (value as? JsonPrimitive)?.intOrNull
    val asDouble: Double? get() = (value as? JsonPrimitive)?.doubleOrNull
    val asBoolean: Boolean? get() = (value as? JsonPrimitive)?.booleanOrNull
}