package com.animestickerappforwhatsapp.anime_sticker.screens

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
fun DialogPrivacySubscribe(onDismiss: () -> Unit) {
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
                    "Subscription Privacy Policy",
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
                    title = "1. What This Policy Covers",
                    body = "This policy explains what information is collected when you subscribe to or purchase premium access in Anime Sticker, and how that information is used. It applies specifically to billing-related data and works alongside our general Privacy Policy."
                )

                TermSection(
                    title = "2. Information Collected During Purchase",
                    body = "When you subscribe or make a one-time purchase, Google Play Billing handles the transaction and shares limited purchase data with us, such as: the product/plan purchased, purchase and expiry timestamps, subscription status (active, cancelled, expired), and an anonymized purchase token used to verify your entitlement. We do not receive or store your card number, bank details, or full billing address."
                )

                TermSection(
                    title = "3. How We Use This Information",
                    body = "Purchase data is used only to: unlock premium features on your account, verify and restore your active subscription across devices, detect fraudulent or duplicate purchases, and provide support if you contact us about a billing issue. We do not use billing data for advertising or sell it to third parties."
                )

                TermSection(
                    title = "4. Third Parties Involved",
                    body = "Google Play Billing acts as the payment processor for all purchases and is governed by Google's own Privacy Policy. Some anonymized purchase and subscription-status data may also be shared with our analytics or crash-reporting tools solely to monitor app stability and subscription-related errors — never for marketing purposes."
                )

                TermSection(
                    title = "5. Data Retention",
                    body = "We retain purchase records for as long as your account is active and for a reasonable period afterward, as required for accounting, fraud prevention, and legal compliance. You can request deletion of your account data at any time, subject to any records we are legally required to keep."
                )

                TermSection(
                    title = "6. Your Rights",
                    body = "Depending on your region, you may have the right to access, correct, or request deletion of your personal data, and to object to certain uses of it. To exercise these rights, contact us through the Help menu in the app."
                )

                TermSection(
                    title = "7. Changes to This Policy",
                    body = "We may update this policy from time to time to reflect changes in our services or applicable regulations. Material changes will be communicated within the app before they take effect."
                )

                TermSection(
                    title = "8. Contact",
                    body = "If you have questions about how your subscription or billing data is handled, please reach out through the Help menu in the app."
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