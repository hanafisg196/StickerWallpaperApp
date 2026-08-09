package com.animestickerappforwhatsapp.anime_sticker.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemKey
import com.animestickerappforwhatsapp.anime_sticker.ui.components.EmptyData

fun <T : Any> LazyGridScope.wallpaperPagingGrid(
    data: LazyPagingItems<T>,
    adInterval: Int = 0, // 0 = tidak ada ad, isi misal 6 buat tiap 6 item
    adContent: (@Composable () -> Unit)? = null,
    content: @Composable (T) -> Unit
) {
    val loadState = data.loadState

    when (loadState.refresh) {
        is LoadState.NotLoading -> if (data.itemCount < 1) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                WallpaperErrorView(
                    message = "No wallpaper yet",
                    onClickRetry = { data.retry() },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            wallpaperItems(data, adInterval, adContent, content)
            wallpaperAppendState(data)
        }

        is LoadState.Loading -> {
            items(12) {
                WallpaperCardShimmer()
            }
        }

        is LoadState.Error -> {
            item(span = { GridItemSpan(maxLineSpan) }) {
                WallpaperErrorView(
                    message = "Failed to load wallpaper",
                    onClickRetry = { data.retry() },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

private fun <T : Any> LazyGridScope.wallpaperItems(
    data: LazyPagingItems<T>,
    adInterval: Int,
    adContent: (@Composable () -> Unit)?,
    content: @Composable (T) -> Unit
) {
    for (index in 0 until data.itemCount) {
        val itemKey = data.peek(index)?.let { item ->
            when (item) {
                is com.animestickerappforwhatsapp.anime_sticker.data.model.Wallpaper -> item.id
                else -> item.hashCode()
            }
        } ?: index

        item(key = itemKey) {
            val item = data[index]
            item?.let { content(it) }
        }

        // selipin ad tiap kelipatan adInterval, full-span 1 baris
        val position = index + 1
        if (adInterval > 0 && adContent != null && position % adInterval == 0) {
            item(
                key = "ad_$position",
                span = { GridItemSpan(maxLineSpan) }
            ) {
                adContent()
            }
        }
    }
}
private fun <T : Any> LazyGridScope.wallpaperAppendState(data: LazyPagingItems<T>) {
    when (data.loadState.append) {
        is LoadState.Loading -> {
            item(span = { GridItemSpan(maxLineSpan) }) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                        .wrapContentWidth(Alignment.CenterHorizontally)
                )
            }
        }

        is LoadState.Error -> {
            item(span = { GridItemSpan(maxLineSpan) }) {
                WallpaperErrorView(
                    message = "No internet connection.",
                    onClickRetry = { data.retry() },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        else -> Unit
    }
}

@Composable
private fun WallpaperErrorView(
    message: String,
    modifier: Modifier = Modifier,
    onClickRetry: () -> Unit
) {
   EmptyData()
}
