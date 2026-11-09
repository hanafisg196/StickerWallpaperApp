package com.anime.live_wallpapershd.screens.dashboard.wallpaper

import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.anime.live_wallpapershd.component.TagShimmer
import com.anime.live_wallpapershd.component.wallpaperPagingGrid
import com.anime.live_wallpapershd.data.model.SearchResponse
import com.anime.live_wallpapershd.screens.dashboard.component.WallpaperCardSearch
import com.anime.live_wallpapershd.screens.dashboard.viewmodel.WallpaperViewModel
import com.anime.live_wallpapershd.ui.theme.AppColors
import org.koin.androidx.compose.koinViewModel

@Composable
fun SearchWallpaperScreen(
    navController: NavController,
    viewModel: WallpaperViewModel = koinViewModel(),
) {
    val randomTags by viewModel.randomTags.observeAsState(emptyList())
    val isWallpaperTagLoading: Boolean by viewModel.isWallpaperTagLoading.observeAsState(false)
    LaunchedEffect(Unit) {
        viewModel.wallpaperRandomTag()
    }
    val query by viewModel.search.collectAsStateWithLifecycle()
    val wallpapers = viewModel.wallpaperBySearch.collectAsLazyPagingItems()
    val refreshState = wallpapers.loadState.refresh

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.BgDark)
    ) {
        // Glow dekoratif
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(AppColors.AccentPink.copy(alpha = 0.20f), Color.Transparent)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            SearchBar(
                query = query,
                onQueryChange = viewModel::setSearchKeyword,
                onBack = { navController.popBackStack() },
                onClear = { viewModel.setSearchKeyword("") }
            )

            if (query.isBlank()) {
                val accents = listOf(
                    AppColors.AccentPink,
                    AppColors.AccentTeal,
                    AppColors.AccentOrange,
                    AppColors.AccentBlue
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(top = 8.dp, bottom = 32.dp)
                ) {
                    SearchHero()

                    Spacer(modifier = Modifier.height(28.dp))

                    SectionHeader(eyebrow = "TRENDING NOW", title = "Popular Tags", accent = AppColors.AccentOrange)

                    Spacer(modifier = Modifier.height(16.dp))

                    // tap sebuah tag untuk langsung mencari
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (isWallpaperTagLoading) {
                            TagShimmer()
                        } else {
                            randomTags.forEachIndexed { index, tag ->
                                TrendingChip(
                                    tag = tag.name,
                                    accent = accents[index % accents.size],
                                    onClick = { viewModel.setSearchKeyword(tag.name) }
                                )
                            }
                        }
                    }
                }
            } else {
                when {
                    refreshState is LoadState.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = AppColors.AccentPink,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }

                    refreshState is LoadState.Error -> {
                        LaunchedEffect(refreshState) {
                            Log.e(
                                "SearchWallpaperScreen",
                                "Failed to load search results",
                                refreshState.error
                            )
                        }
                        ErrorState(
                            message = refreshState.error.localizedMessage
                                ?: "Something went wrong",
                            onRetry = { wallpapers.retry() }
                        )
                    }

                    wallpapers.itemCount == 0 -> {
                        EmptyState()
                    }

                    else -> {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp
                            ),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                SectionHeader(
                                    eyebrow = "RESULTS FOR \"${query.trim().uppercase()}\"",
                                    title = "Wallpapers",
                                    accent = AppColors.AccentTeal,
                                    horizontalPadding = 8.dp
                                )
                            }
                            wallpaperPagingGrid(data = wallpapers) {
                                WallpaperCardSearch(
                                    navController = navController,
                                    wallpaper = it as SearchResponse,
                                )
                                Spacer(Modifier.height(14.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onBack: () -> Unit,
    onClear: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val borderColor by animateColorAsState(
        targetValue = if (focused) AppColors.AccentPink.copy(alpha = 0.8f) else AppColors.divider,
        label = "searchBorder"
    )
    val shape = RoundedCornerShape(28.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .height(56.dp)
            .clip(shape)
            .background(AppColors.SurfaceCard.copy(alpha = 0.92f))
            .border(1.2.dp, borderColor, shape),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(modifier = Modifier.width(8.dp))

        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(AppColors.SurfaceCardAlt)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onBack
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = AppColors.TextPrimary,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (query.isEmpty()) {
                Text(
                    text = "Search wallpapers",
                    color = AppColors.TextSecondary.copy(alpha = 0.75f),
                    fontSize = 15.sp
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = AppColors.TextPrimary,
                    fontSize = 15.sp
                ),
                cursorBrush = SolidColor(AppColors.AccentPink),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { focused = it.isFocused }
            )
        }

        AnimatedVisibility(
            visible = query.isNotEmpty(),
            enter = fadeIn(tween(120)),
            exit = fadeOut(tween(120))
        ) {
            Box(
                modifier = Modifier
                    .padding(horizontal = 8.dp)
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(AppColors.SurfaceCardAlt)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onClear
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Clear",
                    tint = AppColors.TextPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        if (query.isEmpty()) {
            Spacer(modifier = Modifier.width(16.dp))
        }
    }
}

@Composable
private fun SearchHero() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(AppColors.SurfaceCardAlt)
                .border(1.dp, AppColors.divider, RoundedCornerShape(50))
                .padding(horizontal = 12.dp, vertical = 5.dp)
        ) {
            Text(
                text = "SEARCH",
                color = AppColors.TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.sp
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Find your\nwallpaper",
            style = TextStyle(
                brush = Brush.linearGradient(
                    listOf(AppColors.AccentPink, AppColors.AccentOrange, AppColors.TextPrimary)
                ),
                fontSize = 34.sp,
                lineHeight = 38.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-1).sp
            )
        )
    }
}

@Composable
private fun SectionHeader(
    eyebrow: String,
    title: String,
    accent: Color,
    horizontalPadding: androidx.compose.ui.unit.Dp = 24.dp
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(36.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Brush.verticalGradient(listOf(accent, accent.copy(alpha = 0.2f))))
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = eyebrow,
                color = accent,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.4.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                color = AppColors.TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp
            )
        }
    }
}

@Composable
private fun TrendingChip(tag: String, accent: Color, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(50)

    Row(
        modifier = Modifier
            .clip(shape)
            .background(accent.copy(alpha = 0.12f))
            .border(1.dp, accent.copy(alpha = 0.35f), shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "#",
            color = accent,
            fontSize = 14.sp,
            fontWeight = FontWeight.Black
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = tag,
            color = AppColors.TextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun StateCard(
    title: String,
    message: String,
    action: (@Composable () -> Unit)? = null
) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 48.dp)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(AppColors.AccentPink.copy(alpha = 0.14f), AppColors.SurfaceCard)
                )
            )
            .border(1.dp, AppColors.AccentPink.copy(alpha = 0.22f), shape)
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(AppColors.AccentPink, AppColors.AccentOrange))),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.SearchOff,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = title,
            color = AppColors.TextPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = message,
            color = AppColors.TextSecondary,
            fontSize = 12.5.sp,
            textAlign = TextAlign.Center
        )
        if (action != null) {
            Spacer(modifier = Modifier.height(18.dp))
            action()
        }
    }
}

@Composable
private fun EmptyState() {
    StateCard(
        title = "No wallpaper found",
        message = "Try a different keyword"
    )
}

@Composable
private fun ErrorState(message: String, onRetry: () -> Unit) {
    StateCard(
        title = "Failed to load results",
        message = message,
        action = {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.linearGradient(listOf(AppColors.AccentPink, AppColors.AccentOrange))
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onRetry() }
                    .padding(horizontal = 24.dp, vertical = 11.dp)
            ) {
                Text(
                    text = "Tap to retry",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    )
}