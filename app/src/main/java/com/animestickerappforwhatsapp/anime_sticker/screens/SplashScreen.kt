package com.animestickerappforwhatsapp.anime_sticker.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RadialGradientShader
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.animestickerappforwhatsapp.anime_sticker.R
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.AuthWallpaperItem
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel.LoginViewModel
import com.animestickerappforwhatsapp.anime_sticker.ui.theme.AppColors.SurfaceCard
import com.animestickerappforwhatsapp.anime_sticker.ui.theme.AppColors.SurfaceCardAlt
import com.animestickerappforwhatsapp.anime_sticker.ui.theme.AppColors.accentMagenta
import com.animestickerappforwhatsapp.anime_sticker.ui.theme.AppColors.accentLilac
import com.animestickerappforwhatsapp.anime_sticker.ui.theme.AppColors.heroGradient
import com.animestickerappforwhatsapp.anime_sticker.ui.theme.AppColors.TextPrimary
import com.animestickerappforwhatsapp.anime_sticker.ui.theme.AppColors.TextSecondary
import kotlinx.coroutines.delay
import org.koin.androidx.compose.koinViewModel
import kotlin.time.Duration.Companion.milliseconds


@Composable
fun SplashScreen(
    viewModel: LoginViewModel = koinViewModel(),
    onFinished: () -> Unit,
) {
    LaunchedEffect(Unit) {
        delay(1500.milliseconds)
        onFinished()
    }

    val lazyVerticalGridState = rememberLazyGridState()
    val images = viewModel.images.value
    val itemSize = 50.dp
    val density = LocalDensity.current
    val itemSizePx = with(density) { itemSize.toPx() }

    LaunchedEffect(Unit) {
        snapshotFlow { lazyVerticalGridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
            .collect { index ->
                if (images.isNotEmpty() && index == images.size - 1) {
                    viewModel.loadMoreImages()
                }
            }
    }
    LaunchedEffect(images.size) {
        while (true) {
            lazyVerticalGridState.animateScrollBy(
                value = itemSizePx,
                animationSpec = tween(durationMillis = 1000, easing = LinearEasing),
            )
        }
    }

    Scaffold(containerColor = SurfaceCard) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accentLilac.copy(alpha = 0.28f),
                                SurfaceCard.copy(alpha = 0f),
                            ),
                            center = Offset.Unspecified,
                            radius = 900f
                        )
                    )
            )
            LazyVerticalGrid(
                modifier = Modifier.fillMaxWidth(),
                userScrollEnabled = false,
                columns = GridCells.Fixed(3),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                state = lazyVerticalGridState
            ) {
                items(images.size) { index ->
                    AuthWallpaperItem(images[index])
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                SurfaceCardAlt.copy(alpha = 0.6f),
                                SurfaceCard,
                            ),
                            startY = 0.35f * 1000f
                        )
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(bottom = (innerPadding.calculateBottomPadding().value + 40).dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.size(64.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.logo),
                            contentDescription = "app icon"
                        )
                    }
                    Text(
                        text = stringResource(id = R.string.app_name).uppercase(),
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.headlineLarge,
                        modifier = Modifier.padding(top = 12.dp)
                    )

                    Text(
                        text = "100K+ Anime Stickers",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
    }
}