package com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.sticker

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.animestickerappforwhatsapp.anime_sticker.ui.theme.AppColors

// ---------- Palette ----------
private val BgTop = Color(0xFF1B1330)
private val BgMid = Color(0xFF120C24)
private val BgBottom = Color(0xFF0A0714)
private val Gold = Color(0xFFFFC94A)
private val GoldDeep = Color(0xFFFF9D2E)
private val CardGlass = Color(0xFF2A2244)
private val CardBorder = Color(0xFF463A6E)
private val TextMuted = Color(0xFFAFA6C9)

@Composable
fun PremiumScreen(
    onClose: () -> Unit = {},
    onBuy: (PlanType) -> Unit = {},
    onContact: () -> Unit = {}
) {
    var selectedPlan by remember { mutableStateOf(PlanType.ONE_TIME) }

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
                .padding(horizontal = 24.dp)
        ) {

            Spacer(Modifier.height(12.dp))

            // Close button
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
                }
            }

            Spacer(Modifier.height(8.dp))

            // Title
            Text(
                text = "Unlock Pro Wallpapers",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                textAlign = TextAlign.Start
            )
            Text(
                text = "100k Anime Wallpapers",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.headlineSmall.copy(
                    brush = Brush.horizontalGradient(listOf(Gold, GoldDeep))
                )
            )

            Spacer(Modifier.height(28.dp))

            // Crown with glow
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                // Glow
                Box(
                    modifier = Modifier
                        .size(220.dp)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Gold.copy(alpha = 0.35f), Color.Transparent)
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .shadow(24.dp, CircleShape, ambientColor = Gold, spotColor = Gold)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Gold, GoldDeep))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.WorkspacePremium,
                        contentDescription = null,
                        tint = Color(0xFF3B2400),
                        modifier = Modifier.size(56.dp)
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

            // Pricing cards
            PriceOption(
                title = "One Time Payment",
                subtitle = "Lifetime Access • No Ads",
                price = "Rp 119.000",
                badge = "SAVE 79%",
                selected = selectedPlan == PlanType.ONE_TIME,
                onClick = { selectedPlan = PlanType.ONE_TIME }
            )

            Spacer(Modifier.height(12.dp))

            PriceOption(
                title = "Monthly",
                subtitle = "Remove Ads • 3 Months",
                price = "Rp 25.000",
                badge = null,
                selected = selectedPlan == PlanType.MONTHLY,
                onClick = { selectedPlan = PlanType.MONTHLY }
            )

            Spacer(Modifier.height(20.dp))

            // Discount pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Brush.horizontalGradient(listOf(Color(0xFFFF5757), Color(0xFFFF9D2E))))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Filled.Bolt, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "LIMITED TIME DISCOUNT",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Text(
                text = "Subscription automatically renews until cancelled",
                color = TextMuted,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "For any payment-related queries, feel free to contact us.",
                color = TextMuted,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = "Tap here to contact",
                color = Gold,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                textDecoration = TextDecoration.Underline,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onContact() }
            )

            Spacer(Modifier.weight(1f))

            // CTA Button
            val price = if (selectedPlan == PlanType.ONE_TIME) "Rp 119.000" else "Rp 25.000"
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
                    .shadow(20.dp, RoundedCornerShape(16.dp), ambientColor = Gold, spotColor = Gold)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.horizontalGradient(listOf(Gold, GoldDeep)))
                    .clickable { onBuy(selectedPlan) }
                    .padding(vertical = 18.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Buy Now for $price",
                    color = Color(0xFF2C1900),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp
                )
            }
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
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(CardGlass.copy(alpha = if (selected) 0.9f else 0.5f))
            .border(
                width = if (selected) 2.dp else 1.dp,
                brush = if (selected)
                    Brush.horizontalGradient(listOf(Gold, GoldDeep))
                else
                    Brush.horizontalGradient(listOf(CardBorder, CardBorder)),
                shape = RoundedCornerShape(18.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 18.dp, vertical = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {

            // Check circle
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(
                        if (selected) Brush.linearGradient(listOf(Gold, GoldDeep))
                        else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                    )
                    .border(
                        width = 1.5.dp,
                        color = if (selected) Color.Transparent else TextMuted,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Icon(
                        Icons.Filled.Check,
                        contentDescription = null,
                        tint = Color(0xFF2C1900),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    if (badge != null) {
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Gold.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(text = badge, color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Text(text = subtitle, color = TextMuted, fontSize = 13.sp)
            }

            Text(
                text = price,
                color = if (selected) Gold else Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
    }
}

enum class PlanType { ONE_TIME, MONTHLY }
