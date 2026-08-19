package com.animestickerappforwhatsapp.anime_sticker.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.animestickerappforwhatsapp.anime_sticker.data.model.AddRateResponse
import com.animestickerappforwhatsapp.anime_sticker.data.model.Category
import com.animestickerappforwhatsapp.anime_sticker.data.model.FollowResponse
import com.animestickerappforwhatsapp.anime_sticker.data.model.MeResponse
import com.animestickerappforwhatsapp.anime_sticker.data.model.Message
import com.animestickerappforwhatsapp.anime_sticker.data.model.RandomWallpaperTag
import com.animestickerappforwhatsapp.anime_sticker.data.model.RateResponse
import com.animestickerappforwhatsapp.anime_sticker.data.model.RegisterResult
import com.animestickerappforwhatsapp.anime_sticker.data.model.ReportStickerResponse
import com.animestickerappforwhatsapp.anime_sticker.data.model.Slide
import com.animestickerappforwhatsapp.anime_sticker.data.model.StickerDetail
import com.animestickerappforwhatsapp.anime_sticker.data.model.TokenResponse
import com.animestickerappforwhatsapp.anime_sticker.data.model.UploadPackResponse
import com.animestickerappforwhatsapp.anime_sticker.data.model.UserFollow
import com.animestickerappforwhatsapp.anime_sticker.data.model.VersionResponse
import com.animestickerappforwhatsapp.anime_sticker.data.model.Wallpaper
import com.animestickerappforwhatsapp.anime_sticker.data.model.WallpaperSlide
import com.animestickerappforwhatsapp.anime_sticker.data.model.WallpaperTags
import com.animestickerappforwhatsapp.anime_sticker.data.model.toRegisterResult
import com.animestickerappforwhatsapp.anime_sticker.data.networking.ApiService.addDevice
import com.animestickerappforwhatsapp.anime_sticker.data.networking.ApiService.addRate
import com.animestickerappforwhatsapp.anime_sticker.data.networking.ApiService.checkVersion
import com.animestickerappforwhatsapp.anime_sticker.data.networking.ApiService.doFollow
import com.animestickerappforwhatsapp.anime_sticker.data.networking.ApiService.downloadWallpaperCounter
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
import com.animestickerappforwhatsapp.anime_sticker.data.networking.ApiService.getSearchWallpaper
import com.animestickerappforwhatsapp.anime_sticker.data.networking.ApiService.getSlide
import com.animestickerappforwhatsapp.anime_sticker.data.networking.ApiService.getStickerDetail
import com.animestickerappforwhatsapp.anime_sticker.data.networking.ApiService.getUser
import com.animestickerappforwhatsapp.anime_sticker.data.networking.ApiService.getWallpaper
import com.animestickerappforwhatsapp.anime_sticker.data.networking.ApiService.getWallpaperByCategories
import com.animestickerappforwhatsapp.anime_sticker.data.networking.ApiService.getWallpaperCategories
import com.animestickerappforwhatsapp.anime_sticker.data.networking.ApiService.getWallpaperLatest
import com.animestickerappforwhatsapp.anime_sticker.data.networking.ApiService.getWallpaperPopular
import com.animestickerappforwhatsapp.anime_sticker.data.networking.ApiService.getWallpaperPremium
import com.animestickerappforwhatsapp.anime_sticker.data.networking.ApiService.getWallpaperRandom
import com.animestickerappforwhatsapp.anime_sticker.data.networking.ApiService.getWallpaperRandomTag
import com.animestickerappforwhatsapp.anime_sticker.data.networking.ApiService.getWallpaperSlide
import com.animestickerappforwhatsapp.anime_sticker.data.networking.ApiService.getWallpaperTag
import com.animestickerappforwhatsapp.anime_sticker.data.networking.ApiService.getWallpaperTags
import com.animestickerappforwhatsapp.anime_sticker.data.networking.ApiService.packDownload
import com.animestickerappforwhatsapp.anime_sticker.data.networking.ApiService.register
import com.animestickerappforwhatsapp.anime_sticker.data.networking.ApiService.reportSticker
import com.animestickerappforwhatsapp.anime_sticker.data.networking.ApiService.uploadPack
import com.animestickerappforwhatsapp.anime_sticker.data.networking.NextPageAwarePagingSource
import com.animestickerappforwhatsapp.anime_sticker.data.networking.PagedResult
import com.animestickerappforwhatsapp.anime_sticker.data.networking.Result
import com.animestickerappforwhatsapp.anime_sticker.data.networking.ResultPagingSource
import com.animestickerappforwhatsapp.anime_sticker.data.networking.ResultPagingWallpaperSource
import com.animestickerappforwhatsapp.anime_sticker.data.networking.map
import io.ktor.client.HttpClient
import kotlinx.coroutines.flow.Flow
import java.io.File

class NetworkRepository(
    private val httpClient: HttpClient,
) {
    suspend fun checkVersion(
        code : Int
    ): Result<VersionResponse> = httpClient.checkVersion(code)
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
    suspend fun doFollow(
        user: Int,
        follower: Int,
        key : String
    ): Result<FollowResponse> =
        httpClient.doFollow(
            user,
            follower,
            key
        )
    suspend fun getUser(
        user: Int,
        me: Int,
    ): Result<MeResponse> =
        httpClient.getUser(
            user,
            me,
        )
    suspend fun reportSticker(
        email: String,
        name: String,
        message: String,
    ): Result<ReportStickerResponse> =
        httpClient.reportSticker(
            email,
            name,
            message,
        )

    suspend fun wallpaperSlide(): Result<List<WallpaperSlide>> = httpClient.getWallpaperSlide()

    fun getWallpaperCategories(): Flow<PagingData<Any>> = Pager(
        config = PagingConfig(pageSize = 10, initialLoadSize = 10, enablePlaceholders = false),
        pagingSourceFactory = {
            ResultPagingWallpaperSource { page, _ ->
                httpClient.getWallpaperCategories(page).map { it.data }
            }
        }
    ).flow

    fun getWallpaperTags(): Flow<PagingData<Any>> = Pager(
        config = PagingConfig(pageSize = 10, initialLoadSize = 10, enablePlaceholders = false),
        pagingSourceFactory = {
            ResultPagingWallpaperSource { page, _ ->
                httpClient.getWallpaperTags(page).map { it.data }
            }
        }
    ).flow
    fun wallpaperLatest(): Flow<PagingData<Any>> = Pager(
        config = PagingConfig(pageSize = 10, initialLoadSize = 10, enablePlaceholders = false),
        pagingSourceFactory = {
            NextPageAwarePagingSource { page, _ ->
                httpClient.getWallpaperLatest(page).map {
                    PagedResult(items = it.data, hasNextPage = it.nextPageUrl != null)
                }
            }
        }
    ).flow

    suspend fun wallpaperDetail(id : Int): Result<Wallpaper> =
        httpClient.getWallpaper(id)

    fun wallpaperByCategories(id: Int): Flow<PagingData<Any>> = Pager(
        config = PagingConfig(pageSize = 10, initialLoadSize = 10, enablePlaceholders = false),
        pagingSourceFactory = {
            NextPageAwarePagingSource { page, _ ->
                httpClient.getWallpaperByCategories(page, id).map {
                    PagedResult(items = it.data, hasNextPage = it.nextPageUrl != null)
                }
            }
        }
    ).flow
    fun wallpaperByTag(tagName: String): Flow<PagingData<Any>> = Pager(
        config = PagingConfig(pageSize = 10, initialLoadSize = 10, enablePlaceholders = false),
        pagingSourceFactory = {
            NextPageAwarePagingSource { page, _ ->
                httpClient.getWallpaperTag(page, tagName).map {
                    PagedResult(items = it.data, hasNextPage = it.nextPageUrl != null)
                }
            }
        }
    ).flow
    fun wallpaperSearch(search: String): Flow<PagingData<Any>> = Pager(
        config = PagingConfig(pageSize = 10, initialLoadSize = 10, enablePlaceholders = false),
        pagingSourceFactory = {
            NextPageAwarePagingSource { page, _ ->
                httpClient.getSearchWallpaper(search, page - 1).map {
                    PagedResult(items = it.data, hasNextPage = it.nextPageUrl != null)
                }
            }
        }
    ).flow
    suspend fun wallpaperRandomTag(): Result<List<RandomWallpaperTag>> = httpClient.getWallpaperRandomTag()
    fun wallpaperRandom(): Flow<PagingData<Any>> = Pager(
        config = PagingConfig(pageSize = 10, initialLoadSize = 10, enablePlaceholders = false),
        pagingSourceFactory = {
            NextPageAwarePagingSource { page, _ ->
                httpClient.getWallpaperRandom(page).map {
                    PagedResult(items = it.data, hasNextPage = it.nextPageUrl != null)
                }
            }
        }
    ).flow
    fun wallpaperPremium(): Flow<PagingData<Any>> = Pager(
        config = PagingConfig(pageSize = 10, initialLoadSize = 10, enablePlaceholders = false),
        pagingSourceFactory = {
            NextPageAwarePagingSource { page, _ ->
                httpClient.getWallpaperPremium(page).map {
                    PagedResult(items = it.data, hasNextPage = it.nextPageUrl != null)
                }
            }
        }
    ).flow
    fun wallpaperPopular(): Flow<PagingData<Any>> = Pager(
        config = PagingConfig(pageSize = 10, initialLoadSize = 10, enablePlaceholders = false),
        pagingSourceFactory = {
            NextPageAwarePagingSource { page, _ ->
                httpClient.getWallpaperPopular(page).map {
                    PagedResult(items = it.data, hasNextPage = it.nextPageUrl != null)
                }
            }
        }
    ).flow
    suspend fun addDevice(tkn : String): Result<TokenResponse> =
        httpClient.addDevice(tkn)

    suspend fun downloadWallpaperCounter(id : Int): Result<Message> =
        httpClient.downloadWallpaperCounter(id)
}