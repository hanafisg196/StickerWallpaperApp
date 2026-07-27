package com.example.stickerwallpaperapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.stickerwallpaperapp.navigation.NavigationStack
import com.example.stickerwallpaperapp.screens.dashboard.DashboardScreen
import com.example.stickerwallpaperapp.ui.theme.StickerWallpaperAppTheme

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
