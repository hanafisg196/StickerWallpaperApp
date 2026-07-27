package com.example.stickerwallpaperapp.data.networking

import android.util.Log
import com.example.stickerwallpaperapp.data.model.AddRateResponse
import com.example.stickerwallpaperapp.data.model.Category
import com.example.stickerwallpaperapp.data.model.RateResponse
import com.example.stickerwallpaperapp.data.model.Slide
import com.example.stickerwallpaperapp.data.model.StickerDetail
import com.example.stickerwallpaperapp.data.model.StickerPack
import com.example.stickerwallpaperapp.data.networking.HttpRoutes.ITEM_PURCHASE_CODE
import com.example.stickerwallpaperapp.data.networking.HttpRoutes.SECURE_KEY
import io.ktor.client.HttpClient
import io.ktor.client.request.forms.FormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.headers
import io.ktor.client.request.setBody
import io.ktor.client.request.url
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.Parameters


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

}
