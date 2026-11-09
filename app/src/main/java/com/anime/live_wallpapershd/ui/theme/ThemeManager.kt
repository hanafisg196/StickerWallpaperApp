package com.anime.live_wallpapershd.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.pixplicity.easyprefs.library.Prefs

enum class ThemeMode { SYSTEM, LIGHT, DARK }

object ThemeManager {
    private const val KEY_THEME_MODE = "THEME_MODE"

    var mode by mutableStateOf(ThemeMode.LIGHT)
        private set

    fun init() {
        val saved = Prefs.getInt(KEY_THEME_MODE, ThemeMode.LIGHT.ordinal)
        mode = ThemeMode.entries.getOrElse(saved) { ThemeMode.LIGHT }
    }

    fun changeMode(newMode: ThemeMode) {
        mode = newMode
        Prefs.putInt(KEY_THEME_MODE, newMode.ordinal)
    }


    fun toggle(currentlyDark: Boolean) {
        changeMode(if (currentlyDark) ThemeMode.LIGHT else ThemeMode.DARK)
    }
}

@Composable
fun isAppInDarkTheme(): Boolean = when (ThemeManager.mode) {
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
}