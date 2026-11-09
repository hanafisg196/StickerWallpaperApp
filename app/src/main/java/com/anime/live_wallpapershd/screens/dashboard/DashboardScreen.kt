package com.anime.live_wallpapershd.screens.dashboard

import androidx.compose.foundation.layout.Box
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
import com.anime.live_wallpapershd.screens.dashboard.component.ModernBottomNavBar
import com.anime.live_wallpapershd.screens.dashboard.sticker.CategoryScreen
import com.anime.live_wallpapershd.screens.dashboard.sticker.ExploreScreen
import com.anime.live_wallpapershd.screens.dashboard.sticker.HomeScreen
import com.anime.live_wallpapershd.screens.dashboard.sticker.UserProfileScreen
import com.anime.live_wallpapershd.screens.dashboard.viewmodel.DashboardViewModel
import com.anime.live_wallpapershd.screens.dashboard.wallpaper.WallpaperScreen
import com.anime.live_wallpapershd.ui.theme.AppColors.BgDark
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            HorizontalPager(
                state = pagerState,
                beyondViewportPageCount = 1,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                when (page) {
                    0 -> WallpaperScreen(navController = navController)
                    1 -> HomeScreen(
                        navController = navController,
                        dashboardViewModel = viewModel
                    )
                    2 -> ExploreScreen(navController = navController)
                    3 -> CategoryScreen(navController = navController)
                    4 -> UserProfileScreen(navController = navController)
                }
            }
        }
    }
}