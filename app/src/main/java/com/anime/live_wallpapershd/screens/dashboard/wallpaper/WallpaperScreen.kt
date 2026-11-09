package com.anime.live_wallpapershd.screens.dashboard.wallpaper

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.paging.compose.collectAsLazyPagingItems
import com.anime.live_wallpapershd.component.WallpaperSlideScreenShimmer
import com.anime.live_wallpapershd.component.WallpaperTagCardShimmer
import com.anime.live_wallpapershd.component.pagingRowContent
import com.anime.live_wallpapershd.component.wallpaperPagingGrid
import com.anime.live_wallpapershd.data.model.Wallpaper
import com.anime.live_wallpapershd.data.model.WallpaperCategory
import com.anime.live_wallpapershd.data.model.WallpaperTag
import com.anime.live_wallpapershd.navigation.Screen
import com.anime.live_wallpapershd.screens.dashboard.component.CategoryShimmerCard
import com.anime.live_wallpapershd.screens.dashboard.component.WallpaperCard
import com.anime.live_wallpapershd.screens.dashboard.component.WallpaperCategoryScreen
import com.anime.live_wallpapershd.screens.dashboard.component.WallpaperFilter
import com.anime.live_wallpapershd.screens.dashboard.component.WallpaperSlideScreen
import com.anime.live_wallpapershd.screens.dashboard.component.WallpaperTagCard
import com.anime.live_wallpapershd.screens.dashboard.component.WallpaperTopBar
import com.anime.live_wallpapershd.screens.dashboard.viewmodel.WallpaperViewModel
import com.anime.live_wallpapershd.ui.theme.AppColors
import com.anime.live_wallpapershd.utils.AdMobCardBanner
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WallpaperScreen(
    navController: NavController,
    viewModel: WallpaperViewModel = koinViewModel()
) {
    val slides by viewModel.slide.observeAsState(initial = emptyList())
    val categories = viewModel.categories.collectAsLazyPagingItems()
    val tags = viewModel.tags.collectAsLazyPagingItems()
    val wallpaperLatest = viewModel.wallpapersLatest.collectAsLazyPagingItems()
    val wallpaperRandom = viewModel.wallpapersRandom.collectAsLazyPagingItems()
    val wallpaperPremium = viewModel.wallpapersPremium.collectAsLazyPagingItems()
    val wallpapersPopular = viewModel.wallpapersPopular.collectAsLazyPagingItems()
    val isSlideLoading by viewModel.isSlideLoading.observeAsState(initial = false)

    var selectedFilter by remember { mutableStateOf(WallpaperFilter.LATEST) }

    val activeWallpapers = when (selectedFilter) {
        WallpaperFilter.LATEST -> wallpaperLatest
        WallpaperFilter.RANDOM -> wallpaperRandom
        WallpaperFilter.POPULAR -> wallpapersPopular
        WallpaperFilter.PREMIUM -> wallpaperPremium
    }

    val sectionLabel = when (selectedFilter) {
        WallpaperFilter.LATEST -> "Latest Wallpaper"
        WallpaperFilter.RANDOM -> "Random Wallpaper"
        WallpaperFilter.POPULAR -> "Popular Wallpaper"
        WallpaperFilter.PREMIUM -> "Premium Wallpaper"
    }
    val sectionEyebrow = when (selectedFilter) {
        WallpaperFilter.LATEST -> "JUST ADDED"
        WallpaperFilter.RANDOM -> "SHUFFLED FOR YOU"
        WallpaperFilter.POPULAR -> "TRENDING NOW"
        WallpaperFilter.PREMIUM -> "EXCLUSIVE"
    }
    val sectionAccent = when (selectedFilter) {
        WallpaperFilter.LATEST -> AppColors.AccentOrange
        WallpaperFilter.RANDOM -> AppColors.AccentTeal
        WallpaperFilter.POPULAR -> AppColors.AccentPink
        WallpaperFilter.PREMIUM -> AppColors.accentGold
    }

    LaunchedEffect(Unit) {
        viewModel.wallpaperSlide()
    }

    Scaffold(
        containerColor = AppColors.BgDark,
        topBar = {
            WallpaperTopBar(
                onSearch = {
                    navController.navigate(Screen.SearchWallpaperScreen)
                },
                selectedFilter = selectedFilter,
                onFilterSelected = { selectedFilter = it }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(AppColors.AccentPink.copy(alpha = 0.18f), Color.Transparent)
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
                    if (isSlideLoading) {
                        WallpaperSlideScreenShimmer()
                    } else {
                        WallpaperSlideScreen(
                            navController = navController,
                            slides = slides
                        )
                    }
                }

                item(span = { GridItemSpan(maxLineSpan) }) { Spacer(Modifier.height(10.dp)) }

                item(span = { GridItemSpan(maxLineSpan) }) {
                    WallpaperSectionHeader(
                        eyebrow = "BROWSE BY THEME",
                        title = "Categories",
                        accent = AppColors.AccentTeal
                    )
                }
                item(span = { GridItemSpan(maxLineSpan) }) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pagingRowContent(
                            data = categories,
                            emptyMessage = "No categories yet",
                            errorMessage = "Failed to load categories",
                            loadingItemCount = 5,
                            loadingItem = { CategoryShimmerCard() }
                        ) {
                            WallpaperCategoryScreen(
                                navController = navController,
                                category = it as WallpaperCategory,
                            )
                        }
                    }
                }

                item(span = { GridItemSpan(maxLineSpan) }) { Spacer(Modifier.height(10.dp)) }

                item(span = { GridItemSpan(maxLineSpan) }) {
                    WallpaperSectionHeader(
                        eyebrow = "FIND BY KEYWORD",
                        title = "Tags",
                        accent = AppColors.AccentBlue
                    )
                }
                item(span = { GridItemSpan(maxLineSpan) }) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pagingRowContent(
                            data = tags,
                            emptyMessage = "No tags yet.",
                            errorMessage = "Failed to load tags",
                            loadingItemCount = 5,
                            loadingItem = { WallpaperTagCardShimmer() }
                        ) {
                            WallpaperTagCard(
                                navController = navController,
                                tag = it as WallpaperTag,
                            )
                        }
                    }
                }

                item(span = { GridItemSpan(maxLineSpan) }) { Spacer(Modifier.height(10.dp)) }

                item(span = { GridItemSpan(maxLineSpan) }) {
                    WallpaperSectionHeader(
                        eyebrow = sectionEyebrow,
                        title = sectionLabel,
                        accent = sectionAccent
                    )
                }

                wallpaperPagingGrid(
                    data = activeWallpapers,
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

                item(span = { GridItemSpan(maxLineSpan) }) { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
private fun WallpaperSectionHeader(
    eyebrow: String,
    title: String,
    accent: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(36.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Brush.verticalGradient(listOf(accent, accent.copy(alpha = 0.2f))))
        )
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                text = eyebrow,
                color = accent,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.4.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = title,
                color = AppColors.TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp
            )
        }
    }
}