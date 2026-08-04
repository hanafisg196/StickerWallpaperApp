package com.animestickerappforwhatsapp.anime_sticker.data.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive

/**
 * Bentuk mentah JSON dari backend:
 * { "code": 200, "message": "...", "values": [{ "name": "id", "value": 17990 }, { "name": "enabled", "value": true }, ...] }
 *
 * "value" sengaja JsonElement (bukan String) karena tipenya campur:
 * angka (id), boolean (enabled), string (name/username/token/dst).
 */
@Serializable
data class RegisterResponse(
    val code: Int,
    val message: String? = null,
    val values: List<ApiValue> = emptyList()
)

@Serializable
data class ApiValue(
    val name: String,
    val value: JsonElement
)

/** Pengganti loop for-each `response.body().getValues()` di signUp() Activity lama */
data class RegisterResult(
    val code: Int,
    val message: String?,
    val id: Int,
    val name: String,
    val username: String,
    val salt: String,
    val token: String,
    val type: String,
    val image: String,
    val isEnabled: Boolean
)

fun RegisterResponse.toRegisterResult(): RegisterResult {
    val map = values.associateBy { it.name }

    fun stringValue(key: String, default: String) =
        map[key]?.value?.jsonPrimitive?.content ?: default

    fun intValue(key: String, default: Int) =
        map[key]?.value?.jsonPrimitive?.intOrNull ?: default

    fun boolValue(key: String, default: Boolean) =
        map[key]?.value?.jsonPrimitive?.booleanOrNull ?: default

    return RegisterResult(
        code = code,
        message = message,
        id = intValue("id", 0),
        name = stringValue("name", "x"),
        username = stringValue("username", "x"),
        salt = stringValue("salt", "0"),
        token = stringValue("token", "0"),
        type = stringValue("type", "x"),
        image = stringValue("url", "x"),
        isEnabled = boolValue("enabled", false)
    )
}
