package com.anime.live_wallpapershd.screens.dashboard.wallpaper

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.anime.live_wallpapershd.screens.dashboard.viewmodel.StickerDetailViewModel
import com.anime.live_wallpapershd.ui.theme.AppColors
import com.anime.live_wallpapershd.utils.showErrorToast
import com.anime.live_wallpapershd.utils.showSuccessToast

@Composable
fun DialogReportWallpaper(
    viewmodel: StickerDetailViewModel,
    show: Boolean,
    onDismiss: () -> Unit,
    packName: String,
    packId: String
) {
    if (!show) return

    val isReportLoading by viewmodel.isReportLoading.observeAsState(false)
    val context = LocalContext.current

    var nameText by remember { mutableStateOf("") }
    var emailText by remember { mutableStateOf("") }
    var detailText by remember {
        mutableStateOf(
            """
            Wallpaper ID : $packId
            Wallpaper Name : $packName

            Report Detail:
            """.trimIndent()
        )
    }

    val shape = RoundedCornerShape(28.dp)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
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
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Ikon
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(listOf(AppColors.AccentPink, AppColors.AccentOrange))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ReportProblem,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(30.dp)
                )
            }

            Spacer(Modifier.height(16.dp))

            // Pill eyebrow, sama seperti SearchHero
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(AppColors.SurfaceCardAlt)
                    .border(1.dp, AppColors.divider, RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 5.dp)
            ) {
                Text(
                    text = "REPORT",
                    color = AppColors.TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 2.sp
                )
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = "Report Wallpaper",
                color = AppColors.TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = "Is there a problem with this wallpaper?\nHelp us keep the community safe.",
                color = AppColors.TextSecondary,
                fontSize = 12.5.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(20.dp))

            ReportField(
                value = nameText,
                onValueChange = { nameText = it },
                placeholder = "Name",
                singleLine = true
            )

            Spacer(Modifier.height(12.dp))

            ReportField(
                value = emailText,
                onValueChange = { emailText = it },
                placeholder = "Email address",
                singleLine = true
            )

            Spacer(Modifier.height(12.dp))

            ReportField(
                value = detailText,
                onValueChange = { detailText = it },
                placeholder = "Add report details...",
                singleLine = false,
                minLines = 4,
                shape = RoundedCornerShape(18.dp)
            )

            Spacer(Modifier.height(22.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Cancel
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .clip(RoundedCornerShape(50))
                        .background(AppColors.SurfaceCardAlt)
                        .border(1.dp, AppColors.divider, RoundedCornerShape(50))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onDismiss
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Cancel",
                        color = AppColors.TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Send
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.linearGradient(
                                listOf(AppColors.AccentPink, AppColors.AccentOrange)
                            )
                        )
                        .clickable(
                            enabled = !isReportLoading,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            when {
                                nameText.isBlank() ->
                                    showErrorToast(context, "Name cannot be empty.")

                                emailText.isBlank() ->
                                    showErrorToast(context, "Email cannot be empty.")

                                else -> {
                                    viewmodel.reportSticker(
                                        emailText.trim(),
                                        nameText.trim(),
                                        detailText
                                    )
                                    nameText = ""
                                    emailText = ""
                                    detailText = ""
                                    onDismiss()
                                    showSuccessToast(context, "Report sent")
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (isReportLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = "Send",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    singleLine: Boolean,
    minLines: Int = 1,
    shape: RoundedCornerShape = RoundedCornerShape(16.dp)
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = singleLine,
        minLines = minLines,
        maxLines = if (singleLine) 1 else 8,
        placeholder = {
            Text(
                text = placeholder,
                color = AppColors.TextSecondary.copy(alpha = 0.75f),
                fontSize = 13.sp
            )
        },
        textStyle = TextStyle(
            color = AppColors.TextPrimary,
            fontSize = 14.sp
        ),
        shape = shape,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = AppColors.TextPrimary,
            unfocusedTextColor = AppColors.TextPrimary,
            focusedContainerColor = AppColors.SurfaceCardAlt,
            unfocusedContainerColor = AppColors.SurfaceCardAlt,
            focusedBorderColor = AppColors.AccentPink.copy(alpha = 0.8f),
            unfocusedBorderColor = AppColors.divider,
            cursorColor = AppColors.AccentPink
        )
    )
}