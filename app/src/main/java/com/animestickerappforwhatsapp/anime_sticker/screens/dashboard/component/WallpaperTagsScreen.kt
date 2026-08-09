package com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.animestickerappforwhatsapp.anime_sticker.data.model.WallpaperTag
import com.animestickerappforwhatsapp.anime_sticker.navigation.Screen
import com.animestickerappforwhatsapp.anime_sticker.ui.theme.AppColors
import com.animestickerappforwhatsapp.anime_sticker.ui.theme.AppColors.TextSecondary


@Composable
 fun WallpaperTagCard(
    navController: NavController,
    tag: WallpaperTag
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        AppColors.SurfaceCard,
                        AppColors.SurfaceCard.copy(alpha = 0.6f)
                    )
                )
            )
            .border(
                width = 1.dp,
                color = TextSecondary.copy(alpha = 0.25f),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .clickable{
                navController.navigate(Screen.WallpaperByTagScreen(tag.name))
            }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                "#",
                color = TextSecondary.copy(alpha = 0.6f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                tag.name,
                color = TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.2.sp
            )
        }
    }
}