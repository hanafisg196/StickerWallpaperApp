package com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.sticker

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel.LoginStep
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel.LoginViewModel
import com.animestickerappforwhatsapp.anime_sticker.ui.theme.AppColors
import org.koin.androidx.compose.koinViewModel


@Composable
fun LoginScreen(
    viewModel: LoginViewModel = koinViewModel(),
    onLoginFinished: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(state.loginSuccess) {
        if (state.loginSuccess){
            onLoginFinished()
            viewModel.consumeLoginSuccess()
        }
    }

    state.errorMessage?.let { msg ->
        LaunchedEffect(msg) {
            android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
            viewModel.consumeError()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.BgDark),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(targetState = state.step, label = "login_step") { step ->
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

        if (state.isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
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
    val contentAlpha = if (privacyAccepted) 1f else 0.7f

    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(AppColors.SurfaceCard)
                .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(22.dp))
                .padding(vertical = 32.dp, horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                AppColors.AccentPink.copy(alpha = 0.18f),
                                Color(0xFFB16FFF).copy(alpha = 0.10f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = AppColors.AccentPink, modifier = Modifier.size(26.dp))
            }

            Spacer(Modifier.height(18.dp))
            Text("You're not logged in", color = AppColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Text(
                "Log in to save packs, follow creators,\nand sync your profile",
                color = AppColors.TextSecondary.copy(alpha = 0.7f),
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                lineHeight = 17.sp
            )

            Spacer(Modifier.height(20.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Checkbox(checked = privacyAccepted, onCheckedChange = onPrivacyCheckedChange)
                Text(
                    "I accept the privacy policy",
                    color = AppColors.TextSecondary,
                    fontSize = 12.sp,
                    modifier = Modifier.clickable { onOpenPrivacyPolicy() }
                )
            }

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(contentAlpha)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onGoogleLoginClick
                    )
                    .padding(vertical = 11.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("G", color = Color(0xFF4285F4), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(8.dp))
                Text("Continue with Google", color = Color(0xFF1F1F1F), fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun NameInputCard(
    name: String,
    onNameChanged: (String) -> Unit,
    onConfirm: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(AppColors.SurfaceCard)
            .padding(24.dp)
    ) {
        Text("What should we call you?", color = AppColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = name,
            onValueChange = onNameChanged,
            label = { Text("Full name") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(AppColors.AccentPink)
                .clickable(onClick = onConfirm)
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Text("Save", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        }
    }
}