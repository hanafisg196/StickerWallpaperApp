package com.anime.live_wallpapershd.component

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.anime.live_wallpapershd.data.model.FavoritePack
import com.anime.live_wallpapershd.data.model.StickerPack
import com.anime.live_wallpapershd.navigation.Screen
import com.anime.live_wallpapershd.ui.theme.AppColors.AccentBlue
import com.anime.live_wallpapershd.ui.theme.AppColors.AccentPink
import com.anime.live_wallpapershd.ui.theme.AppColors.AccentTeal
import com.anime.live_wallpapershd.ui.theme.AppColors.SurfaceCard
import com.anime.live_wallpapershd.ui.theme.AppColors.SurfaceCardAlt
import com.anime.live_wallpapershd.ui.theme.AppColors.TextPrimary
import com.anime.live_wallpapershd.ui.theme.AppColors.TextSecondary
import com.anime.live_wallpapershd.utils.AdManager
import com.anime.live_wallpapershd.utils.FavoriteManager


@Composable
fun StickerPackCard(
    navController: NavController,
    pack: StickerPack,
) {
    val context = LocalContext.current
    val activity = context as Activity
    val favoritePack = remember(pack.identifier) {
        FavoritePack(
            id = pack.identifier,
            title = pack.name,
            username = pack.user,
            thumbnails = pack.stickers.take(6).map { it.imageFileThumb },
            downloads = pack.downloads,
            size = pack.size,
            createdAgo = pack.created
        )
    }

    var isFavorite by rememberSaveable(pack.identifier) {
        mutableStateOf(FavoriteManager.isFavorite(pack.identifier))
    }
    val isPremium = pack.premium == "true"

    Card(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .clickable {
                AdManager.registerClickAndMaybeShowInterstitial(activity)
                navController.navigate(
                    Screen.DetailStickerScreen(pack.identifier)
                )
            },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(AccentBlue, AccentTeal))),
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(pack.trayImageFile)
                                .crossfade(true)
                                .build(),
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }

                    // Badge premium — pojok kanan bawah avatar
                    if (isPremium) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFFC107)) // gold
                                .border(2.dp, SurfaceCard, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.WorkspacePremium,
                                contentDescription = "Premium pack",
                                tint = Color(0xFF7A4E00),
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            pack.name,
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isPremium) {
                            Spacer(Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFFFC107).copy(alpha = 0.18f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    "Premium",
                                    color = Color(0xFFB8860B),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(pack.user, color = TextSecondary, fontSize = 13.sp)
                    }
                }
                IconButton(
                    onClick = {
                        if (pack.identifier != 0) {
                            isFavorite = FavoriteManager.toggleFavorite(favoritePack)
                        }
                    }
                ) {
                    Icon(
                        if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Add to favorite",
                        tint = if (isFavorite) AccentPink else TextSecondary
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(pack.stickers.take(6)) { thumb ->
                    AsyncImage(
                        model = thumb.imageFileThumb,
                        contentDescription = null,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(Modifier, thickness = 1.dp, color = SurfaceCardAlt)
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatItem(Icons.Filled.Download, pack.downloads)
                StatItem(Icons.Filled.Refresh, pack.size)
                StatItem(Icons.Filled.Schedule, pack.created)
                Icon(
                    Icons.Filled.MoreVert,
                    contentDescription = "Lainnya",
                    tint = TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
@Composable
 fun StatItem(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(4.dp))
        Text(text, color = TextSecondary, fontSize = 12.sp)
    }
}