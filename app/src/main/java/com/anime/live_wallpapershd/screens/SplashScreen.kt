package com.anime.live_wallpapershd.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anime.live_wallpapershd.R
import com.anime.live_wallpapershd.ui.theme.AppColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import kotlin.random.Random

private data class Star(val x: Float, val y: Float, val size: Float, val phase: Float)

@Composable
fun SplashScreen(
    onFinished: () -> Unit,
) {
    val currentOnFinished by rememberUpdatedState(onFinished)

    // ---------- warna dari tema ----------
    val bgBase = AppColors.bgBase
    val bgRaised = AppColors.bgSurfaceRaised
    val magenta = AppColors.accentMagenta
    val lilac = AppColors.accentLilac
    val gold = AppColors.accentGold
    val teal = AppColors.AccentTeal
    val textPrimary = AppColors.TextPrimary
    val textSecondary = AppColors.TextSecondary

    // ---------- animasi masuk (staggered) ----------
    val logoScale = remember { Animatable(0.5f) }
    val logoAlpha = remember { Animatable(0f) }
    val titleAlpha = remember { Animatable(0f) }
    val titleOffset = remember { Animatable(24f) }
    val tagAlpha = remember { Animatable(0f) }
    val progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch { logoAlpha.animateTo(1f, tween(500)) }
        launch {
            logoScale.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
            )
        }
        launch {
            delay(350)
            launch { titleAlpha.animateTo(1f, tween(600)) }
            titleOffset.animateTo(0f, tween(600, easing = FastOutSlowInEasing))
        }
        launch {
            delay(750)
            tagAlpha.animateTo(1f, tween(700))
        }
        progress.animateTo(1f, tween(1900, easing = FastOutSlowInEasing))
        delay(150)
        currentOnFinished()
    }

    // ---------- animasi loop ----------
    val infinite = rememberInfiniteTransition(label = "splash")
    val ringAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(4000, easing = LinearEasing)),
        label = "ring"
    )
    val glowPulse by infinite.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glow"
    )
    val orbShift by infinite.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(5000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "orb"
    )
    val twinkle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3000, easing = LinearEasing)),
        label = "twinkle"
    )

    val stars = remember {
        val r = Random(7)
        List(40) { Star(r.nextFloat(), r.nextFloat(), r.nextFloat() * 2.2f + 0.8f, r.nextFloat()) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(bgBase, bgRaised, bgBase)))
    ) {
        // ---------- background: orbs + bintang ----------
        Canvas(modifier = Modifier.fillMaxSize()) {
            // orb magenta (kiri atas)
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(magenta.copy(alpha = 0.30f), magenta.copy(alpha = 0f)),
                    center = Offset(size.width * 0.15f + orbShift * 40f, size.height * 0.18f),
                    radius = size.width * 0.75f
                ),
                radius = size.width * 0.75f,
                center = Offset(size.width * 0.15f + orbShift * 40f, size.height * 0.18f)
            )
            // orb lilac (kanan bawah)
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(lilac.copy(alpha = 0.35f), lilac.copy(alpha = 0f)),
                    center = Offset(size.width * 0.9f - orbShift * 40f, size.height * 0.78f),
                    radius = size.width * 0.9f
                ),
                radius = size.width * 0.9f,
                center = Offset(size.width * 0.9f - orbShift * 40f, size.height * 0.78f)
            )
            // bintang berkedip
            stars.forEach { s ->
                val a = 0.15f + 0.85f * abs(sin(2f * PI.toFloat() * (twinkle + s.phase)))
                drawCircle(
                    color = (if (s.phase > 0.7f) gold else textPrimary).copy(alpha = a * 0.7f),
                    radius = s.size.dp.toPx(),
                    center = Offset(s.x * size.width, s.y * size.height)
                )
            }
        }

        // ---------- konten tengah ----------
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
        ) {
            // logo + ring berputar + glow
            Box(
                modifier = Modifier
                    .size(150.dp)
                    .scale(logoScale.value)
                    .alpha(logoAlpha.value),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // glow berdenyut
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(magenta.copy(alpha = 0.45f), lilac.copy(alpha = 0.15f), lilac.copy(alpha = 0f)),
                            center = center,
                            radius = size.minDimension / 2f * glowPulse
                        ),
                        radius = size.minDimension / 2f * glowPulse
                    )
                    // ring gradient berputar
                    rotate(ringAngle) {
                        drawCircle(
                            brush = Brush.sweepGradient(
                                listOf(magenta, lilac, teal, gold, magenta),
                                center = center
                            ),
                            radius = size.minDimension / 2f - 10.dp.toPx(),
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .clip(CircleShape)
                        .background(AppColors.SurfaceCard),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logo),
                        contentDescription = "app icon",
                        modifier = Modifier.size(64.dp)
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

            // judul gradient
            Text(
                text = stringResource(id = R.string.app_name).uppercase(),
                style = MaterialTheme.typography.headlineLarge.copy(
                    brush = Brush.horizontalGradient(listOf(magenta, lilac)),
                    fontWeight = FontWeight.Black,
                    letterSpacing = 4.sp,
                    textAlign = TextAlign.Center
                ),
                modifier = Modifier
                    .alpha(titleAlpha.value)
                    .padding(top = titleOffset.value.dp)
            )

            Spacer(Modifier.height(10.dp))

            // motto
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.alpha(tagAlpha.value)
            ) {
                Box(
                    modifier = Modifier
                        .width(48.dp)
                        .height(2.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Brush.horizontalGradient(listOf(magenta, gold)))
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "MADE FOR ANIME FANS",
                    color = textSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 3.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        // ---------- progress bar bawah ----------
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 48.dp)
                .width(140.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(50))
                .background(textPrimary.copy(alpha = 0.10f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.value)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(listOf(magenta, lilac)))
            )
        }
    }
}