package com.animestickerappforwhatsapp.anime_sticker.helper

import android.content.Context
import com.animestickerappforwhatsapp.anime_sticker.data.model.RegisterResult

import com.pixplicity.easyprefs.library.Prefs

class PrefManagerCompat(androidContext: Context) {

    fun getString(key: String): String = Prefs.getString(key, "")

    fun setString(key: String, value: String) {
        Prefs.putString(key, value)
    }

    fun getInt(key: String): Int = Prefs.getInt(key, 0)

    fun isLoggedIn(): Boolean = Prefs.getBoolean("LOGGED", false)

    fun saveSession(result: RegisterResult) {
        Prefs.putInt("ID_USER", result.id)
        Prefs.putString("SALT_USER", result.salt)
        Prefs.putString("TOKEN_USER", result.token)
        Prefs.putString("NAME_USER", result.name)
        Prefs.putString("TYPE_USER", result.type)
        Prefs.putString("USERN_USER", result.username)
        Prefs.putString("IMAGE_USER", result.image)
        Prefs.putBoolean("LOGGED", result.isEnabled)
    }

    fun clearSession() {
        Prefs.putBoolean("LOGGED", false)
        Prefs.clear()
    }
}