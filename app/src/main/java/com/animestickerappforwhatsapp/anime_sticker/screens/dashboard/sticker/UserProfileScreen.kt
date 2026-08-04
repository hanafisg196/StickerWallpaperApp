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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.SafetyCheck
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.paging.compose.collectAsLazyPagingItems
import coil3.compose.AsyncImage
import com.animestickerappforwhatsapp.anime_sticker.component.StickerPackCard
import com.animestickerappforwhatsapp.anime_sticker.component.stickerPackPagingItems
import com.animestickerappforwhatsapp.anime_sticker.helper.PrefManagerCompat
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel.UserProfileViewModel
import com.animestickerappforwhatsapp.anime_sticker.ui.theme.AppColors
import org.koin.androidx.compose.koinViewModel

@Composable
fun UserProfileScreen(
    navController: NavController,
) {

    val context = LocalContext.current
    val prefManager = remember { PrefManagerCompat(context) }
    var isLoggedIn by rememberSaveable {
        mutableStateOf(prefManager.isLoggedIn())
    }
    var showLogoutDialog by remember { mutableStateOf(false) }

    Scaffold(containerColor = AppColors.BgDark) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            ProfileTopBar(
                onStatsClick = { /* TODO: open stats/insights */ },
                onSearchClick = { /* TODO: open search */ },
                onInstagramClick = { /* TODO: open instagram badge/link */ },
                onSettingsClick = { /* TODO: open settings */ },
                onLogoutClick = { showLogoutDialog = true }
            )

            if (isLoggedIn) {
                ThreadsStyleProfile(
                    navController = navController,
                    name = prefManager.getString("NAME_USER").ifBlank { "User" },
                    username = prefManager.getString("USERN_USER").ifBlank { "username" },
                    avatarUrl = prefManager.getString("IMAGE_USER").ifBlank { null },
                    bio = "Anime sticker creator",
                    followersCount = 0,
                    onEditClick = { /* TODO: navigate to edit profile */ },
                    onShareClick = { /* TODO: share profile link */ }
                )
            } else {
                Spacer(Modifier.height(12.dp))
                ProfileHeader()
                Spacer(Modifier.height(20.dp))
                LoginScreen(
                    onLoginFinished = { isLoggedIn = true },
                    onOpenPrivacyPolicy = { }
                )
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
                    prefManager.clearSession()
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
    onSearchClick: () -> Unit,
    onInstagramClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onStatsClick) {
            Icon(
                imageVector = Icons.Default.SafetyCheck,
                contentDescription = "Stats",
                tint = AppColors.TextPrimary,
                modifier = Modifier.size(22.dp)
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {

            IconButton(onClick = onInstagramClick) {
                Icon(
                    imageVector = Icons.Default.Upload,
                    contentDescription = "Instagram",
                    tint = AppColors.TextPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }

            Box {
                IconButton(onClick = { showMenu = true }) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings",
                        tint = AppColors.TextPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false },
                    containerColor = AppColors.SurfaceCard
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
private fun ThreadsStyleProfile(
    navController: NavController,
    name: String,
    username: String,
    avatarUrl: String?,
    bio: String,
    followersCount: Int,
    onEditClick: () -> Unit,
    onShareClick: () -> Unit = {}
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    color = AppColors.TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "@$username",
                    color = AppColors.TextSecondary,
                    fontSize = 13.sp
                )
            }

            Spacer(Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF6F8CFF), Color(0xFFB16FFF))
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
                        fontSize = 22.sp
                    )
                }
            }
        }

        // Followers count now sits right under the top row, like the reference layout
        Text(
            text = "$followersCount followers",
            color = AppColors.TextSecondary,
            fontSize = 12.5.sp,
            modifier = Modifier.padding(horizontal = 20.dp)
        )


        Spacer(Modifier.height(12.dp))

        // Edit profile + Share profile, side by side, right after followers count
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ProfileActionButton(
                text = "Edit profile",
                modifier = Modifier.weight(1f),
                onClick = onEditClick
            )
            ProfileActionButton(
                text = "Share profile",
                modifier = Modifier.weight(1f),
                onClick = onShareClick
            )
        }

        Spacer(Modifier.height(16.dp))

        // Bio moved below the edit profile button
        if (bio.isNotBlank()) {
            Text(
                text = bio,
                color = AppColors.TextPrimary,
                fontSize = 13.5.sp,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(Modifier.height(8.dp))
        }

        Row(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Language,
                contentDescription = null,
                tint = AppColors.TextSecondary,
                modifier = Modifier.size(13.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "yourdomain.com",
                color = AppColors.TextSecondary,
                fontSize = 12.sp
            )
        }

        Spacer(Modifier.height(20.dp))

        ProfileTabs(
            navController = navController
        )

    }
}

@Composable
private fun ProfileActionButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.15f),
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = AppColors.TextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun ProfileTabs(
    navController: NavController
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Packs", "Following")

    Row(modifier = Modifier.fillMaxWidth()) {
        tabs.forEachIndexed { index, title ->
            val isSelected = selectedTab == index
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { selectedTab = index }
                    ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    color = if (isSelected) AppColors.TextPrimary else AppColors.TextSecondary,
                    fontSize = 13.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(
                            if (isSelected) AppColors.TextPrimary else Color.Transparent
                        )
                )
            }
        }
    }
    when (selectedTab) {
        0 -> MyContent(
            navController = navController
        )
        1 -> EmptyPacksState()
    }
}

@Composable
private fun EmptyPacksState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 40.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(AppColors.SurfaceCard),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Article,
                contentDescription = null,
                tint = AppColors.AccentPink.copy(alpha = 0.75f),
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = "No packs yet",
            color = AppColors.TextPrimary,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Packs you create will show up here",
            color = AppColors.TextSecondary.copy(alpha = 0.7f),
            fontSize = 11.5.sp
        )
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
            contentPadding = PaddingValues(bottom = 24.dp)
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