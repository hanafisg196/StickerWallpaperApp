package com.anime.live_wallpapershd.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.anime.live_wallpapershd.data.model.AddRateResponse
import com.anime.live_wallpapershd.data.model.Category
import com.anime.live_wallpapershd.data.model.FollowResponse
import com.anime.live_wallpapershd.data.model.MeResponse
import com.anime.live_wallpapershd.data.model.Message
import com.anime.live_wallpapershd.data.model.RandomWallpaperTag
import com.anime.live_wallpapershd.data.model.RateResponse
import com.anime.live_wallpapershd.data.model.RegisterResult
import com.anime.live_wallpapershd.data.model.ReportStickerResponse
import com.anime.live_wallpapershd.data.model.Slide
import com.anime.live_wallpapershd.data.model.StickerDetail
import com.anime.live_wallpapershd.data.model.TokenResponse
import com.anime.live_wallpapershd.data.model.UploadPackResponse
import com.anime.live_wallpapershd.data.model.UserFollow
import com.anime.live_wallpapershd.data.model.VersionResponse
import com.anime.live_wallpapershd.data.model.Wallpaper
import com.anime.live_wallpapershd.data.model.WallpaperSlide
import com.anime.live_wallpapershd.data.model.toRegisterResult
import com.anime.live_wallpapershd.data.networking.ApiService.addDevice
import com.anime.live_wallpapershd.data.networking.ApiService.addRate
import com.anime.live_wallpapershd.data.networking.ApiService.checkVersion
import com.anime.live_wallpapershd.data.networking.ApiService.doFollow
import com.anime.live_wallpapershd.data.networking.ApiService.downloadWallpaperCounter
import com.anime.live_wallpapershd.data.networking.ApiService.editToken
import com.anime.live_wallpapershd.data.networking.ApiService.getCategoryAll
import com.anime.live_wallpapershd.data.networking.ApiService.getCategoryPopular
import com.anime.live_wallpapershd.data.networking.ApiService.getFollowing
import com.anime.live_wallpapershd.data.networking.ApiService.getPackByCategory
import com.anime.live_wallpapershd.data.networking.ApiService.getPackBySearch
import com.anime.live_wallpapershd.data.networking.ApiService.getPacks
import com.anime.live_wallpapershd.data.networking.ApiService.getPacksByMe
import com.anime.live_wallpapershd.data.networking.ApiService.getPacksByUser
import com.anime.live_wallpapershd.data.networking.ApiService.getRate
import com.anime.live_wallpapershd.data.networking.ApiService.getSearchWallpaper
import com.anime.live_wallpapershd.data.networking.ApiService.getSlide
import com.anime.live_wallpapershd.data.networking.ApiService.getStickerDetail
import com.anime.live_wallpapershd.data.networking.ApiService.getUser
import com.anime.live_wallpapershd.data.networking.ApiService.getWallpaper
import com.anime.live_wallpapershd.data.networking.ApiService.getWallpaperByCategories
import com.anime.live_wallpapershd.data.networking.ApiService.getWallpaperCategories
import com.anime.live_wallpapershd.data.networking.ApiService.getWallpaperLatest
import com.anime.live_wallpapershd.data.networking.ApiService.getWallpaperPopular
import com.anime.live_wallpapershd.data.networking.ApiService.getWallpaperPremium
import com.anime.live_wallpapershd.data.networking.ApiService.getWallpaperRandom
import com.anime.live_wallpapershd.data.networking.ApiService.getWallpaperRandomTag
import com.anime.live_wallpapershd.data.networking.ApiService.getWallpaperSlide
import com.anime.live_wallpapershd.data.networking.ApiService.getWallpaperTag
import com.anime.live_wallpapershd.data.networking.ApiService.getWallpaperTags
import com.anime.live_wallpapershd.data.networking.ApiService.packDownload
import com.anime.live_wallpapershd.data.networking.ApiService.register
import com.anime.live_wallpapershd.data.networking.ApiService.reportSticker
import com.anime.live_wallpapershd.data.networking.ApiService.uploadPack
import com.anime.live_wallpapershd.data.networking.NextPageAwarePagingSource
import com.anime.live_wallpapershd.data.networking.PagedResult
import com.anime.live_wallpapershd.data.networking.Result
import com.anime.live_wallpapershd.data.networking.ResultPagingSource
import com.anime.live_wallpapershd.data.networking.ResultPagingWallpaperSource
import com.anime.live_wallpapershd.data.networking.map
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