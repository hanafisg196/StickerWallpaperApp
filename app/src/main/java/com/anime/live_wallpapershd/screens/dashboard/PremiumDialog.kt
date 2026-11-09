package com.anime.live_wallpapershd.screens.dashboard

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.anime.live_wallpapershd.screens.DialogPrivacySubscribe
import com.anime.live_wallpapershd.ui.theme.AppColors
import com.anime.live_wallpapershd.ui.theme.LocalAppPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

/* -------------------------------------------------------------------------- */
/*  Warna: semua diambil dari AppColors (otomatis ikut dark / light)           */
/* -------------------------------------------------------------------------- */

@Immutable
private data class PremiumColors(
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val card: Color,
    val cardAlt: Color,
    val pink: Color,
    val pinkSoft: Color,
    val magenta: Color,
    val lilac: Color,
    val purple: Color,
    val teal: Color,
    val link: Color,
    val gold: Color,
    val orange: Color,
    val textMain: Color,
    val textSub: Color,
    val outline: Color,      // outline tebal ala panel komik
    val hardShadow: Color,   // bayangan keras ala komik
    val isDark: Boolean
)

@Composable
private fun rememberPremiumColors(): PremiumColors {
    val dark = LocalAppPalette.current.isDark
    val base = AppColors.bgBase
    return PremiumColors(
        bgTop = base,
        bgMid = if (dark) AppColors.bgSurface else AppColors.bgSurfaceRaised,
        bgBottom = AppColors.AccentColor
            .copy(alpha = if (dark) 0.38f else 0.22f)
            .compositeOver(base),
        card = AppColors.SurfaceCard,
        cardAlt = AppColors.SurfaceCardAlt,
        pink = AppColors.AccentPink,
        pinkSoft = AppColors.PinkAccentBright,
        magenta = AppColors.accentMagenta,
        lilac = AppColors.accentLilac,
        purple = AppColors.PurpleAccent,
        teal = AppColors.AccentTeal,
        link = if (dark) AppColors.AccentTeal else AppColors.AccentBlue,
        gold = AppColors.accentGold,
        orange = AppColors.AccentOrange,
        textMain = AppColors.TextPrimary,
        textSub = AppColors.TextSecondary,
        outline = if (dark) Color.White.copy(alpha = 0.9f) else AppColors.TextPrimary,
        hardShadow = if (dark) AppColors.PurpleAccent.copy(alpha = 0.85f) else AppColors.accentLilac,
        isDark = dark
    )
}

enum class PlanType {
    KOHAI, SENPAI, SENSEI, SHOGUN, DENSETSU
}

private val fallbackPrices = mapOf(
    PlanType.KOHAI to "Rp 15.000",
    PlanType.SENPAI to "Rp 25.000",
    PlanType.SENSEI to "Rp 65.000",
    PlanType.SHOGUN to "Rp 139.000",
    PlanType.DENSETSU to "Rp 249.000",
)

private data class PlanUi(
    val type: PlanType,
    val icon: String,
    val title: String,
    val subtitle: String,
    val badge: String?
)

private val plans = listOf(
    PlanUi(PlanType.KOHAI, "🌱", "Kohai", "1 month no ads", null),
    PlanUi(PlanType.SENPAI, "🌸", "Senpai", "3 months no ads", null),
    PlanUi(PlanType.SENSEI, "✨", "Sensei", "6 months no ads", "NAKAMA PICK"),
    PlanUi(PlanType.SHOGUN, "👑", "Shogun", "12 months no ads", "BEST POWER-UP"),
    PlanUi(PlanType.DENSETSU, "🐉", "Densetsu", "Pay once, no ads forever", "LEGENDARY"),
)

/* -------------------------------------------------------------------------- */
/*  Dialog                                                                    */
/* -------------------------------------------------------------------------- */

@Composable
fun PremiumDialog(
    show: Boolean,
    onDismiss: () -> Unit,
    onBuy: (PlanType) -> Unit = {},
    onContact: () -> Unit = {},
    prices: Map<PlanType, String?> = emptyMap(),
    isLoading: Boolean = false,
    onRestore: () -> Unit = {}
) {
    if (!show) return

    val c = rememberPremiumColors()
    var selectedPlan by remember { mutableStateOf(PlanType.SHOGUN) }

    fun priceFor(plan: PlanType): String =
        prices[plan] ?: fallbackPrices.getValue(plan)

    var showDialogTerm by remember { mutableStateOf(false) }
    if (showDialogTerm) {
        DialogTermSubscribe { showDialogTerm = false }
    }
    var showDialogPrivacy by remember { mutableStateOf(false) }
    if (showDialogPrivacy) {
        DialogPrivacySubscribe { showDialogPrivacy = false }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(c.bgTop, c.bgMid, c.bgBottom)))
        ) {
            MangaBackdrop(c, Modifier.fillMaxSize())
            SakuraRain(c, Modifier.fillMaxSize())

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.systemBars)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(24.dp))

                CrestHero(c)

                Spacer(Modifier.height(4.dp))

                // Chip judul bergaya opening anime
                Box(
                    modifier = Modifier
                        .graphicsLayer { rotationZ = -2f }
                        .clip(RoundedCornerShape(50))
                        .background(c.card.copy(alpha = 0.75f))
                        .border(1.5.dp, c.pink, RoundedCornerShape(50))
                        .padding(horizontal = 14.dp, vertical = 5.dp)
                ) {
                    Text(
                        "✦  プレミアム  ✦",
                        color = c.pink,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.sp
                    )
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    "Unlock the full\nvisual experience",
                    style = TextStyle(
                        brush = Brush.horizontalGradient(
                            if (c.isDark) listOf(c.pinkSoft, c.teal)
                            else listOf(c.magenta, c.lilac)
                        ),
                        fontSize = 28.sp,
                        lineHeight = 34.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Unlock every premium sticker pack\nand wallpaper — with no ads. ♡",
                    color = c.textSub,
                    fontSize = 14.sp,
                    lineHeight = 19.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FeatureChip("🚫", "No Ads", c, Modifier.weight(1f))
                    FeatureChip("🎴", "All Packs", c, Modifier.weight(1f))
                    FeatureChip("🖼️", "HD Quality", c, Modifier.weight(1f))
                }

                Spacer(Modifier.height(22.dp))

                plans.forEachIndexed { index, plan ->
                    if (index > 0) Spacer(Modifier.height(10.dp))
                    PriceOption(
                        c = c,
                        icon = plan.icon,
                        title = plan.title,
                        subtitle = plan.subtitle,
                        price = priceFor(plan.type),
                        badge = plan.badge,
                        selected = selectedPlan == plan.type,
                        onClick = { selectedPlan = plan.type }
                    )
                }

                Spacer(Modifier.height(24.dp))

                UnlockButton(c = c, isLoading = isLoading) { onBuy(selectedPlan) }

                Spacer(Modifier.height(18.dp))

                Text(
                    "Restore Purchases",
                    color = c.textSub,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = TextDecoration.Underline,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.clickable { onRestore() }
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "This subscription keeps renewing until you cancel it. Make sure to cancel 24 hours before your current period ends, or your Google Play account will be billed again.",
                    color = c.textSub.copy(alpha = 0.75f),
                    fontSize = 10.5.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 14.sp
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Privacy Policy",
                        color = c.link,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier.clickable { showDialogPrivacy = true }
                    )
                    Text("  •  ", color = c.textSub, fontSize = 12.sp)
                    Text(
                        "Terms of Service",
                        color = c.link,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier.clickable { showDialogTerm = true }
                    )
                }

                Spacer(Modifier.height(28.dp))
            }

            // Tombol tutup
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .windowInsetsPadding(WindowInsets.systemBars)
                    .padding(16.dp)
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(c.card.copy(alpha = 0.8f))
                    .border(1.5.dp, c.outline.copy(alpha = 0.5f), CircleShape)
                    .clickable { onDismiss() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "Close",
                    tint = c.textMain,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

/* -------------------------------------------------------------------------- */
/*  Latar manga: speed-line fokus + halftone di pojok                          */
/* -------------------------------------------------------------------------- */

@Composable
private fun MangaBackdrop(c: PremiumColors, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Focus lines (efek "dramatis" khas manga) memancar dari belakang hero
        val origin = Offset(w / 2f, h * 0.2f)
        val far = hypot(w, h)
        val rays = 44
        val lineColor = c.pink.copy(alpha = if (c.isDark) 0.16f else 0.14f)
        val brush = Brush.radialGradient(
            colors = listOf(Color.Transparent, lineColor),
            center = origin,
            radius = far * 0.8f
        )
        repeat(rays) { i ->
            val a = i * (2f * PI.toFloat() / rays)
            val hw = if (i % 2 == 0) 0.032f else 0.014f
            val inner = 130.dp.toPx()
            val path = Path().apply {
                moveTo(origin.x + cos(a) * inner, origin.y + sin(a) * inner)
                lineTo(origin.x + cos(a - hw) * far, origin.y + sin(a - hw) * far)
                lineTo(origin.x + cos(a + hw) * far, origin.y + sin(a + hw) * far)
                close()
            }
            drawPath(path, brush)
        }

        // Halftone dots (screentone) di dua pojok
        val dotColor = c.lilac.copy(alpha = if (c.isDark) 0.28f else 0.22f)
        drawHalftone(Offset(w, 0f), -1f, 1f, dotColor)
        drawHalftone(Offset(0f, h), 1f, -1f, dotColor)
    }
}

private fun DrawScope.drawHalftone(origin: Offset, dirX: Float, dirY: Float, color: Color) {
    val n = 10
    val gap = 12.dp.toPx()
    val maxR = 3.2.dp.toPx()
    for (row in 0 until n) {
        for (col in 0 until n) {
            val dist = (row + col) / (2f * n)
            val r = maxR * (1f - dist)
            if (r > 0.4f) {
                drawCircle(
                    color = color,
                    radius = r,
                    center = Offset(origin.x + col * gap * dirX, origin.y + row * gap * dirY)
                )
            }
        }
    }
}

/* -------------------------------------------------------------------------- */
/*  Hero: starburst + cincin putus-putus + sparkle + mahkota + stiker          */
/* -------------------------------------------------------------------------- */

@Composable
private fun CrestHero(c: PremiumColors) {
    val t = rememberInfiniteTransition(label = "hero")
    val spin by t.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(28000, easing = LinearEasing)),
        label = "spin"
    )
    val twinkle by t.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse
        ),
        label = "twinkle"
    )
    val bob by t.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse
        ),
        label = "bob"
    )

    Box(modifier = Modifier.size(250.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val ctr = center
            val r = size.minDimension / 2f

            // Sinar speed-line berputar (selang-seling pink & lilac)
            rotate(spin, ctr) {
                val rays = 16
                repeat(rays) { i ->
                    rotate(i * (360f / rays), ctr) {
                        val half = (if (i % 2 == 0) 16.dp else 9.dp).toPx()
                        val rayColor = if (i % 2 == 0) c.pink else c.lilac
                        val ray = Path().apply {
                            moveTo(ctr.x, ctr.y)
                            lineTo(ctr.x - half, ctr.y - r)
                            lineTo(ctr.x + half, ctr.y - r)
                            close()
                        }
                        drawPath(
                            ray,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    rayColor.copy(alpha = if (c.isDark) 0.34f else 0.30f)
                                ),
                                startY = ctr.y - r,
                                endY = ctr.y
                            )
                        )
                    }
                }
            }

            // Cincin sihir putus-putus
            drawCircle(
                color = c.teal.copy(alpha = 0.55f),
                radius = r * 0.62f,
                style = Stroke(
                    width = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(
                        floatArrayOf(10.dp.toPx(), 10.dp.toPx()), -spin
                    )
                )
            )
            drawCircle(
                color = c.pink.copy(alpha = 0.35f),
                radius = r * 0.74f,
                style = Stroke(width = 1.dp.toPx())
            )

            // Sparkle berkelip
            val sparkleColors = listOf(Color.White, c.gold, c.teal, c.gold, Color.White)
            val sparkles = listOf(
                Triple(-96f, -70f, 10f),
                Triple(100f, -50f, 7f),
                Triple(88f, 76f, 12f),
                Triple(-88f, 66f, 6f),
                Triple(8f, -108f, 6f)
            )
            sparkles.forEachIndexed { i, (dx, dy, rad) ->
                val a = if (i % 2 == 0) twinkle else (1.25f - twinkle).coerceIn(0.2f, 1f)
                drawSparkle(
                    center = Offset(ctr.x + dx.dp.toPx(), ctr.y + dy.dp.toPx()),
                    radius = rad.dp.toPx(),
                    color = sparkleColors[i].copy(alpha = a)
                )
            }
        }

        // Lambang mahkota
        Box(
            modifier = Modifier
                .graphicsLayer { translationY = bob.dp.toPx() }
                .size(112.dp)
                .shadow(
                    elevation = 24.dp,
                    shape = CircleShape,
                    ambientColor = c.pink,
                    spotColor = c.pink
                )
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(c.gold, c.orange)))
                .padding(5.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(c.pink, c.lilac)))
                .border(3.dp, Color.White.copy(alpha = 0.95f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.WorkspacePremium,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(54.dp)
            )
        }

        // Stiker "speech bubble" ala komik
        StickerTag(
            text = "No Ads! ♡",
            c = c,
            tilt = -9f,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = 20.dp)
                .graphicsLayer { translationY = -bob.dp.toPx() * 0.6f }
        )
        StickerTag(
            text = "HD ✦",
            c = c,
            tilt = 8f,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 22.dp)
                .graphicsLayer { translationY = bob.dp.toPx() * 0.6f }
        )
    }
}

@Composable
private fun StickerTag(text: String, c: PremiumColors, tilt: Float, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .graphicsLayer { rotationZ = tilt }
            .padding(end = 3.dp, bottom = 3.dp)
            .drawBehind {
                drawRoundRect(
                    color = c.hardShadow,
                    topLeft = Offset(3.dp.toPx(), 3.dp.toPx()),
                    size = size,
                    cornerRadius = CornerRadius(14.dp.toPx())
                )
            }
            .clip(shape)
            .background(c.card)
            .border(2.dp, c.outline, shape)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text,
            color = c.pink,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

private fun DrawScope.drawSparkle(center: Offset, radius: Float, color: Color) {
    val k = radius * 0.22f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        quadraticBezierTo(center.x + k, center.y - k, center.x + radius, center.y)
        quadraticBezierTo(center.x + k, center.y + k, center.x, center.y + radius)
        quadraticBezierTo(center.x - k, center.y + k, center.x - radius, center.y)
        quadraticBezierTo(center.x - k, center.y - k, center.x, center.y - radius)
        close()
    }
    drawPath(path, color)
}

/* -------------------------------------------------------------------------- */
/*  Kelopak sakura (bentuk kelopak asli dengan lekukan) berjatuhan             */
/* -------------------------------------------------------------------------- */

private data class Petal(
    val x: Float,
    val phase: Float,
    val speed: Int,
    val size: Float,
    val sway: Float,
    val dir: Float,
    val alpha: Float
)

@Composable
private fun SakuraRain(c: PremiumColors, modifier: Modifier = Modifier) {
    val t = rememberInfiniteTransition(label = "sakura")
    val progress by t.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(16000, easing = LinearEasing)),
        label = "progress"
    )
    val petals = remember {
        val rnd = Random(11)
        List(18) {
            Petal(
                x = rnd.nextFloat(),
                phase = rnd.nextFloat(),
                speed = if (rnd.nextBoolean()) 1 else 2,
                size = 9f + rnd.nextFloat() * 9f,
                sway = 10f + rnd.nextFloat() * 22f,
                dir = if (rnd.nextBoolean()) 1f else -1f,
                alpha = 0.35f + rnd.nextFloat() * 0.4f
            )
        }
    }

    Canvas(modifier = modifier) {
        petals.forEach { p ->
            val cycle = (p.phase + progress * p.speed) % 1f
            val s = p.size.dp.toPx()
            val y = cycle * (size.height + 2 * s) - s
            val x = p.x * size.width +
                    sin((p.phase + progress * p.speed) * 4f * PI.toFloat()) * p.sway.dp.toPx()
            val rot = p.phase * 360f + progress * 360f * p.speed * p.dir
            val color = (if (c.isDark) c.pinkSoft else c.pink).copy(alpha = p.alpha)

            translate(x, y) {
                rotate(rot, Offset.Zero) {
                    drawPetal(s, color)
                }
            }
        }
    }
}

private fun DrawScope.drawPetal(s: Float, color: Color) {
    val path = Path().apply {
        moveTo(0f, s * 0.5f)
        cubicTo(-s * 0.9f, s * 0.1f, -s * 0.6f, -s * 0.7f, -s * 0.12f, -s * 0.55f)
        lineTo(0f, -s * 0.35f) // lekukan khas kelopak sakura
        lineTo(s * 0.12f, -s * 0.55f)
        cubicTo(s * 0.6f, -s * 0.7f, s * 0.9f, s * 0.1f, 0f, s * 0.5f)
        close()
    }
    drawPath(path, color)
}

/* -------------------------------------------------------------------------- */
/*  Chip keunggulan kecil                                                     */
/* -------------------------------------------------------------------------- */

@Composable
private fun FeatureChip(emoji: String, label: String, c: PremiumColors, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(c.card.copy(alpha = 0.8f))
            .border(1.5.dp, c.outline.copy(alpha = 0.25f), shape)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(emoji, fontSize = 18.sp)
        Spacer(Modifier.height(2.dp))
        Text(
            label,
            color = c.textMain,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

/* -------------------------------------------------------------------------- */
/*  Kartu paket bergaya panel komik (outline tebal + bayangan keras)           */
/* -------------------------------------------------------------------------- */

@Composable
private fun PriceOption(
    c: PremiumColors,
    icon: String,
    title: String,
    subtitle: String,
    price: String,
    badge: String?,
    selected: Boolean,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1f else 0.97f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "priceScale"
    )
    val shape = RoundedCornerShape(18.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .padding(end = 4.dp, bottom = 4.dp)
            .drawBehind {
                if (selected) {
                    drawRoundRect(
                        color = c.hardShadow,
                        topLeft = Offset(4.dp.toPx(), 4.dp.toPx()),
                        size = size,
                        cornerRadius = CornerRadius(18.dp.toPx())
                    )
                }
            }
            .clip(shape)
            .background(if (selected) c.card else c.cardAlt.copy(alpha = 0.7f))
            .border(
                width = if (selected) 2.5.dp else 1.5.dp,
                brush = if (selected) {
                    Brush.horizontalGradient(listOf(c.pink, c.lilac))
                } else {
                    SolidColor(c.outline.copy(alpha = 0.18f))
                },
                shape = shape
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Bubble emoji
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(
                        if (selected) Brush.linearGradient(listOf(c.pink, c.lilac))
                        else SolidColor(c.lilac.copy(alpha = 0.15f))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(icon, fontSize = 20.sp)
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        title,
                        color = c.textMain,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )
                    if (badge != null) {
                        Spacer(Modifier.width(8.dp))
                        // Stiker ribbon miring
                        Box(
                            modifier = Modifier
                                .graphicsLayer { rotationZ = -4f }
                                .clip(RoundedCornerShape(6.dp))
                                .background(Brush.horizontalGradient(listOf(c.pink, c.orange)))
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                badge,
                                color = Color.White,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }
                Text(subtitle, color = c.textSub, fontSize = 12.sp)
            }

            Spacer(Modifier.width(8.dp))

            Text(
                price,
                color = if (selected) c.pink else c.textMain,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp
            )

            Spacer(Modifier.width(10.dp))

            // Indikator pilihan
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(
                        if (selected) Brush.linearGradient(listOf(c.pink, c.lilac))
                        else SolidColor(Color.Transparent)
                    )
                    .border(
                        width = 1.5.dp,
                        color = if (selected) Color.Transparent else c.textSub.copy(alpha = 0.5f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Icon(
                        Icons.Filled.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

/* -------------------------------------------------------------------------- */
/*  CTA: berdenyut + kilau yang menyapu (efek "kira-kira")                     */
/* -------------------------------------------------------------------------- */

@Composable
private fun UnlockButton(c: PremiumColors, isLoading: Boolean, onClick: () -> Unit) {
    val pill = RoundedCornerShape(50)

    val t = rememberInfiniteTransition(label = "cta")
    val pulse by t.animateFloat(
        initialValue = 1f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val shine by t.animateFloat(
        initialValue = -0.4f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            tween(2200, delayMillis = 700, easing = LinearEasing)
        ),
        label = "shine"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                val s = if (isLoading) 1f else pulse
                scaleX = s
                scaleY = s
            }
            .padding(end = 4.dp, bottom = 4.dp)
            .drawBehind {
                drawRoundRect(
                    color = c.hardShadow,
                    topLeft = Offset(4.dp.toPx(), 4.dp.toPx()),
                    size = size,
                    cornerRadius = CornerRadius(size.height / 2f)
                )
            }
            .clip(pill)
            .background(
                if (isLoading) Brush.horizontalGradient(listOf(Color.Gray, Color.DarkGray))
                else Brush.horizontalGradient(listOf(c.magenta, c.lilac))
            )
            .drawWithContent {
                drawContent()
                if (!isLoading) {
                    val h = size.height
                    val band = h * 1.1f
                    val skew = h * 0.5f
                    val x = shine * size.width
                    val path = Path().apply {
                        moveTo(x + skew, 0f)
                        lineTo(x + skew + band, 0f)
                        lineTo(x + band, h)
                        lineTo(x, h)
                        close()
                    }
                    drawPath(path, Color.White.copy(alpha = 0.32f))
                }
            }
            .border(2.dp, Color.White.copy(alpha = 0.9f), pill)
            .clickable(enabled = !isLoading, onClick = onClick)
            .padding(vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "Connecting...",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            } else {
                Text(
                    "✦  Unlock Premium  ✦",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}