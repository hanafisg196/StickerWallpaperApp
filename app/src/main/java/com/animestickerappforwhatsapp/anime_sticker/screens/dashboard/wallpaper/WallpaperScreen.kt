package com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.wallpaper

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.paging.compose.collectAsLazyPagingItems
import com.animestickerappforwhatsapp.anime_sticker.component.WallpaperSlideScreenShimmer
import com.animestickerappforwhatsapp.anime_sticker.component.WallpaperTagCardShimmer
import com.animestickerappforwhatsapp.anime_sticker.component.pagingRowContent
import com.animestickerappforwhatsapp.anime_sticker.component.wallpaperPagingGrid
import com.animestickerappforwhatsapp.anime_sticker.navigation.Screen
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.component.CategoryShimmerCard
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.component.WallpaperCard
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.component.WallpaperCategoryScreen
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.component.WallpaperFilter
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.component.WallpaperSlideScreen
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.component.WallpaperTagCard
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.component.WallpaperTopBar
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel.WallpaperViewModel
import com.animestickerappforwhatsapp.anime_sticker.ui.theme.AppColors.AccentPink
import com.animestickerappforwhatsapp.anime_sticker.ui.theme.AppColors.BgDark
import com.animestickerappforwhatsapp.anime_sticker.ui.theme.AppColors.TextPrimary
import com.animestickerappforwhatsapp.anime_sticker.utils.AdMobCardBanner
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
    LaunchedEffect(Unit) {
        viewModel.wallpaperSlide()
    }

    Scaffold(
        containerColor = BgDark,
        topBar = { WallpaperTopBar(
            onSearch = {
                navController.navigate(Screen.SearchWallpaperScreen)
            } ,
            selectedFilter = selectedFilter,
            onFilterSelected = { selectedFilter = it }
        ) }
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
            item(span = { GridItemSpan(maxLineSpan) }) {
                if (isSlideLoading){
                    WallpaperSlideScreenShimmer()
                } else {
                    WallpaperSlideScreen(
                        navController = navController,
                        slides = slides
                    )
                }
            }
            item(span = { GridItemSpan(maxLineSpan) }) { Spacer(Modifier.height(4.dp)) }
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(16.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(AccentPink)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Categories",
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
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
                            category =  it as com.animestickerappforwhatsapp.anime_sticker.data.model.WallpaperCategory,
                        )
                    }
                }
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(16.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(AccentPink)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Tags",
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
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
                            tag = it as com.animestickerappforwhatsapp.anime_sticker.data.model.WallpaperTag,
                        )
                    }
                }
            }
            item(span = { GridItemSpan(maxLineSpan) }) { Spacer(Modifier.height(4.dp)) }
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(16.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(AccentPink)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        sectionLabel,
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            wallpaperPagingGrid(
                data = activeWallpapers,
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
            item(span = { GridItemSpan(maxLineSpan) }) { Spacer(Modifier.height(24.dp)) }
        }
    }
}



