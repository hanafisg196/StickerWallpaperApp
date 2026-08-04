package com.animestickerappforwhatsapp.anime_sticker.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.animestickerappforwhatsapp.anime_sticker.data.model.AddRateResponse
import com.animestickerappforwhatsapp.anime_sticker.data.model.Category
import com.animestickerappforwhatsapp.anime_sticker.data.model.RateResponse
import com.animestickerappforwhatsapp.anime_sticker.data.model.RegisterResponse
import com.animestickerappforwhatsapp.anime_sticker.data.model.RegisterResult

import com.animestickerappforwhatsapp.anime_sticker.data.model.Slide
import com.animestickerappforwhatsapp.anime_sticker.data.model.StickerDetail
import com.animestickerappforwhatsapp.anime_sticker.data.model.TokenResponse
import com.animestickerappforwhatsapp.anime_sticker.data.model.UploadPackResponse
import com.animestickerappforwhatsapp.anime_sticker.data.model.UserFollow
import com.animestickerappforwhatsapp.anime_sticker.data.model.toRegisterResult
import com.animestickerappforwhatsapp.anime_sticker.data.networking.ApiService.addRate
import com.animestickerappforwhatsapp.anime_sticker.data.networking.ApiService.editToken
import com.animestickerappforwhatsapp.anime_sticker.data.networking.ApiService.getCategoryAll
import com.animestickerappforwhatsapp.anime_sticker.data.networking.ApiService.getCategoryPopular
import com.animestickerappforwhatsapp.anime_sticker.data.networking.ApiService.getFollowing
import com.animestickerappforwhatsapp.anime_sticker.data.networking.ApiService.getPackByCategory
import com.animestickerappforwhatsapp.anime_sticker.data.networking.ApiService.getPackBySearch
import com.animestickerappforwhatsapp.anime_sticker.data.networking.ApiService.getPacks
import com.animestickerappforwhatsapp.anime_sticker.data.networking.ApiService.getPacksByMe
import com.animestickerappforwhatsapp.anime_sticker.data.networking.ApiService.getPacksByUser
import com.animestickerappforwhatsapp.anime_sticker.data.networking.ApiService.getRate
import com.animestickerappforwhatsapp.anime_sticker.data.networking.ApiService.getSlide
import com.animestickerappforwhatsapp.anime_sticker.data.networking.ApiService.getStickerDetail
import com.animestickerappforwhatsapp.anime_sticker.data.networking.ApiService.packDownload
import com.animestickerappforwhatsapp.anime_sticker.data.networking.ApiService.register
import com.animestickerappforwhatsapp.anime_sticker.data.networking.ApiService.uploadPack
import com.animestickerappforwhatsapp.anime_sticker.data.networking.Result
import com.animestickerappforwhatsapp.anime_sticker.data.networking.ResultPagingSource

import io.ktor.client.HttpClient
import kotlinx.coroutines.flow.Flow
import java.io.File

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
    fun getPackByCategory(order : String, category: Int): Flow<PagingData<Any>> = Pager(
        config = PagingConfig(pageSize = 10, initialLoadSize = 10, enablePlaceholders = false),
        pagingSourceFactory = {
            ResultPagingSource { page, _ ->
                httpClient.getPackByCategory(page,order,category)
            }
        }
    ).flow
    fun getPackBySearch(query : String): Flow<PagingData<Any>> = Pager(
        config = PagingConfig(pageSize = 10, initialLoadSize = 10, enablePlaceholders = false),
        pagingSourceFactory = {
            ResultPagingSource { page, _ ->
                httpClient.getPackBySearch(page,query)
            }
        }
    ).flow
    suspend fun getFollowing(userId : Int): Result<List<UserFollow>> = httpClient.getFollowing(
        userId
    )
    suspend fun register(
        name: String,
        username: String,
        password: String,
        type: String,
        image: String
    ): Result<RegisterResult> {
        return when (val result = httpClient.register(name, username, password, type, image)) {
            is Result.Success -> Result.Success(result.value.toRegisterResult())
            is Result.Error -> Result.Error(result.throwable)
            is Result.Loading -> Result.Loading
        }
    }
    suspend fun editToken(
        id: Int,
        key: String,
        token: String,
        name: String
    ): Result<TokenResponse> =
        httpClient.editToken(
            id,
            key,
            token,
            name
        )
    fun getPacksByUser(order: String, userId: Int): Flow<PagingData<Any>> = Pager(
        config = PagingConfig(pageSize = 10, initialLoadSize = 10, enablePlaceholders = false),
        pagingSourceFactory = {
            ResultPagingSource { page, _ ->
                httpClient.getPacksByUser(page,order,userId)
            }
        }
    ).flow
    fun getPacksByMe(userId: Int): Flow<PagingData<Any>> = Pager(
        config = PagingConfig(pageSize = 10, initialLoadSize = 10, enablePlaceholders = false),
        pagingSourceFactory = {
            ResultPagingSource { page, _ ->
                httpClient.getPacksByMe(page,userId)
            }
        }
    ).flow

    suspend fun uploadPack(
        trayFile: File,
        stickerFiles: List<File>,
        size: Int,
        id: String,
        key: String,
        name: String,
        publisher: String,
        email: String,
        website: String,
        privacy: String,
        license: String,
        categories: String
    ): Result<UploadPackResponse> =
        httpClient.uploadPack(
            trayFile,
            stickerFiles,
            size,
            id,
            key,
            name,
            publisher,
            email,
            website,
            privacy,
            license,
            categories
        )
}