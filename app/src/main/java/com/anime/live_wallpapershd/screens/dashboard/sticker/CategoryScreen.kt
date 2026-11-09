package com.anime.live_wallpapershd.screens.dashboard.sticker

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.anime.live_wallpapershd.component.SeasonCardShimmer
import com.anime.live_wallpapershd.data.model.Category
import com.anime.live_wallpapershd.navigation.Screen
import com.anime.live_wallpapershd.screens.dashboard.viewmodel.CategoryViewModel
import com.anime.live_wallpapershd.ui.theme.AppColors
import kotlinx.coroutines.delay
import org.koin.androidx.compose.koinViewModel

@Composable
fun CategoryScreen(
    navController: NavController,
    viewModel: CategoryViewModel = koinViewModel()
) {
    val categories by viewModel.categories.observeAsState(initial = emptyList())
    val isLoading by viewModel.isLoading.observeAsState(initial = false)

    val pink = AppColors.AccentPink
    val teal = AppColors.AccentTeal
    val blue = AppColors.AccentBlue
    val orange = AppColors.AccentOrange

    val cardAccents = remember(pink, teal, blue, orange) {
        listOf(
            listOf(pink, Color(0xFFB33D63)),
            listOf(teal, Color(0xFF1E8F86)),
            listOf(blue, Color(0xFF3A54B8)),
            listOf(orange, Color(0xFFC97A2E)),
        )
    }

    LaunchedEffect(Unit) {
        viewModel.getCategories()
    }

    Scaffold(containerColor = AppColors.BgDark) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Glow dekoratif di belakang header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(pink.copy(alpha = 0.22f), Color.Transparent)
                        )
                    )
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 28.dp),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(14.dp),
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(14.dp)
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    CategoriesHeader(
                        count = categories.size,
                        showCount = !isLoading && categories.isNotEmpty(),
                        accent = listOf(pink, orange)
                    )
                }

                if (isLoading) {
                    items(6) {
                        SeasonCardShimmer(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(0.82f)
                        )
                    }
                } else {
                    itemsIndexed(categories) { index, category ->
                        CategoryCard(
                            index = index,
                            category = category,
                            accent = cardAccents[index % cardAccents.size],
                            onClick = {
                                navController.navigate(
                                    Screen.PackDetailScreen(category.id, category.title)
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryCard(
    index: Int,
    category: Category,
    accent: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(24.dp)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "pressScale"
    )

    // Animasi masuk bertahap (staggered)
    val enter = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(index.coerceAtMost(8) * 70L)
        enter.animateTo(1f, tween(450))
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(0.82f)
            .graphicsLayer {
                alpha = enter.value
                translationY = (1f - enter.value) * 60f
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(shape)
            .background(Brush.linearGradient(accent))
            .border(1.dp, Color.White.copy(alpha = 0.14f), shape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
    ) {
        AsyncImage(
            model = category.image,
            contentDescription = category.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Tint warna aksen
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(accent.map { it.copy(alpha = 0.28f) })
                )
        )

        // Gradasi gelap di bawah agar teks terbaca
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.45f to Color.Transparent,
                        1f to Color.Black.copy(alpha = 0.88f)
                    )
                )
        )

        // Badge nomor
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.Black.copy(alpha = 0.35f))
                .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(50))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = "%02d".format(index + 1),
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }

        // Tombol panah
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
                .size(32.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "↗", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }

        // Info bawah
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Text(
                text = category.title,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                lineHeight = 20.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.16f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "Sticker pack",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun CategoriesHeader(
    count: Int,
    showCount: Boolean,
    accent: List<Color>
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 20.dp, bottom = 10.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(AppColors.SurfaceCardAlt)
                .border(1.dp, AppColors.divider, RoundedCornerShape(50))
                .padding(horizontal = 12.dp, vertical = 5.dp)
        ) {
            Text(
                text = "KOLEKSI",
                color = AppColors.TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.sp
            )
        }

        Spacer(Modifier.height(12.dp))

        Text(
            text = "Categories\nStickers",
            style = TextStyle(
                brush = Brush.linearGradient(accent + AppColors.TextPrimary),
                fontSize = 36.sp,
                lineHeight = 40.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-1).sp
            )
        )

        if (showCount) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = "$count pack siap dipakai di WhatsApp",
                color = AppColors.TextSecondary,
                fontSize = 13.sp
            )
        }
    }
}