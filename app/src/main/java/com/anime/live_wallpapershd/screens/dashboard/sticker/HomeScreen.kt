package com.anime.live_wallpapershd.screens.dashboard.sticker

import android.annotation.SuppressLint
import android.app.Activity
import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.paging.compose.collectAsLazyPagingItems
import com.anime.live_wallpapershd.component.CategorySlideShimmer
import com.anime.live_wallpapershd.component.StickerPackCard
import com.anime.live_wallpapershd.component.StickerSlideShimmer
import com.anime.live_wallpapershd.component.stickerPackPagingItems
import com.anime.live_wallpapershd.data.model.StickerPack
import com.anime.live_wallpapershd.helper.PrefManagerCompat
import com.anime.live_wallpapershd.navigation.Screen
import com.anime.live_wallpapershd.screens.dashboard.DialogLogin
import com.anime.live_wallpapershd.screens.dashboard.PremiumDialog
import com.anime.live_wallpapershd.screens.dashboard.component.AppTopBar
import com.anime.live_wallpapershd.screens.dashboard.component.CategorySlide
import com.anime.live_wallpapershd.screens.dashboard.component.PromoBanner
import com.anime.live_wallpapershd.screens.dashboard.component.StickerSlide
import com.anime.live_wallpapershd.screens.dashboard.viewmodel.DashboardViewModel
import com.anime.live_wallpapershd.screens.dashboard.viewmodel.MainViewModel
import com.anime.live_wallpapershd.ui.theme.AppColors
import com.anime.live_wallpapershd.utils.AdMobCardBanner
import com.pixplicity.easyprefs.library.Prefs
import org.koin.androidx.compose.koinViewModel

@SuppressLint("ContextCastToActivity")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    dashboardViewModel: DashboardViewModel,
    viewModel: MainViewModel = koinViewModel(),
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

    val listState = rememberLazyListState()
    // FAB melebar di posisi atas, mengecil jadi ikon saat di-scroll
    val fabExpanded by remember { derivedStateOf { listState.firstVisibleItemIndex == 0 } }

    Scaffold(
        containerColor = AppColors.BgDark,
        topBar = {
            AppTopBar(
                title = "Aniwall - Stickers",
                onPremium = {
                    showPremium = true
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    if (Prefs.getInt("ID_USER") == 0) {
                        showLoginDialog = true
                    } else {
                        navController.navigate(Screen.UploadScreen)
                    }
                },
                expanded = fabExpanded,
                containerColor = AppColors.AccentPink,
                contentColor = Color.White,
                shape = RoundedCornerShape(20.dp),
                icon = { Icon(Icons.Filled.Add, contentDescription = "Tambah") },
                text = { Text("Upload", fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Glow dekoratif di bagian atas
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

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 8.dp, bottom = 96.dp)
            ) {
                item {
                    if (isSlideLoading && slides.isEmpty()) {
                        StickerSlideShimmer(2)
                    } else {
                        StickerSlide(
                            navController = navController,
                            slides = slides
                        )
//                        PromoBanner {  }
                    }
                }

                item { Spacer(Modifier.height(26.dp)) }

                item {
                    HomeSectionHeader(
                        eyebrow = "BROWSE BY THEME",
                        title = "Categories",
                        accent = AppColors.AccentTeal
                    )
                    Spacer(Modifier.height(14.dp))
                    if (isSlideLoading && slides.isEmpty()) {
                        CategorySlideShimmer(3)
                    } else {
                        CategorySlide(
                            navController = navController,
                            category = slideCategories
                        )
                    }
                }

                item { Spacer(Modifier.height(30.dp)) }

                item {
                    HomeSectionHeader(
                        eyebrow = "JUST ADDED",
                        title = "Latest Stickers",
                        accent = AppColors.AccentOrange
                    )
                    Spacer(Modifier.height(16.dp))
                }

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
}

@Composable
private fun HomeSectionHeader(
    eyebrow: String,
    title: String,
    accent: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(36.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(
                    Brush.verticalGradient(listOf(accent, accent.copy(alpha = 0.2f)))
                )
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