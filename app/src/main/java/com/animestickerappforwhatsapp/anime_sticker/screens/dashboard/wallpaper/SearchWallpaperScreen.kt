package com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.wallpaper

import android.util.Log
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.animestickerappforwhatsapp.anime_sticker.component.TagShimmer
import com.animestickerappforwhatsapp.anime_sticker.component.WallpaperTagCardShimmer
import com.animestickerappforwhatsapp.anime_sticker.component.wallpaperPagingGrid
import com.animestickerappforwhatsapp.anime_sticker.data.model.SearchResponse
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.component.WallpaperCardSearch
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel.WallpaperViewModel
import com.animestickerappforwhatsapp.anime_sticker.ui.theme.AppColors
import org.koin.androidx.compose.koinViewModel

private object SearchTokens {
    val Surface = Color(0xFF161618)
    val Border = Color(0xFF29292C)
    val TextPrimary = Color(0xFFF5F5F6)
    val TextMuted = Color(0xFF7C7C82)
    val Accent = Color(0xFFFF6B35)
}

@Composable
fun SearchWallpaperScreen(
    navController: NavController,
    viewModel: WallpaperViewModel = koinViewModel(),
) {
    val randomTags by viewModel.randomTags.observeAsState(emptyList())
    val isWallpaperTagLoading : Boolean by viewModel.isWallpaperTagLoading.observeAsState(false)
    LaunchedEffect(Unit) {
        viewModel.wallpaperRandomTag()
    }
    val query by viewModel.search.collectAsStateWithLifecycle()
    val wallpapers = viewModel.wallpaperBySearch.collectAsLazyPagingItems()
    val refreshState = wallpapers.loadState.refresh

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.BgDark)
            .statusBarsPadding()
    ) {
        SearchBar(
            query = query,
            onQueryChange = viewModel::setSearchKeyword,
            onBack = { navController.popBackStack() },
            onClear = { viewModel.setSearchKeyword("") }
        )

        Spacer(modifier = Modifier.height(32.dp))

        if (query.isBlank()) {
            // trending tag chips, tapping one triggers a real search
            SectionLabel(isSearching = false, resultCount = 0)
            Spacer(modifier = Modifier.height(16.dp))
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isWallpaperTagLoading){
                    TagShimmer()
                } else {
                    randomTags.forEach { tag ->
                        TrendingChip(tag = tag.name, onClick = { viewModel.setSearchKeyword(tag.name) })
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
                        CircularProgressIndicator(color = SearchTokens.Accent)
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
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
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

@Composable
private fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onBack: () -> Unit,
    onClear: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp)
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(SearchTokens.Surface)
            .border(1.dp, SearchTokens.Border, RoundedCornerShape(14.dp)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = SearchTokens.TextPrimary,
                modifier = Modifier.size(20.dp)
            )
        }

        Box(modifier = Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text(
                    text = "Search sticker packs",
                    color = SearchTokens.TextMuted,
                    fontSize = 15.sp
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = SearchTokens.TextPrimary,
                    fontSize = 15.sp
                ),
                cursorBrush = SolidColor(SearchTokens.Accent),
                modifier = Modifier.fillMaxWidth()
            )
        }

        AnimatedVisibility(
            visible = query.isNotEmpty(),
            enter = fadeIn(tween(120)),
            exit = fadeOut(tween(120))
        ) {
            IconButton(onClick = onClear) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Clear",
                    tint = SearchTokens.TextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.size(4.dp))
    }
}

@Composable
private fun SectionLabel(isSearching: Boolean, resultCount: Int) {
    Text(
        text = if (isSearching) "$resultCount RESULTS" else "TAGS",
        color = SearchTokens.TextMuted,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.2.sp,
        modifier = Modifier.padding(horizontal = 20.dp)
    )
}

@Composable
private fun TrendingChip(tag: String, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }

    Text(
        text = tag,
        color = SearchTokens.TextPrimary,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .border(1.dp, SearchTokens.Border, RoundedCornerShape(50))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 9.dp)
    )
}

@Composable
private fun EmptyState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 96.dp, start = 40.dp, end = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Rounded.SearchOff,
            contentDescription = null,
            tint = SearchTokens.TextMuted,
            modifier = Modifier.size(32.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "No wallpaper found",
            color = SearchTokens.TextPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Try a different keyword",
            color = SearchTokens.TextMuted,
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ErrorState(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 96.dp, start = 40.dp, end = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Rounded.SearchOff,
            contentDescription = null,
            tint = SearchTokens.TextMuted,
            modifier = Modifier.size(32.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Failed to load results",
            color = SearchTokens.TextPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = message,
            color = SearchTokens.TextMuted,
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Tap to retry",
            color = SearchTokens.Accent,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.clickable { onRetry() }
        )
    }
}