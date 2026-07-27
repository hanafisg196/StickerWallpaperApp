package com.example.stickerwallpaperapp.screens.dashboard.sticker

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.paging.compose.collectAsLazyPagingItems
import com.example.stickerwallpaperapp.component.StickerPackCard
import com.example.stickerwallpaperapp.component.stickerPackPagingItems
import com.example.stickerwallpaperapp.screens.dashboard.DashboardViewModel
import com.example.stickerwallpaperapp.screens.dashboard.component.AppTopBar
import com.example.stickerwallpaperapp.ui.theme.AppColors.AccentPink
import com.example.stickerwallpaperapp.ui.theme.AppColors.BgDark

@Composable
fun PopularScreen(
    navController: NavController,
    dashboardViewModel: DashboardViewModel,
) {
    val popularPacks = dashboardViewModel.popularPacks.collectAsLazyPagingItems()
    Scaffold(
        containerColor = BgDark,
        topBar = { AppTopBar() },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { /* TODO add sticker */ },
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
            stickerPackPagingItems(data = popularPacks) {
                StickerPackCard(
                    navController = navController,
                    pack = it as com.example.stickerwallpaperapp.data.model.StickerPack
                )
                Spacer(Modifier.height(14.dp))
            }
        }
    }
    }
