package com.anime.live_wallpapershd.screens.dashboard.sticker

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PersonAddAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.paging.compose.collectAsLazyPagingItems
import coil3.compose.AsyncImage
import com.anime.live_wallpapershd.component.CategorySlideShimmer
import com.anime.live_wallpapershd.component.CreatorStoryShimmer
import com.anime.live_wallpapershd.component.StickerPackCard
import com.anime.live_wallpapershd.component.stickerPackPagingItems
import com.anime.live_wallpapershd.data.model.Category
import com.anime.live_wallpapershd.data.model.StickerPack
import com.anime.live_wallpapershd.data.model.UserFollow
import com.anime.live_wallpapershd.navigation.Screen
import com.anime.live_wallpapershd.screens.dashboard.viewmodel.ExploreViewModel
import com.anime.live_wallpapershd.ui.theme.AppColors
import com.anime.live_wallpapershd.ui.theme.AppColors.AccentOrange
import com.anime.live_wallpapershd.ui.theme.AppColors.AccentPink
import com.anime.live_wallpapershd.ui.theme.AppColors.AccentTeal
import com.anime.live_wallpapershd.ui.theme.AppColors.BgDark
import com.anime.live_wallpapershd.ui.theme.AppColors.SurfaceCard
import com.anime.live_wallpapershd.ui.theme.AppColors.TextPrimary
import com.anime.live_wallpapershd.ui.theme.AppColors.TextSecondary
import com.anime.live_wallpapershd.utils.AdMobCardBanner
import com.pixplicity.easyprefs.library.Prefs
import org.koin.androidx.compose.koinViewModel

@Composable
fun ExploreScreen(
    navController: NavController,
    viewModel: ExploreViewModel = koinViewModel()
) {
    var searchQuery by remember { mutableStateOf("") }
    val slideCategories by viewModel.slideCategories.observeAsState(initial = emptyList())
    val popularPacks = viewModel.popularPacks.collectAsLazyPagingItems()
    val searchPacks = viewModel.searchPacks.collectAsLazyPagingItems()
    val userFollowing by viewModel.userFollowing.observeAsState(initial = emptyList())
    val isCategoriesLoading by viewModel.isCategoriesLoading.observeAsState(initial = false)
    val isStoriesLoading by viewModel.isStoriesLoading.observeAsState(initial = false)
    val profileId = Prefs.getInt("ID_USER", 0)

    LaunchedEffect(profileId) {
        if (profileId != 0) {
            viewModel.getFollowing(profileId)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.getSlideCategories()
    }

    LaunchedEffect(searchQuery) {
        viewModel.searchKeyword(searchQuery)
    }

    val isSearching = searchQuery.isNotBlank()

    Scaffold(containerColor = BgDark) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Glow dekoratif di belakang header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(AccentPink.copy(alpha = 0.20f), Color.Transparent)
                        )
                    )
            )

            Column(modifier = Modifier.fillMaxSize()) {
                Spacer(Modifier.height(16.dp))
                ExploreHeader()
                Spacer(Modifier.height(16.dp))
                ExploreSearchBar(query = searchQuery, onQueryChange = { searchQuery = it })

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 22.dp, bottom = 32.dp)
                ) {
                    // Following & kategori disembunyikan saat sedang mencari
                    if (!isSearching) {
                        item {
                            SectionHeader(
                                eyebrow = "PEOPLE YOU FOLLOW",
                                title = "Following",
                                accent = AccentPink
                            )
                            Spacer(Modifier.height(14.dp))
                            when {
                                isStoriesLoading -> CreatorStoryShimmer(4)
                                userFollowing.isEmpty() -> EmptyFollowingState()
                                else -> CreatorStoriesRow(
                                    navController = navController,
                                    userFollow = userFollowing
                                )
                            }
                            Spacer(Modifier.height(30.dp))
                        }

                        item {
                            SectionHeader(
                                eyebrow = "BROWSE BY THEME",
                                title = "Categories",
                                accent = AccentTeal
                            )
                            Spacer(Modifier.height(14.dp))
                            if (isCategoriesLoading) {
                                CategorySlideShimmer(4)
                            } else {
                                CategoryRow(
                                    navController = navController,
                                    categories = slideCategories,
                                )
                            }
                            Spacer(Modifier.height(30.dp))
                        }
                    }

                    item {
                        if (isSearching) {
                            SectionHeader(
                                eyebrow = "RESULTS FOR \"${searchQuery.uppercase()}\"",
                                title = "Search Sticker",
                                accent = AccentTeal
                            )
                        } else {
                            SectionHeader(
                                eyebrow = "TRENDING NOW",
                                title = "Popular Sticker",
                                accent = AccentOrange
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                    }

                    stickerPackPagingItems(
                        data = if (isSearching) searchPacks else popularPacks,
                        adInterval = 3,
                        key = { (it as StickerPack).identifier },
                        adContent = { adPosition ->
                            AdMobCardBanner(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                                cacheKey = "sticker_pack_ad_$adPosition"
                            )
                        }
                    ) {
                        StickerPackCard(
                            navController = navController,
                            pack = it as StickerPack
                        )
                        Spacer(Modifier.height(14.dp))
                    }
                }
            }
        }
    }
}

/** Efek "membal" saat ditekan, tanpa ripple. */
private fun Modifier.bounceClick(onClick: () -> Unit): Modifier = composed {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "bounce"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interaction,
            indication = null,
            onClick = onClick
        )
}

@Composable
private fun ExploreHeader() {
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
                text = "DISCOVER",
                color = TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.sp
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Explore Stickers",
            style = TextStyle(
                brush = Brush.linearGradient(listOf(AccentPink, AccentOrange, TextPrimary)),
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-1).sp
            )
        )
    }
}

@Composable
private fun ExploreSearchBar(
    query: String,
    onQueryChange: (String) -> Unit
) {
    var localText by remember(query) { mutableStateOf(query) }
    var focused by remember { mutableStateOf(false) }

    val borderColor by animateColorAsState(
        targetValue = if (focused) AccentPink.copy(alpha = 0.8f) else AppColors.divider,
        label = "searchBorder"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .height(54.dp)
                .clip(RoundedCornerShape(27.dp))
                .background(SurfaceCard.copy(alpha = 0.9f))
                .border(1.2.dp, borderColor, RoundedCornerShape(27.dp))
                .padding(start = 18.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = if (focused) AccentPink else TextSecondary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))

            Box(modifier = Modifier.weight(1f)) {
                BasicTextField(
                    value = localText,
                    onValueChange = { localText = it },
                    singleLine = true,
                    textStyle = TextStyle(color = TextPrimary, fontSize = 14.sp),
                    cursorBrush = SolidColor(AccentPink),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = { onQueryChange(localText) }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { focused = it.isFocused }
                )
                if (localText.isEmpty()) {
                    Text(
                        text = "Search stickers, packs, creators...",
                        color = TextSecondary.copy(alpha = 0.7f),
                        fontSize = 13.5.sp
                    )
                }
            }

            if (localText.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(AppColors.SurfaceCardAlt)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            localText = ""
                            onQueryChange("")
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Clear",
                        tint = TextPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        Spacer(Modifier.width(10.dp))

        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Brush.linearGradient(listOf(AccentPink, AccentOrange)))
                .bounceClick { onQueryChange(localText) },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search",
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun CreatorStoriesRow(
    navController: NavController,
    userFollow: List<UserFollow>
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(userFollow) { item ->
            CreatorStoryItem(
                navController = navController,
                userFollow = item
            )
        }
    }
}

private val gradientPalette = listOf(
    listOf(Color(0xFFFF6FA0), Color(0xFFFF9E7A)),
    listOf(Color(0xFF6F8CFF), Color(0xFF7CE0FF)),
    listOf(Color(0xFFFFC46F), Color(0xFFFF8A6F)),
    listOf(Color(0xFF6FFFC4), Color(0xFF6FD8FF)),
    listOf(Color(0xFFB16FFF), Color(0xFFFF6FE0)),
    listOf(Color(0xFFFF8A6F), Color(0xFFFFD86F))
)

private fun gradientForUser(id: Int): List<Color> {
    val index = kotlin.math.abs(id.hashCode()) % gradientPalette.size
    return gradientPalette[index]
}

@Composable
private fun CreatorStoryItem(
    navController: NavController,
    userFollow: UserFollow
) {
    val gradient = remember(userFollow.id) { gradientForUser(userFollow.id) }
    val hasNewUpload = true

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(70.dp)
            // clickable dipasang di sini supaya seluruh avatar bisa ditekan
            .bounceClick {
                navController.navigate(
                    Screen.ProfilePackScreen(
                        userFollow.id,
                        userFollow.name,
                        userFollow.image,
                    )
                )
            }
    ) {
        Box(
            modifier = Modifier.size(70.dp),
            contentAlignment = Alignment.Center
        ) {
            // Ring gradien
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .border(
                        width = 2.5.dp,
                        brush = if (hasNewUpload) {
                            Brush.sweepGradient(gradient + gradient.first())
                        } else {
                            SolidColor(AppColors.divider)
                        },
                        shape = CircleShape
                    )
            )

            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(gradient.map { it.copy(alpha = 0.25f) })
                    )
            ) {
                AsyncImage(
                    model = userFollow.image,
                    contentDescription = userFollow.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            if (hasNewUpload) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(BgDark)
                        .padding(3.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(gradient))
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        Text(
            text = userFollow.name,
            color = TextPrimary,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CategoryRow(
    categories: List<Category>,
    navController: NavController
) {
    val accents = listOf(
        listOf(AccentPink, Color(0xFFB33D63)),
        listOf(AccentTeal, Color(0xFF1E8F86)),
        listOf(AccentOrange, Color(0xFFC97A2E)),
        listOf(Color(0xFF6F8CFF), Color(0xFF3A54B8)),
    )

    LazyRow(
        contentPadding = PaddingValues(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        itemsIndexed(categories) { index, category ->
            CategoryCard(
                navController = navController,
                category = category,
                accent = accents[index % accents.size]
            )
        }
    }
}

@Composable
private fun CategoryCard(
    navController: NavController,
    category: Category,
    accent: List<Color>
) {
    val shape = RoundedCornerShape(20.dp)

    Box(
        modifier = Modifier
            .width(152.dp)
            .height(108.dp)
            .bounceClick {
                navController.navigate(
                    Screen.PackDetailScreen(
                        category = category.id,
                        title = category.title
                    )
                )
            }
            .clip(shape)
            .background(Brush.linearGradient(accent))
            .border(1.dp, Color.White.copy(alpha = 0.14f), shape)
    ) {
        AsyncImage(
            model = category.image,
            contentDescription = category.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(accent.map { it.copy(alpha = 0.25f) }))
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.35f to Color.Transparent,
                        1f to Color.Black.copy(alpha = 0.85f)
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp)
        ) {
            Text(
                text = category.title,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "${category.packs} packs",
                color = Color.White.copy(alpha = 0.75f),
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun SectionHeader(
    eyebrow: String,
    title: String,
    accent: Color,
    onSeeAll: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(36.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        Brush.verticalGradient(listOf(accent, accent.copy(alpha = 0.2f)))
                    )
            )
            Spacer(Modifier.width(12.dp))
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
                Spacer(Modifier.height(2.dp))
                Text(
                    text = title,
                    color = TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.3).sp
                )
            }
        }
        if (onSeeAll != null) {
            Text(
                text = "See All",
                color = TextSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onSeeAll
                )
            )
        }
    }
}

@Composable
private fun EmptyFollowingState() {
    val shape = RoundedCornerShape(22.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    listOf(AccentPink.copy(alpha = 0.16f), SurfaceCard)
                )
            )
            .border(1.dp, AccentPink.copy(alpha = 0.25f), shape)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(AccentPink, AccentOrange))),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.PersonAddAlt,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "You're not following anyone yet",
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = "Follow creators to see their stories here",
                color = TextSecondary.copy(alpha = 0.8f),
                fontSize = 12.sp
            )
        }
    }
}