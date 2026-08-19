package com.animestickerappforwhatsapp.anime_sticker.navigation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.animestickerappforwhatsapp.anime_sticker.screens.SplashScreen
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.DashboardScreen
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.sticker.PackDetailScreen
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.sticker.ProfilePackScreen
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.sticker.StickerPackScreen
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.sticker.UploadScreen
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.wallpaper.SearchWallpaperScreen
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.wallpaper.WallpaperByCategoryScreen
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.wallpaper.WallpaperByTagScreen
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.wallpaper.WallpaperDetailScreen
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.wallpaper.WallpaperDetailScrollAbleScreen
import com.animestickerappforwhatsapp.anime_sticker.ui.theme.AppColors.BgDark

@Composable
fun NavigationStack(
    navController: NavHostController = rememberNavController(),
    pendingDeepLink: Screen? = null,
    onDeepLinkHandled: () -> Unit = {}
) {

    LaunchedEffect(pendingDeepLink) {
        pendingDeepLink?.let { targetScreen ->
            navController.navigate(targetScreen) {
                launchSingleTop = true
            }
            onDeepLinkHandled()
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = BgDark
    ) {
        NavHost(
            navController = navController,
            startDestination = Screen.SplashScreen,
            enterTransition = {
                slideInHorizontally(
                    initialOffsetX = { it },
                    animationSpec = tween(300, easing = FastOutSlowInEasing)
                ) + fadeIn(animationSpec = tween(300))
            },
            exitTransition = {
                slideOutHorizontally(
                    targetOffsetX = { -it / 4 },
                    animationSpec = tween(300, easing = FastOutSlowInEasing)
                ) + fadeOut(animationSpec = tween(300))
            },
            popEnterTransition = {
                slideInHorizontally(
                    initialOffsetX = { -it / 4 },
                    animationSpec = tween(300, easing = FastOutSlowInEasing)
                ) + fadeIn(animationSpec = tween(300))
            },
            popExitTransition = {
                slideOutHorizontally(
                    targetOffsetX = { it },
                    animationSpec = tween(300, easing = FastOutSlowInEasing)
                ) + fadeOut(animationSpec = tween(300))
            }
        ) {
            composable<Screen.SplashScreen> {
                SplashScreen(
                    onFinished = {
                        navController.navigate(Screen.DashboardScreen) {
                            popUpTo(Screen.SplashScreen) { inclusive = true }
                        }
                    }
                )
            }
            composable<Screen.DashboardScreen> {
                DashboardScreen(
                    navController = navController
                )
            }
            composable<Screen.DetailStickerScreen> {
                val args = it.toRoute<Screen.DetailStickerScreen>()
                StickerPackScreen(
                    navController = navController,
                    identifier = args.identifier
                )
            }
            composable<Screen.PackDetailScreen> {
                val args = it.toRoute<Screen.PackDetailScreen>()
                PackDetailScreen(
                    navController = navController,
                    category = args.category,
                    title = args.title,
                )
            }
            composable<Screen.UploadScreen> {
                UploadScreen(
                    navController = navController
                )
            }
            composable<Screen.ProfilePackScreen> {
                val args = it.toRoute<Screen.ProfilePackScreen>()
                ProfilePackScreen(
                    navController = navController,
                    userId = args.userId,
                    userName = args.userName,
                    avatar = args.avatar,
                    publisher = args.publisher
                )
            }
            composable<Screen.SearchWallpaperScreen> {
                SearchWallpaperScreen(
                    navController = navController
                )
            }
            composable<Screen.WallpaperDetailScreen> {
                val args = it.toRoute<Screen.WallpaperDetailScreen>()
                WallpaperDetailScreen(
                    navController = navController,
                    id = args.id,
                    initialThumbnailUrl = args.thumbnailUrl
                )
            }
            composable<Screen.WallpaperByCategoryScreen> {
                val args = it.toRoute<Screen.WallpaperByCategoryScreen>()
                WallpaperByCategoryScreen(
                    navController = navController,
                    id = args.id,
                    page = args.page
                )
            }
            composable<Screen.WallpaperByTagScreen> {
                val args = it.toRoute<Screen.WallpaperByTagScreen>()
                WallpaperByTagScreen(
                    navController = navController,
                    tagName = args.tagName
                )
            }
            composable<Screen.WallpaperDetailScrollAbleScreen> {
                WallpaperDetailScrollAbleScreen(
                    navController = navController
                )
            }
        }
    }
}