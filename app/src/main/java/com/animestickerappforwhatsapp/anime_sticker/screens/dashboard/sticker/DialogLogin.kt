package com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.sticker

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel.LoginStep
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel.LoginViewModel
import com.animestickerappforwhatsapp.anime_sticker.ui.theme.AppColors
import com.animestickerappforwhatsapp.anime_sticker.utils.showSuccessToast
import org.koin.androidx.compose.koinViewModel

@Composable
fun DialogLogin(
    viewModel: LoginViewModel = koinViewModel(),
    show: Boolean,
    onDismiss: () -> Unit,
    onLoginFinished: () -> Unit = onDismiss,
    onOpenPrivacyPolicy: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(state.loginSuccess) {
        if (state.loginSuccess) {
            showSuccessToast(context, "Login Success")
            onLoginFinished()
            viewModel.consumeLoginSuccess()
        }
    }

    state.errorMessage?.let { msg ->
        LaunchedEffect(msg) {
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.consumeError()
        }
    }

    if (!show) return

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
            if (!state.isLoading) {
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

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 28.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AnimatedContent(
                    targetState = state.step,
                    label = "login_step",
                    transitionSpec = {
                        (fadeIn(tween(220))) togetherWith (fadeOut(tween(140)))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { step ->
                    when (step) {
                        is LoginStep.ChooseMethod -> ChooseMethodCard(
                            privacyAccepted = state.privacyAccepted,
                            onPrivacyCheckedChange = viewModel::onPrivacyCheckedChange,
                            onOpenPrivacyPolicy = onOpenPrivacyPolicy,
                            onGoogleLoginClick = { viewModel.onGoogleLoginClick(context) }
                        )

                        is LoginStep.NameInput -> NameInputCard(
                            name = state.nameInput,
                            onNameChanged = viewModel::onNameInputChanged,
                            onConfirm = viewModel::onConfirmName
                        )
                    }
                }
            }

            if (state.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(AppColors.SurfaceCard.copy(alpha = 0.85f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = AppColors.AccentPink,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ChooseMethodCard(
    privacyAccepted: Boolean,
    onPrivacyCheckedChange: (Boolean) -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onGoogleLoginClick: () -> Unit
) {
    val contentAlpha by animateFloatAsState(
        targetValue = if (privacyAccepted) 1f else 0.45f,
        animationSpec = tween(200),
        label = "buttonAlpha"
    )
    val buttonScale by animateFloatAsState(
        targetValue = if (privacyAccepted) 1f else 0.98f,
        animationSpec = tween(200),
        label = "buttonScale"
    )
    val checkboxBg by animateColorAsState(
        targetValue = if (privacyAccepted) AppColors.AccentPink else Color.Transparent,
        animationSpec = tween(200),
        label = "checkboxBg"
    )

    Column(horizontalAlignment = Alignment.CenterHorizontally) {

        // Glowing lock badge
        Box(
            modifier = Modifier
                .size(84.dp)
                .shadow(
                    elevation = 28.dp,
                    shape = CircleShape,
                    ambientColor = AppColors.AccentPink,
                    spotColor = AppColors.AccentPink
                )
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(
                            AppColors.AccentPink.copy(alpha = 0.30f),
                            Color(0xFFB16FFF).copy(alpha = 0.18f)
                        )
                    )
                )
                .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Outlined.Lock,
                contentDescription = null,
                tint = AppColors.AccentPink,
                modifier = Modifier.size(32.dp)
            )
        }

        Spacer(Modifier.height(24.dp))

        Text(
            "You're not logged in",
            color = AppColors.TextPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp
        )

        Spacer(Modifier.height(8.dp))

        Text(
            "Log in to save packs, follow creators,\nand sync your profile across devices",
            textAlign = TextAlign.Center,
            color = AppColors.TextSecondary,
            fontSize = 14.sp,
            lineHeight = 19.sp
        )

        Spacer(Modifier.height(30.dp))

        // Custom animated checkbox + privacy line
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { onPrivacyCheckedChange(!privacyAccepted) }
                .padding(vertical = 6.dp, horizontal = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(checkboxBg)
                    .border(
                        1.5.dp,
                        if (privacyAccepted) AppColors.AccentPink else AppColors.TextSecondary.copy(alpha = 0.5f),
                        RoundedCornerShape(6.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (privacyAccepted) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }

            Spacer(Modifier.width(10.dp))

            Text(
                "I accept the ",
                color = AppColors.TextSecondary,
                fontSize = 13.sp
            )
            Text(
                "privacy policy",
                color = AppColors.AccentPink,
                fontSize = 13.sp,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier.clickable { onOpenPrivacyPolicy() }
            )
        }

        Spacer(Modifier.height(24.dp))

        // Google button — pill shaped, elevated, with scale + fade feedback
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .scale(buttonScale)
                .alpha(contentAlpha)
                .shadow(
                    elevation = if (privacyAccepted) 10.dp else 0.dp,
                    shape = RoundedCornerShape(50),
                    ambientColor = Color.Black.copy(alpha = 0.25f)
                )
                .clip(RoundedCornerShape(50))
                .background(Color.White)
                .clickable(
                    enabled = privacyAccepted,
                    onClick = onGoogleLoginClick
                )
                .padding(vertical = 15.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "G",
                color = Color(0xFF4285F4),
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )

            Spacer(Modifier.width(10.dp))

            Text(
                "Continue with Google",
                color = Color(0xFF1F1F1F),
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
private fun NameInputCard(
    name: String,
    onNameChanged: (String) -> Unit,
    onConfirm: () -> Unit
) {
    val canConfirm = name.isNotBlank()
    val contentAlpha by animateFloatAsState(
        targetValue = if (canConfirm) 1f else 0.45f,
        animationSpec = tween(200),
        label = "confirmAlpha"
    )
    val buttonScale by animateFloatAsState(
        targetValue = if (canConfirm) 1f else 0.98f,
        animationSpec = tween(200),
        label = "confirmScale"
    )

    Column(horizontalAlignment = Alignment.CenterHorizontally) {

        Box(
            modifier = Modifier
                .size(84.dp)
                .shadow(
                    elevation = 28.dp,
                    shape = CircleShape,
                    ambientColor = AppColors.AccentPink,
                    spotColor = AppColors.AccentPink
                )
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(
                            AppColors.AccentPink.copy(alpha = 0.30f),
                            Color(0xFFB16FFF).copy(alpha = 0.18f)
                        )
                    )
                )
                .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Person,
                contentDescription = null,
                tint = AppColors.AccentPink,
                modifier = Modifier.size(34.dp)
            )
        }

        Spacer(Modifier.height(24.dp))

        Text(
            "What should we call you?",
            color = AppColors.TextPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(8.dp))

        Text(
            "This name will show up on your packs\nand comments",
            textAlign = TextAlign.Center,
            color = AppColors.TextSecondary,
            fontSize = 14.sp,
            lineHeight = 19.sp
        )

        Spacer(Modifier.height(26.dp))

        OutlinedTextField(
            value = name,
            onValueChange = onNameChanged,
            singleLine = true,
            placeholder = { Text("Your name", color = AppColors.TextSecondary.copy(alpha = 0.6f)) },
            shape = RoundedCornerShape(14.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = AppColors.TextPrimary,
                unfocusedTextColor = AppColors.TextPrimary,
                focusedBorderColor = AppColors.AccentPink,
                unfocusedBorderColor = AppColors.TextSecondary.copy(alpha = 0.35f),
                cursorColor = AppColors.AccentPink
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(26.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .scale(buttonScale)
                .alpha(contentAlpha)
                .shadow(
                    elevation = if (canConfirm) 10.dp else 0.dp,
                    shape = RoundedCornerShape(50),
                    ambientColor = AppColors.AccentPink.copy(alpha = 0.4f)
                )
                .clip(RoundedCornerShape(50))
                .background(
                    Brush.linearGradient(
                        listOf(AppColors.AccentPink, Color(0xFFB16FFF))
                    )
                )
                .clickable(enabled = canConfirm, onClick = onConfirm)
                .padding(vertical = 15.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Continue",
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
        }
    }
}