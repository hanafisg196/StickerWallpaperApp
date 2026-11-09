package com.anime.live_wallpapershd.screens.dashboard.sticker

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import coil3.compose.AsyncImage
import com.anime.live_wallpapershd.component.FavoritePackCard
import com.anime.live_wallpapershd.component.StickerPackCard
import com.anime.live_wallpapershd.component.stickerPackPagingItems
import com.anime.live_wallpapershd.data.model.FavoritePack
import com.anime.live_wallpapershd.data.model.StickerPack
import com.anime.live_wallpapershd.helper.PrefManagerCompat
import com.anime.live_wallpapershd.navigation.Screen
import com.anime.live_wallpapershd.screens.dashboard.DialogLogin
import com.anime.live_wallpapershd.screens.dashboard.viewmodel.MainViewModel
import com.anime.live_wallpapershd.screens.dashboard.viewmodel.ProfilePackViewModel
import com.anime.live_wallpapershd.screens.dashboard.viewmodel.UserProfileViewModel
import com.anime.live_wallpapershd.ui.theme.AppColors
import com.anime.live_wallpapershd.utils.FavoriteManager
import com.pixplicity.easyprefs.library.Prefs
import org.koin.androidx.compose.koinViewModel

// AppColors memakai getter @Composable, jadi ini juga harus @Composable get()
private val BrandColors: List<Color>
    @Composable get() = listOf(AppColors.AccentPink, AppColors.AccentOrange)

private val BrandGradient: Brush
    @Composable get() = Brush.linearGradient(BrandColors)

@Composable
fun UserProfileScreen(
    navController: NavController,
    viewModel: ProfilePackViewModel = koinViewModel(),
    mainViewModel: MainViewModel = koinViewModel()
) {
    val userId = Prefs.getInt("ID_USER")
    LaunchedEffect(userId) {
        viewModel.getMe(userId)
        viewModel.setUserId(userId)
    }
    val followers: String by viewModel.followers.observeAsState(initial = "0")
    val following: String by viewModel.following.observeAsState(initial = "0")

    val context = LocalContext.current
    val prefManager = remember { PrefManagerCompat(context) }
    var isLoggedIn by rememberSaveable {
        mutableStateOf(prefManager.isLoggedIn())
    }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showLoginDialog by rememberSaveable { mutableStateOf(false) }

    DialogLogin(
        show = showLoginDialog,
        onDismiss = {
            showLoginDialog = false
        },
        onLoginFinished = {
            mainViewModel.onLoginSuccess()
            isLoggedIn = true
            showLoginDialog = false
        }
    )

    Scaffold(containerColor = AppColors.BgDark) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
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

            Column(modifier = Modifier.fillMaxSize()) {
                if (isLoggedIn) {
                    ProfileTopBar(
                        onStatsClick = { /* TODO: open stats/insights */ },
                        onUploadPack = { navController.navigate(Screen.UploadScreen) },
                        onSettingsClick = { /* TODO: open settings */ },
                        onLogoutClick = { showLogoutDialog = true }
                    )
                    ProfileContent(
                        modifier = Modifier.weight(1f),
                        navController = navController,
                        name = prefManager.getString("NAME_USER").ifBlank { "User" },
                        username = prefManager.getString("USERN_USER").ifBlank { "username" },
                        avatarUrl = prefManager.getString("IMAGE_USER").ifBlank { null },
                        bio = "Anime sticker creator",
                        followersCount = followers,
                        followingCount = following
                    )
                } else {
                    Spacer(Modifier.height(16.dp))
                    ProfileHeader()
                    Spacer(Modifier.height(20.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        NotLoggedInCard(onGoogleClick = {
                            showLoginDialog = true
                        })
                    }
                }
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            shape = RoundedCornerShape(24.dp),
            title = { Text("Log out?", fontWeight = FontWeight.Bold) },
            text = { Text("You'll need to log in again to save packs and follow creators.") },
            confirmButton = {
                TextButton(onClick = {
                    mainViewModel.onLogout()
                    isLoggedIn = false
                    showLogoutDialog = false
                }) {
                    Text("Log out", color = AppColors.AccentPink, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel", color = AppColors.TextSecondary)
                }
            },
            containerColor = AppColors.SurfaceCard,
            titleContentColor = AppColors.TextPrimary,
            textContentColor = AppColors.TextSecondary
        )
    }
}

@Composable
private fun ProfileTopBar(
    onStatsClick: () -> Unit,
    onUploadPack: () -> Unit,
    onSettingsClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        TopBarIcon(
            icon = Icons.Default.CheckCircle,
            contentDescription = "Stats",
            onClick = onStatsClick
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TopBarIcon(
                icon = Icons.Default.Upload,
                contentDescription = "Upload Pack",
                onClick = onUploadPack,
                highlighted = true
            )

            Box {
                TopBarIcon(
                    icon = Icons.Default.Settings,
                    contentDescription = "Settings",
                    onClick = { showMenu = true }
                )

                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false },
                    containerColor = AppColors.SurfaceCard,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    DropdownMenuItem(
                        text = { Text("Settings", color = AppColors.TextPrimary) },
                        onClick = {
                            showMenu = false
                            onSettingsClick()
                        }
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                "Log out",
                                color = AppColors.AccentPink,
                                fontWeight = FontWeight.SemiBold
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Logout,
                                contentDescription = null,
                                tint = AppColors.AccentPink,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        onClick = {
                            showMenu = false
                            onLogoutClick()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TopBarIcon(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    highlighted: Boolean = false
) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .then(
                if (highlighted) Modifier.background(BrandGradient)
                else Modifier
                    .background(AppColors.SurfaceCard.copy(alpha = 0.7f))
                    .border(1.dp, AppColors.divider, CircleShape)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (highlighted) Color.White else AppColors.TextPrimary,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun ProfileContent(
    modifier: Modifier = Modifier,
    navController: NavController,
    name: String,
    username: String,
    avatarUrl: String?,
    bio: String,
    followersCount: String,
    followingCount: String
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Avatar dengan ring gradien
            Box(
                modifier = Modifier.size(104.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .border(
                            3.dp,
                            Brush.sweepGradient(BrandColors + BrandColors.first()),
                            CircleShape
                        )
                )
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .clip(CircleShape)
                        .background(if (avatarUrl == null) BrandGradient else Brush.linearGradient(listOf(AppColors.SurfaceCard, AppColors.SurfaceCard))),
                    contentAlignment = Alignment.Center
                ) {
                    if (avatarUrl != null) {
                        AsyncImage(
                            model = avatarUrl,
                            contentDescription = name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = name.take(1).uppercase(),
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 34.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = name,
                color = AppColors.TextPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-0.5).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "@$username",
                color = AppColors.AccentPink,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = bio,
                color = AppColors.TextSecondary,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(18.dp))

            val statShape = RoundedCornerShape(20.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(statShape)
                    .background(AppColors.SurfaceCard)
                    .border(1.dp, AppColors.divider, statShape)
                    .padding(vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatCell(followersCount.ifEmpty { "0" }, "followers")
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(28.dp)
                        .background(AppColors.divider)
                )
                StatCell(followingCount.ifEmpty { "0" }, "following")
            }
        }

        Spacer(Modifier.height(20.dp))

        ProfileTabs(
            modifier = Modifier.weight(1f),
            navController = navController
        )
    }
}

@Composable
private fun RowScope.StatCell(count: String, label: String) {
    Column(
        modifier = Modifier.weight(1f),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = count,
            color = AppColors.TextPrimary,
            fontSize = 19.sp,
            fontWeight = FontWeight.Black
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            color = AppColors.TextSecondary,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun ProfileTabs(
    modifier: Modifier = Modifier,
    navController: NavController
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Packs" to Icons.Default.Apps, "Favorite" to Icons.Default.Favorite)
    val trackShape = RoundedCornerShape(16.dp)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .clip(trackShape)
                .background(AppColors.SurfaceCard.copy(alpha = 0.5f))
                .border(1.dp, AppColors.divider, trackShape)
                .padding(4.dp)
        ) {
            tabs.forEachIndexed { index, (title, icon) ->
                val isSelected = selectedTab == index
                val bgColor by animateColorAsState(
                    targetValue = if (isSelected) AppColors.SurfaceCard else Color.Transparent,
                    label = "tabBg"
                )
                val borderColor by animateColorAsState(
                    targetValue = if (isSelected) AppColors.AccentPink.copy(alpha = 0.45f) else Color.Transparent,
                    label = "tabBorder"
                )
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(bgColor)
                        .border(1.dp, borderColor, RoundedCornerShape(12.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { selectedTab = index }
                        )
                        .padding(vertical = 11.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isSelected) AppColors.AccentPink else AppColors.TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = title,
                        color = if (isSelected) AppColors.TextPrimary else AppColors.TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Box(modifier = Modifier.weight(1f)) {
            when (selectedTab) {
                0 -> MyContent(navController = navController)
                1 -> FavoriteContent(navController)
            }
        }
    }
}

@Composable
fun FavoriteContent(
    navController: NavController
) {
    val favorites = remember {
        mutableStateListOf<FavoritePack>().apply {
            addAll(FavoriteManager.getAllFavorites())
        }
    }

    if (favorites.isEmpty()) {
        EmptyBlock(
            icon = Icons.Default.Favorite,
            title = "No favorites yet",
            subtitle = "Tap the heart on a pack to save it here"
        )
        return
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(
            items = favorites,
            key = { it.id }
        ) { pack ->
            FavoritePackCard(
                pack = pack,
                onClick = {
                },
                onRemove = {
                    FavoriteManager.toggleFavorite(pack)
                    favorites.remove(pack)
                }
            )
        }
    }
}

@Composable
private fun ProfileHeader() {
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
                text = "PROFILE",
                color = AppColors.TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.sp
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Your Profile",
            style = TextStyle(
                brush = Brush.linearGradient(
                    listOf(AppColors.AccentPink, AppColors.AccentOrange, AppColors.TextPrimary)
                ),
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-1).sp
            )
        )
    }
}

@Composable
private fun MyContent(
    navController: NavController,
    viewModel: UserProfileViewModel = koinViewModel()
) {
    val myPacks = viewModel.myPacks.collectAsLazyPagingItems()
    val isEmpty = myPacks.loadState.refresh is LoadState.NotLoading && myPacks.itemCount == 0

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        if (isEmpty) {
            item {
                EmptyBlock(
                    icon = Icons.Default.Upload,
                    title = "No packs yet",
                    subtitle = "Tap the upload button to create your first sticker pack"
                )
            }
        } else {
            stickerPackPagingItems(data = myPacks) {
                StickerPackCard(
                    navController = navController,
                    pack = it as StickerPack
                )
                Spacer(Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun EmptyBlock(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        listOf(AppColors.AccentPink.copy(alpha = 0.12f), AppColors.SurfaceCard)
                    )
                )
                .border(1.dp, AppColors.AccentPink.copy(alpha = 0.2f), shape)
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(BrandGradient),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = title,
                color = AppColors.TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                color = AppColors.TextSecondary,
                fontSize = 12.5.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun NotLoggedInCard(onGoogleClick: () -> Unit) {
    val shape = RoundedCornerShape(28.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        listOf(AppColors.AccentPink.copy(alpha = 0.14f), AppColors.SurfaceCard)
                    )
                )
                .border(1.dp, AppColors.divider, shape)
                .padding(vertical = 36.dp, horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(BrandGradient),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Lock,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(Modifier.height(20.dp))
            Text(
                "You're not logged in",
                color = AppColors.TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Log in to save packs, follow creators,\nand sync your profile",
                color = AppColors.TextSecondary,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                lineHeight = 19.sp
            )
            Spacer(Modifier.height(28.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .clickable { onGoogleClick() }
                    .padding(vertical = 14.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("G", color = Color(0xFF4285F4), fontSize = 17.sp, fontWeight = FontWeight.Black)
                Spacer(Modifier.width(10.dp))
                Text(
                    "Continue with Google",
                    color = Color(0xFF1F1F1F),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}