package com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.wallpaper

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.paging.compose.collectAsLazyPagingItems
import com.animestickerappforwhatsapp.anime_sticker.component.wallpaperPagingGrid
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.component.WallpaperCard
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel.WallpaperViewModel
import com.animestickerappforwhatsapp.anime_sticker.utils.AdMobCardBanner
import org.koin.androidx.compose.koinViewModel

@Composable
fun WallpaperByTagScreen(
    navController: NavController,
    viewModel: WallpaperViewModel = koinViewModel(),
    tagName : String
) {
    LaunchedEffect(tagName) {
        viewModel.setTagName(tagName)
    }
    val wallpapers = viewModel.wallpaperByTag.collectAsLazyPagingItems()
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            WallpaperDetailTopBar(
                navController = navController,
                pageName = tagName
            ) {

            }
        }
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            wallpaperPagingGrid(
                data = wallpapers,
                adInterval = 6,
                adContent = { position ->
                    AdMobCardBanner(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        heightDp = 330,
                        cacheKey = "wallpaper_grid_ad_$position"
                    )
                }
            ) {
                WallpaperCard(
                    navController = navController,
                    wallpaper = it as com.animestickerappforwhatsapp.anime_sticker.data.model.Wallpaper,
                )
                Spacer(Modifier.height(14.dp))
            }
        }
    }
}