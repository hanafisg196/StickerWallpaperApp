package com.anime.live_wallpapershd.screens.dashboard.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anime.live_wallpapershd.ui.theme.AppColors

enum class WallpaperFilter(
    val label: String,
    val icon: ImageVector
) {
    LATEST("Latest", Icons.Filled.NewReleases),
    RANDOM("Random", Icons.Filled.Shuffle),
    POPULAR("Popular", Icons.AutoMirrored.Filled.TrendingUp),
    PREMIUM("Premium", Icons.Filled.WorkspacePremium),
}

/** Warna aksen tiap filter, diambil dari AppColors sehingga mengikuti tema aktif. */
@Composable
fun WallpaperFilter.accent(): Color = when (this) {
    WallpaperFilter.LATEST -> AppColors.AccentOrange
    WallpaperFilter.RANDOM -> AppColors.AccentTeal
    WallpaperFilter.POPULAR -> AppColors.AccentPink
    WallpaperFilter.PREMIUM -> AppColors.accentGold
}

@Composable
fun WallpaperTopBar(
    onSearch: () -> Unit = {},
    selectedFilter: WallpaperFilter = WallpaperFilter.LATEST,
    onFilterSelected: (WallpaperFilter) -> Unit = {},
) {
    var showFilterMenu by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppColors.BgDark)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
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
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "ANIWALL",
                color = AppColors.AccentPink,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.4.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "Wallpapers",
                color = AppColors.TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp,
                maxLines = 1
            )
        }

        TopBarIconButton(
            icon = Icons.Filled.Search,
            contentDescription = "Cari",
            onClick = onSearch
        )

        Spacer(Modifier.width(10.dp))

        Box {
            TopBarIconButton(
                icon = Icons.Filled.Tune,
                contentDescription = "Filter",
                onClick = { showFilterMenu = true },
                tint = selectedFilter.accent()
            )

            DropdownMenu(
                expanded = showFilterMenu,
                onDismissRequest = { showFilterMenu = false },
                shape = RoundedCornerShape(20.dp),
                containerColor = AppColors.SurfaceCard,
                tonalElevation = 0.dp,
                shadowElevation = 12.dp,
                border = BorderStroke(1.dp, AppColors.AccentPink.copy(alpha = 0.22f)),
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                Text(
                    text = "FILTER WALLPAPERS",
                    color = AppColors.TextSecondary,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.4.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
                HorizontalDivider(
                    color = AppColors.divider,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                WallpaperFilter.entries.forEach { filter ->
                    val isSelected = filter == selectedFilter
                    val accent = filter.accent()

                    DropdownMenuItem(
                        modifier = Modifier
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (isSelected) accent.copy(alpha = 0.12f) else Color.Transparent
                            ),
                        text = {
                            Text(
                                text = filter.label,
                                color = if (isSelected) accent else AppColors.TextPrimary,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 14.sp
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = filter.icon,
                                contentDescription = null,
                                tint = if (isSelected) accent else accent.copy(alpha = 0.7f),
                                modifier = Modifier.size(19.dp)
                            )
                        },
                        trailingIcon = {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        },
                        onClick = {
                            onFilterSelected(filter)
                            showFilterMenu = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TopBarIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    tint: Color = AppColors.TextPrimary
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(AppColors.SurfaceCardAlt)
            .border(1.dp, AppColors.divider, CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
    }
}