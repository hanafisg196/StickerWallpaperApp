package com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.component

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.animestickerappforwhatsapp.anime_sticker.ui.theme.AppColors
import com.animestickerappforwhatsapp.anime_sticker.ui.theme.AppColors.TextPrimary
import com.animestickerappforwhatsapp.anime_sticker.ui.theme.AppColors.bgSurface
import com.animestickerappforwhatsapp.anime_sticker.ui.theme.AppColors.bgSurfaceRaised

enum class WallpaperFilter(val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    LATEST("Latest", Icons.Filled.NewReleases),
    RANDOM("Random", Icons.Filled.WorkspacePremium),
    POPULAR("Popular", Icons.AutoMirrored.Filled.TrendingUp),
    PREMIUM("Premium", Icons.Filled.WorkspacePremium),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WallpaperTopBar(
    onSearch: () -> Unit = {},
    selectedFilter: WallpaperFilter = WallpaperFilter.LATEST,
    onFilterSelected: (WallpaperFilter) -> Unit = {},
) {
    var showFilterMenu by remember { mutableStateOf(false) }

    CenterAlignedTopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = AppColors.BgDark,
            scrolledContainerColor = Color.Unspecified,
            navigationIconContentColor = Color.Unspecified,
            titleContentColor = TextPrimary,
            actionIconContentColor = Color.Unspecified
        ),
        title = {
            Text("100k Wallpapers", fontWeight = FontWeight.SemiBold, fontSize = 20.sp)
        },
        actions = {
            IconButton(onClick = onSearch) {
                Icon(Icons.Filled.Search, contentDescription = "Cari", tint = TextPrimary)
            }

            IconButton(onClick = { showFilterMenu = true }) {
                Icon(Icons.Filled.Tune, contentDescription = "Filter", tint = TextPrimary)
            }

            DropdownMenu(
                expanded = showFilterMenu,
                onDismissRequest = { showFilterMenu = false },
                shape = RoundedCornerShape(16.dp),
                containerColor = bgSurfaceRaised,
                tonalElevation = 8.dp,
                shadowElevation = 12.dp,
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                Text(
                    "Filter Wallpapers",
                    color = TextPrimary.copy(alpha = 0.5f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                WallpaperFilter.entries.forEach { filter ->
                    val isSelected = filter == selectedFilter
                    DropdownMenuItem(
                        text = {
                            Text(
                                filter.label,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else TextPrimary,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                fontSize = 14.sp
                            )
                        },
                        leadingIcon = {
                            Icon(
                                filter.icon,
                                contentDescription = null,
                                tint = if (isSelected) MaterialTheme.colorScheme.primary else TextPrimary.copy(alpha = 0.6f),
                                modifier = Modifier.size(19.dp)
                            )
                        },
                        trailingIcon = {
                            if (isSelected) {
                                Icon(
                                    Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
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
    )
}