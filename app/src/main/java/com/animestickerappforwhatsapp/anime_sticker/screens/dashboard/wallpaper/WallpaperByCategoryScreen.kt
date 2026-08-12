package com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.wallpaper

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.paging.compose.collectAsLazyPagingItems
import com.animestickerappforwhatsapp.anime_sticker.component.wallpaperPagingGrid
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.component.WallpaperCard
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel.WallpaperViewModel
import com.animestickerappforwhatsapp.anime_sticker.utils.AdMobCardBanner
import org.koin.androidx.compose.koinViewModel

@Composable
fun WallpaperByCategoryScreen(
    navController: NavController,
    viewModel: WallpaperViewModel = koinViewModel(),
    id : Int,
    page : String
) {
    LaunchedEffect(id) {
        viewModel.setCategoryId(id)
    }
    val wallpapers = viewModel.wallpaperByCategory.collectAsLazyPagingItems()
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            WallpaperDetailTopBar(
                navController = navController,
                pageName = page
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WallpaperDetailTopBar(
    navController: NavController,
    pageName: String?,
    actions: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = {
            if (pageName != null) {
                Text(
                    pageName,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        navigationIcon = {
            IconButton(onClick = {
                navController.navigateUp()
            }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Color.White)
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
    )
}