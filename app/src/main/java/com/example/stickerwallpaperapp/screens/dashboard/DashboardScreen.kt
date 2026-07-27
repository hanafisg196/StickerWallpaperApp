package com.example.stickerwallpaperapp.screens.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.example.stickerwallpaperapp.screens.dashboard.component.ModernBottomNavBar
import com.example.stickerwallpaperapp.screens.dashboard.component.PlaceholderScreen
import com.example.stickerwallpaperapp.screens.dashboard.sticker.HomeScreen
import com.example.stickerwallpaperapp.screens.dashboard.sticker.PopularScreen
import com.example.stickerwallpaperapp.ui.theme.AppColors.BgDark
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@Composable
fun DashboardScreen(
    navController: NavController,
    viewModel: DashboardViewModel = koinViewModel()
) {
    val pagerState = rememberPagerState(
        initialPage = rememberSaveable { mutableIntStateOf(1) }.intValue
    ) { 5 } // total tab = 5

    val coroutineScope = rememberCoroutineScope()
    var selectedTab by rememberSaveable { mutableIntStateOf(pagerState.currentPage) }

    // sinkronin: kalau user swipe, update selectedTab (buat bottom nav highlight)
    LaunchedEffect(pagerState.currentPage) {
        selectedTab = pagerState.currentPage
    }

    Scaffold(
        containerColor = BgDark,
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
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) { page ->
            when (page) {
                0 -> WallpaperScreen()
                1 -> HomeScreen(
                    navController = navController,
                    dashboardViewModel = viewModel
                )
                2 -> PopularScreen(
                    navController = navController,
                    dashboardViewModel = viewModel
                )
                3 -> PlaceholderScreen("Favorit")
                4 -> PlaceholderScreen("Profil")
            }
        }
    }
}