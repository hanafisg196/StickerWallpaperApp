package com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.sticker

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.paging.compose.collectAsLazyPagingItems
import com.animestickerappforwhatsapp.anime_sticker.component.StickerPackCard
import com.animestickerappforwhatsapp.anime_sticker.component.stickerPackPagingItems
import com.animestickerappforwhatsapp.anime_sticker.data.model.StickerPack
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel.PackDetailViewModel
import com.animestickerappforwhatsapp.anime_sticker.ui.theme.AppColors.BgDark
import com.animestickerappforwhatsapp.anime_sticker.utils.AdMobCardBanner
import org.koin.androidx.compose.koinViewModel


@Composable
fun PackDetailScreen(
    navController: NavController,
    category: Int,
    title: String?,
    viewModel: PackDetailViewModel = koinViewModel()
) {
    val packList = viewModel.listPack.collectAsLazyPagingItems()

    LaunchedEffect(category) {
        viewModel.setCategoryId(category)
    }
    Scaffold(
        containerColor = BgDark,
        topBar = { StickerTopBar(
            navController = navController,
            pageName = title
        ) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item { Spacer(Modifier.height(22.dp)) }
            stickerPackPagingItems(
                data = packList,
                adInterval = 3,
                key = { (it as StickerPack).identifier },
                adContent = { adPosition ->
                    AdMobCardBanner(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        heightDp = 330,
                        cacheKey = "sticker_pack_ad_$adPosition"
                    )
                }
            ) {
                StickerPackCard(
                    navController = navController,
                    pack = it as StickerPack
                )
                Spacer(Modifier.height(14.dp))
            }
        }
    }
 }


