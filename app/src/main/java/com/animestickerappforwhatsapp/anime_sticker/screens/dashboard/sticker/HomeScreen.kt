package com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.sticker

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.paging.compose.collectAsLazyPagingItems
import com.animestickerappforwhatsapp.anime_sticker.component.CategorySlideShimmer
import com.animestickerappforwhatsapp.anime_sticker.component.StickerPackCard
import com.animestickerappforwhatsapp.anime_sticker.component.StickerSlideShimmer
import com.animestickerappforwhatsapp.anime_sticker.component.stickerPackPagingItems
import com.animestickerappforwhatsapp.anime_sticker.navigation.Screen
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel.DashboardViewModel
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.baner.CategorySlide
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.baner.StickerSlide
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.component.AppTopBar


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    dashboardViewModel: DashboardViewModel,
) {
    LaunchedEffect(Unit) {
        dashboardViewModel.getSlide()
        dashboardViewModel.getSlideCategories()
    }
    val latestPacks = dashboardViewModel.latestPacks.collectAsLazyPagingItems()
    val isSlideLoading by dashboardViewModel.isSlideLoading.observeAsState(initial = false)
    val slides by dashboardViewModel.slides.observeAsState(initial = emptyList())
    val slideCategories by dashboardViewModel.slideCategories.observeAsState(initial = emptyList())
    Scaffold(
        containerColor = BgDark,
        topBar = { AppTopBar("100K Anime Stickers") },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    navController.navigate(Screen.UploadScreen)
                },
                containerColor = AccentPink,
                contentColor = Color.White,
                shape = CircleShape
            ) { Icon(Icons.Filled.Add, contentDescription = "Tambah") }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                if (isSlideLoading && slides.isEmpty()){
                    StickerSlideShimmer(2)
                } else {
                    StickerSlide(
                        navController = navController,
                        slides = slides
                    )
                }
            }
            item { Spacer(Modifier.height(18.dp)) }
            item {
                if (isSlideLoading && slides.isEmpty()){
                    CategorySlideShimmer(3)
                } else {
                    CategorySlide(
                        navController = navController,
                        category = slideCategories
                    )
                }
            }
            item { Spacer(Modifier.height(22.dp)) }
            stickerPackPagingItems(data = latestPacks) {
                StickerPackCard(
                    navController = navController,
                    pack = it as com.animestickerappforwhatsapp.anime_sticker.data.model.StickerPack
                )
                Spacer(Modifier.height(14.dp))
               }
            }
        }

    }



@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun BannerPager() {
    val pagerState = rememberPagerState(pageCount = { sampleBanners.size })

    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
        ) { page ->
            val banner = sampleBanners[page]
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 4.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = banner.gradient,
                        )
                    )
            ) {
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
                    Text(
                        banner.title,
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        banner.subtitle,
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 13.sp
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        PagerIndicator(pagerState.currentPage, sampleBanners.size)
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

@Composable
private fun CategoryRow() {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(sampleCategories) { category ->
            Box(
                modifier = Modifier
                    .width(180.dp)
                    .height(88.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(category.gradient, start = Offset(0f, 0f)))
                    .padding(16.dp)
            ) {
                Text(
                    category.emoji,
                    fontSize = 26.sp,
                    modifier = Modifier.align(Alignment.TopEnd)
                )
                Column(modifier = Modifier.align(Alignment.BottomStart)) {
                    Text(
                        category.title,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        "${category.count} packs",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}
/* ---------------------------------------------------------
   COLOR PALETTE — dark, modern, sedikit "neon pastel"
--------------------------------------------------------- */
private val BgDark = Color(0xFF15121F)
private val SurfaceCard = Color(0xFF201C2E)
private val SurfaceCardAlt = Color(0xFF262138)
private val AccentPink = Color(0xFFFF5C8A)
private val AccentTeal = Color(0xFF34D1C5)
private val AccentBlue = Color(0xFF5C7CFF)
private val TextPrimary = Color(0xFFF5F3FA)
private val TextSecondary = Color(0xFFA9A3BE)

/* ---------------------------------------------------------
   DATA MODELS
--------------------------------------------------------- */
data class Banner(val title: String, val subtitle: String, val gradient: List<Color>)
data class Category(val title: String, val count: Int, val gradient: List<Color>, val emoji: String)
private val sampleBanners = listOf(
    Banner("Spy X Family", "308 stiker populer minggu ini", listOf(Color(0xFF3B2E4A), Color(0xFF1B1626))),
    Banner("Jujutsu Kaisen", "Sticker season terbaru", listOf(Color(0xFF2E1B3B), Color(0xFF120E1C))),
    Banner("Frieren", "Koleksi baru ditambahkan", listOf(Color(0xFF1E2E3B), Color(0xFF10141C)))
)

private val sampleCategories = listOf(
    Category("User Sticker", 308, listOf(AccentTeal, Color(0xFF1E8F86)), "🧑‍🎨"),
    Category("2023 Season", 193, listOf(AccentBlue, Color(0xFF3C4FBF)), "🌸"),
)



