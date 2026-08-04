package com.animestickerappforwhatsapp.anime_sticker.screens.dashboard

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage

private val BgDark = Color(0xFF15121F)
private val SurfaceCard = Color(0xFF201C2E)
private val AccentPink = Color(0xFFFF5C8A)
private val TextPrimary = Color(0xFFF5F3FA)
private val TextSecondary = Color(0xFFA9A3BE)

data class WallpaperBanner(
    val title: String,
    val subtitle: String,
    val imageUrl: String,
    val gradient: List<Color> // tetap dipakai buat overlay shadow, bukan background lagi
)

data class WallpaperCategory(
    val label: String,
    val imageUrl: String
)

data class WallpaperTag(
    val label: String
)

data class Wallpaper(
    val title: String,
    val resolution: String,
    val downloads: String,
    val isPremium: Boolean,
    val gradient: List<Color>,
    val categoryIndex: Int = 0,
    val tags: List<String> = emptyList() // buat filter di WallpaperTagRow
)
/* ---------------------------------------------------------
   SAMPLE DATA
--------------------------------------------------------- */
private val wallpaperBanners = listOf(
    WallpaperBanner(
        title = "Koleksi Spesial",
        subtitle = "Wallpaper eksklusif minggu ini",
        imageUrl = "https://picsum.photos/seed/banner1/800/400",
        gradient = listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f))
    ),
    WallpaperBanner(
        title = "Trending Sekarang",
        subtitle = "Paling banyak diunduh",
        imageUrl = "https://picsum.photos/seed/banner2/800/400",
        gradient = listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f))
    )
)

private val wallpaperCategories = listOf(
    WallpaperCategory("Semua", "https://picsum.photos/seed/all/100"),
    WallpaperCategory("Anime", "https://picsum.photos/seed/anime/100"),
    WallpaperCategory("Minimalist", "https://picsum.photos/seed/minimal/100"),
    WallpaperCategory("Dark", "https://picsum.photos/seed/dark/100"),
    WallpaperCategory("Nature", "https://picsum.photos/seed/nature/100"),
    WallpaperCategory("Abstract", "https://picsum.photos/seed/abstract/100")
)
private val sampleWallpapers = listOf(
    Wallpaper("Neon City", "1080x2400", "12.4K", false, listOf(Color(0xFFFF5C8A), Color(0xFF3B2E4A))),
    Wallpaper("Sakura Dream", "1080x2400", "8.9K", true, listOf(Color(0xFFB35C7A), Color(0xFF2E1B3B))),
    Wallpaper("Deep Space", "1440x3200", "21K", false, listOf(Color(0xFF5C7CFF), Color(0xFF15121F))),
    Wallpaper("Misty Forest", "1080x2400", "5.2K", false, listOf(Color(0xFF34D1C5), Color(0xFF1E2E3B))),
    Wallpaper("Golden Hour", "1080x1920", "9.7K", true, listOf(Color(0xFFFFA75C), Color(0xFF3B2E1B))),
    Wallpaper("Mono Lines", "1440x3200", "3.4K", false, listOf(Color(0xFF6D6D6D), Color(0xFF1C1C1C))),
    Wallpaper("Ocean Glow", "1080x2400", "15.1K", false, listOf(Color(0xFF5C7CFF), Color(0xFF34D1C5))),
    Wallpaper("Retro Sunset", "1080x1920", "6.6K", true, listOf(Color(0xFFFF5C8A), Color(0xFFFFA75C)))
)
private val wallpaperTags = listOf(
    WallpaperTag("Trending"),
    WallpaperTag("4K"),
    WallpaperTag("Gelap"),
    WallpaperTag("Pastel"),
    WallpaperTag("Gradient"),
    WallpaperTag("Baru")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WallpaperScreen() {
    var selectedCategory by remember { mutableIntStateOf(0) }
    var selectedTag by remember { mutableIntStateOf(0) }
    Scaffold(
        containerColor = BgDark,
        topBar = { WallpaperTopBar() }
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) { BannerPager() }
            item(span = { GridItemSpan(maxLineSpan) }) { Spacer(Modifier.height(4.dp)) }
            item(span = { GridItemSpan(maxLineSpan) }) {
                WallpaperCategoryRow(
                    selectedIndex = selectedCategory,
                    onSelected = { selectedCategory = it }
                )
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                WallpaperTagRow(
                    selectedTag = selectedTag,
                    onTagToggled = { selectedTag = it }
                )
            }
            item(span = { GridItemSpan(maxLineSpan) }) { Spacer(Modifier.height(4.dp)) }

            items(sampleWallpapers) { wallpaper ->
                WallpaperCard(wallpaper)
            }

            item(span = { GridItemSpan(maxLineSpan) }) { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WallpaperTopBar() {
    CenterAlignedTopAppBar(
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = BgDark,
            titleContentColor = TextPrimary
        ),
        title = {
            Text("100k Wallpapers", fontWeight = FontWeight.SemiBold, fontSize = 20.sp)
        },
        actions = {
            IconButton(onClick = {}) {
                Icon(Icons.Filled.Search, contentDescription = "Cari", tint = TextPrimary)
            }
            IconButton(onClick = {}) {
                Icon(Icons.Filled.Tune, contentDescription = "Filter", tint = TextPrimary)
            }
        }
    )
}

/* ---------------------------------------------------------
   BANNER PAGER — sama persis konsepnya dengan BannerPager
   di HomeScreen: HorizontalPager + dot indicator yang
   melebar saat aktif.
--------------------------------------------------------- */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun BannerPager() {
    val pagerState = rememberPagerState(pageCount = { wallpaperBanners.size })

    Column {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
        ) { page ->
            val banner = wallpaperBanners[page]
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 4.dp)
                    .clip(RoundedCornerShape(28.dp))
            ) {
                AsyncImage(
                    model = banner.imageUrl,
                    contentDescription = banner.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.horizontalGradient(banner.gradient))
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(horizontal = 22.dp)
                ) {
                    Text(
                        banner.title,
                        color = Color.White,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        banner.subtitle,
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 12.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 22.dp)
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(AccentPink),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.ChevronRight, contentDescription = "Lihat", tint = Color.White)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        PagerIndicator(pagerState.currentPage, wallpaperBanners.size)
    }
}

@Composable
private fun PagerIndicator(current: Int, count: Int) {
    Row(
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth()
    ) {
        repeat(count) { index ->
            val selected = index == current
            val width by animateFloatAsState(if (selected) 22f else 7f, label = "dotWidth")
            Box(
                modifier = Modifier
                    .padding(horizontal = 3.dp)
                    .height(7.dp)
                    .width(width.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (selected) AccentPink else TextSecondary.copy(alpha = 0.3f))
            )
        }
    }
}
@Composable
private fun WallpaperCategoryRow(selectedIndex: Int, onSelected: (Int) -> Unit) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(wallpaperCategories.size) { index ->
            val category = wallpaperCategories[index]

            Box(
                modifier = Modifier
                    .width(120.dp)
                    .height(120.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable(onClick = { onSelected(index) })
            ) {
                AsyncImage(
                    model = category.imageUrl,
                    contentDescription = category.label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.55f)
                                ),
                                startY = 100f
                            )
                        )
                )

                Text(
                    category.label,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                )
            }
        }
    }
}

@Composable
private fun WallpaperTagRow(
    selectedTag: Int,
    onTagToggled: (Int) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(wallpaperTags.size) { index ->
            val tag = wallpaperTags[index]

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .border(
                        width = 1.dp,
                        color = SurfaceCard,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable(onClick = { onTagToggled(index) })
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    "#${tag.label}",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal
                )
            }
        }
    }
}

@Composable
private fun WallpaperCard(wallpaper: Wallpaper) {
    var liked by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.62f)
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.verticalGradient(wallpaper.gradient))
    ) {
        // gradient tipis di bawah biar teks kebaca
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f)),
                        startY = 140f
                    )
                )
        )

        if (wallpaper.isPremium) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.Black.copy(alpha = 0.35f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.WorkspacePremium,
                        contentDescription = "Premium",
                        tint = Color(0xFFFFD54A),
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text("PRO", color = Color(0xFFFFD54A), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        IconButton(
            onClick = { liked = !liked },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(2.dp)
        ) {
            Icon(
                if (liked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = "Suka",
                tint = if (liked) AccentPink else Color.White
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp)
        ) {
            Text(
                wallpaper.title,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.Download,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.size(11.dp)
                )
                Spacer(Modifier.width(3.dp))
                Text(
                    wallpaper.downloads,
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 10.sp
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    wallpaper.resolution,
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 10.sp
                )
            }
        }
    }
}