package com.example.stickerwallpaperapp.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.stickerwallpaperapp.R

@Composable
fun EmptyData() {
    Box(
        modifier = Modifier
            .fillMaxSize()
    ){
        AnimatedPreloader(
            resId = R.raw.empty,
            modifier = Modifier
                .align(Alignment.TopCenter)
        )
    }
}