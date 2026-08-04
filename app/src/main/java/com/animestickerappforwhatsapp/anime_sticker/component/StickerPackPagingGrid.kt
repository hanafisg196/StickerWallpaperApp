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

/**
 * Menampilkan sticker pack dengan paging, langsung sebagai item-item
 * di dalam LazyListScope milik pemanggil (bukan LazyColumn sendiri),
 * supaya tidak nested-scroll saat digabung dengan section lain.
 *
 * Pemakaian di dalam LazyColumn:
 * LazyColumn {
 *     item { StickerSlide(...) }
 *     stickerPackPagingItems(data = stickerPacks) { pack ->
 *         StickerPackCard(pack = pack)
 *     }
 * }
 */
fun <T : Any> LazyListScope.stickerPackPagingItems(
    data: LazyPagingItems<T>,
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
            items(data.itemCount) { index ->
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