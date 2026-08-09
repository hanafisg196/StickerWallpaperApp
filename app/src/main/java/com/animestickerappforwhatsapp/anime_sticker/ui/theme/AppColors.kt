package com.animestickerappforwhatsapp.anime_sticker.ui.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object AppColors {
    // Background & Surface
    val SurfaceCard = Color(0xFF201C2E)
    val SurfaceCardAlt = Color(0xFF262138)

    // Accent
    val AccentPink = Color(0xFFFF5C8A)
    val AccentTeal = Color(0xFF34D1C5)
    val AccentBlue = Color(0xFF5C7CFF)
    val AccentOrange = Color(0xFFFFA75C)
    val AccentColor = Color(0xFF7C6CF6)
    // Text
    val TextPrimary = Color(0xFFF5F3FA)
    val TextSecondary = Color(0xFFA9A3BE)
    val TextMuted = Color(0xFF8C8C99)
    val bgBase = Color(0xFF130B1F)
    val bgSurface = Color(0xFF1E1330)
    val bgSurfaceRaised = Color(0xFF2A1B44)
    val accentMagenta = Color(0xFFFF4F93)
    val accentLilac = Color(0xFF9C7CF4)
    val accentGold = Color(0xFFFFC257)

    val BgDark = Color(0xFF1B1425)
    val BgDarkSecondary = Color(0xFF241B33)
    val CardDark = Color(0xFF2E2340)
    val CardDarkLight = Color(0xFF3A2C52)
    val PinkAccent = Color(0xFFEF7B94)
    val PinkAccentBright = Color(0xFFFF9AB5)
    val PurpleAccent = Color(0xFF8B5CF6)
    val GoldStar = Color(0xFFFFC94D)
    val TextGray = Color(0xFFBBB3C8)
    val GreenAccent = Color(0xFF3DDC97)

    val divider = Color(0xFF352455)

    val heroGradient = Brush.linearGradient(
        colors = listOf(accentMagenta, accentLilac),
        start = Offset(0f, 0f),
        end = Offset(1000f, 1000f)
    )
}
