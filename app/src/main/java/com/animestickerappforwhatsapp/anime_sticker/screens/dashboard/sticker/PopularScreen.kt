package com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.sticker

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.paging.compose.collectAsLazyPagingItems
import com.animestickerappforwhatsapp.anime_sticker.component.StickerPackCard
import com.animestickerappforwhatsapp.anime_sticker.component.stickerPackPagingItems
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel.DashboardViewModel
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.component.AppTopBar
import com.animestickerappforwhatsapp.anime_sticker.ui.theme.AppColors.BgDark

@Composable
fun PopularScreen(
    navController: NavController,
    dashboardViewModel: DashboardViewModel,
) {
    val popularPacks = dashboardViewModel.popularPacks.collectAsLazyPagingItems()
    Scaffold(
        containerColor = BgDark,
        topBar = { AppTopBar("Popular Stickers") },
        floatingActionButton = {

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
                    pack = it as com.animestickerappforwhatsapp.anime_sticker.data.model.StickerPack
                )
                Spacer(Modifier.height(14.dp))
            }
        }
    }
}
