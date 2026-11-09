package com.anime.live_wallpapershd.screens.dashboard.sticker

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.paging.compose.collectAsLazyPagingItems
import coil3.compose.AsyncImage
import com.anime.live_wallpapershd.component.ProfileHeaderShimmer
import com.anime.live_wallpapershd.component.StickerPackCard
import com.anime.live_wallpapershd.component.stickerPackPagingItems
import com.anime.live_wallpapershd.data.model.StickerPack
import com.anime.live_wallpapershd.screens.dashboard.DialogLogin
import com.anime.live_wallpapershd.screens.dashboard.viewmodel.ProfilePackViewModel
import com.anime.live_wallpapershd.ui.theme.AppColors
import com.pixplicity.easyprefs.library.Prefs
import org.koin.androidx.compose.koinViewModel

@Composable
fun ProfilePackScreen(
    navController: NavController,
    viewModel: ProfilePackViewModel = koinViewModel(),
    userId: Int,
    userName: String,
    avatar: String,
    publisher: String? = null
) {
    val myPacks = viewModel.userPacks.collectAsLazyPagingItems()

    LaunchedEffect(userId) {
        viewModel.getMe(userId)
        viewModel.setUserId(userId)
        viewModel.fetchFollowStatus(userId)
    }

    val packs: String by viewModel.packs.observeAsState(initial = "")
    val followers: String by viewModel.followers.observeAsState(initial = "")
    val following: String by viewModel.following.observeAsState(initial = "")
    val isFollowing: Boolean by viewModel.isFollowing.observeAsState(initial = false)
    val isFollowLoading: Boolean by viewModel.isFollowLoading.observeAsState(initial = false)
    val isMeLoading: Boolean by viewModel.isMeLoading.observeAsState(initial = false)

    var showLoginDialog by rememberSaveable { mutableStateOf(false) }
    DialogLogin(
        show = showLoginDialog,
        onDismiss = {
            showLoginDialog = false
        },
    )

    Scaffold(
        containerColor = AppColors.BgDark,
        topBar = {
            StickerTopBar(
                navController = navController,
                pageName = "Profile"
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            item {
                if (isMeLoading) {
                    ProfileHeaderShimmer()
                } else {
                    ProfileHeader(
                        userId = userId,
                        packs = packs,
                        followers = followers,
                        following = following,
                        userName = userName,
                        avatar = avatar,
                        publisher = publisher,
                        isFollowing = isFollowing,
                        isFollowLoading = isFollowLoading,
                        onFollowClick = {
                            if (Prefs.getBoolean("LOGGED")) {
                                viewModel.doFollow(userId)
                            } else {
                                showLoginDialog = true
                            }
                        },
                    )
                }
                Spacer(Modifier.height(28.dp))
                ProfileSectionHeader(eyebrow = "CREATED BY ${userName.uppercase()}", title = "Sticker Packs")
                Spacer(Modifier.height(16.dp))
            }

            stickerPackPagingItems(data = myPacks) {
                StickerPackCard(
                    navController = navController,
                    pack = it as StickerPack,
                )
                Spacer(Modifier.height(14.dp))
            }
        }
    }
}

private val profileGradients = listOf(
    listOf(Color(0xFFFF6FA0), Color(0xFFFF9E7A)),
    listOf(Color(0xFF6F8CFF), Color(0xFF7CE0FF)),
    listOf(Color(0xFFFFC46F), Color(0xFFFF8A6F)),
    listOf(Color(0xFF6FFFC4), Color(0xFF6FD8FF)),
    listOf(Color(0xFFB16FFF), Color(0xFFFF6FE0)),
    listOf(Color(0xFFFF8A6F), Color(0xFFFFD86F))
)

@Composable
private fun ProfileHeader(
    userId: Int,
    packs: String,
    followers: String,
    following: String,
    userName: String,
    avatar: String,
    publisher: String? = null,
    isFollowing: Boolean,
    isFollowLoading: Boolean,
    onFollowClick: () -> Unit
) {
    val gradient = remember(userId) {
        profileGradients[kotlin.math.abs(userId.hashCode()) % profileGradients.size]
    }

    Box(modifier = Modifier.fillMaxWidth()) {
        // Banner glow mengikuti warna user
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            gradient[0].copy(alpha = 0.40f),
                            gradient[1].copy(alpha = 0.12f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(top = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Avatar dengan ring gradien
            Box(
                modifier = Modifier.size(108.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .border(
                            3.dp,
                            Brush.sweepGradient(gradient + gradient.first()),
                            CircleShape
                        )
                )
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(gradient.map { it.copy(alpha = 0.3f) }))
                ) {
                    AsyncImage(
                        model = avatar,
                        contentDescription = userName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = userName,
                color = AppColors.TextPrimary,
                fontWeight = FontWeight.Black,
                fontSize = 24.sp,
                letterSpacing = (-0.5).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )

            if (!publisher.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(AppColors.SurfaceCardAlt)
                        .border(1.dp, AppColors.divider, RoundedCornerShape(50))
                        .padding(horizontal = 14.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = publisher,
                        color = AppColors.TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // Kartu statistik
            val statShape = RoundedCornerShape(22.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(statShape)
                    .background(AppColors.SurfaceCard)
                    .border(1.dp, AppColors.divider, statShape)
                    .padding(vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatCell(packs.ifEmpty { "0" }, "packs")
                StatDivider()
                StatCell(followers.ifEmpty { "0" }, "followers")
                StatDivider()
                StatCell(following.ifEmpty { "0" }, "following")
            }

            Spacer(Modifier.height(16.dp))

            FollowButton(
                gradient = gradient,
                isFollowing = isFollowing,
                isLoading = isFollowLoading,
                onClick = onFollowClick
            )
        }
    }
}

@Composable
private fun RowScope.StatCell(count: String, title: String) {
    Box(
        modifier = Modifier.weight(1f),
        contentAlignment = Alignment.Center
    ) {
        ProfileCount(count, title)
    }
}

@Composable
private fun StatDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(30.dp)
            .background(AppColors.divider)
    )
}

@Composable
private fun FollowButton(
    gradient: List<Color>,
    isFollowing: Boolean,
    isLoading: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    val bg = if (isFollowing) {
        Modifier
            .background(AppColors.SurfaceCard, shape)
            .border(1.2.dp, AppColors.divider, shape)
    } else {
        Modifier.background(Brush.linearGradient(listOf(AppColors.AccentPink, AppColors.AccentOrange)), shape)
    }

    Button(
        onClick = onClick,
        enabled = !isLoading,
        shape = shape,
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = if (isFollowing) AppColors.TextPrimary else Color.White,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = (if (isFollowing) AppColors.TextPrimary else Color.White).copy(alpha = 0.7f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .then(bg)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = if (isFollowing) AppColors.TextPrimary else Color.White,
                strokeWidth = 2.dp,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(10.dp))
        }
        Text(
            text = when {
                isLoading -> "Loading..."
                isFollowing -> "Unfollow"
                else -> "Follow"
            },
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ProfileSectionHeader(eyebrow: String, title: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(36.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(AppColors.AccentPink, AppColors.AccentPink.copy(alpha = 0.2f))
                    )
                )
        )
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                text = eyebrow,
                color = AppColors.AccentPink,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.4.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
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
fun ProfileCount(
    count: String,
    title: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = count,
            fontSize = 20.sp,
            color = AppColors.TextPrimary,
            fontWeight = FontWeight.Black
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = title,
            color = AppColors.TextSecondary,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Medium
        )
    }
}