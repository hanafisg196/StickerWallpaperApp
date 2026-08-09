package com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.sticker

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.paging.compose.collectAsLazyPagingItems
import coil3.compose.AsyncImage
import com.animestickerappforwhatsapp.anime_sticker.component.ProfileHeaderShimmer
import com.animestickerappforwhatsapp.anime_sticker.component.StickerPackCard
import com.animestickerappforwhatsapp.anime_sticker.component.stickerPackPagingItems
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel.ProfilePackViewModel
import com.animestickerappforwhatsapp.anime_sticker.ui.theme.AppColors
import com.google.firebase.events.Publisher
import com.pixplicity.easyprefs.library.Prefs
import org.koin.androidx.compose.koinViewModel
import kotlin.text.toInt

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
        containerColor = Color.Transparent,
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
                .padding(padding)
                .background(AppColors.BgDark),
            contentPadding = PaddingValues(
                bottom = 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (isMeLoading){
                item {
                    ProfileHeaderShimmer()
                }
            } else {
                item {
                    ProfileHeader(
                        packs = packs,
                        followers = followers,
                        following = following,
                        userName = userName,
                        avatar = avatar,
                        publisher = publisher,
                        isFollowing = isFollowing,
                        isFollowLoading = isFollowLoading,
                        onFollowClick = {
                            if (Prefs.getBoolean("LOGGED")){
                                viewModel.doFollow(userId)
                            } else {
                                showLoginDialog = true
                            } },
                    )
                }
            }

            stickerPackPagingItems(data = myPacks) {
                StickerPackCard(
                    navController = navController,
                    pack = it as com.animestickerappforwhatsapp.anime_sticker.data.model.StickerPack,
                )
                Spacer(Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun ProfileHeader(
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

    Column(
        modifier = Modifier.padding(horizontal = 16.dp)
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically,
        ) {

            AsyncImage(
                model = avatar,
                contentDescription = null,
                modifier = Modifier
                    .size(90.dp)
                    .clip(CircleShape)
                    .border(2.dp, Color.Gray, CircleShape)
            )

            Spacer(Modifier.width(18.dp))

            Column {
                Text(
                    userName,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 18.sp
                )

                Spacer(Modifier.height(18.dp))

                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ProfileCount(
                        packs.ifEmpty { "0" },
                        "packs"
                    )

                    ProfileCount(
                        followers.ifEmpty { "0" },
                        "followers"
                    )

                    ProfileCount(
                        following.ifEmpty { "0" },
                        "following"
                    )
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF202026)
        ) {
            if (publisher != null) {
                Text(
                    publisher,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        Button(
            onClick = onFollowClick,
            enabled = !isFollowLoading,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(
                when {
                    isFollowLoading -> "Loading..."
                    isFollowing -> "Unfollow"
                    else -> "Follow"
                }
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
            count,
            fontSize = 18.sp,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )

        Text(
            title,
            color = Color.Gray
        )
    }
}