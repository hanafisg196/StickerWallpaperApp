package com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.sticker

import android.annotation.SuppressLint
import android.app.Activity
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.paging.compose.collectAsLazyPagingItems
import com.animestickerappforwhatsapp.anime_sticker.component.CategorySlideShimmer
import com.animestickerappforwhatsapp.anime_sticker.component.StickerPackCard
import com.animestickerappforwhatsapp.anime_sticker.component.StickerSlideShimmer
import com.animestickerappforwhatsapp.anime_sticker.component.stickerPackPagingItems
import com.animestickerappforwhatsapp.anime_sticker.data.model.StickerPack
import com.animestickerappforwhatsapp.anime_sticker.helper.PrefManagerCompat
import com.animestickerappforwhatsapp.anime_sticker.navigation.Screen
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.DialogLogin
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.PremiumDialog
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.component.AppTopBar
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.component.CategorySlide
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.component.StickerSlide
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel.DashboardViewModel
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel.MainViewModel
import com.animestickerappforwhatsapp.anime_sticker.ui.theme.AppColors.AccentPink
import com.animestickerappforwhatsapp.anime_sticker.ui.theme.AppColors.BgDark
import com.animestickerappforwhatsapp.anime_sticker.utils.AdMobCardBanner
import com.animestickerappforwhatsapp.anime_sticker.utils.BillingManager
import com.pixplicity.easyprefs.library.Prefs
import org.koin.androidx.compose.koinViewModel


@SuppressLint("ContextCastToActivity")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    dashboardViewModel: DashboardViewModel,
    viewModel: MainViewModel = koinViewModel() ,
    mainViewModel: MainViewModel = koinViewModel()
) {
    val activity = LocalContext.current as Activity
    val context = LocalContext.current
    val isPremium by viewModel.isPremium.collectAsStateWithLifecycle()
    val livePrices by viewModel.prices.collectAsStateWithLifecycle()
    val isLoadingProducts by viewModel.isLoadingProducts.collectAsStateWithLifecycle()
    val purchaseError by viewModel.purchaseError.collectAsStateWithLifecycle()
    var showPremium by rememberSaveable { mutableStateOf(false) }
    var showLoginDialog by rememberSaveable { mutableStateOf(false) }
    val prefManager = remember { PrefManagerCompat(context) }
    var isLoggedIn by rememberSaveable {
        mutableStateOf(prefManager.isLoggedIn())
    }
    LaunchedEffect(purchaseError) {
        purchaseError?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
            viewModel.clearError()
        }
    }
    LaunchedEffect(isPremium) {
        if (isPremium && showPremium) {
            Toast.makeText(context, "Pembelian berhasil! Fitur Premium aktif.", Toast.LENGTH_SHORT).show()
            showPremium = false
        }
    }
    DialogLogin(
        show = showLoginDialog,
        onDismiss = {
            showLoginDialog = false
        },
        onLoginFinished = {
            mainViewModel.onLoginSuccess()
            isLoggedIn = true
            showLoginDialog = false
        }
    )
    PremiumDialog(
        show = showPremium,
        onDismiss = {
            showPremium = false
        },
        prices = livePrices,
        isLoading = isLoadingProducts,
        onBuy = { plan ->
            if (Prefs.getBoolean("LOGGED")) {
                activity.let { act -> viewModel.buyPlan(act, plan) }
            } else {
                showPremium = false
                showLoginDialog = true
            }
        },
    )
    LaunchedEffect(Unit) {
        dashboardViewModel.getSlide()
        dashboardViewModel.getSlideCategories()
    }
    val latestPacks = dashboardViewModel.latestPacks.collectAsLazyPagingItems()
    val isSlideLoading by dashboardViewModel.isSlideLoading.observeAsState(initial = false)
    val slides by dashboardViewModel.slides.observeAsState(initial = emptyList())
    val slideCategories by dashboardViewModel.slideCategories.observeAsState(initial = emptyList())
    Scaffold(
        containerColor = BgDark,
        topBar = {
            AppTopBar(
                title = "100K Anime Stickers",
                onPremium = {
                    showPremium = true
                }

            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (Prefs.getInt("ID_USER") == 0) {
                        showLoginDialog = true
                    } else {
                        navController.navigate(Screen.UploadScreen)
                    }
                },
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
            item {
                if (isSlideLoading && slides.isEmpty()) {
                    StickerSlideShimmer(2)
                } else {
                    StickerSlide(
                        navController = navController,
                        slides = slides
                    )
                }
            }
            item { Spacer(Modifier.height(18.dp)) }
            item {
                if (isSlideLoading && slides.isEmpty()) {
                    CategorySlideShimmer(3)
                } else {
                    CategorySlide(
                        navController = navController,
                        category = slideCategories
                    )
                }
            }
            item { Spacer(Modifier.height(22.dp)) }
            stickerPackPagingItems(
                data = latestPacks,
                adInterval = 3,
                key = { (it as StickerPack).identifier },
                adContent = { adPosition ->
                    AdMobCardBanner(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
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


