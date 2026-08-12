package com.animestickerappforwhatsapp.anime_sticker.screens.dashboard

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.statusBars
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.animestickerappforwhatsapp.anime_sticker.screens.DialogPrivacySubscribe
import com.animestickerappforwhatsapp.anime_sticker.ui.theme.AppColors

private val Gold = Color(0xFFFFC94A)
private val GoldDeep = Color(0xFFFF9D2E)

enum class PlanType {
    STARTER, PLUS, PRO, ULTIMATE, ONE_TIME
}

private val fallbackPrices = mapOf(
    PlanType.STARTER to "Rp 15.000",
    PlanType.PLUS to "Rp 25.000",
    PlanType.PRO to "Rp 65.000",
    PlanType.ULTIMATE to "Rp 139.000",
    PlanType.ONE_TIME to "Rp 249.000",
)

@Composable
fun PremiumDialog(
    show: Boolean,
    onDismiss: () -> Unit,
    onBuy: (PlanType) -> Unit = {},
    onContact: () -> Unit = {},
    prices: Map<PlanType, String?> = emptyMap(),
    isLoading: Boolean = false // <-- FITUR BARU: Menandai proses query harga/billing
) {
    if (!show) return

    var selectedPlan by remember { mutableStateOf(PlanType.ULTIMATE) }

    fun priceFor(plan: PlanType): String =
        prices[plan] ?: fallbackPrices.getValue(plan)

    var showDialogTerm by remember { mutableStateOf(false) }
    if (showDialogTerm) {
        DialogTermSubscribe {
            showDialogTerm = false
        }
    }
    var showDialogPrivacy by remember { mutableStateOf(false) }
    if (showDialogPrivacy) {
        DialogPrivacySubscribe {
            showDialogPrivacy = false
        }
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
                .background(
                    Brush.verticalGradient(
                        listOf(
                            AppColors.SurfaceCard,
                            AppColors.SurfaceCard.copy(alpha = 0.94f)
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Spacer(Modifier.height(40.dp))

                // Glowing crown badge
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(180.dp)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(Gold.copy(alpha = 0.30f), Color.Transparent)
                                )
                            )
                    )
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .shadow(
                                elevation = 28.dp,
                                shape = CircleShape,
                                ambientColor = Gold,
                                spotColor = Gold
                            )
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(Gold, GoldDeep)))
                            .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.WorkspacePremium,
                            contentDescription = null,
                            tint = Color(0xFF3B2400),
                            modifier = Modifier.size(46.dp)
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))

                Text(
                    "Unlock the full\nvisual experience",
                    color = AppColors.TextPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Unlock every premium sticker pack, wallpaper\nand theme — with zero ads.",
                    color = AppColors.TextSecondary,
                    fontSize = 14.sp,
                    lineHeight = 19.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(28.dp))

                PriceOption(
                    title = "Starter",
                    subtitle = "1 month access",
                    price = priceFor(PlanType.STARTER),
                    badge = null,
                    selected = selectedPlan == PlanType.STARTER,
                    onClick = { selectedPlan = PlanType.STARTER }
                )

                Spacer(Modifier.height(12.dp))

                PriceOption(
                    title = "Plus",
                    subtitle = "3 months access",
                    price = priceFor(PlanType.PLUS),
                    badge = null,
                    selected = selectedPlan == PlanType.PLUS,
                    onClick = { selectedPlan = PlanType.PLUS }
                )

                Spacer(Modifier.height(12.dp))

                PriceOption(
                    title = "Pro",
                    subtitle = "6 months access",
                    price = priceFor(PlanType.PRO),
                    badge = "POPULAR",
                    selected = selectedPlan == PlanType.PRO,
                    onClick = { selectedPlan = PlanType.PRO }
                )

                Spacer(Modifier.height(12.dp))

                PriceOption(
                    title = "Ultimate",
                    subtitle = "12 months access",
                    price = priceFor(PlanType.ULTIMATE),
                    badge = "BEST VALUE",
                    selected = selectedPlan == PlanType.ULTIMATE,
                    onClick = { selectedPlan = PlanType.ULTIMATE }
                )

                Spacer(Modifier.height(12.dp))

                PriceOption(
                    title = "One Time Payment",
                    subtitle = "Pay once, yours forever",
                    price = priceFor(PlanType.ONE_TIME),
                    badge = "BEST DEAL",
                    selected = selectedPlan == PlanType.ONE_TIME,
                    onClick = { selectedPlan = PlanType.ONE_TIME }
                )

                Spacer(Modifier.height(20.dp))

                Text(
                    "Restore Purchases",
                    color = AppColors.TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = TextDecoration.Underline,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    "This subscription keeps renewing until you cancel it. Make sure to cancel 24 hours before your current period ends, or your Google Play account will be billed again.",
                    color = AppColors.TextSecondary.copy(alpha = 0.6f),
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
                        color = Gold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier.clickable { showDialogPrivacy = true }
                    )
                    Text(
                        "  •  ",
                        color = AppColors.TextSecondary,
                        fontSize = 12.sp
                    )
                    Text(
                        "Terms of Service",
                        color = Gold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier.clickable { showDialogTerm = true }
                    )
                }

                Spacer(Modifier.height(24.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .shadow(
                            elevation = 16.dp,
                            shape = RoundedCornerShape(50),
                            ambientColor = Gold,
                            spotColor = Gold
                        )
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (isLoading) Brush.horizontalGradient(listOf(Color.Gray, Color.DarkGray))
                            else Brush.horizontalGradient(listOf(Gold, GoldDeep))
                        )
                        .clickable(enabled = !isLoading) { onBuy(selectedPlan) }
                        .padding(vertical = 16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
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
                            "Unlock Premium",
                            color = Color(0xFF2C1900),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))
            }

            Icon(
                Icons.Default.Close,
                contentDescription = "Close",
                tint = AppColors.TextSecondary,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(20.dp)
                    .size(22.dp)
                    .clickable { onDismiss() }
            )
        }
    }
}

@Composable
private fun PriceOption(
    title: String,
    subtitle: String,
    price: String,
    badge: String?,
    selected: Boolean,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1f else 0.985f,
        animationSpec = tween(180),
        label = "priceScale"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clip(RoundedCornerShape(16.dp))
            .background(
                AppColors.SurfaceCard.copy(alpha = if (selected) 1f else 0.5f)
            )
            .border(
                width = if (selected) 2.dp else 1.dp,
                brush = if (selected)
                    Brush.horizontalGradient(listOf(Gold, GoldDeep))
                else
                    Brush.horizontalGradient(
                        listOf(
                            AppColors.TextSecondary.copy(alpha = 0.25f),
                            AppColors.TextSecondary.copy(alpha = 0.25f)
                        )
                    ),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {

            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(
                        if (selected) Brush.linearGradient(listOf(Gold, GoldDeep))
                        else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                    )
                    .border(
                        width = 1.5.dp,
                        color = if (selected) Color.Transparent else AppColors.TextSecondary.copy(alpha = 0.5f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Icon(
                        Icons.Filled.Check,
                        contentDescription = null,
                        tint = Color(0xFF2C1900),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        title,
                        color = AppColors.TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    if (badge != null) {
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Gold.copy(alpha = 0.18f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(badge, color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Text(subtitle, color = AppColors.TextSecondary, fontSize = 12.sp)
            }

            Text(
                price,
                color = if (selected) Gold else AppColors.TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }
    }
}

