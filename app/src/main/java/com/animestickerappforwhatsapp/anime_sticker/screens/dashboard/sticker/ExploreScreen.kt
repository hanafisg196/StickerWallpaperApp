package com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.sticker

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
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
import com.animestickerappforwhatsapp.anime_sticker.component.CategorySlideShimmer
import com.animestickerappforwhatsapp.anime_sticker.component.CreatorStoryShimmer
import com.animestickerappforwhatsapp.anime_sticker.component.StickerPackCard
import com.animestickerappforwhatsapp.anime_sticker.component.stickerPackPagingItems
import com.animestickerappforwhatsapp.anime_sticker.data.model.Category
import com.animestickerappforwhatsapp.anime_sticker.data.model.StickerPack
import com.animestickerappforwhatsapp.anime_sticker.data.model.UserFollow
import com.animestickerappforwhatsapp.anime_sticker.navigation.Screen
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel.ExploreViewModel
import com.animestickerappforwhatsapp.anime_sticker.ui.theme.AppColors.AccentPink
import com.animestickerappforwhatsapp.anime_sticker.ui.theme.AppColors.BgDark
import com.animestickerappforwhatsapp.anime_sticker.ui.theme.AppColors.SurfaceCard
import com.animestickerappforwhatsapp.anime_sticker.ui.theme.AppColors.TextPrimary
import com.animestickerappforwhatsapp.anime_sticker.ui.theme.AppColors.TextSecondary
import com.animestickerappforwhatsapp.anime_sticker.utils.AdMobCardBanner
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
    Scaffold(containerColor = BgDark) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BgDark)
            ) {
                Spacer(Modifier.height(12.dp))
                ExploreHeader()
                Spacer(Modifier.height(12.dp))
                ExploreSearchBar(query = searchQuery, onQueryChange = { searchQuery = it })
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize(),
                contentPadding = PaddingValues(top = 8.dp, bottom = 32.dp)
            ) {
                item {
                    SectionHeader(eyebrow = "PEOPLE YOU FOLLOW", title = "Following", showSeeAll = false)
                    Spacer(Modifier.height(5.dp))
                    if (isStoriesLoading) {
                        CreatorStoryShimmer(4)
                    } else {
                        if (userFollowing.isEmpty()) {
                            EmptyFollowingState()
                        } else {
                            CreatorStoriesRow(
                                navController = navController,
                                userFollow = userFollowing
                            )
                        }
                    }

                    Spacer(Modifier.height(30.dp))
                }

                item {
                    if (isCategoriesLoading){
                        CategorySlideShimmer(4)
                    } else {
                        CategoryRow(
                            navController = navController,
                            categories = slideCategories,
                        )
                    }

                    Spacer(Modifier.height(28.dp))
                }

                if (searchQuery != ""){
                    item {
                        SectionHeader(eyebrow = "Search : $searchQuery", title = "Search Sticker", showSeeAll = false)
                        Spacer(Modifier.height(16.dp))
                    }
                    stickerPackPagingItems(
                        data = popularPacks,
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
                } else {
                    item {
                        SectionHeader(eyebrow = "TRENDING NOW", title = "Popular Sticker", showSeeAll = false)
                        Spacer(Modifier.height(16.dp))
                    }
                    stickerPackPagingItems(
                        data = popularPacks,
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

@Composable
private fun ExploreHeader() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
    ) {
        Text(
            text = "Discover",
            color = TextSecondary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 1.5.sp
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = "Explore Stickers",
            color = TextPrimary,
            fontSize = 28.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = (-0.5).sp
        )
    }
}

@Composable
private fun ExploreSearchBar(
    query: String,
    onQueryChange: (String) -> Unit
) {
    var localText by remember(query) { mutableStateOf(query) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .height(52.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(SurfaceCard)
                .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(26.dp))
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search",
                tint = TextSecondary,
                modifier = Modifier.size(19.dp)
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
                    modifier = Modifier.fillMaxWidth()
                )
                if (localText.isEmpty()) {
                    Text(
                        text = "Search stickers, packs, creators...",
                        color = TextSecondary.copy(alpha = 0.7f),
                        fontSize = 13.5.sp
                    )
                }
            }
        }

        Spacer(Modifier.width(10.dp))

        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.linearGradient(listOf(AccentPink, AccentPink.copy(alpha = 0.7f)))
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    onQueryChange(localText)
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Filter",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun CreatorStoriesRow(
    navController: NavController,
    userFollow:  List<UserFollow>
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
        modifier = Modifier.width(64.dp)
    ) {
        Box(
            modifier = Modifier.size(64.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .border(
                        width = 2.dp,
                        brush = if (hasNewUpload) {
                            Brush.linearGradient(gradient)
                        } else {
                            SolidColor(Color.White.copy(alpha = 0.10f))
                        },
                        shape = CircleShape
                    )
                    .padding(2.5.dp)
                    .clip(CircleShape)
                    .background(BgDark)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        navController.navigate(Screen.ProfilePackScreen(
                            userFollow.id,
                            userFollow.name,
                            userFollow.image,
                            )
                        )
                    }
            )

            Box(
                modifier = Modifier
                    .size(55.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(gradient.map { it.copy(alpha = 0.22f) })
                    ),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = userFollow.image,
                    contentDescription = userFollow.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(55.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, Color.White.copy(alpha = 0.6f), CircleShape)
                )
            }

            if (hasNewUpload) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(BgDark)
                        .padding(2.5.dp)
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
    LazyRow(
        contentPadding = PaddingValues(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(categories) { category ->
            CategoryCard(
                navController = navController,
                category = category,
            )
        }
    }
}

@Composable
private fun CategoryCard(
    navController: NavController,
    category: Category,
) {
    Row(
        modifier = Modifier
            .width(178.dp)
            .height(76.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(SurfaceCard)
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.06f),
                shape = RoundedCornerShape(18.dp)
            )
            .clickable{
                navController.navigate(Screen.PackDetailScreen(
                    category = category.id,
                    title = category.title
                ))
            }
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(Color(0xFFE85D8A), Color(0xFFE8536E)))),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = category.image,
                contentDescription = category.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, Color.White.copy(alpha = 0.6f), CircleShape)
            )
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = category.title,
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.1).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = "${category.packs} packs",
                color = TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal
            )
        }
    }
}


@Composable
private fun SectionHeader(eyebrow: String, title: String, showSeeAll: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Column {
            Text(
                text = eyebrow,
                color = AccentPink,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.2.sp
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = title,
                color = TextPrimary,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp
            )
        }
        if (showSeeAll) {
            Text(
                text = "See All",
                color = TextSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { /* TODO: navigate to full popular list */ }
            )
        }
    }
}



@Composable
private fun EmptyFollowingState() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 12.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(SurfaceCard)
            .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(18.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(AccentPink.copy(alpha = 0.25f), AccentPink.copy(alpha = 0.1f))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.PersonAddAlt,
                contentDescription = null,
                tint = AccentPink,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "You don't have followers yet",
                color = TextPrimary,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = "Follow creators to see their stories here",
                color = TextSecondary.copy(alpha = 0.7f),
                fontSize = 11.5.sp
            )
        }
    }
}

