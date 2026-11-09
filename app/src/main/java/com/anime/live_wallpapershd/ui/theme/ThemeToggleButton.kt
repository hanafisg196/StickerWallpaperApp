package com.anime.live_wallpapershd.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun ThemeToggleButton(modifier: Modifier = Modifier) {
    val isDark = isAppInDarkTheme()
    IconButton(
        onClick = { ThemeManager.toggle(isDark) },
        modifier = modifier
    ) {
        Icon(
            imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
            contentDescription = "Ganti tema",
            tint = AppColors.TextPrimary
        )
    }
}