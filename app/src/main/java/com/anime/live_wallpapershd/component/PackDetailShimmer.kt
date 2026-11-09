package com.anime.live_wallpapershd.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.anime.live_wallpapershd.ui.theme.AppColors

/**
 * Shimmer mengikuti tema: dasar memakai TextPrimary transparan (abu di tema terang,
 * keunguan di tema gelap), sorotan memakai AccentPink.
 */
fun Modifier.shimmerEffect(): Modifier = composed {
    val base = AppColors.TextPrimary.copy(alpha = 0.07f)
    val highlight = AppColors.AccentPink.copy(alpha = 0.20f)

    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1300, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerTranslate"
    )
    val brush = Brush.linearGradient(
        colors = listOf(base, highlight, base),
        start = Offset(translateAnim - 300f, 0f),
        end = Offset(translateAnim, 300f)
    )
    background(brush)
}

/** Balok shimmer generik. */
@Composable
private fun ShimmerBar(
    width: Dp? = null,
    height: Dp,
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(8.dp)
) {
    Box(
        modifier = modifier
            .then(if (width != null) Modifier.width(width) else Modifier.fillMaxWidth())
            .height(height)
            .clip(shape)
            .shimmerEffect()
    )
}

/** Kartu shimmer, gaya sama dengan StateCard / EmptyPacksState. */
@Composable
private fun ShimmerCardContainer(
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(AppColors.AccentPink.copy(alpha = 0.14f), AppColors.SurfaceCard)
                )
            )
            .border(1.dp, AppColors.AccentPink.copy(alpha = 0.22f), shape)
            .padding(20.dp),
        horizontalAlignment = horizontalAlignment,
        content = content
    )
}

@Composable
fun ShimmerPackHeader() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .shimmerEffect()
        )
        Spacer(Modifier.width(16.dp))
        Column {
            ShimmerBar(width = 140.dp, height = 22.dp)
            Spacer(Modifier.height(8.dp))
            ShimmerBar(width = 90.dp, height = 14.dp)
        }
    }
}

@Composable
fun ShimmerStatsRow() {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        repeat(3) {
            ShimmerBar(
                width = 80.dp,
                height = 34.dp,
                shape = RoundedCornerShape(50)
            )
        }
    }
}

@Composable
fun ShimmerStickerThumbnail(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(16.dp))
            .background(AppColors.SurfaceCardAlt)
            .border(1.dp, AppColors.divider, RoundedCornerShape(16.dp))
            .shimmerEffect()
    )
}

@Composable
fun ShimmerUsersRateCard() {
    ShimmerCardContainer {
        ShimmerBar(width = 100.dp, height = 17.dp)
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            ShimmerBar(width = 60.dp, height = 44.dp, shape = RoundedCornerShape(12.dp))
            Spacer(Modifier.width(14.dp))
            Column {
                ShimmerBar(width = 100.dp, height = 18.dp)
                Spacer(Modifier.height(6.dp))
                ShimmerBar(width = 70.dp, height = 12.dp)
            }
        }
        Spacer(Modifier.height(18.dp))
        repeat(5) {
            ShimmerBar(height = 14.dp, shape = RoundedCornerShape(50))
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
fun ShimmerAuthorRow() {
    val shape = RoundedCornerShape(20.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(AppColors.SurfaceCardAlt)
            .border(1.dp, AppColors.divider, shape)
            .padding(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .shimmerEffect()
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            ShimmerBar(width = 120.dp, height = 16.dp)
            Spacer(Modifier.height(6.dp))
            ShimmerBar(width = 80.dp, height = 12.dp)
        }
        Spacer(Modifier.width(12.dp))
        ShimmerBar(width = 64.dp, height = 26.dp, shape = RoundedCornerShape(50))
        Spacer(Modifier.width(12.dp))
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .shimmerEffect()
        )
    }
}

@Composable
fun ShimmerRateThisPackCard() {
    ShimmerCardContainer(horizontalAlignment = Alignment.CenterHorizontally) {
        ShimmerBar(width = 130.dp, height = 17.dp)
        Spacer(Modifier.height(8.dp))
        ShimmerBar(width = 100.dp, height = 12.dp)
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(5) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .shimmerEffect()
                )
            }
        }
    }
}