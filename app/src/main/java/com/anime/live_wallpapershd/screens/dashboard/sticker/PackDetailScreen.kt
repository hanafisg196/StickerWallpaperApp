package com.anime.live_wallpapershd.screens.dashboard.sticker

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.anime.live_wallpapershd.component.StickerPackCard
import com.anime.live_wallpapershd.component.stickerPackPagingItems
import com.anime.live_wallpapershd.data.model.StickerPack
import com.anime.live_wallpapershd.screens.dashboard.viewmodel.PackDetailViewModel
import com.anime.live_wallpapershd.ui.theme.AppColors
import com.anime.live_wallpapershd.ui.theme.AppColors.AccentOrange
import com.anime.live_wallpapershd.ui.theme.AppColors.AccentPink
import com.anime.live_wallpapershd.ui.theme.AppColors.BgDark
import com.anime.live_wallpapershd.ui.theme.AppColors.SurfaceCard
import com.anime.live_wallpapershd.ui.theme.AppColors.TextPrimary
import com.anime.live_wallpapershd.ui.theme.AppColors.TextSecondary
import com.anime.live_wallpapershd.utils.AdMobCardBanner
import org.koin.androidx.compose.koinViewModel

@Composable
fun PackDetailScreen(
    navController: NavController,
    category: Int,
    title: String?,
    viewModel: PackDetailViewModel = koinViewModel()
) {
    val packList = viewModel.listPack.collectAsLazyPagingItems()

    LaunchedEffect(category) {
        viewModel.setCategoryId(category)
    }

    val isInitialLoading =
        packList.loadState.refresh is LoadState.Loading && packList.itemCount == 0
    val isEmpty =
        packList.loadState.refresh is LoadState.NotLoading && packList.itemCount == 0

    Scaffold(
        containerColor = BgDark,
        topBar = {
            StickerTopBar(
                navController = navController,
                pageName = title
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            item {
                PackDetailHeader(title = title ?: "Stickers")
                Spacer(Modifier.height(20.dp))
            }

            when {
                isInitialLoading -> item { LoadingState() }
                isEmpty -> item { EmptyPacksState() }
                else -> stickerPackPagingItems(
                    data = packList,
                    adInterval = 3,
                    key = { (it as StickerPack).identifier },
                    adContent = { adPosition ->
                        AdMobCardBanner(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            cacheKey = "sticker_pack_ad_$adPosition"
                        )
                    }
                ) {
                    StickerPackCard(
                        navController = navController,
                        pack = it as StickerPack
                    )
                    Spacer(Modifier.height(14.dp))
                }
            }
        }
    }
}

@Composable
private fun PackDetailHeader(title: String) {
    Box(modifier = Modifier.fillMaxWidth()) {
        // Glow dekoratif di belakang judul
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        listOf(AccentPink.copy(alpha = 0.20f), Color.Transparent)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, top = 22.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(AppColors.SurfaceCardAlt)
                    .border(1.dp, AppColors.divider, RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 5.dp)
            ) {
                Text(
                    text = "CATEGORY",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 2.sp
                )
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = title,
                style = TextStyle(
                    brush = Brush.linearGradient(listOf(AccentPink, AccentOrange, TextPrimary)),
                    fontSize = 32.sp,
                    lineHeight = 36.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-1).sp
                )
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = "Pick your favorite pack and add it to WhatsApp",
                color = TextSecondary,
                fontSize = 13.sp
            )

            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun LoadingState() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 64.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            color = AccentPink,
            strokeWidth = 3.dp,
            modifier = Modifier.size(36.dp)
        )
    }
}

@Composable
private fun EmptyPacksState() {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 24.dp)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(AccentPink.copy(alpha = 0.14f), SurfaceCard)
                )
            )
            .border(1.dp, AccentPink.copy(alpha = 0.22f), shape)
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(AccentPink, AccentOrange))),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "✦", color = Color.White, fontSize = 24.sp)
        }

        Spacer(Modifier.height(14.dp))

        Text(
            text = "No packs here yet",
            color = TextPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = "New sticker packs for this category will show up soon",
            color = TextSecondary,
            fontSize = 12.5.sp,
            textAlign = TextAlign.Center
        )
    }
}