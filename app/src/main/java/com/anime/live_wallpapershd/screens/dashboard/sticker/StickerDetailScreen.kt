package com.anime.live_wallpapershd.screens.dashboard.sticker

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.util.Log
import android.widget.Toast
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.StarHalf
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Whatsapp
import androidx.compose.material.icons.outlined.RemoveRedEye
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.anime.live_wallpapershd.component.ShimmerAuthorRow
import com.anime.live_wallpapershd.component.ShimmerPackHeader
import com.anime.live_wallpapershd.component.ShimmerRateThisPackCard
import com.anime.live_wallpapershd.component.ShimmerStatsRow
import com.anime.live_wallpapershd.component.ShimmerStickerThumbnail
import com.anime.live_wallpapershd.component.ShimmerUsersRateCard
import com.anime.live_wallpapershd.data.model.FavoritePack
import com.anime.live_wallpapershd.data.model.RateResponse
import com.anime.live_wallpapershd.data.model.averageRate
import com.anime.live_wallpapershd.data.model.starCount
import com.anime.live_wallpapershd.data.model.totalReviews
import com.anime.live_wallpapershd.helper.PrefManagerCompat
import com.anime.live_wallpapershd.navigation.Screen
import com.anime.live_wallpapershd.provider.addStickerPackToWhatsApp
import com.anime.live_wallpapershd.screens.dashboard.DialogLogin
import com.anime.live_wallpapershd.screens.dashboard.PremiumDialog
import com.anime.live_wallpapershd.screens.dashboard.viewmodel.MainViewModel
import com.anime.live_wallpapershd.screens.dashboard.viewmodel.StickerDetailViewModel
import com.anime.live_wallpapershd.ui.theme.AppColors
import com.anime.live_wallpapershd.ui.theme.AppColors.BgDark
import com.anime.live_wallpapershd.ui.theme.AppColors.BgDarkSecondary
import com.anime.live_wallpapershd.ui.theme.AppColors.CardDark
import com.anime.live_wallpapershd.ui.theme.AppColors.CardDarkLight
import com.anime.live_wallpapershd.ui.theme.AppColors.GoldStar
import com.anime.live_wallpapershd.ui.theme.AppColors.GreenAccent
import com.anime.live_wallpapershd.ui.theme.AppColors.PinkAccent
import com.anime.live_wallpapershd.ui.theme.AppColors.PinkAccentBright
import com.anime.live_wallpapershd.ui.theme.AppColors.PurpleAccent
import com.anime.live_wallpapershd.ui.theme.AppColors.TextGray
import com.anime.live_wallpapershd.utils.AdManager
import com.anime.live_wallpapershd.utils.AdMobCardBanner
import com.anime.live_wallpapershd.utils.BannerSize
import com.anime.live_wallpapershd.utils.BillingManager
import com.anime.live_wallpapershd.utils.CheckSubs
import com.anime.live_wallpapershd.utils.FavoriteManager
import com.anime.live_wallpapershd.utils.findActivity
import com.pixplicity.easyprefs.library.Prefs
import org.koin.androidx.compose.koinViewModel

// Dulu `val` biasa. Sekarang getter @Composable supaya ikut tema.
// Nama tetap sama, jadi pemakaian di file lain (HeroGradient) tidak perlu diubah.
private val ScreenGradient: Brush
    @Composable get() = Brush.verticalGradient(
        colors = listOf(BgDarkSecondary, BgDark)
    )

val HeroGradient: Brush
    @Composable get() = Brush.linearGradient(
        colors = listOf(PurpleAccent, PinkAccent),
        start = Offset(0f, 0f),
        end = Offset(300f, 300f)
    )

private val ActionButtonGradient: Brush
    @Composable get() = Brush.horizontalGradient(
        colors = listOf(PinkAccentBright, PinkAccent)
    )

@SuppressLint("ContextCastToActivity")
@Composable
fun StickerPackScreen(
    navController: NavController,
    identifier: Int,
    viewModel: StickerDetailViewModel = koinViewModel(),
    mainViewModel: MainViewModel = koinViewModel()
) {
    var isFavorite by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    val activity = LocalContext.current as Activity
    val rateSubmittedEvent: String? by viewModel.rateSubmittedEvent.observeAsState("")
    val isFollowing by viewModel.isFollowing.observeAsState(false)
    val isFollowLoading by viewModel.isFollowLoading.observeAsState(false)
    var showLoginDialog by rememberSaveable { mutableStateOf(false) }

    val billingManager = remember { BillingManager(activity) }
    var showPremium by rememberSaveable { mutableStateOf(false) }
    val isLoadingProducts by billingManager.isLoadingProducts.collectAsState()
    val purchaseError by billingManager.purchaseError.collectAsState()
    val livePrices by billingManager.prices.collectAsState()
    val prefManager = remember { PrefManagerCompat(context) }
    var isLoggedIn by rememberSaveable {
        mutableStateOf(prefManager.isLoggedIn())
    }
    DisposableEffect(Unit) {
        billingManager.startConnection()
        onDispose { billingManager.endConnection() }
    }
    LaunchedEffect(purchaseError) {
        purchaseError?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
            billingManager.clearPurchaseError()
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
        onBuy = { plan ->
            if (Prefs.getBoolean("LOGGED")) {
                billingManager.launchPurchase(activity, plan)
            } else {
                showPremium = false
                showLoginDialog = true
            }
        },
        prices = livePrices,
        isLoading = isLoadingProducts
    )
    LaunchedEffect(rateSubmittedEvent) {
        if (!rateSubmittedEvent.isNullOrBlank()) {
            rateSubmittedEvent?.let { message ->
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            }
        }
    }
    LaunchedEffect(identifier) {
        viewModel.getStickerDetail(identifier)
        isFavorite = FavoriteManager.isFavorite(identifier)
    }
    val addToWhatsAppState by viewModel.addToWhatsAppState.observeAsState(
        StickerDetailViewModel.AddToWhatsAppState.Idle
    )
    LaunchedEffect(addToWhatsAppState) {
        when (val state = addToWhatsAppState) {
            is StickerDetailViewModel.AddToWhatsAppState.Ready -> {
                addStickerPackToWhatsApp(activity, state.pack)
            }
            is StickerDetailViewModel.AddToWhatsAppState.Failed -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
            }
            else -> Unit
        }
    }
    val isPackLoading: Boolean by viewModel.isPackLoading.observeAsState(initial = false)
    val isRateLoading: Boolean by viewModel.isRateLoading.observeAsState(initial = false)
    val title: String by viewModel.title.observeAsState(initial = "")
    val username: String by viewModel.username.observeAsState(initial = "")
    val publisher: String by viewModel.publisher.observeAsState(initial = "")
    val avatar: String by viewModel.avatar.observeAsState(initial = "")
    val downloads: String by viewModel.downloads.observeAsState(initial = "")
    val sizes: String by viewModel.sizes.observeAsState(initial = "")
    val created: String by viewModel.created.observeAsState(initial = "")
    val stickers by viewModel.stickers.observeAsState(initial = emptyList())
    val stickerThumb: String by viewModel.stickerThumb.observeAsState(initial = "")
    val userId: String by viewModel.userId.observeAsState(initial = "")
    val packId: Int by viewModel.packId.observeAsState(initial = 0)
    val packTypeStatus: String by viewModel.premium.observeAsState(initial = "")
    val isPremium = packTypeStatus.trim().equals("true", ignoreCase = true)
    val isAnimated: Boolean by viewModel.animated.observeAsState(initial = false)

    LaunchedEffect(userId) {
        val id = userId.toIntOrNull() ?: return@LaunchedEffect
        viewModel.fetchFollowStatus(id)
    }
    LaunchedEffect(userId, identifier) {
        if (userId.isNotBlank()) {
            viewModel.getRate(userId, identifier)
        }
    }
    var showInfoDialog by rememberSaveable { mutableStateOf(false) }
    var showReportDialog by rememberSaveable { mutableStateOf(false) }
    DialogInfoPack(
        show = showInfoDialog,
        onDismiss = {
            showInfoDialog = false
        },
    )
    DialogReport(
        viewmodel = viewModel,
        show = showReportDialog,
        onDismiss = {
            showReportDialog = false
        },
        packName = title,
        packId = packId.toString()
    )
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            StickerTopBar(
                navController = navController,
                pageName = title
            ) {
                if (isPackLoading) {
                    Box(
                        modifier = Modifier.size(48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = AppColors.TextPrimary
                        )
                    }
                } else {
                    IconButton(onClick = {
                        showReportDialog = true
                    }) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = null,
                            tint = AppColors.TextPrimary
                        )
                    }
                }
            }
        },
        bottomBar = {
            StickerBottomBar(
                viewModel = viewModel,
                id = packId,
                isPreparing = addToWhatsAppState is StickerDetailViewModel.AddToWhatsAppState.Preparing,
                packName = title,
                isFavorite = isFavorite,
                isPremium = isPremium,
                isPackLoading = isPackLoading,
                onFavoriteToggle = {
                    if (packId != 0) {
                        val favoritePack = FavoritePack(
                            id = packId,
                            title = title,
                            username = username,
                            thumbnails = stickers.take(6).map { it.imageFileThumb },
                            downloads = downloads,
                            size = sizes,
                            createdAgo = created
                        )
                        isFavorite = FavoriteManager.toggleFavorite(favoritePack)
                    }
                },
                onRemoveAdsClick = {
                    showPremium = true
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ScreenGradient)
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column {
                        if (isPackLoading) {
                            ShimmerPackHeader()
                        } else {
                            PackHeader(title = title, publisher = publisher, avatar = stickerThumb)
                        }
                        Spacer(Modifier.height(16.dp))
                        if (isPackLoading) {
                            ShimmerStatsRow()
                        } else {
                            PackStatsRow(created = created, downloads = downloads, size = sizes)
                        }
                        Spacer(Modifier.height(20.dp))
                        Text(
                            "STICKERS",
                            color = TextGray,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                        Spacer(Modifier.height(10.dp))
                    }
                }
                if (isPackLoading) {
                    items(12) {
                        ShimmerStickerThumbnail()
                    }
                } else {
                    items(stickers) { sticker ->
                        StickerThumbnail(
                            imageUrl = sticker.imageFileThumb,
                            isAnimated = isAnimated
                        )
                    }
                }
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column {
                        Spacer(Modifier.height(20.dp))
                        if (isPackLoading) {
                            ShimmerAuthorRow()
                            Spacer(Modifier.height(16.dp))
                            ShimmerRateThisPackCard()
                        } else {
                            AuthorRow(
                                navController = navController,
                                userName = username,
                                userImageUrl = avatar,
                                publisher = publisher,
                                isFollowing = isFollowing,
                                isFollowLoading = isFollowLoading,
                                onFollowClick = {
                                    if (Prefs.getBoolean("LOGGED")) {
                                        viewModel.doFollow(userId.toInt())
                                    } else {
                                        showLoginDialog = true
                                    }
                                },
                                userId = userId
                            )
                            Spacer(Modifier.height(16.dp))
                            RateThisPackCard(
                                onRateSelected = { stars ->
                                    if (userId.isNotBlank()) {
                                        viewModel.addRate(userId, packId, stars.toFloat())
                                    }
                                }
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                        val showRateShimmer = isPackLoading || isRateLoading

                        if (showRateShimmer) {
                            ShimmerUsersRateCard()
                        } else {
                            UsersRateCard(viewModel = viewModel)
                        }
                        Spacer(Modifier.height(24.dp))
                        if (!CheckSubs.checkSubscribe()) {
                            AdMobCardBanner(
                                modifier = Modifier.fillMaxWidth(),
                                cacheKey = "sticker_retangel_baner_$packId"
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StickerTopBar(
    navController: NavController,
    pageName: String?,
    actions: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = {
            if (pageName != null) {
                Text(
                    pageName,
                    color = AppColors.TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        navigationIcon = {
            IconButton(onClick = {
                navController.navigateUp()
            }) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null,
                    tint = AppColors.TextPrimary
                )
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
    )
}

@Composable
private fun PackHeader(
    title: String,
    publisher: String,
    avatar: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .shadow(12.dp, CircleShape, spotColor = PinkAccent)
                .clip(CircleShape)
                .background(HeroGradient),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(avatar)
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
            )
        }
        Spacer(Modifier.width(16.dp))
        Column {
            Text(
                title,
                color = AppColors.TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(GreenAccent)
                )
                Spacer(Modifier.width(6.dp))
                Text(publisher, color = TextGray, fontSize = 14.sp)
            }
        }
    }
}

@Composable
private fun PackStatsRow(
    created: String,
    downloads: String,
    size: String
) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        StatChip(Icons.Default.Schedule, created)
        StatChip(Icons.Default.Download, downloads)
        StatChip(Icons.Default.Save, size)
    }
}

@Composable
fun StatChip(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(CardDark)
            .border(1.dp, CardDarkLight, RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Icon(icon, contentDescription = null, tint = PinkAccentBright, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(6.dp))
        Text(
            label,
            color = AppColors.TextPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun StickerThumbnail(
    imageUrl: String,
    isAnimated: Boolean = false,
    modifier: Modifier = Modifier
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.9f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "stickerScale"
    )
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .scale(scale)
            .border(1.dp, AppColors.divider, RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { pressed = !pressed },
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(imageUrl)
                .crossfade(true)
                .build(),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize(0.75f)
                .clip(RoundedCornerShape(12.dp)),
            contentScale = ContentScale.Fit
        )

        if (isAnimated) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(4.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.Black.copy(alpha = 0.6f))
                    .padding(horizontal = 4.dp, vertical = 1.dp)
            ) {
                Text("GIF", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun AuthorRow(
    navController: NavController,
    userName: String,
    userImageUrl: String,
    publisher: String,
    isFollowing: Boolean = false,
    isFollowLoading: Boolean = false,
    onFollowClick: () -> Unit = {},
    onMoreClick: () -> Unit = {},
    userId: String
) {
    // Teks di atas tombol hijau: selalu gelap supaya kontras di kedua tema
    val onGreen = Color(0xFF130B1F)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardDark)
            .padding(12.dp)
            .clickable {
                navController.navigate(
                    Screen.ProfilePackScreen(
                        userId.toInt(),
                        userName,
                        userImageUrl,
                    )
                )
            }
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(GreenAccent, PurpleAccent))),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = userImageUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                userName,
                color = AppColors.TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
            Text(publisher, color = TextGray, fontSize = 12.sp)
        }
        Button(
            onClick = onFollowClick,
            enabled = !isFollowLoading,
            colors = ButtonDefaults.buttonColors(
                containerColor = GreenAccent,
                disabledContainerColor = GreenAccent.copy(alpha = 0.6f)
            ),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            shape = RoundedCornerShape(50)
        ) {
            if (isFollowLoading) {
                CircularProgressIndicator(
                    color = onGreen,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(14.dp)
                )
            } else {
                Text(
                    if (isFollowing) "UNFOLLOW" else "FOLLOW",
                    color = onGreen,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }
        IconButton(onClick = onMoreClick) {
            Icon(Icons.Default.MoreVert, contentDescription = null, tint = TextGray)
        }
    }
}

@Composable
private fun RateThisPackCard(
    onRateSelected: (Int) -> Unit
) {
    var selectedStars by remember { mutableIntStateOf(0) }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.verticalGradient(listOf(CardDarkLight, CardDark))
            )
            .border(1.dp, AppColors.divider, RoundedCornerShape(20.dp))
            .padding(20.dp)
            .animateContentSize()
    ) {
        Text(
            "Rate this Pack",
            color = AppColors.TextPrimary,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(4.dp))
        Text(
            if (selectedStars == 0) "Tap a star to rate" else "You rated $selectedStars star${if (selectedStars > 1) "s" else ""}",
            color = TextGray,
            fontSize = 12.sp
        )
        Spacer(Modifier.height(12.dp))
        Row {
            repeat(5) { index ->
                val starIndex = index + 1
                val isFilled = starIndex <= selectedStars
                val starScale by animateFloatAsState(
                    targetValue = if (isFilled) 1.15f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "starScale$index"
                )
                Icon(
                    imageVector = if (isFilled) Icons.Default.Star else Icons.Default.StarBorder,
                    contentDescription = null,
                    tint = if (isFilled) GoldStar else TextGray.copy(alpha = 0.5f),
                    modifier = Modifier
                        .size(34.dp)
                        .scale(starScale)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            selectedStars = starIndex
                            onRateSelected(starIndex)
                        }
                )
            }
        }
    }
}

@SuppressLint("DefaultLocale")
@Composable
private fun UsersRateCard(viewModel: StickerDetailViewModel) {
    val rateResponse: RateResponse? by viewModel.rate.observeAsState()

    val average = rateResponse?.averageRate() ?: 0.0
    val totalReviews = rateResponse?.totalReviews() ?: 0
    val fullStars = average.toInt()
    val hasHalfStar = (average - fullStars) >= 0.5

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(CardDark)
            .border(1.dp, AppColors.divider, RoundedCornerShape(20.dp))
            .padding(20.dp)
    ) {
        Text(
            "Users rates",
            color = AppColors.TextPrimary,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                String.format("%.1f", average),
                color = AppColors.TextPrimary,
                fontSize = 44.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.width(14.dp))
            Column {
                Row {
                    repeat(5) { index ->
                        val icon = when {
                            index < fullStars -> Icons.Default.Star
                            index == fullStars && hasHalfStar -> Icons.AutoMirrored.Filled.StarHalf
                            else -> Icons.Default.StarBorder
                        }
                        Icon(
                            icon,
                            contentDescription = null,
                            tint = GoldStar,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(formatReviewCount(totalReviews), color = TextGray, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(18.dp))
        (5 downTo 1).forEach { star ->
            val count = rateResponse?.starCount(star) ?: 0
            val percent = if (totalReviews > 0) count.toFloat() / totalReviews else 0f
            RatingBarLine(star, percent)
            Spacer(Modifier.height(10.dp))
        }
    }
}

@SuppressLint("DefaultLocale")
private fun formatReviewCount(count: Int): String {
    return if (count >= 1000) {
        String.format("%.1fK reviews", count / 1000.0)
    } else {
        "$count reviews"
    }
}

@Composable
private fun RatingBarLine(stars: Int, percent: Float) {
    val animatedPercent by animateFloatAsState(
        targetValue = percent,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy),
        label = "ratingBar$stars"
    )
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            "$stars",
            color = TextGray,
            fontSize = 12.sp,
            modifier = Modifier.width(14.dp),
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.width(6.dp))
        Icon(
            Icons.Default.Star,
            contentDescription = null,
            tint = GoldStar,
            modifier = Modifier.size(12.dp)
        )
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(8.dp)
                .clip(RoundedCornerShape(50))
                .background(AppColors.divider)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedPercent)
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(listOf(PurpleAccent, PinkAccentBright)))
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            "${(percent * 100).toInt()}%",
            color = TextGray,
            fontSize = 11.sp,
            modifier = Modifier.width(32.dp)
        )
    }
}

@Composable
private fun StickerBottomBar(
    viewModel: StickerDetailViewModel,
    id: Int,
    isPreparing: Boolean = false,
    isPackLoading: Boolean = false,
    packName: String,
    isFavorite: Boolean = false,
    isPremium: Boolean = false,
    onFavoriteToggle: () -> Unit = {},
    onRemoveAdsClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val activity = context.findActivity()
    val favoriteScale by animateFloatAsState(
        targetValue = if (isFavorite) 1.2f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "favoriteScale"
    )

    var isProcessingAd by remember { mutableStateOf(false) }
    var showPremiumChoiceDialog by remember { mutableStateOf(false) }

    if (isProcessingAd) {
        Box(
            modifier = Modifier
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
        }
    }
    if (showPremiumChoiceDialog) {
        PremiumAdChoiceDialog(
            title = "Sticker Pack Premium",
            description = "This sticker pack is exclusive to premium users. Watch a short ad to unlock access, or remove ads forever.",
            onWatchAd = {
                showPremiumChoiceDialog = false
                isProcessingAd = true
                AdManager.showRewarded(
                    activity = activity,
                    onUserEarnedReward = { _, _ ->
                        isProcessingAd = false
                        viewModel.addToWhatsApp(context, id)
                    },
                    onDismissed = {
                        isProcessingAd = false
                    },
                    onFailedToShow = { errorMsg ->
                        isProcessingAd = false
                        Log.e("StickerBottomBar", "Rewarded failed to appear.: $errorMsg")
                        Toast.makeText(context, "Ads are not yet available; please try again.", Toast.LENGTH_SHORT).show()
                    }
                )
            },
            onRemoveAds = {
                showPremiumChoiceDialog = false
                onRemoveAdsClick()
            },
            onDismiss = { showPremiumChoiceDialog = false }
        )
    }

    fun requestAddToWhatsApp() {
        val isUserSubscribed = CheckSubs.checkSubscribe()

        if (isPremium && !isUserSubscribed) {
            showPremiumChoiceDialog = true
            return
        }
        if (isUserSubscribed) {
            viewModel.addToWhatsApp(context, id)
            return
        }
        isProcessingAd = true
        AdManager.showInterstitial(
            activity = activity,
            onDismissed = {
                isProcessingAd = false
                viewModel.addToWhatsApp(context, id)
            },
            onFailedToShow = {
                isProcessingAd = false
                viewModel.addToWhatsApp(context, id)
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgDark)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .shadow(10.dp, RoundedCornerShape(14.dp), spotColor = PinkAccent)
                    .clip(RoundedCornerShape(14.dp))
                    .background(ActionButtonGradient)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        enabled = !isPreparing && !isProcessingAd && !isPackLoading
                    ) {
                        requestAddToWhatsApp()
                    },
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isPreparing || isProcessingAd) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            Icons.Default.Whatsapp,
                            contentDescription = null,
                            tint = Color.White
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        when {
                            isPreparing -> "PREPARING..."
                            isProcessingAd -> "LOADING AD..."
                            else -> "ADD TO WHATSAPP"
                        },
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            IconButton(
                onClick = {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, packName)
                        putExtra(
                            Intent.EXTRA_TEXT,
                            """
                    Check out this awesome sticker pack: $packName
            
                    https://play.google.com/store/apps/details?id=${context.packageName}
                    """.trimIndent()
                        )
                    }
                    context.startActivity(Intent.createChooser(intent, "Share"))
                },
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF2F5BD9))
            ) {
                Icon(Icons.Default.Share, contentDescription = null, tint = Color.White)
            }
            Spacer(Modifier.width(10.dp))
            IconButton(
                onClick = onFavoriteToggle,
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (isFavorite) Brush.linearGradient(listOf(PinkAccentBright, PinkAccent))
                        else SolidColor(CardDarkLight)
                    )
            ) {
                Icon(
                    Icons.Default.Favorite,
                    contentDescription = null,
                    tint = if (isFavorite) Color.White else TextGray,
                    modifier = Modifier.scale(favoriteScale)
                )
            }
        }
        if (!CheckSubs.checkSubscribe()) {
            AdMobCardBanner(
                modifier = Modifier.fillMaxWidth(),
                adSize = BannerSize.STANDARD,
                cacheKey = "stiker_standard_baner_$id",
            )
        }
    }
}

@Composable
fun PremiumAdChoiceDialog(
    title: String,
    description: String,
    onWatchAd: () -> Unit,
    onRemoveAds: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppColors.BgDark,
        shape = RoundedCornerShape(20.dp),
        icon = {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(AppColors.accentGold.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Wallpaper,
                    contentDescription = null,
                    tint = AppColors.accentGold,
                    modifier = Modifier.size(26.dp)
                )
            }
        },
        title = {
            Text(
                text = title,
                color = AppColors.TextPrimary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 17.sp
            )
        },
        text = {
            Text(
                text = description,
                color = AppColors.TextSecondary,
                fontSize = 14.sp
            )
        },
        confirmButton = {
            Button(
                onClick = onWatchAd,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppColors.AccentColor,
                    contentColor = Color.White
                )
            ) {
                Icon(
                    imageVector = Icons.Outlined.RemoveRedEye,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Watch Ad", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onRemoveAds,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Remove Ads (Upgrade)",
                    color = AppColors.accentGold,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    )
}