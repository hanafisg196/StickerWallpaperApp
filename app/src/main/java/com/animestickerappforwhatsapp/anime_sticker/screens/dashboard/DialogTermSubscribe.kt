package com.animestickerappforwhatsapp.anime_sticker.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.animestickerappforwhatsapp.anime_sticker.ui.theme.AppColors

@Composable
fun DialogTermSubscribe(onDismiss: () -> Unit) {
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
                .background(AppColors.SurfaceCard)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
            ) {
                Spacer(Modifier.height(50.dp))

                Text(
                    "Subscription Terms",
                    color = AppColors.TextPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Last updated: August 11, 2026",
                    color = AppColors.TextSecondary,
                    fontSize = 12.sp
                )

                Spacer(Modifier.height(24.dp))

                TermSection(
                    title = "1. Payments Are Processed by Google Play",
                    body = "All purchases, including recurring subscription plans (Starter, Plus, Pro, Ultimate) and one-time payments (One Time Payment), are processed entirely through Google Play Billing. We do not store or process your payment card details directly."
                )

                TermSection(
                    title = "2. Price and Duration",
                    body = "The price and duration of each plan are clearly shown before you complete a purchase, displayed in the local currency linked to your Google Play account. Prices may change from time to time; if a price change affects an active subscription, you will be notified in advance through Google Play before the new price takes effect."
                )

                TermSection(
                    title = "3. Automatic Renewal",
                    body = "The Starter, Plus, Pro, and Ultimate plans are auto-renewing subscriptions. Your subscription will automatically renew at the end of each billing period unless cancelled at least 24 hours before the period ends. Renewal charges are billed to the payment method on file with your Google Play account. The One Time Payment plan does not auto-renew, as it is a single, one-time purchase."
                )

                TermSection(
                    title = "4. How to Cancel Your Subscription",
                    body = "You can cancel your subscription at any time through:\nGoogle Play Store → profile icon → Payments & subscriptions → Subscriptions → select Anime Sticker → Cancel subscription.\nDeleting the app does not automatically cancel your subscription. Cancellation takes effect after the current paid period ends; you can continue using premium features until that period is over."
                )

                TermSection(
                    title = "5. Refund Policy",
                    body = "Refunds are subject to Google Play's applicable refund policy. We do not provide refunds for the unused portion of a subscription period, except where required by law in your jurisdiction. To request a refund, please contact Google Play support or use the help option on your Google Play purchase history page."
                )

                TermSection(
                    title = "6. Free Trial (if offered)",
                    body = "If we offer a free trial period, your subscription will automatically convert to a paid subscription once the trial ends, unless you cancel before the trial period is over."
                )

                TermSection(
                    title = "7. Changes to These Terms",
                    body = "We may update these terms from time to time to reflect changes in Google Play policy or our services. Significant changes will be communicated within the app before they take effect."
                )

                TermSection(
                    title = "8. Contact",
                    body = "If you have any questions about billing or your subscription, please reach out through the Help menu in the app, or contact Google Play payment support for transaction-related issues."
                )

                Spacer(Modifier.height(40.dp))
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
                    .clip(CircleShape)
                    .clickable { onDismiss() }
            )
        }
    }
}

@Composable
private fun TermSection(title: String, body: String) {
    Column {
        Text(
            title,
            color = AppColors.TextPrimary,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.5.sp
        )
        Spacer(Modifier.height(6.dp))
        Text(
            body,
            color = AppColors.TextSecondary,
            fontSize = 13.sp,
            lineHeight = 19.sp
        )
        Spacer(Modifier.height(20.dp))
    }
}