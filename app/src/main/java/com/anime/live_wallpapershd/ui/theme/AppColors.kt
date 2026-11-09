package com.anime.live_wallpapershd.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/** Satu set warna lengkap untuk satu tema. */
data class AppPalette(
    // Background & Surface
    val surfaceCard: Color,
    val surfaceCardAlt: Color,
    // Accent
    val accentPink: Color,
    val accentTeal: Color,
    val accentBlue: Color,
    val accentOrange: Color,
    val accentColor: Color,
    // Text
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val bgBase: Color,
    val bgSurface: Color,
    val bgSurfaceRaised: Color,
    val accentMagenta: Color,
    val accentLilac: Color,
    val accentGold: Color,
    // Legacy names (tetap dipakai di screen lama)
    val bgDark: Color,
    val bgDarkSecondary: Color,
    val cardDark: Color,
    val cardDarkLight: Color,
    val pinkAccent: Color,
    val pinkAccentBright: Color,
    val purpleAccent: Color,
    val goldStar: Color,
    val textGray: Color,
    val greenAccent: Color,
    val divider: Color,
    val isDark: Boolean
)

// ===================== DARK (warna asli kamu) =====================
val DarkPalette = AppPalette(
    surfaceCard = Color(0xFF201C2E),
    surfaceCardAlt = Color(0xFF262138),
    accentPink = Color(0xFFFF5C8A),
    accentTeal = Color(0xFF34D1C5),
    accentBlue = Color(0xFF5C7CFF),
    accentOrange = Color(0xFFFFA75C),
    accentColor = Color(0xFF7C6CF6),
    textPrimary = Color(0xFFF5F3FA),
    textSecondary = Color(0xFFA9A3BE),
    textMuted = Color(0xFF8C8C99),
    bgBase = Color(0xFF130B1F),
    bgSurface = Color(0xFF1E1330),
    bgSurfaceRaised = Color(0xFF2A1B44),
    accentMagenta = Color(0xFFFF4F93),
    accentLilac = Color(0xFF9C7CF4),
    accentGold = Color(0xFFFFC257),
    bgDark = Color(0xFF1B1425),
    bgDarkSecondary = Color(0xFF241B33),
    cardDark = Color(0xFF2E2340),
    cardDarkLight = Color(0xFF3A2C52),
    pinkAccent = Color(0xFFEF7B94),
    pinkAccentBright = Color(0xFFFF9AB5),
    purpleAccent = Color(0xFF8B5CF6),
    goldStar = Color(0xFFFFC94D),
    textGray = Color(0xFFBBB3C8),
    greenAccent = Color(0xFF3DDC97),
    divider = Color(0xFF352455),
    isDark = true
)

// ===================== LIGHT (putih) =====================
val LightPalette = AppPalette(
    surfaceCard = Color(0xFFFFFFFF),
    surfaceCardAlt = Color(0xFFF4F1FA),
    accentPink = Color(0xFFFF3D78),
    accentTeal = Color(0xFF14B8AA),
    accentBlue = Color(0xFF3D5CF0),
    accentOrange = Color(0xFFF58A2E),
    accentColor = Color(0xFF6C5CE7),
    textPrimary = Color(0xFF1F1B2E),
    textSecondary = Color(0xFF5E5873),
    textMuted = Color(0xFF8A859A),
    bgBase = Color(0xFFFAF8FF),
    bgSurface = Color(0xFFFFFFFF),
    bgSurfaceRaised = Color(0xFFF1ECFB),
    accentMagenta = Color(0xFFE6397D),
    accentLilac = Color(0xFF7C5CE0),
    accentGold = Color(0xFFE8A317),
    bgDark = Color(0xFFF7F4FC),
    bgDarkSecondary = Color(0xFFEFEAF8),
    cardDark = Color(0xFFFFFFFF),
    cardDarkLight = Color(0xFFF3EEFB),
    pinkAccent = Color(0xFFE8607E),
    pinkAccentBright = Color(0xFFFF7C9C),
    purpleAccent = Color(0xFF7C3AED),
    goldStar = Color(0xFFF5B400),
    textGray = Color(0xFF6B647C),
    greenAccent = Color(0xFF1FB67A),
    divider = Color(0xFFE4DEF0),
    isDark = false
)

val LocalAppPalette = staticCompositionLocalOf { LightPalette }

/**
 * Dipakai persis seperti sebelumnya: AppColors.SurfaceCard, AppColors.bgBase, dst.
 * Bedanya sekarang nilainya mengikuti tema aktif (harus dipanggil dari @Composable).
 */
object AppColors {
    // Background & Surface
    val SurfaceCard @Composable get() = LocalAppPalette.current.surfaceCard
    val SurfaceCardAlt @Composable get() = LocalAppPalette.current.surfaceCardAlt

    // Accent
    val AccentPink @Composable get() = LocalAppPalette.current.accentPink
    val AccentTeal @Composable get() = LocalAppPalette.current.accentTeal
    val AccentBlue @Composable get() = LocalAppPalette.current.accentBlue
    val AccentOrange @Composable get() = LocalAppPalette.current.accentOrange
    val AccentColor @Composable get() = LocalAppPalette.current.accentColor

    // Text
    val TextPrimary @Composable get() = LocalAppPalette.current.textPrimary
    val TextSecondary @Composable get() = LocalAppPalette.current.textSecondary
    val TextMuted @Composable get() = LocalAppPalette.current.textMuted
    val bgBase @Composable get() = LocalAppPalette.current.bgBase
    val bgSurface @Composable get() = LocalAppPalette.current.bgSurface
    val bgSurfaceRaised @Composable get() = LocalAppPalette.current.bgSurfaceRaised
    val accentMagenta @Composable get() = LocalAppPalette.current.accentMagenta
    val accentLilac @Composable get() = LocalAppPalette.current.accentLilac
    val accentGold @Composable get() = LocalAppPalette.current.accentGold

    val BgDark @Composable get() = LocalAppPalette.current.bgDark
    val BgDarkSecondary @Composable get() = LocalAppPalette.current.bgDarkSecondary
    val CardDark @Composable get() = LocalAppPalette.current.cardDark
    val CardDarkLight @Composable get() = LocalAppPalette.current.cardDarkLight
    val PinkAccent @Composable get() = LocalAppPalette.current.pinkAccent
    val PinkAccentBright @Composable get() = LocalAppPalette.current.pinkAccentBright
    val PurpleAccent @Composable get() = LocalAppPalette.current.purpleAccent
    val GoldStar @Composable get() = LocalAppPalette.current.goldStar
    val TextGray @Composable get() = LocalAppPalette.current.textGray
    val GreenAccent @Composable get() = LocalAppPalette.current.greenAccent

    val divider @Composable get() = LocalAppPalette.current.divider

    val heroGradient: Brush
        @Composable get() = Brush.linearGradient(
            colors = listOf(accentMagenta, accentLilac),
            start = Offset(0f, 0f),
            end = Offset(1000f, 1000f)
        )
}

@Composable
fun AnimeStickerTheme(
    darkTheme: Boolean = isAppInDarkTheme(),
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) DarkPalette else LightPalette

    val materialColors = if (darkTheme) {
        darkColorScheme(
            primary = palette.accentColor,
            background = palette.bgBase,
            surface = palette.surfaceCard,
            onPrimary = Color.White,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary
        )
    } else {
        lightColorScheme(
            primary = palette.accentColor,
            background = palette.bgBase,
            surface = palette.surfaceCard,
            onPrimary = Color.White,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalAppPalette provides palette) {
        MaterialTheme(colorScheme = materialColors, content = content)
    }
}