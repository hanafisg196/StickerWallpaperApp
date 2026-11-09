package com.anime.live_wallpapershd.screens.dashboard.wallpaper

import android.annotation.SuppressLint
import android.app.Activity
import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.util.Log
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.VolumeOff
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.AspectRatio
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.RemoveRedEye
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.edit
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePainter
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.anime.live_wallpapershd.data.networking.HttpRoutes
import com.anime.live_wallpapershd.helper.PrefManagerCompat
import com.anime.live_wallpapershd.screens.dashboard.DialogLogin
import com.anime.live_wallpapershd.screens.dashboard.PremiumDialog
import com.anime.live_wallpapershd.screens.dashboard.component.LoadingDialog
import com.anime.live_wallpapershd.screens.dashboard.viewmodel.MainViewModel
import com.anime.live_wallpapershd.screens.dashboard.viewmodel.StickerDetailViewModel
import com.anime.live_wallpapershd.screens.dashboard.viewmodel.WallpaperViewModel
import com.anime.live_wallpapershd.service.LiveWallpaperService
import com.anime.live_wallpapershd.ui.theme.AppColors
import com.anime.live_wallpapershd.utils.AdManager
import com.anime.live_wallpapershd.utils.AdMobCardBanner
import com.anime.live_wallpapershd.utils.BannerSize
import com.anime.live_wallpapershd.utils.BillingManager
import com.anime.live_wallpapershd.utils.CheckSubs
import com.anime.live_wallpapershd.utils.DownloadProgressDialog
import com.anime.live_wallpapershd.utils.downloadWallpaper
import com.anime.live_wallpapershd.utils.findActivity
import com.pixplicity.easyprefs.library.Prefs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.androidx.compose.koinViewModel
import java.io.File
import java.net.URL
import kotlin.time.Duration.Companion.milliseconds

@SuppressLint("ContextCastToActivity")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WallpaperDetailScreen(
    navController: NavController,
    viewModel: WallpaperViewModel = koinViewModel(),
    reportModel : StickerDetailViewModel = koinViewModel(),
    mainViewModel: MainViewModel = koinViewModel(),
    id: Int,
    initialThumbnailUrl: String = "",
) {
    LaunchedEffect(id) {
        viewModel.wallpaperDetail(id)
    }
    val context = LocalContext.current
    val wallpaperTypeStatus: String by viewModel.type.observeAsState(initial = "")
    val isPremium = wallpaperTypeStatus.trim().equals("premium", ignoreCase = true)
    var isMuted by remember { mutableStateOf(true) }
    val isLoadingWallpaper: Boolean by viewModel.isWallpaperLoading.observeAsState(initial = false)
    val wallpaper: String by viewModel.wallpaperUrl.observeAsState(initial = "")
    val animated: Int by viewModel.animated.observeAsState(initial = 0)
    val wallpaperId: Int by viewModel.wallpaperId.observeAsState(initial = 0)
    val thumbnail: String by viewModel.thumbnail.observeAsState(initial = "")
    val isVideo = animated == 1
    val isFetching = isLoadingWallpaper
    val imageUrl = if (wallpaper.isBlank()) "" else HttpRoutes.IMAGE_URL + wallpaper
    val thumbnailUrl = when {
        thumbnail.isNotBlank() -> HttpRoutes.IMAGE_URL + thumbnail
        initialThumbnailUrl.isNotBlank() -> initialThumbnailUrl
        else -> ""
    }
    val wallpaperTitle : String by viewModel.wallpaperTitle.observeAsState(initial = "")
    val wallpaperResolution : String by viewModel.resolution.observeAsState(initial = "")
    val wallpaperViews : Int by viewModel.views.observeAsState(initial = 0)
    val wallpaperDownload : Int by viewModel.downloads.observeAsState(initial = 0)
    val wallpaperType : String by viewModel.mimeType.observeAsState(initial = "")
    var isFavorite by remember { mutableStateOf(false) }
    val favoriteScale by animateFloatAsState(
        targetValue = if (isFavorite) 1.15f else 1f,
        label = "favoriteScale"
    )
    var showDetailsSheet by remember { mutableStateOf(false) }
    var showDialogSetWallpaperImage by remember { mutableStateOf(false) }
    val detailsSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    fun shareWallpaper() {
        val playStoreLink = "https://play.google.com/store/apps/details?id=${context.packageName}"

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, wallpaperTitle)
            putExtra(
                Intent.EXTRA_TEXT,
                "Check out this wallpaper \"$wallpaperTitle\" 👉 \nGet the app: $playStoreLink"
            )
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share wallpaper via"))
    }
    var showLoginDialog by rememberSaveable { mutableStateOf(false) }
    val activity = LocalContext.current as Activity
    val billingManager = remember { BillingManager(activity) }
    val isLoadingProducts by billingManager.isLoadingProducts.collectAsState()
    val purchaseError by billingManager.purchaseError.collectAsState()
    val livePrices by billingManager.prices.collectAsState()
    val prefManager = remember { PrefManagerCompat(context) }
    var isLoggedIn by rememberSaveable {
        mutableStateOf(prefManager.isLoggedIn())
    }
    LaunchedEffect(purchaseError) {
        purchaseError?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
            billingManager.clearPurchaseError()
        }
    }
    var showPremium by rememberSaveable { mutableStateOf(false) }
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
            showPremium = false },
        onBuy = { plan ->
            if(Prefs.getBoolean("LOGGED")){
                billingManager.launchPurchase(activity, plan)
            } else {
                showPremium = false
                showLoginDialog = true
            }

        },
        prices = livePrices,
        isLoading = isLoadingProducts
    )
    if (showDialogSetWallpaperImage) {
        BottomApplyWallpaperSheet(
            context = context,
            imageUrl = imageUrl,
            isVideo = isVideo,
            isPremium = isPremium,
            onDismiss = { showDialogSetWallpaperImage = false },
            onRemoveAdsClick = {
                showDialogSetWallpaperImage = false
                showPremium = true
            }
        )
    }
    var showReport by rememberSaveable { mutableStateOf(false) }
    DialogReportWallpaper(
        viewmodel = reportModel,
        show = showReport,
        onDismiss = {
            showReport = false
        },
        packName = wallpaperTitle,
        packId = wallpaperId.toString()
    )

    Box(modifier = Modifier.fillMaxSize()) {
        WallpaperMedia(
            url = imageUrl,
            thumbnailUrl = thumbnailUrl,
            isVideo = isVideo,
            isFetching = isFetching,
            isMuted = isMuted,
            onToggleMute = { isMuted = !isMuted },
            modifier = Modifier.fillMaxSize()
        )

        // Scrim atas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Black.copy(alpha = 0.45f), Color.Transparent)
                    )
                )
        )
        // Scrim bawah (lebih tinggi supaya judul & tombol selalu terbaca)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(380.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f))
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassIconButton(
                icon = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = "Back",
                onClick = { navController.popBackStack() }
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassIconButton(
                    icon = Icons.Outlined.Share,
                    contentDescription = "Share",
                    onClick = { shareWallpaper() }
                )
                GlassIconButton(
                    icon = if (isMuted) Icons.AutoMirrored.Outlined.VolumeOff else Icons.AutoMirrored.Outlined.VolumeUp,
                    contentDescription = if (isMuted) "Unmute" else "Mute",
                    onClick = { isMuted = !isMuted }
                )
                GlassIconButton(
                    icon = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (isFavorite) AppColors.AccentPink else Color.White,
                    scale = favoriteScale,
                    onClick = {
                        isFavorite = !isFavorite
                    }
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.Start
        ) {
            if (isVideo || isPremium) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (isVideo) {
                        GlassChip(text = "LIVE", tint = AppColors.AccentTeal)
                    }
                    if (isPremium) {
                        GlassChip(text = "PREMIUM", tint = AppColors.accentGold)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            Text(
                text = wallpaperTitle,
                color = Color.White,
                fontSize = 24.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-0.5).sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            val applyShape = RoundedCornerShape(20.dp)
            Button(
                onClick = { showDialogSetWallpaperImage = true },
                shape = applyShape,
                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(applyShape)
                    .background(
                        Brush.linearGradient(
                            listOf(AppColors.AccentPink, AppColors.AccentOrange)
                        )
                    )
            ) {
                Icon(
                    imageVector = Icons.Outlined.Wallpaper,
                    contentDescription = null,
                    modifier = Modifier.size(21.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Apply",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            val actionShape = RoundedCornerShape(20.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(actionShape)
                    .background(Color.Black.copy(alpha = 0.40f))
                    .border(1.dp, Color.White.copy(alpha = 0.16f), actionShape),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                DownloadWallpaperButton(
                    id = wallpaperId,
                    wallpaper = imageUrl,
                    isPremium = isPremium,
                    modifier = Modifier.weight(1f),
                    onRemoveAdsClick = {
                        showPremium = true
                    }
                )

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(26.dp)
                        .align(Alignment.CenterVertically)
                        .background(Color.White.copy(alpha = 0.18f))
                )
                MinimalActionItem(
                    icon = Icons.Outlined.Info,
                    label = "Details",
                    modifier = Modifier.weight(1f),
                    onClick = { showDetailsSheet = true }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black.copy(alpha = 0.35f))
            ) {
                AdMobCardBanner(
                    modifier = Modifier.fillMaxWidth(),
                    adSize = BannerSize.STANDARD,
                    cacheKey = "wallapepr_retangle_baner$id"
                )
            }
        }

        if (showDetailsSheet) {
            ModalBottomSheet(
                onDismissRequest = { showDetailsSheet = false },
                sheetState = detailsSheetState,
                containerColor = AppColors.BgDark,
                contentColor = AppColors.TextPrimary,
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                dragHandle = {
                    Box(
                        modifier = Modifier
                            .padding(top = 12.dp, bottom = 4.dp)
                            .width(36.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(50))
                            .background(AppColors.TextMuted.copy(alpha = 0.4f))
                    )
                }
            ) {
                DetailsSheetContent(
                    title = wallpaperTitle,
                    resolution = wallpaperResolution,
                    mimeType = wallpaperType,
                    views = wallpaperViews.toString(),
                    download = wallpaperDownload.toString(),
                    onReport = {
                        showReport = true
                    }
                )
            }
        }
    }

}

@Composable
private fun WallpaperMedia(
    url: String,
    thumbnailUrl: String,
    isVideo: Boolean,
    isFetching: Boolean,
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        when {
            isFetching || url.isBlank() -> {
                InitialPlaceholder(thumbnailUrl = thumbnailUrl, modifier = Modifier.fillMaxSize())
            }
            isVideo -> VideoWallpaperContent(
                url = url,
                thumbnailUrl = thumbnailUrl,
                isMuted = isMuted,
                onToggleMute = onToggleMute,
                modifier = Modifier.fillMaxSize()
            )
            else -> ImageWallpaperContent(
                url = url,
                thumbnailUrl = thumbnailUrl,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun InitialPlaceholder(thumbnailUrl: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(Color(0xFF1C1B22)),
        contentAlignment = Alignment.Center
    ) {
        if (thumbnailUrl.isNotBlank()) {
            AsyncImage(
                model = thumbnailUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(30.dp)
            )
        }

        LoadingBadge()
    }
}

@Composable
private fun LoadingBadge() {
    Box(
        modifier = Modifier
            .size(60.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.40f))
            .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            color = AppColors.AccentPink,
            strokeWidth = 3.dp,
            modifier = Modifier.size(26.dp)
        )
    }
}

@Composable
private fun ImageWallpaperContent(
    url: String,
    thumbnailUrl: String,
    modifier: Modifier = Modifier
) {
    var loadState by remember(url) {
        mutableStateOf<AsyncImagePainter.State>(AsyncImagePainter.State.Empty)
    }
    val isReady = loadState is AsyncImagePainter.State.Success
    val isError = loadState is AsyncImagePainter.State.Error

    val blurRadius by animateDpAsState(
        targetValue = if (isReady) 0.dp else 26.dp,
        animationSpec = tween(500),
        label = "imageBlurRadius"
    )

    Box(modifier = modifier.background(Color(0xFF1C1B22))) {
        if (!isError) {
            if (thumbnailUrl.isNotBlank()) {
                AsyncImage(
                    model = thumbnailUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .blur(20.dp)
                        .alpha(if (isReady) 0f else 1f)
                )
            }
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(url)
                    .crossfade(300)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                onState = { loadState = it },
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(if (isReady) 1f else 0f)
                    .blur(blurRadius)
            )
        } else {
            ErrorState(modifier = Modifier.fillMaxSize())
        }
    }
}

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
private fun VideoWallpaperContent(
    url: String,
    thumbnailUrl: String,
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var playbackState by remember(url) { mutableIntStateOf(Player.STATE_IDLE) }
    var hasError by remember(url) { mutableStateOf(false) }
    var hasRenderedFrame by remember(url) { mutableStateOf(false) }
    val exoPlayer = remember(url) {
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                5_000,
                15_000,
                500,
                1_000
            )
            .build()

        ExoPlayer.Builder(context)
            .setLoadControl(loadControl)
            .build().apply {
                setMediaItem(MediaItem.fromUri(url))
                repeatMode = Player.REPEAT_MODE_ONE
                volume = if (isMuted) 0f else 1f
                playWhenReady = true
                prepare()
            }
    }
    LaunchedEffect(isMuted, exoPlayer) {
        exoPlayer.volume = if (isMuted) 0f else 1f
    }

    DisposableEffect(exoPlayer, lifecycleOwner) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                playbackState = state
                if (state == Player.STATE_READY) hasError = false
            }

            override fun onRenderedFirstFrame() {
                hasRenderedFrame = true
            }

            override fun onPlayerError(error: PlaybackException) {
                hasError = true
                Log.e("WallpaperDetail", "ExoPlayer error for $url", error)
            }
        }
        exoPlayer.addListener(listener)

        val lifecycleObserver = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> exoPlayer.play()
                Lifecycle.Event.ON_PAUSE -> exoPlayer.pause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(lifecycleObserver)

        onDispose {
            exoPlayer.removeListener(listener)
            lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
            exoPlayer.stop()
            exoPlayer.clearMediaItems()
            exoPlayer.release()
        }
    }

    val isBuffering = playbackState == Player.STATE_IDLE || playbackState == Player.STATE_BUFFERING

    Box(modifier = modifier) {
        if (thumbnailUrl.isNotBlank()) {
            AsyncImage(
                model = thumbnailUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(30.dp)
                    .alpha(if (hasRenderedFrame) 0f else 1f)
            )
        }

        AndroidView(
            factory = {
                PlayerView(context).apply {
                    player = exoPlayer
                    useController = false
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                    setShutterBackgroundColor(android.graphics.Color.TRANSPARENT)
                    setKeepContentOnPlayerReset(true)
                }
            },
            onRelease = { it.player = null },
            update = { it.player = exoPlayer },
            modifier = Modifier
                .fillMaxSize()
                .alpha(if (hasRenderedFrame) 1f else 0f)
        )
        AnimatedVisibility(
            visible = isBuffering && hasRenderedFrame && !hasError,
            enter = fadeIn(),
            exit = fadeOut(animationSpec = tween(300)),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                LoadingBadge()
            }
        }

        if (hasError) {
            ErrorState(modifier = Modifier.fillMaxSize())
        }
    }
}

@Composable
private fun ErrorState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(Color(0xFF141318)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.ErrorOutline,
                    contentDescription = "Failed to load wallpaper",
                    tint = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.size(32.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Failed to load wallpaper",
                color = Color.White.copy(alpha = 0.75f),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun DetailsSheetContent(
    title: String,
    resolution: String,
    mimeType: String,
    views: String,
    download: String,
    onReport: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .navigationBarsPadding()
            .padding(bottom = 24.dp)
    ) {
        Text(
            text = "DETAILS",
            color = AppColors.AccentPink,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.4.sp
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = title,
            color = AppColors.TextPrimary,
            fontSize = 22.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = (-0.5).sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(18.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(
                icon = Icons.Outlined.RemoveRedEye,
                value = views,
                label = "Views",
                accent = AppColors.AccentBlue,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                icon = Icons.Outlined.Download,
                value = download,
                label = "Downloads",
                accent = AppColors.AccentTeal,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        DetailRow(icon = Icons.Outlined.AspectRatio, label = "Resolution", value = resolution)
        DetailDivider()
        DetailRow(icon = Icons.Outlined.Wallpaper, label = "Type", value = mimeType)
        DetailDivider()
        Spacer(modifier = Modifier.height(12.dp))

        ReportButton(
            onClick = {
                onReport()
            }
        )
    }
}

@Composable
private fun StatCard(
    icon: ImageVector,
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(AppColors.CardDark)
            .border(1.dp, AppColors.divider, shape)
            .padding(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = value,
            color = AppColors.TextPrimary,
            fontSize = 22.sp,
            fontWeight = FontWeight.Black
        )
        Text(
            text = label,
            color = AppColors.TextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun DetailRow(
    icon: ImageVector,
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(AppColors.AccentPink.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = AppColors.AccentPink,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label,
            color = AppColors.TextSecondary,
            fontSize = 14.sp,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            color = AppColors.TextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun DetailDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(AppColors.divider)
    )
}

@Composable
private fun GlassChip(
    text: String,
    tint: Color
) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(Color.Black.copy(alpha = 0.45f))
            .border(1.dp, tint.copy(alpha = 0.7f), shape)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            color = tint,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp
        )
    }
}

@Composable
private fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color = Color.White,
    scale: Float = 1f,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.38f))
            .border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier
                .size(21.dp)
                .scale(scale)
        )
    }
}

@Composable
private fun MinimalActionItem(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 15.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = Color.White,
            modifier = Modifier.size(19.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BottomApplyWallpaperSheet(
    context: Context,
    imageUrl: String,
    isVideo: Boolean,
    isPremium: Boolean,
    onDismiss: () -> Unit,
    onRemoveAdsClick: () -> Unit = {}
) {
    val activity = context.findActivity()
    val sheetScope = rememberCoroutineScope()
    val modalBottomSheetState = rememberModalBottomSheetState()

    var showLoadingDialog by remember { mutableStateOf(false) }
    var selectedFlag by remember { mutableStateOf<Int?>(null) }
    var isProcessingAd by remember { mutableStateOf(false) }
    var pendingAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var showPremiumChoiceDialog by remember { mutableStateOf(false) }
    var isDownloading by remember { mutableStateOf(false) }

    val isUserSubscribed = CheckSubs.checkSubscribe()

    if (isDownloading) {
        DownloadProgressDialog(
            onDismissRequest = { isDownloading = false }
        )
    }

    if (showLoadingDialog) {
        LoadingDialog(
            text = if (isVideo) "Downloading wallpaper...." else "Applying wallpaper...",
            onDismiss = { showLoadingDialog = false }
        )
    }

    if (isProcessingAd) {
        LoadingDialog(
            text = "Loading ad...",
            onDismiss = { isProcessingAd = false }
        )
    }

    if (showPremiumChoiceDialog) {
        PremiumWallpaperChoiceDialog(
            onWatchAd = {
                showPremiumChoiceDialog = false
                isProcessingAd = true
                AdManager.showRewarded(
                    activity = activity,
                    onUserEarnedReward = { _, _ ->
                        isProcessingAd = false
                        pendingAction?.invoke()
                        pendingAction = null
                    },
                    onDismissed = {
                        isProcessingAd = false
                        pendingAction = null
                    },
                    onFailedToShow = { errorMsg ->
                        isProcessingAd = false
                        pendingAction = null
                        Log.e("WallpaperSheet", "Rewarded failed to appear.: $errorMsg")
                    }
                )
            },
            onRemoveAds = {
                showPremiumChoiceDialog = false
                pendingAction = null
                onRemoveAdsClick()
            },
            onDismiss = {
                showPremiumChoiceDialog = false
                pendingAction = null
            }
        )
    }

    fun requestApply(action: () -> Unit) {
        if (isPremium && !isUserSubscribed) {
            pendingAction = action
            showPremiumChoiceDialog = true
            return
        } else {
            if (isUserSubscribed) {
                action()
                return
            }
            isProcessingAd = true
            AdManager.showInterstitial(
                activity = activity,
                onDismissed = {
                    isProcessingAd = false
                    action()
                },
                onFailedToShow = {
                    isProcessingAd = false
                    action()
                }
            )
        }
    }

    fun applyImageWallpaper(flag: Int) {
        if (imageUrl.isBlank()) return
        selectedFlag = flag
        showLoadingDialog = true
        sheetScope.launch(Dispatchers.IO) @androidx.annotation.RequiresPermission(android.Manifest.permission.SET_WALLPAPER) {
            try {
                val bitmap = URL(imageUrl).openStream().use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
                if (bitmap == null) {
                    Log.e("WallpaperSheet", "Failed to decode bitmap from $imageUrl")
                    return@launch
                }
                WallpaperManager.getInstance(context)
                    .setBitmap(bitmap, null, false, flag)
            } catch (e: Exception) {
                Log.e("WallpaperSheet", "Failed to set wallpaper image", e)
            } finally {
                withContext(Dispatchers.Main) {
                    showLoadingDialog = false
                    selectedFlag = null
                    onDismiss()
                }
            }
        }
    }

    fun applyVideoWallpaper() {
        if (imageUrl.isBlank()) return
        showLoadingDialog = true
        sheetScope.launch(Dispatchers.IO) {
            try {
                val prefs = context.getSharedPreferences("video_wallpaper_prefs", Context.MODE_PRIVATE)
                val oldPath = prefs.getString("video_path", null)
                val outputFile = File(context.filesDir, "live_wallpaper_video_${System.currentTimeMillis()}.mp4")

                URL(imageUrl).openStream().use { input ->
                    outputFile.outputStream().use { output -> input.copyTo(output) }
                }

                if (!outputFile.exists() || outputFile.length() == 0L) {
                    throw IllegalStateException("Downloaded file invalid")
                }
                prefs.edit { putString("video_path", outputFile.absolutePath) }

                withContext(Dispatchers.Main) {
                    showLoadingDialog = false
                    val intent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
                        putExtra(
                            WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                            ComponentName(context, LiveWallpaperService::class.java)
                        )
                    }
                    try {
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        Log.e("WallpaperSheet", "Failed to open live wallpaper picker", e)
                    }
                    onDismiss()
                }
                if (oldPath != null && oldPath != outputFile.absolutePath) {
                    delay(3000.milliseconds)
                    val oldFile = File(oldPath)
                    if (oldFile.exists()) {
                        val deleted = oldFile.delete()
                        Log.d("WallpaperSheet", "Old video deleted=$deleted path=$oldPath")
                    }
                }
            } catch (e: Exception) {
                Log.e("WallpaperSheet", "Failed to download/set video wallpaper", e)
                withContext(Dispatchers.Main) {
                    showLoadingDialog = false
                    onDismiss()
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = { onDismiss() },
        sheetState = modalBottomSheetState,
        containerColor = AppColors.BgDark,
        contentColor = AppColors.TextPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 4.dp)
                    .width(36.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(AppColors.TextMuted.copy(alpha = 0.4f))
            )
        },
        contentWindowInsets = { BottomSheetDefaults.windowInsets.only(WindowInsetsSides.Bottom) },
    ) {
        Column(
            modifier = Modifier
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(AppColors.CardDark)
                        .border(1.dp, AppColors.divider, RoundedCornerShape(18.dp))
                ) {
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = "Apply Wallpaper",
                        color = AppColors.TextPrimary,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-0.3).sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isVideo)
                            "This wallpaper will be set as a live wallpaper."
                        else
                            "Select the location where the wallpaper will be applied.",
                        color = AppColors.TextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
            }

            WallpaperOptionCard(
                icon = Icons.Outlined.Download,
                title = "Download to Gallery",
                subtitle = "Save file directly to your device",
                accent = AppColors.AccentBlue,
                isLoading = false,
                onClick = {
                    requestApply {
                        isDownloading = true
                        downloadWallpaper(
                            context = context,
                            mediaUrl = imageUrl
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (isVideo) {
                WallpaperOptionCard(
                    icon = Icons.Outlined.Wallpaper,
                    title = "Set Live Wallpaper",
                    subtitle = "Open system live wallpaper settings",
                    accent = AppColors.AccentPink,
                    isLoading = showLoadingDialog,
                    onClick = { requestApply { applyVideoWallpaper() } }
                )
            } else {
                WallpaperOptionCard(
                    icon = Icons.Outlined.Home,
                    title = "Home Screen",
                    subtitle = "Apply to home screen",
                    accent = AppColors.AccentTeal,
                    isLoading = showLoadingDialog && selectedFlag == WallpaperManager.FLAG_SYSTEM,
                    onClick = { requestApply { applyImageWallpaper(WallpaperManager.FLAG_SYSTEM) } }
                )
                Spacer(modifier = Modifier.height(12.dp))
                WallpaperOptionCard(
                    icon = Icons.Outlined.Lock,
                    title = "Lock Screen",
                    subtitle = "Apply to lock screen",
                    accent = AppColors.accentMagenta,
                    isLoading = showLoadingDialog && selectedFlag == WallpaperManager.FLAG_LOCK,
                    onClick = { requestApply { applyImageWallpaper(WallpaperManager.FLAG_LOCK) } }
                )
                Spacer(modifier = Modifier.height(12.dp))
                WallpaperOptionCard(
                    icon = Icons.Outlined.Wallpaper,
                    title = "Both",
                    subtitle = "Home screen & lock screen at once",
                    accent = AppColors.accentGold,
                    isLoading = showLoadingDialog &&
                            selectedFlag == (WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK),
                    onClick = {
                        requestApply {
                            applyImageWallpaper(WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK)
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun WallpaperOptionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    isLoading: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(AppColors.CardDark)
            .border(1.dp, AppColors.divider, shape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(accent.copy(alpha = 0.28f), accent.copy(alpha = 0.10f))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = AppColors.TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                color = AppColors.TextSecondary,
                fontSize = 12.sp
            )
        }
        if (isLoading) {
            CircularProgressIndicator(
                color = accent,
                strokeWidth = 2.dp,
                modifier = Modifier.size(20.dp)
            )
        } else {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                contentDescription = null,
                tint = AppColors.TextMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun PremiumWallpaperChoiceDialog(
    onWatchAd: () -> Unit,
    onRemoveAds: () -> Unit,
    onDismiss: () -> Unit
) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppColors.BgDark,
        shape = RoundedCornerShape(28.dp),
        icon = {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(AppColors.accentGold.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Wallpaper,
                    contentDescription = null,
                    tint = AppColors.accentGold,
                    modifier = Modifier.size(28.dp)
                )
            }
        },
        title = {
            Text(
                text = "Wallpaper Premium",
                color = AppColors.TextPrimary,
                fontWeight = FontWeight.Black,
                fontSize = 19.sp
            )
        },
        text = {
            Text(
                text = "This wallpaper is exclusive to premium users. Watch a short ad to unlock access, or remove ads forever..",
                color = AppColors.TextSecondary,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
        },
        confirmButton = {
            val btnShape = RoundedCornerShape(16.dp)
            Button(
                onClick = onWatchAd,
                shape = btnShape,
                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(btnShape)
                    .background(
                        Brush.linearGradient(
                            listOf(AppColors.AccentPink, AppColors.AccentOrange)
                        )
                    )
            ) {
                Icon(
                    imageVector = Icons.Outlined.RemoveRedEye,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Watch Ad", fontWeight = FontWeight.Bold)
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
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    )
}

@Composable
private fun ReportButton(
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFFF4D4D).copy(alpha = 0.1f))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color(0xFFFF4D4D)),
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Outlined.Flag,
            contentDescription = null,
            tint = Color(0xFFFF4D4D),
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = "Report",
            color = Color(0xFFFF4D4D),
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = Color(0xFFFF4D4D).copy(alpha = 0.6f),
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
fun DownloadWallpaperButton(
    id: Int,
    wallpaper: String,
    isPremium: Boolean,
    modifier: Modifier = Modifier,
    onRemoveAdsClick: () -> Unit = {},
    viewModel : MainViewModel = koinViewModel()
) {
    val context = LocalContext.current
    val activity = context.findActivity()

    var isDownloading by remember { mutableStateOf(false) }
    var showPremiumChoiceDialog by remember { mutableStateOf(false) }
    var isProcessingAd by remember { mutableStateOf(false) }
    var pendingAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val isUserSubscribed = remember { CheckSubs.checkSubscribe() }

    if (isDownloading) {
        DownloadProgressDialog(
            onDismissRequest = { isDownloading = false }
        )
    }

    if (showPremiumChoiceDialog) {
        PremiumWallpaperChoiceDialog(
            onWatchAd = {
                showPremiumChoiceDialog = false
                isProcessingAd = true
                var hasEarnedReward = false

                AdManager.showRewarded(
                    activity = activity,
                    onUserEarnedReward = { _, _ ->
                        hasEarnedReward = true
                    },
                    onDismissed = {
                        isProcessingAd = false
                        if (hasEarnedReward) {
                            pendingAction?.invoke()
                        }
                        pendingAction = null
                    },
                    onFailedToShow = { errorMsg ->
                        isProcessingAd = false
                        pendingAction = null
                        Log.e("WallpaperSheet", "Rewarded failed to appear: $errorMsg")
                    }
                )
            },
            onRemoveAds = {
                showPremiumChoiceDialog = false
                pendingAction = null
                onRemoveAdsClick()
            },
            onDismiss = {
                showPremiumChoiceDialog = false
                pendingAction = null
            }
        )
    }

    fun requestApply(action: () -> Unit) {
        if (isPremium && !isUserSubscribed) {
            pendingAction = action
            showPremiumChoiceDialog = true
        } else {
            if (isUserSubscribed) {
                action()
                return
            }

            if (activity == null) {
                action()
                return
            }

            isProcessingAd = true
            AdManager.showInterstitial(
                activity = activity,
                onDismissed = {
                    isProcessingAd = false
                    action()
                },
                onFailedToShow = {
                    isProcessingAd = false
                    action()
                }
            )
        }
    }

    MinimalActionItem(
        icon = Icons.Outlined.Download,
        label = "Download",
        modifier = modifier,
        onClick = {
            if (wallpaper.isNotBlank()) {
                requestApply {
                    isDownloading = true
                    downloadWallpaper(context, wallpaper)
                    viewModel.downloadCounter(id)
                }
            }
        }
    )
}