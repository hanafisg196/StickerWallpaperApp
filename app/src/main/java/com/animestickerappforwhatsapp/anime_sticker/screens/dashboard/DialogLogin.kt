package com.animestickerappforwhatsapp.anime_sticker.screens.dashboard

import android.widget.Toast
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.animestickerappforwhatsapp.anime_sticker.R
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
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val lazyVerticalGridState = rememberLazyGridState()
    val images = viewModel.images.value
    val itemSize = 50.dp
    val density = LocalDensity.current
    val itemSizePx = with(density) { itemSize.toPx() }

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

    LaunchedEffect(Unit) {
        snapshotFlow { lazyVerticalGridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
            .collect { index ->
                if (images.isNotEmpty() && index == images.size - 1) {
                    viewModel.loadMoreImages()
                }
            }
    }
    LaunchedEffect(images.size) {
        while (true) {
            lazyVerticalGridState.animateScrollBy(
                value = itemSizePx,
                animationSpec = tween(durationMillis = 1000, easing = LinearEasing),
            )
        }
    }

    var showPrivacyPolice by remember { mutableStateOf(false) }
    if (showPrivacyPolice) {
        PrivacyPolicyDialog(onDismiss = { showPrivacyPolice = false })
    }
    var showTerm by remember { mutableStateOf(false) }
    if (showTerm) {
        TermOfService(onDismiss = { showTerm = false })
    }

    if (!show) return

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Scaffold { innerPadding ->
            LazyVerticalGrid(
                modifier = Modifier
                    .fillMaxWidth(),
                userScrollEnabled = false,
                columns = GridCells.Fixed(3),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                state = lazyVerticalGridState
            ) {
                items(images.size) { index ->
                    AuthWallpaperItem(images[index])
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                MaterialTheme.colorScheme.background
                            )
                        )
                    )
            ) {
                if (!state.isLoading) {
                    Button(
                        modifier = Modifier
                            .padding(
                                top = (innerPadding.calculateTopPadding().value + 10).dp,
                                end = 20.dp
                            )
                            .align(Alignment.TopEnd),
                        onClick = { onDismiss() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppColors.AccentPink,
                            contentColor = Color.White
                        )
                    ) {
                        Text(text = "Skip", fontWeight = FontWeight.Bold)
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(bottom = (innerPadding.calculateBottomPadding().value + 40).dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.size(64.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.logo),
                            contentDescription = "app icon"
                        )
                    }
                    Text(
                        text = stringResource(id = R.string.app_name).uppercase(),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.headlineLarge,
                    )
                    Text(
                        text = "ANISUKI DEV",
                        fontWeight = FontWeight.Normal,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "LOG IN",
                        fontWeight = FontWeight.Normal,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        modifier = Modifier.clip(MaterialTheme.shapes.medium),
                        enabled = !state.isLoading,
                        onClick = { viewModel.onGoogleLoginClick(context) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppColors.AccentPink,
                            contentColor = Color.White,
                            disabledContainerColor = AppColors.AccentPink.copy(alpha = 0.5f),
                            disabledContentColor = Color.White.copy(alpha = 0.7f)
                        )
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.google),
                            contentDescription = "Google Icon",
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(text = "CONTINUE WITH GOOGLE", fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(15.dp))

                    val annotatedString = buildAnnotatedString {
                        withStyle(style = SpanStyle(color = MaterialTheme.colorScheme.outline)) {
                            append("By continuing, you acknowledge that you read, and understood and agree to our ")
                        }
                        pushStringAnnotation(tag = "policy", annotation = "policy")
                        withStyle(style = SpanStyle(color = AppColors.AccentPink)) {
                            append("Privacy Policy")
                        }
                        pop()

                        withStyle(style = SpanStyle(color = MaterialTheme.colorScheme.outline)) {
                            append(" and ")
                        }

                        pushStringAnnotation(tag = "terms", annotation = "terms")
                        withStyle(style = SpanStyle(color = AppColors.AccentPink)) {
                            append("Term and Condition")
                        }
                        pop()
                    }

                    var textLayoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }
                    Text(
                        text = annotatedString,
                        style = TextStyle(
                            textAlign = TextAlign.Center,
                            fontSize = 12.sp,
                        ),
                        modifier = Modifier
                            .padding(horizontal = 10.dp)
                            .pointerInput(Unit) {
                                detectTapGestures { offsetPosition ->
                                    textLayoutResult?.let { layout ->
                                        val offset = layout.getOffsetForPosition(offsetPosition)

                                        annotatedString.getStringAnnotations("policy", offset, offset)
                                            .firstOrNull()?.let { showPrivacyPolice = true }

                                        annotatedString.getStringAnnotations("terms", offset, offset)
                                            .firstOrNull()?.let { showTerm = true }
                                    }
                                }
                            },
                        onTextLayout = { layoutResult: TextLayoutResult ->
                            textLayoutResult = layoutResult
                        }
                    )
                }

                // Loading overlay: sibling di Box terluar, bukan di dalam Column
                // -> nutup seluruh dialog (termasuk tombol Google & teks policy)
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
}

@Composable
fun AuthWallpaperItem(drawable: Int) {
    Box(
        modifier = Modifier
            .height(220.dp)
            .background(
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = MaterialTheme.shapes.medium
            )
            .clip(MaterialTheme.shapes.medium)
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(drawable)
                .crossfade(false)
                .build(),
            contentDescription = "Background Preview Scroller",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(shape = MaterialTheme.shapes.medium),
        )
    }
}