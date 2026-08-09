package com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.animestickerappforwhatsapp.anime_sticker.data.model.WallpaperCategory
import com.animestickerappforwhatsapp.anime_sticker.data.networking.HttpRoutes
import com.animestickerappforwhatsapp.anime_sticker.navigation.Screen

private val CardWidth = 130.dp
private val CardHeight = 150.dp
private val CardShape = RoundedCornerShape(24.dp)


@Composable
fun WallpaperCategoryScreen(
    navController: NavController,
    category: WallpaperCategory,
) {
    Box(
        modifier = Modifier
            .width(CardWidth)
            .height(CardHeight)
            .clip(CardShape)
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.12f),
                shape = CardShape
            )
    ) {
        AsyncImage(
            model = HttpRoutes.IMAGE_URL + category.previewUrl,
            contentDescription = category.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clickable{
                    navController.navigate(Screen.WallpaperByCategoryScreen(
                        id = category.id,
                        page = category.name
                    ))
                }
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.75f)
                        ),
                        startY = 0f,
                        endY = Float.POSITIVE_INFINITY
                    )
                )
        )

        Text(
            text = category.name,
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.2.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 14.dp, vertical = 14.dp)
        )
    }
}

@Composable
fun CategoryShimmerCard() {
    Box(
        modifier = Modifier
            .width(CardWidth)
            .height(CardHeight)
            .clip(CardShape)
            .background(Color.White.copy(alpha = 0.06f))
    )
}