package com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.component

import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.animestickerappforwhatsapp.anime_sticker.data.model.Slide
import com.animestickerappforwhatsapp.anime_sticker.navigation.Screen
import com.animestickerappforwhatsapp.anime_sticker.ui.theme.AppColors.AccentPink
import com.animestickerappforwhatsapp.anime_sticker.ui.theme.AppColors.TextSecondary


@OptIn(ExperimentalFoundationApi::class)
@Composable
fun StickerSlide(
    navController: NavController,
    slides: List<Slide>,
) {
    val context = LocalContext.current
    val pagerState = rememberPagerState(pageCount = { slides.size })

    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
        ) { page ->
            val slide = slides[page]

            val imageRequest = remember(slide.image) {
                ImageRequest.Builder(context)
                    .data(slide.image)
                    .size(800, 400)
                    .memoryCacheKey(slide.image)
                    .diskCacheKey(slide.image)
                    .crossfade(true)
                    .build()
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 4.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .clickable{
                        navController.navigate(
                            Screen.PackDetailScreen(
                                slide.category?.id ?:0 ,
                                slide.category?.title
                            )
                        )
                    }
            ) {
                AsyncImage(
                    model = imageRequest,
                    contentDescription = slide.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f)),
                                startY = 260f
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(20.dp)
                ) {
                    slide.category?.title?.let {
                        Text(
                            it,
                            color = Color.White,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    slide.category?.title?.let {
                        Text(
                            it ,
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        PagerIndicator(pagerState.currentPage, slides.size)
    }
}
@Composable
private fun PagerIndicator(current: Int, count: Int) {
    Row(
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth()
    ) {
        repeat(count) { index ->
            val selected = index == current
            val width by animateFloatAsState(if (selected) 22f else 7f, label = "dotWidth")
            Box(
                modifier = Modifier
                    .padding(horizontal = 3.dp)
                    .height(7.dp)
                    .width(width.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (selected) AccentPink else TextSecondary.copy(alpha = 0.3f))
            )
        }
    }
}
