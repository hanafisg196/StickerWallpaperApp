package com.example.stickerwallpaperapp.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.example.stickerwallpaperapp.data.model.AddRateResponse
import com.example.stickerwallpaperapp.data.model.Category
import com.example.stickerwallpaperapp.data.model.RateResponse
import com.example.stickerwallpaperapp.data.model.Slide
import com.example.stickerwallpaperapp.data.model.StickerDetail
import com.example.stickerwallpaperapp.data.model.StickerPack
import com.example.stickerwallpaperapp.data.networking.ApiService.addRate
import com.example.stickerwallpaperapp.data.networking.ApiService.getCategoryAll
import com.example.stickerwallpaperapp.data.networking.ApiService.getCategoryPopular
import com.example.stickerwallpaperapp.data.networking.ApiService.getPacks
import com.example.stickerwallpaperapp.data.networking.ApiService.getRate
import com.example.stickerwallpaperapp.data.networking.ApiService.getSlide
import com.example.stickerwallpaperapp.data.networking.ApiService.getStickerDetail
import com.example.stickerwallpaperapp.data.networking.ApiService.packDownload
import com.example.stickerwallpaperapp.data.networking.Result
import com.example.stickerwallpaperapp.data.networking.ResultPagingSource
import io.ktor.client.HttpClient
import kotlinx.coroutines.flow.Flow

class NetworkRepository(
    private val httpClient: HttpClient,
) {
    suspend fun slide(): Result<List<Slide>> = httpClient.getSlide()
    suspend fun allCategories(): Result<List<Category>> = httpClient.getCategoryAll()
    suspend fun popularCategories(): Result<List<Category>> = httpClient.getCategoryPopular()
    fun getPacks(order : String): Flow<PagingData<Any>> = Pager(
        config = PagingConfig(pageSize = 10, initialLoadSize = 10, enablePlaceholders = false),
        pagingSourceFactory = {
            ResultPagingSource { page, _ ->
                httpClient.getPacks(page,order)
            }
        }
    ).flow
    suspend fun getStickerDetail(identifier : Int): Result<StickerDetail> =
        httpClient.getStickerDetail(identifier)
    suspend fun getRate(userId : String, packId : Int): Result<RateResponse> =
        httpClient.getRate(userId,packId)
    suspend fun addRate(userId : String, packId : Int, value : Float): Result<AddRateResponse> =
        httpClient.addRate(userId,packId,value)
    suspend fun packDownload(id : Int,): Result<Int> =
        httpClient.packDownload(id)
}