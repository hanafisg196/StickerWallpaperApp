package com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.wallpaper

import androidx.annotation.OptIn
import androidx.compose.foundation.background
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
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.net.toUri
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import kotlinx.coroutines.delay

// =====================================================================================
// MODEL
// =====================================================================================

enum class WallpaperType { IMAGE, VIDEO }

data class WallpaperItem(
    val id: String,
    val type: WallpaperType,
    val url: String,
    val title: String = "",
    val username: String = "@wallpaperku",
    val caption: String = "Wallpaper keren buat kamu ✨"
)

// =====================================================================================
// CONTOH DATA (5 video + 5 gambar). Video contoh publik dari Google (masih aktif per
// pengecekan terbaru). Ganti url ini dengan url video/gambar aslimu, struktur kode
// TIDAK perlu diubah sama sekali.
// =====================================================================================

val sampleWallpapers = listOf(
    WallpaperItem(
        id = "v1", type = WallpaperType.VIDEO,
        url = "https://storage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
        title = "Big Buck Bunny", caption = "Contoh video 1 🎬"
    ),
    WallpaperItem(
        id = "i1", type = WallpaperType.IMAGE,
        url = "https://picsum.photos/id/1015/1080/1920",
        title = "Wallpaper Alam", caption = "Contoh gambar 1 🌄"
    ),
    WallpaperItem(
        id = "v2", type = WallpaperType.VIDEO,
        url = "https://storage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
        title = "Elephants Dream", caption = "Contoh video 2 🎬"
    ),
    WallpaperItem(
        id = "i2", type = WallpaperType.IMAGE,
        url = "https://picsum.photos/id/1025/1080/1920",
        title = "Wallpaper Anjing", caption = "Contoh gambar 2 🐶"
    ),
    WallpaperItem(
        id = "v3", type = WallpaperType.VIDEO,
        url = "https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
        title = "For Bigger Blazes", caption = "Contoh video 3 🎬"
    ),
    WallpaperItem(
        id = "i3", type = WallpaperType.IMAGE,
        url = "https://picsum.photos/id/1035/1080/1920",
        title = "Wallpaper Hutan", caption = "Contoh gambar 3 🌲"
    ),
    WallpaperItem(
        id = "v4", type = WallpaperType.VIDEO,
        url = "https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
        title = "For Bigger Escapes", caption = "Contoh video 4 🎬"
    ),
    WallpaperItem(
        id = "i4", type = WallpaperType.IMAGE,
        url = "https://picsum.photos/id/1043/1080/1920",
        title = "Wallpaper Bunga", caption = "Contoh gambar 4 🌸"
    ),
    WallpaperItem(
        id = "v5", type = WallpaperType.VIDEO,
        url = "https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoyrides.mp4",
        title = "For Bigger Joyrides", caption = "Contoh video 5 🎬"
    ),
    WallpaperItem(
        id = "i5", type = WallpaperType.IMAGE,
        url = "https://picsum.photos/id/1050/1080/1920",
        title = "Wallpaper Gunung", caption = "Contoh gambar 5 ⛰️"
    ),
)

// =====================================================================================
// SCREEN UTAMA — VerticalPager (mirip TikTok / YouTube Shorts)
// =====================================================================================

@Composable
fun WallpaperDetailScrollAbleScreen(
    navController: NavController,
    wallpapers: List<WallpaperItem> = sampleWallpapers
) {
    val pagerState = rememberPagerState(pageCount = { wallpapers.size })

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        VerticalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val item = wallpapers[page]
            // hanya halaman yang sedang aktif & sudah settle yang boleh play videonya
            val isCurrentPage = pagerState.currentPage == page && pagerState.currentPageOffsetFraction == 0f

            Box(modifier = Modifier.fillMaxSize()) {
                when (item.type) {
                    WallpaperType.IMAGE -> WallpaperImagePage(url = item.url)
                    WallpaperType.VIDEO -> WallpaperVideoPage(url = item.url, isPlaying = isCurrentPage)
                }

                // Gradient scrim biar teks kebaca (seperti TikTok)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f)),
                                startY = 550f
                            )
                        )
                )

                WallpaperOverlay(item = item)
            }
        }
    }
}

// =====================================================================================
// PAGE: GAMBAR
// =====================================================================================

@Composable
private fun WallpaperImagePage(url: String) {
    AsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data(url)
            .crossfade(true)
            .build(),
        contentDescription = null,
        modifier = Modifier.fillMaxSize(),
        contentScale = ContentScale.Crop
    )
}

// =====================================================================================
// PAGE: VIDEO (ExoPlayer / Media3) — INI BAGIAN YANG DIPERBAIKI
// =====================================================================================

@OptIn(UnstableApi::class)
@Composable
private fun WallpaperVideoPage(url: String, isPlaying: Boolean) {
    val context = LocalContext.current

    // Player dibuat sekali per url, dan HANYA di-release saat composable ini benar2 hilang
    val exoPlayer = remember(url) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(url.toUri()))
            repeatMode = Player.REPEAT_MODE_ONE
            prepare()
        }
    }

    var isBuffering by remember { mutableStateOf(true) }
    var isMuted by remember { mutableStateOf(false) }
    var showPauseIcon by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }

    // Dengarkan status buffering supaya kita bisa tampilkan loading indicator,
    // bukan layar kosong/hitam yang bikin terlihat seperti "video gak tampil"
    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
            }
        }
        exoPlayer.addListener(listener)
        onDispose { exoPlayer.removeListener(listener) }
    }

    // Play/pause dilakukan lewat efek, BUKAN langsung di body composable
    LaunchedEffect(isPlaying) {
        if (isPlaying) exoPlayer.play() else exoPlayer.pause()
    }

    // Update progress bar tipis di bawah, mirip TikTok
    LaunchedEffect(isPlaying, exoPlayer) {
        while (true) {
            val duration = exoPlayer.duration
            if (duration > 0) {
                progress = exoPlayer.currentPosition.toFloat() / duration.toFloat()
            }
            delay(200)
        }
    }

    // Pastikan player dilepas saat halaman ini benar-benar dibuang dari pager
    DisposableEffect(url) {
        onDispose { exoPlayer.release() }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    indication = null,
                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                ) {
                    // Tap layar = play/pause, sama seperti TikTok
                    if (exoPlayer.isPlaying) {
                        exoPlayer.pause()
                        showPauseIcon = true
                    } else {
                        exoPlayer.play()
                        showPauseIcon = false
                    }
                },
            factory = {
                PlayerView(context).apply {
                    useController = false
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                    setBackgroundColor(android.graphics.Color.BLACK)
                }
            },
            // PENTING: update memastikan PlayerView selalu terhubung ke exoPlayer
            // yang benar setiap kali composable ini di-recompose.
            update = { playerView -> playerView.player = exoPlayer }
        )

        if (isBuffering) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = Color.White
            )
        }

        if (showPauseIcon) {
            Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = "Paused",
                tint = Color.White.copy(alpha = 0.85f),
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(64.dp)
            )
        }

        // Tombol mute, pojok kanan atas seperti TikTok
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 48.dp, end = 16.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.4f))
                .clickable {
                    isMuted = !isMuted
                    exoPlayer.volume = if (isMuted) 0f else 1f
                }
                .padding(8.dp)
        ) {
            Text(
                text = if (isMuted) "🔇" else "🔊",
                fontSize = 16.sp
            )
        }

        // Progress bar tipis di paling bawah
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(2.dp),
            color = Color.White,
            trackColor = Color.White.copy(alpha = 0.25f)
        )
    }
}

// =====================================================================================
// OVERLAY UI: avatar, username, caption, tombol like/share (mirip TikTok)
// =====================================================================================

@Composable
private fun WallpaperOverlay(item: WallpaperItem) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 20.dp, start = 12.dp, end = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        // Info kiri bawah: avatar, username, caption
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Bottom
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color.Gray),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Person, contentDescription = null, tint = Color.White)
                }
                Spacer(modifier = Modifier.height(0.dp).padding(end = 8.dp))
                Text(
                    text = item.username,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = item.caption, color = Color.White, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.MusicNote,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.padding(start = 4.dp))
                Text(text = "Audio asli - ${item.title}", color = Color.White, fontSize = 12.sp)
            }
        }

        // Tombol aksi kanan bawah
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Bottom,
            modifier = Modifier.padding(bottom = 4.dp)
        ) {
            ActionButton(icon = Icons.Filled.Favorite, label = "12.3K")
            Spacer(modifier = Modifier.height(18.dp))
            ActionButton(icon = Icons.Filled.Share, label = "Share")
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun ActionButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.35f))
                .padding(10.dp)
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(26.dp))
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, color = Color.White, fontSize = 11.sp)
    }
}