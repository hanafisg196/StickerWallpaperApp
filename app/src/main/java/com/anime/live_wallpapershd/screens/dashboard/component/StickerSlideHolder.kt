package com.anime.live_wallpapershd.screens.dashboard.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.anime.live_wallpapershd.ui.theme.AppColors.accentLilac
import com.anime.live_wallpapershd.ui.theme.AppColors.accentMagenta
import kotlin.math.max

private val BannerShape = RoundedCornerShape(24.dp)
private val BannerInnerShape = RoundedCornerShape(22.dp)

// Contoh URL (boleh diganti)
const val sampleBannerUrl = "https://picsum.photos/id/1015/1000/500"

@Composable
fun PromoBanner(
    imageUrl: String = sampleBannerUrl,
    modifier: Modifier = Modifier,
    badgeText: String? = "PROMO",   // isi null kalau tidak mau ada label
    onClick: () -> Unit = {},
) {
    val context = LocalContext.current
    val magenta = accentMagenta
    val lilac = accentLilac

    // 1) Animasi masuk (muncul membesar dengan efek pegas)
    val enter = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        enter.animateTo(
            1f,
            spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessLow)
        )
    }

    // 2) Efek tekan (mengecil sedikit saat disentuh)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium),
        label = "press"
    )

    // 3) Animasi tanpa henti
    val infinite = rememberInfiniteTransition(label = "infinite")

    // Border gradient berputar
    val borderAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(4000, easing = LinearEasing)),
        label = "border"
    )
    // Ken Burns: zoom pelan masuk-keluar
    val kenBurns by infinite.animateFloat(
        initialValue = 1.08f,
        targetValue = 1.20f,
        animationSpec = infiniteRepeatable(
            tween(6000, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "kenBurns"
    )
    // Kilau cahaya menyapu, lalu jeda sebentar
    val shimmer by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = 3800
                0f at 0
                1f at 1400 using FastOutSlowInEasing
                1f at 3800
            }
        ),
        label = "shimmer"
    )
    // Titik pada label berdenyut
    val pulse by infinite.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "pulse"
    )

    val imageRequest = remember(imageUrl) {
        ImageRequest.Builder(context)
            .data(imageUrl)
            .size(1000, 500)
            .memoryCacheKey(imageUrl)
            .diskCacheKey(imageUrl)
            .crossfade(true)
            .build()
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .aspectRatio(2f)
            .graphicsLayer {
                val s = lerp(0.88f, 1f, enter.value) * pressScale
                scaleX = s
                scaleY = s
                alpha = enter.value.coerceIn(0f, 1f)
            }
            .shadow(
                elevation = 14.dp,
                shape = BannerShape,
                ambientColor = magenta,
                spotColor = lilac
            )
            .clip(BannerShape)
            // Border gradient yang berputar
            .drawBehind {
                val d = max(size.width, size.height) * 1.6f
                rotate(degrees = borderAngle, pivot = center) {
                    drawRect(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                magenta,
                                Color.White.copy(alpha = 0.9f),
                                lilac,
                                Color.Transparent,
                                magenta
                            ),
                            center = center
                        ),
                        topLeft = Offset(center.x - d / 2, center.y - d / 2),
                        size = Size(d, d)
                    )
                }
            }
            .padding(2.dp)
            .clip(BannerInnerShape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
    ) {
        // Gambar + Ken Burns
        AsyncImage(
            model = imageRequest,
            contentDescription = "Banner promo",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = kenBurns
                    scaleY = kenBurns
                    translationX = (kenBurns - 1.14f) * size.width * 0.25f
                }
        )

        // Vignette bawah
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.55f to Color.Transparent,
                        1f to Color.Black.copy(alpha = 0.35f)
                    )
                )
        )

        // Kilau cahaya diagonal yang menyapu
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    val x = size.width * (-0.3f + shimmer * 1.6f)
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.28f),
                                Color.Transparent
                            ),
                            start = Offset(x - size.width * 0.2f, 0f),
                            end = Offset(x + size.width * 0.2f, size.height)
                        )
                    )
                }
        )

        // Label promo di pojok kiri atas
        if (badgeText != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(listOf(magenta, lilac)))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .graphicsLayer { alpha = pulse }
                        .clip(CircleShape)
                        .background(Color.White)
                )
                Text(
                    text = badgeText,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}