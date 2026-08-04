package com.animestickerappforwhatsapp.anime_sticker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.animestickerappforwhatsapp.anime_sticker.navigation.NavigationStack
import com.animestickerappforwhatsapp.anime_sticker.ui.theme.StickerWallpaperAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StickerWallpaperAppTheme {
                NavigationStack()
            }
        }
    }
}
