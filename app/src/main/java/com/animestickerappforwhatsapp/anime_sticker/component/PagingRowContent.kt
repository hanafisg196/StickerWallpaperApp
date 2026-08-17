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
import androidx.paging.compose.itemKey
import com.animestickerappforwhatsapp.anime_sticker.ui.components.EmptyData

fun <T : Any> LazyListScope.pagingRowContent(
    data: LazyPagingItems<T>,
    emptyMessage: String = "No data yet",
    errorMessage: String = "Failed to load data",
    loadingItemCount: Int = 6,
    loadingItem: @Composable () -> Unit = {
        StickerPackShimmerItem(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
        )
    },
    content: @Composable (T) -> Unit
) {
    val loadState = data.loadState
    val refresh = loadState.refresh

    when (refresh) {
        is LoadState.NotLoading if data.itemCount < 1 -> {
            item {
                PagingErrorView(
                    message = emptyMessage,
                    onClickRetry = { data.retry() },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        is LoadState.Loading if data.itemCount < 1 -> {
            items(loadingItemCount) {
                loadingItem()
            }
        }

        is LoadState.Error -> {
            item {
                PagingErrorView(
                    message = errorMessage,
                    onClickRetry = { data.retry() },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        else -> {
            items(
                count = data.itemCount,
                key = data.itemKey { it.hashCode() }
            ) { index ->
                val item = data[index]
                item?.let { content(it) }
            }

            when (loadState.append) {
                is LoadState.Loading -> {
                    item {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                                .wrapContentWidth(Alignment.CenterHorizontally)
                        )
                    }
                }

                is LoadState.Error -> {
                    item {
                        PagingErrorView(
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
internal fun PagingErrorView(
    message: String,
    modifier: Modifier = Modifier,
    onClickRetry: () -> Unit
) {
    EmptyData()
}