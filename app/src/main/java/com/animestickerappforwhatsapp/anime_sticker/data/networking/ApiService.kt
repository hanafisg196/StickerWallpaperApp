package com.animestickerappforwhatsapp.anime_sticker.data.networking

import com.animestickerappforwhatsapp.anime_sticker.data.model.AddRateResponse
import com.animestickerappforwhatsapp.anime_sticker.data.model.Category
import com.animestickerappforwhatsapp.anime_sticker.data.model.FollowResponse
import com.animestickerappforwhatsapp.anime_sticker.data.model.RateResponse
import com.animestickerappforwhatsapp.anime_sticker.data.model.RegisterResponse
import com.animestickerappforwhatsapp.anime_sticker.data.model.Slide
import com.animestickerappforwhatsapp.anime_sticker.data.model.StickerDetail
import com.animestickerappforwhatsapp.anime_sticker.data.model.StickerPack
import com.animestickerappforwhatsapp.anime_sticker.data.model.TokenResponse
import com.animestickerappforwhatsapp.anime_sticker.data.model.UploadPackResponse
import com.animestickerappforwhatsapp.anime_sticker.data.model.UserFollow
import com.animestickerappforwhatsapp.anime_sticker.data.networking.HttpRoutes.ITEM_PURCHASE_CODE
import com.animestickerappforwhatsapp.anime_sticker.data.networking.HttpRoutes.SECURE_KEY

import io.ktor.client.HttpClient
import io.ktor.client.request.forms.FormDataContent
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.headers
import io.ktor.client.request.setBody
import io.ktor.client.request.url
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.Parameters
import java.io.File


object ApiService {
    suspend fun HttpClient.getSlide(): Result<List<Slide>> =
        getResults<List<Slide>> {
            url(HttpRoutes.SLIDE)
            method = HttpMethod.Get
        }
    suspend fun HttpClient.getCategoryPopular(): Result<List<Category>> =
        getResults<List<Category>> {
            url(HttpRoutes.CATEGORY_POPULAR)
            method = HttpMethod.Get
        }
    suspend fun HttpClient.getCategoryAll(): Result<List<Category>> =
        getResults<List<Category>> {
            url(HttpRoutes.CATEGORY)
            method = HttpMethod.Get
        }
    suspend fun HttpClient.getPacks(page: Int = 0, order : String) =
        getResults<List<StickerPack>> {
            url("${HttpRoutes.LATEST_PACK}${page}/${order}/${SECURE_KEY}/${ITEM_PURCHASE_CODE}")
            method = HttpMethod.Get
        }

    suspend fun HttpClient.getStickerDetail(identifier: Int): Result<StickerDetail> {
        return getResults<StickerDetail> {
            url("${HttpRoutes.STICKER_DETAIL}${identifier}/${SECURE_KEY}/${ITEM_PURCHASE_CODE}")
            method = HttpMethod.Get
        }
    }
    suspend fun HttpClient.getRate(userId: String, packId : Int): Result<RateResponse> {
        return getResults<RateResponse> {
            url("${HttpRoutes.GET_RATE}${userId}/${packId}/${SECURE_KEY}/${ITEM_PURCHASE_CODE}")
            method = HttpMethod.Get
        }
    }
    suspend fun HttpClient.addRate(userId: String, packId: Int, value: Float): Result<AddRateResponse> {
        return getResults<AddRateResponse> {
            url("${HttpRoutes.ADD_RATE}${userId}/${packId}/${value}/${SECURE_KEY}/${ITEM_PURCHASE_CODE}")
            method = HttpMethod.Get
        }
    }
    suspend fun HttpClient.packDownload(id: Int) =
        getResults<Int> {
            url("${HttpRoutes.PACK_DOWNLOAD}${SECURE_KEY}/${ITEM_PURCHASE_CODE}/")
            method = HttpMethod.Post
            headers {
                append(HttpHeaders.Accept, "application/json")
            }
            setBody(FormDataContent(Parameters.build {
                append("id", id.toString())
            }))
        }
    suspend fun HttpClient.getPackByCategory(
        page: Int = 0,
        order : String,
        category : Int
    ) =
        getResults<List<StickerPack>> {
            url("${HttpRoutes.PACK_BY_CATEGORY}${page}/${order}/${category}/${SECURE_KEY}/${ITEM_PURCHASE_CODE}")
            method = HttpMethod.Get
        }
    suspend fun HttpClient.getPackBySearch(page: Int = 0, query : String) =
        getResults<List<StickerPack>> {
            url("${HttpRoutes.PACK_BY_SEARCH}${page}/${query}/${SECURE_KEY}/${ITEM_PURCHASE_CODE}")
            method = HttpMethod.Get
        }
    suspend fun HttpClient.getFollowing(
        userId : Int
    ): Result<List<UserFollow>> =
        getResults<List<UserFollow>> {
            url("${HttpRoutes.FOLLOWING_LIST}${userId}/${SECURE_KEY}/${ITEM_PURCHASE_CODE}")
            method = HttpMethod.Get
        }

    suspend fun HttpClient.register(
        name: String,
        username: String,
        password: String,
        type: String,
        image: String
    ) =
        getResults<RegisterResponse> {
            url("${HttpRoutes.REGISTER}${SECURE_KEY}/${ITEM_PURCHASE_CODE}/")
            method = HttpMethod.Post
            headers {
                append(HttpHeaders.Accept, "application/json")
            }
            setBody(FormDataContent(Parameters.build {
                append("name", name)
                append("username", username)
                append("password", password)
                append("type", type)
                append("image", image)
            }))
        }
    suspend fun HttpClient.editToken(
        id: Int,
        key: String,
        token: String,
        name: String
    ) =
        getResults<TokenResponse> {
            url("${HttpRoutes.EDIT_TOKEN}${SECURE_KEY}/${ITEM_PURCHASE_CODE}/")
            method = HttpMethod.Post
            headers {
                append(HttpHeaders.Accept, "application/json")
            }
            setBody(FormDataContent(Parameters.build {
                append("id", id.toString())
                append("key", key)
                append("token", token)
                append("name", name)
            }))
        }
    suspend fun HttpClient.getPacksByUser(page: Int = 0, order : String, userId : Int) =
        getResults<List<StickerPack>> {
            url("${HttpRoutes.PACK_BY_USER}${page}/${order}/$userId/${SECURE_KEY}/${ITEM_PURCHASE_CODE}")
            method = HttpMethod.Get
        }
    suspend fun HttpClient.getPacksByMe(page: Int = 0, userId : Int) =
        getResults<List<StickerPack>> {
            url("${HttpRoutes.PACK_BY_ME}${page}/${userId}/${SECURE_KEY}/${ITEM_PURCHASE_CODE}")
            method = HttpMethod.Get
        }
    suspend fun HttpClient.uploadPack(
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
    ) = getResults<UploadPackResponse> {
        url("${HttpRoutes.PACK_UPLOAD}${SECURE_KEY}/${ITEM_PURCHASE_CODE}/")
        method = HttpMethod.Post
        headers {
            append(HttpHeaders.Accept, "application/json")
        }
        setBody(
            MultiPartFormDataContent(
                formData {
                    append(
                        "uploaded_file",           // ✅ ganti dari "file"
                        trayFile.readBytes(),
                        Headers.build {
                            append(HttpHeaders.ContentType, "image/webp")
                            append(HttpHeaders.ContentDisposition, "filename=\"${trayFile.name}\"")
                        }
                    )
                    stickerFiles.forEachIndexed { index, stickerFile ->
                        append(
                            "sticker_$index",       // ✅ ganti dari "files", pakai index
                            stickerFile.readBytes(),
                            Headers.build {
                                append(HttpHeaders.ContentType, "image/webp")
                                append(
                                    HttpHeaders.ContentDisposition,
                                    "filename=\"${stickerFile.name}\""
                                )
                            }
                        )
                    }
                    append("size", size.toString())
                    append("id", id)
                    append("key", key)
                    append("name", name)
                    append("publisher", publisher)
                    append("email", email)
                    append("website", website)
                    append("privacy", privacy)
                    append("license", license)
                    append("categories", categories)
                }
            )
        )
    }
    suspend fun HttpClient.doFollow(
        user: Int,
        follower: Int,
        key : String
    ): Result<FollowResponse> =
        getResults<FollowResponse> {
            url("${HttpRoutes.DO_FOLLOWING}${user}/${follower}/$key/${SECURE_KEY}/${ITEM_PURCHASE_CODE}")
            method = HttpMethod.Get
        }
}
