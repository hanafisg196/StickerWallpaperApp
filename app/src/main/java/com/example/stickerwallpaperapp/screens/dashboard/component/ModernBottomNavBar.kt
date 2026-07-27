package com.example.stickerwallpaperapp.screens.dashboard.component

import android.annotation.SuppressLint
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.example.stickerwallpaperapp.ui.theme.AppColors.AccentPink
import com.example.stickerwallpaperapp.ui.theme.AppColors.SurfaceCard
import com.example.stickerwallpaperapp.ui.theme.AppColors.TextSecondary

@Composable
 fun PlaceholderScreen(label: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text("Halaman $label belum dibuat", color = TextSecondary)
    }
}

data class BottomNavItem(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navItems = listOf(
    BottomNavItem("Wallpaper", Icons.Filled.Wallpaper, Icons.Outlined.Wallpaper),
    BottomNavItem("Home", Icons.Filled.Home, Icons.Outlined.Home),
    BottomNavItem("Explore", Icons.Filled.Explore, Icons.Outlined.Explore),
    BottomNavItem("Favorit", Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder),
    BottomNavItem("Profil", Icons.Filled.Person, Icons.Outlined.Person)
)

@SuppressLint("UseOfNonLambdaOffsetOverload")
@Composable
fun ModernBottomNavBar(
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current

    var itemWidths by remember { mutableStateOf(List(navItems.size) { 0.dp }) }
    var itemOffsets by remember { mutableStateOf(List(navItems.size) { 0.dp }) }

    val indicatorWidth by animateDpAsState(
        targetValue = itemWidths.getOrElse(selectedIndex) { 0.dp },
        animationSpec = spring(dampingRatio = 0.9f, stiffness = 400f),
        label = "indicatorWidth"
    )
    val indicatorOffset by animateDpAsState(
        targetValue = itemOffsets.getOrElse(selectedIndex) { 0.dp },
        animationSpec = spring(dampingRatio = 0.9f, stiffness = 400f),
        label = "indicatorOffset"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .shadow(
                    elevation = 8.dp,
                    shape = RoundedCornerShape(28.dp),
                    ambientColor = Color.Black.copy(alpha = 0.12f),
                    spotColor = Color.Black.copy(alpha = 0.12f),
                    clip = false
                )
                .clip(RoundedCornerShape(28.dp))
                .background(SurfaceCard)
                .padding(6.dp)
        ) {
            if (indicatorWidth > 0.dp) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .offset(x = indicatorOffset)
                        .width(indicatorWidth)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(20.dp))
                        .background(AccentPink)
                )
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                navItems.forEachIndexed { index, item ->
                    NavBarItem(
                        item = item,
                        selected = index == selectedIndex,
                        onClick = { onItemSelected(index) },
                        modifier = Modifier
                            .weight(1f)
                            .onGloballyPositioned { coordinates ->
                                val widthDp = with(density) { coordinates.size.width.toDp() }
                                val xDp = with(density) { coordinates.positionInParent().x.toDp() }
                                itemWidths = itemWidths.toMutableList().also { it[index] = widthDp }
                                itemOffsets = itemOffsets.toMutableList().also { it[index] = xDp }
                            }
                    )
                }
            }
        }
    }
}