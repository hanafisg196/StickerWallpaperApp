package com.animestickerappforwhatsapp.anime_sticker.data.networking

import androidx.paging.PagingSource
import androidx.paging.PagingState




open class ResultPagingSource(private val pagingData: suspend (page: Int, pageSize: Int) -> Result<List<Any>>) :
    PagingSource<Int, Any>() {

    override fun getRefreshKey(state: PagingState<Int, Any>): Int? = null

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Any> =
        (params.key ?: 0).let { _page ->   // <- mulai dari 1
            try {
                pagingData(_page, params.loadSize)
                    .run {
                        when (this) {
                            is Result.Success -> LoadResult.Page(
                                data = value,
                                prevKey = _page.takeIf { it > 0 }?.dec(),   // <- sesuaikan juga
                                nextKey = if (value.isEmpty()) null else _page.inc()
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