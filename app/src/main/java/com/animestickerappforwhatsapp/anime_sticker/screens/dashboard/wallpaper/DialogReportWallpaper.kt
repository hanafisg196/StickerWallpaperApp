package com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.wallpaper


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel.StickerDetailViewModel
import com.animestickerappforwhatsapp.anime_sticker.ui.theme.AppColors
import com.animestickerappforwhatsapp.anime_sticker.utils.showErrorToast
import com.animestickerappforwhatsapp.anime_sticker.utils.showSuccessToast


@Composable
fun DialogReportWallpaper(
    viewmodel: StickerDetailViewModel,
    show: Boolean,
    onDismiss: () -> Unit,
    packName : String,
    packId : String

) {
    val isReportLoading by viewmodel.isReportLoading.observeAsState(false)
    val context = LocalContext.current
    if (!show) return
    var nameText by remember { mutableStateOf("") }
    var emailText by remember { mutableStateOf("") }
    var detailText by remember {
        mutableStateOf(
            """
        WallpaperId ID : $packId
        Wallpaper Name : $packName
        
        Report Detail:
        """.trimIndent()
        )
    }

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
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            AppColors.SurfaceCard,
                            AppColors.SurfaceCard.copy(alpha = 0.94f)
                        )
                    )
                )
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Box(
                modifier = Modifier
                    .size(70.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFFFF416C),
                                Color(0xFFFF4B2B)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ReportProblem,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(34.dp)
                )
            }


            Spacer(Modifier.height(18.dp))


            Text(
                text = "Report Wallpaper",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )


            Spacer(Modifier.height(6.dp))


            Text(
                text = "Help us keep the community safe.",
                color = Color.White.copy(.55f),
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )


            Spacer(Modifier.height(22.dp))


            Text(
                text = "Is there a problem with this wallpaper?",
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = nameText,
                onValueChange = {
                    nameText = it
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),

                placeholder = {
                    Text(
                        "Name",
                        color = Color.White.copy(.4f),
                        fontSize = 12.sp
                    )
                },

                textStyle = androidx.compose.ui.text.TextStyle(
                    color = Color.White,
                    fontSize = 13.sp
                ),

                shape = RoundedCornerShape(16.dp),

                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFFFF5252),
                    unfocusedBorderColor = Color.White.copy(.2f),
                    cursorColor = Color(0xFFFF5252)
                )
            )

            Spacer(Modifier.height(12.dp))


            OutlinedTextField(
                value = emailText,
                onValueChange = {
                    emailText = it
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),

                placeholder = {
                    Text(
                        "Email address",
                        color = Color.White.copy(.4f),
                        fontSize = 12.sp
                    )
                },

                textStyle = androidx.compose.ui.text.TextStyle(
                    color = Color.White,
                    fontSize = 13.sp
                ),

                shape = RoundedCornerShape(16.dp),

                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFFFF5252),
                    unfocusedBorderColor = Color.White.copy(.2f),
                    cursorColor = Color(0xFFFF5252)
                )
            )

            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = detailText,
                onValueChange = {
                    detailText = it
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp),

                placeholder = {
                    Text(
                        "Add report details...",
                        color = Color.White.copy(.4f)
                    )
                },

                textStyle = androidx.compose.ui.text.TextStyle(
                    color = Color.White,
                    fontSize = 14.sp
                ),

                shape = RoundedCornerShape(18.dp),

                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFFFF5252),
                    unfocusedBorderColor = Color.White.copy(.2f),
                    cursorColor = Color(0xFFFF5252)
                )
            )


            Spacer(Modifier.height(22.dp))


            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ){


                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),

                    shape = RoundedCornerShape(16.dp),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White.copy(.08f)
                    )

                ){
                    Text(
                        "Cancel",
                        color = Color.White.copy(.8f)
                    )
                }
                Button(
                    onClick = {
                        when {
                            nameText.isBlank() -> showErrorToast(context, "Name cannot be empty.")
                            emailText.isBlank() -> showErrorToast(context, "Email cannot be empty.")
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
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),

                    shape = RoundedCornerShape(16.dp),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent
                    ),

                    contentPadding = PaddingValues()

                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFFFF416C),
                                        Color(0xFFFF4B2B)
                                    )
                                )
                            ),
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
                                "Send",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )

                        }
                    }
                }
            }
        }
    }
}