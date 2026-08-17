package com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.sticker

import android.util.Log
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.paging.compose.collectAsLazyPagingItems
import coil3.compose.AsyncImage
import com.animestickerappforwhatsapp.anime_sticker.component.FavoritePackCard
import com.animestickerappforwhatsapp.anime_sticker.component.StickerPackCard
import com.animestickerappforwhatsapp.anime_sticker.component.stickerPackPagingItems
import com.animestickerappforwhatsapp.anime_sticker.data.model.FavoritePack
import com.animestickerappforwhatsapp.anime_sticker.helper.PrefManagerCompat
import com.animestickerappforwhatsapp.anime_sticker.navigation.Screen
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.DialogLogin
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel.MainViewModel
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel.ProfilePackViewModel
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel.UserProfileViewModel
import com.animestickerappforwhatsapp.anime_sticker.ui.theme.AppColors
import com.animestickerappforwhatsapp.anime_sticker.utils.FavoriteManager
import com.pixplicity.easyprefs.library.Prefs
import org.koin.androidx.compose.koinViewModel

private val BrandGradient = Brush.linearGradient(listOf(Color(0xFF6F8CFF), Color(0xFFB16FFF)))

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
    Log.d("following", following)
    Log.d("followers", followers)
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (isLoggedIn){
                ProfileTopBar(
                    onStatsClick = { /* TODO: open stats/insights */ },
                    onUploadPack = {  navController.navigate(Screen.UploadScreen) },
                    onSettingsClick = { /* TODO: open settings */ },
                    onLogoutClick = { showLogoutDialog = true }
                )
            }
            if (isLoggedIn) {
                ThreadsStyleProfile(
                    navController = navController,
                    name = prefManager.getString("NAME_USER").ifBlank { "User" },
                    username = prefManager.getString("USERN_USER").ifBlank { "username" },
                    avatarUrl = prefManager.getString("IMAGE_USER").ifBlank { null },
                    bio = "Anime sticker creator",
                    followersCount = followers,
                    followingCount = following,
                    onEditClick = { /* TODO: navigate to edit profile */ },
                    onShareClick = { /* TODO: share profile link */ }
                )
            } else {
                Spacer(Modifier.height(12.dp))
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

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Log out?") },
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
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {

            TopBarIcon(
                icon = Icons.Default.CheckCircle,
                contentDescription = "Stats",
                onClick = onStatsClick
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                TopBarIcon(
                    icon = Icons.Default.Upload,
                    contentDescription = "Upload Pack",
                    onClick = onUploadPack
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
                        shape = RoundedCornerShape(14.dp)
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
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(AppColors.SurfaceCard.copy(alpha = 0.6f)),
        contentAlignment = Alignment.Center
    ) {
        IconButton(onClick = onClick) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = AppColors.TextPrimary,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

@Composable
private fun ThreadsStyleProfile(
    navController: NavController,
    name: String,
    username: String,
    avatarUrl: String?,
    bio: String,
    followersCount: String,
    followingCount: String,
    onEditClick: () -> Unit,
    onShareClick: () -> Unit = {}
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    color = AppColors.TextPrimary,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "@$username",
                    color = AppColors.TextSecondary,
                    fontSize = 13.sp
                )
            }

            Spacer(Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .size(74.dp)
                    .clip(CircleShape)
                    .background(BrandGradient)
                    .padding(3.dp)
                    .clip(CircleShape)
                    .background(AppColors.BgDark)
                    .padding(3.dp)
                    .clip(CircleShape)
                    .background(
                        if (avatarUrl == null) BrandGradient else Brush.linearGradient(
                            listOf(AppColors.SurfaceCard, AppColors.SurfaceCard)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (avatarUrl != null) {
                    AsyncImage(
                        model = avatarUrl,
                        contentDescription = name,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                } else {
                    Text(
                        text = name.take(1).uppercase(),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp
                    )
                }
            }
        }
        Row(
            modifier = Modifier.padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            StatPill(count = followersCount, label = "followers")
            StatPill(count = followingCount, label = "following")
        }

        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
//            Button(
//                onClick = onEditClick,
//                modifier = Modifier.weight(1f).height(42.dp),
//                shape = RoundedCornerShape(10.dp),
//                colors = ButtonDefaults.buttonColors(
//                    containerColor = AppColors.AccentPink,
//                    contentColor = Color.White
//                )
//            ) {
//                Text("Edit profile", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
//            }
        }

        Spacer(Modifier.height(22.dp))
        ProfileTabs(
            navController = navController
        )

    }
}

@Composable
private fun StatPill(count: String, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = count,
            color = AppColors.TextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            color = AppColors.TextSecondary,
            fontSize = 12.5.sp
        )
    }
}

@Composable
private fun ProfileTabs(
    navController: NavController
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Packs" to Icons.Default.Apps, "Favorite" to Icons.Default.Favorite)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .background(AppColors.SurfaceCard.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .padding(4.dp)
    ) {
        tabs.forEachIndexed { index, (title, icon) ->
            val isSelected = selectedTab == index
            val bgColor by animateColorAsState(
                targetValue = if (isSelected) AppColors.SurfaceCard else Color.Transparent,
                label = "tabBg"
            )
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(bgColor)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { selectedTab = index }
                    )
                    .padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isSelected) AppColors.AccentPink else AppColors.TextSecondary,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = title,
                    color = if (isSelected) AppColors.TextPrimary else AppColors.TextSecondary,
                    fontSize = 12.5.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                )
            }
        }
    }

    Spacer(Modifier.height(4.dp))

    when (selectedTab) {
        0 -> MyContent(
            navController = navController
        )
        1 -> FavoriteContent(navController)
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
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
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
        Text(
            text = "Profile",
            color = AppColors.TextSecondary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 1.5.sp
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = "Your Profile",
            color = AppColors.TextPrimary,
            fontSize = 28.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = (-0.5).sp
        )
    }
}

@Composable
private fun MyContent(
    navController: NavController,
    viewModel: UserProfileViewModel  = koinViewModel()
)
{
    val myPacks = viewModel.myPacks.collectAsLazyPagingItems()
    Scaffold(
        containerColor = AppColors.BgDark,
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            stickerPackPagingItems(data = myPacks) {
                StickerPackCard(
                    navController = navController,
                    pack = it as com.animestickerappforwhatsapp.anime_sticker.data.model.StickerPack
                )
                Spacer(Modifier.height(14.dp))
            }
        }
    }
}


@Composable
fun NotLoggedInCard(onGoogleClick: () -> Unit) {
    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(AppColors.SurfaceCard)
                .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(24.dp))
                .padding(vertical = 36.dp, horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.06f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Lock,
                    contentDescription = null,
                    tint = AppColors.TextSecondary,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(Modifier.height(20.dp))
            Text(
                "You're not logged in",
                color = AppColors.TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(7.dp))
            Text(
                "Log in to save packs, follow creators,\nand sync your profile",
                color = AppColors.TextSecondary.copy(alpha = 0.6f),
                fontSize = 12.5.sp,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp
            )
            Spacer(Modifier.height(26.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White)
                    .clickable { onGoogleClick() }
                    .padding(vertical = 13.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("G", color = Color(0xFF4285F4), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(9.dp))
                Text(
                    "Continue with Google",
                    color = Color(0xFF1F1F1F),
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}