package com.animestickerappforwhatsapp.anime_sticker.screens.dashboard

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.component.ModernBottomNavBar
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.sticker.CategoryScreen
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.sticker.ExploreScreen
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.sticker.HomeScreen
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.sticker.UserProfileScreen
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel.DashboardViewModel
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.wallpaper.WallpaperScreen
import com.animestickerappforwhatsapp.anime_sticker.ui.theme.AppColors.BgDark
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@Composable
fun DashboardScreen(
    navController: NavController,
    viewModel: DashboardViewModel = koinViewModel()
) {
    val pagerState = rememberPagerState(
        initialPage = rememberSaveable { mutableIntStateOf(1) }.intValue
    ) { 5 }
    val coroutineScope = rememberCoroutineScope()
    var selectedTab by rememberSaveable { mutableIntStateOf(pagerState.currentPage) }
    LaunchedEffect(pagerState.currentPage) {
        selectedTab = pagerState.currentPage
    }

    Scaffold(
        containerColor = BgDark,
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            ModernBottomNavBar(
                selectedIndex = selectedTab,
                onItemSelected = { index ->
                    selectedTab = index
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(index)
                    }
                }
            )
        }
    ) { padding ->
        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 1,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) { page ->
            when (page) {
                0 -> WallpaperScreen(
                    navController = navController,
                )
                1 -> HomeScreen(
                    navController = navController,
                    dashboardViewModel = viewModel
                )
                2 -> ExploreScreen(
                    navController = navController,
                )
                3 -> CategoryScreen(
                    navController = navController
                )
                4 -> UserProfileScreen(
                    navController = navController,
                )
            }
        }
    }
}