package com.anime.live_wallpapershd.utils

import com.pixplicity.easyprefs.library.Prefs


object CheckSubs {
    fun checkSubscribe(): Boolean = Prefs.getBoolean("SUBSCRIBE", false)
}
