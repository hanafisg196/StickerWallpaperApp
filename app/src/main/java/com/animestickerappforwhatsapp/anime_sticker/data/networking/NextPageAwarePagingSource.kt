package com.animestickerappforwhatsapp.anime_sticker.data.networking

import androidx.paging.PagingSource
import androidx.paging.PagingState

data class PagedResult<T>(
    val items: List<T>,
    val hasNextPage: Boolean
)

open class NextPageAwarePagingSource(
    private val pagingData: suspend (page: Int, pageSize: Int) -> Result<PagedResult<Any>>
) : PagingSource<Int, Any>() {

    override fun getRefreshKey(state: PagingState<Int, Any>): Int? = null

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Any> =
        (params.key ?: 1).let { _page ->
            try {
                pagingData(_page, params.loadSize)
                    .run {
                        when (this) {
                            is Result.Success -> LoadResult.Page(
                                data = value.items,
                                prevKey = _page.takeIf { it > 1 }?.dec(),
                                nextKey = if (value.hasNextPage) _page.inc() else null
                            )
                            is Result.Error -> LoadResult.Error(throwable)
                            is Result.Loading -> LoadResult.Error(
                                IllegalStateException("Loading state not expected here")
                            )
                        }
                    }
            } catch (e: Exception) {
                LoadResult.Error(e)
            }
        }
}