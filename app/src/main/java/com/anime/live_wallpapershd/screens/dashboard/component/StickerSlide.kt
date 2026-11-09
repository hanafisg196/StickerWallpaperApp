package com.anime.live_wallpapershd.screens.dashboard.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.anime.live_wallpapershd.data.model.Slide
import com.anime.live_wallpapershd.navigation.Screen
import com.anime.live_wallpapershd.ui.theme.AppColors.TextSecondary
import com.anime.live_wallpapershd.ui.theme.AppColors.accentLilac
import com.anime.live_wallpapershd.ui.theme.AppColors.accentMagenta
import kotlin.math.abs

private const val AUTO_SCROLL_MS = 4000
private val CardShape = RoundedCornerShape(28.dp)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun StickerSlide(
    navController: NavController,
    slides: List<Slide>,
) {
    if (slides.isEmpty()) return

    val context = LocalContext.current
    val pagerState = rememberPagerState(pageCount = { slides.size })
    val isDragged by pagerState.interactionSource.collectIsDraggedAsState()
    val progress = remember { Animatable(0f) }

    val magenta = accentMagenta
    val lilac = accentLilac
    val inactive = TextSecondary.copy(alpha = 0.3f)

    // Auto-scroll: progress 0..1 dipakai juga oleh indikator.
    // Pakai settledPage supaya efek tidak restart di tengah animasi scroll.
    LaunchedEffect(pagerState.settledPage, isDragged, slides.size) {
        progress.snapTo(0f)
        if (isDragged || slides.size <= 1) return@LaunchedEffect
        progress.animateTo(1f, tween(AUTO_SCROLL_MS, easing = LinearEasing))
        val next = (pagerState.settledPage + 1) % slides.size
        pagerState.animateScrollToPage(
            page = next,
            animationSpec = tween(800, easing = FastOutSlowInEasing)
        )
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 28.dp),
            pageSpacing = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
        ) { page ->
            val slide = slides[page]

            val imageRequest = remember(slide.image) {
                ImageRequest.Builder(context)
                    .data(slide.image)
                    .size(1000, 500)
                    .memoryCacheKey(slide.image)
                    .diskCacheKey(slide.image)
                    .crossfade(true)
                    .build()
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 14.dp)
                    .graphicsLayer {
                        val offset = (pagerState.currentPage - page) +
                                pagerState.currentPageOffsetFraction
                        val dist = abs(offset).coerceIn(0f, 1f)
                        val s = lerp(1f, 0.86f, dist)
                        scaleX = s
                        scaleY = s
                        alpha = lerp(1f, 0.5f, dist)
                        // tilt 3D halus
                        rotationY = offset * 14f
                        cameraDistance = 14f * density
                    }
                    .shadow(
                        elevation = 14.dp,
                        shape = CardShape,
                        ambientColor = magenta,
                        spotColor = lilac
                    )
                    .clip(CardShape)
                    .border(
                        BorderStroke(
                            1.dp,
                            Brush.linearGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.55f),
                                    magenta.copy(alpha = 0.25f),
                                    lilac.copy(alpha = 0.45f)
                                )
                            )
                        ),
                        CardShape
                    )
                    .clickable {
                        navController.navigate(
                            Screen.PackDetailScreen(
                                slide.category?.id ?: 0,
                                slide.category?.title
                            )
                        )
                    }
            ) {
                // Gambar + parallax tipis (scale kecil supaya teks gambar tidak kepotong)
                AsyncImage(
                    model = imageRequest,
                    contentDescription = slide.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val offset = (pagerState.currentPage - page) +
                                    pagerState.currentPageOffsetFraction
                            scaleX = 1.08f
                            scaleY = 1.08f
                            translationX = offset * size.width * 0.08f
                        }
                )

                // Kilau kaca tipis di pojok kiri atas
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.14f),
                                    Color.Transparent
                                ),
                                start = Offset(0f, 0f),
                                end = Offset(500f, 350f)
                            )
                        )
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        PagerIndicator(
            current = pagerState.currentPage,
            count = slides.size,
            progress = progress.value,
            activeBrush = Brush.horizontalGradient(listOf(magenta, lilac)),
            inactiveColor = inactive
        )
    }
}

@Composable
private fun PagerIndicator(
    current: Int,
    count: Int,
    progress: Float,
    activeBrush: Brush,
    inactiveColor: Color,
) {
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        repeat(count) { index ->
            val selected = index == current
            val width by animateDpAsState(
                targetValue = if (selected) 30.dp else 7.dp,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "dotWidth"
            )
            val trackColor by animateColorAsState(
                targetValue = inactiveColor,
                animationSpec = tween(300),
                label = "dotColor"
            )
            Box(
                modifier = Modifier
                    .padding(horizontal = 3.dp)
                    .height(7.dp)
                    .width(width)
                    .clip(RoundedCornerShape(50))
                    .background(trackColor)
            ) {
                if (selected) {
                    // Isi gradient maju sesuai timer auto-scroll
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progress.coerceIn(0.2f, 1f))
                            .background(activeBrush)
                    )
                }
            }
        }
    }
}