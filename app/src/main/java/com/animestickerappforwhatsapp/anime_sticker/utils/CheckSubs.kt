package com.animestickerappforwhatsapp.anime_sticker.utils

import com.pixplicity.easyprefs.library.Prefs


object CheckSubs {
    fun checkSubscribe(): Boolean = Prefs.getBoolean("SUBSCRIBE", false)
}
