package com.animestickerappforwhatsapp.anime_sticker.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import com.animestickerappforwhatsapp.anime_sticker.ui.components.EmptyData

fun <T : Any> LazyListScope.stickerPackPagingItems(
    data: LazyPagingItems<T>,
    adInterval: Int = 0, // 0 = tidak ada ad, isi misal 6 buat tiap 6 item
    adContent: (@Composable () -> Unit)? = null,
    content: @Composable (T) -> Unit
) {
    val loadState = data.loadState

    when (loadState.refresh) {
        is LoadState.NotLoading if data.itemCount < 1 -> {
            item {
                StickerPackErrorView(
                    message = "No sticker packs yet",
                    onClickRetry = { data.retry() },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        is LoadState.Loading -> {
            items(6) {
                StickerPackShimmerItem(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
        }

        is LoadState.Error -> {
            item {
                StickerPackErrorView(
                    message = "Failed to load sticker pack",
                    onClickRetry = { data.retry() },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        else -> {
            for (index in 0 until data.itemCount) {
                val item = data[index]
                item?.let {
                    item(
                        key = "pack_${it.hashCode()}", // idealnya pakai id asli, misal it.id
                        contentType = "pack"
                    ) {
                        content(it)
                    }
                }

                val position = index + 1
                if (adInterval > 0 && adContent != null && position % adInterval == 0) {
                    item(
                        key = "ad_$position",
                        contentType = "ad"
                    ) {
                        adContent()
                    }
                }
            }

            when (loadState.append) {
                is LoadState.Loading -> {
                    item {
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
                    item {
                        StickerPackErrorView(
                            message = "No internet connection.",
                            onClickRetry = { data.retry() },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                else -> Unit
            }
        }
    }
}

@Composable
private fun StickerPackErrorView(
    message: String,
    modifier: Modifier = Modifier,
    onClickRetry: () -> Unit
) {
    EmptyData()
}

