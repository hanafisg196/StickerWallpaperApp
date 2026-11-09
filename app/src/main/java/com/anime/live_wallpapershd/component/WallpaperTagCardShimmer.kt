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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.anime.live_wallpapershd.ui.theme.AppColors

@Composable
fun WallpaperTagCardShimmer() {
    val brush = rememberShimmerBrush()
    val overlay = shimmerOverlayColor()

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(brush)
            .border(
                width = 1.dp,
                color = AppColors.divider,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .width(48.dp)
                .height(14.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(overlay)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TagShimmer() {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val alpha by transition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shimmerAlpha"
    )
    val base = AppColors.divider

    FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        repeat(10) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(base.copy(alpha = alpha))
                    .height(36.dp)
                    .width(80.dp)
            )
        }
    }
}