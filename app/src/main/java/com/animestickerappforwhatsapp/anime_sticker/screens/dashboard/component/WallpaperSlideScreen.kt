package com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.component

import android.util.Log
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.animestickerappforwhatsapp.anime_sticker.data.model.WallpaperSlide
import com.animestickerappforwhatsapp.anime_sticker.data.networking.HttpRoutes
import com.animestickerappforwhatsapp.anime_sticker.navigation.Screen

private object BannerTokens {
    val AccentStart = Color(0xFFFF6B35)
    val AccentEnd = Color(0xFFFF3D68)
    val IndicatorInactive = Color(0xFF3A3A3D)
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WallpaperSlideScreen(
    navController: NavController,
    slides: List<WallpaperSlide>,
) {
    if (slides.isEmpty()) return
    val pagerState = rememberPagerState(pageCount = { slides.size })

    Column {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
        ) { page ->
            val slide = slides[page]
            val imagUrl = HttpRoutes.IMAGE_URL + slide.image
            Log.d("Image", imagUrl)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 4.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .clickable {
                        navController.navigate(Screen.WallpaperByCategoryScreen(
                            id = slide.id,
                            page = slide.name
                        ))
                    }
            ) {
                AsyncImage(
                    model = imagUrl,
                    contentDescription = slide.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.55f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(horizontal = 22.dp)
                ) {
                    Text(
                        text = slide.name,
                        color = Color.White,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = slide.type.replaceFirstChar { it.uppercase() },
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 12.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 22.dp)
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(BannerTokens.AccentStart, BannerTokens.AccentEnd)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.ChevronRight,
                        contentDescription = "Lihat",
                        tint = Color.White
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        PagerIndicator(
            currentPage = pagerState.currentPage,
            pageCount = slides.size
        )
    }
}

@Composable
private fun PagerIndicator(currentPage: Int, pageCount: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        repeat(pageCount) { index ->
            val isActive = index == currentPage
            Box(
                modifier = Modifier
                    .padding(horizontal = 3.dp)
                    .height(6.dp)
                    .width(if (isActive) 18.dp else 6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (isActive) {
                            Brush.horizontalGradient(
                                listOf(BannerTokens.AccentStart, BannerTokens.AccentEnd)
                            )
                        } else {
                            Brush.horizontalGradient(
                                listOf(BannerTokens.IndicatorInactive, BannerTokens.IndicatorInactive)
                            )
                        }
                    )
            )
        }
    }
}