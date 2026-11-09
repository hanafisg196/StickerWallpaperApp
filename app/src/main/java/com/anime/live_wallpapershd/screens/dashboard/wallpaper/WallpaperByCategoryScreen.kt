package com.anime.live_wallpapershd.screens.dashboard.wallpaper

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.anime.live_wallpapershd.component.wallpaperPagingGrid
import com.anime.live_wallpapershd.data.model.Wallpaper
import com.anime.live_wallpapershd.screens.dashboard.component.WallpaperCard
import com.anime.live_wallpapershd.screens.dashboard.viewmodel.WallpaperViewModel
import com.anime.live_wallpapershd.ui.theme.AppColors
import com.anime.live_wallpapershd.utils.AdMobCardBanner
import org.koin.androidx.compose.koinViewModel

@Composable
fun WallpaperByCategoryScreen(
    navController: NavController,
    viewModel: WallpaperViewModel = koinViewModel(),
    id: Int,
    page: String
) {
    LaunchedEffect(id) {
        viewModel.setCategoryId(id)
    }
    val wallpapers = viewModel.wallpaperByCategory.collectAsLazyPagingItems()

    val isInitialLoading =
        wallpapers.loadState.refresh is LoadState.Loading && wallpapers.itemCount == 0
    val isEmpty =
        wallpapers.loadState.refresh is LoadState.NotLoading && wallpapers.itemCount == 0

    Scaffold(
        containerColor = AppColors.BgDark,
        topBar = {
            // Judul besar ada di header grid, jadi top bar cukup tombol back
            WallpaperDetailTopBar(
                navController = navController,
                pageName = null
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Glow dekoratif
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(AppColors.AccentPink.copy(alpha = 0.20f), Color.Transparent)
                        )
                    )
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    WallpaperCategoryHeader(title = page)
                }

                when {
                    isInitialLoading -> item(span = { GridItemSpan(maxLineSpan) }) {
                        LoadingState()
                    }

                    isEmpty -> item(span = { GridItemSpan(maxLineSpan) }) {
                        EmptyWallpapersState()
                    }

                    else -> wallpaperPagingGrid(
                        data = wallpapers,
                        adInterval = 6,
                        adContent = { position ->
                            AdMobCardBanner(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                                cacheKey = "wallpaper_grid_ad_$position"
                            )
                        }
                    ) {
                        WallpaperCard(
                            navController = navController,
                            wallpaper = it as Wallpaper,
                        )
                        Spacer(Modifier.height(14.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun WallpaperCategoryHeader(title: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 12.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(AppColors.SurfaceCardAlt)
                .border(1.dp, AppColors.divider, RoundedCornerShape(50))
                .padding(horizontal = 12.dp, vertical = 5.dp)
        ) {
            Text(
                text = "WALLPAPERS",
                color = AppColors.TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.sp
            )
        }

        Spacer(Modifier.height(10.dp))

        Text(
            text = title,
            style = TextStyle(
                brush = Brush.linearGradient(
                    listOf(AppColors.AccentPink, AppColors.AccentOrange, AppColors.TextPrimary)
                ),
                fontSize = 32.sp,
                lineHeight = 36.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-1).sp
            ),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = "Tap a wallpaper to preview and apply it",
            color = AppColors.TextSecondary,
            fontSize = 13.sp
        )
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
            color = AppColors.AccentPink,
            strokeWidth = 3.dp,
            modifier = Modifier.size(36.dp)
        )
    }
}

@Composable
private fun EmptyWallpapersState() {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 24.dp)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(AppColors.AccentPink.copy(alpha = 0.14f), AppColors.SurfaceCard)
                )
            )
            .border(1.dp, AppColors.AccentPink.copy(alpha = 0.22f), shape)
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(listOf(AppColors.AccentPink, AppColors.AccentOrange))
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Wallpaper,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(26.dp)
            )
        }

        Spacer(Modifier.height(14.dp))

        Text(
            text = "No wallpapers here yet",
            color = AppColors.TextPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = "New wallpapers for this category will show up soon",
            color = AppColors.TextSecondary,
            fontSize = 12.5.sp,
            textAlign = TextAlign.Center
        )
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
                    text = pageName,
                    color = AppColors.TextPrimary,
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        navigationIcon = {
            Box(
                modifier = Modifier
                    .padding(start = 12.dp)
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(AppColors.SurfaceCard.copy(alpha = 0.7f))
                    .border(1.dp, AppColors.divider, CircleShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { navController.navigateUp() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = AppColors.TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
    )
}