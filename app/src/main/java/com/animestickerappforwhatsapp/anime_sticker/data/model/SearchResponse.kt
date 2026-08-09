package com.animestickerappforwhatsapp.anime_sticker.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SearchResponses(
    val data: List<SearchResponse>,
    @SerialName("next_page_url")
    val nextPageUrl: String? = null
)

@Serializable
data class SearchResponse(
    @SerialName("id")
    val id: Int,

    @SerialName("collection_id")
    val collectionId: Int,

    @SerialName("user_id")
    val userId: Int,

    @SerialName("external_id")
    val externalId: Int? = null,

    @SerialName("title")
    val title: String,

    @SerialName("adaptive")
    val adaptive: Int,

    @SerialName("animated")
    val animated: Int,

    @SerialName("thumb_url")
    val thumbUrl: String,

    @SerialName("url")
    val url: String? = null,

    @SerialName("dark_url")
    val darkUrl: String? = null,

    @SerialName("mime_type")
    val mimeType: String,

    @SerialName("resolution")
    val resolution: String,

    @SerialName("featured")
    val featured: Int,

    @SerialName("type")
    val type: String,

    @SerialName("unlock_option")
    val unlockOption: String? = null,

    @SerialName("view_count")
    val viewCount: Int,

    @SerialName("download_count")
    val downloadCount: Int,

    @SerialName("status")
    val status: Int,

    @SerialName("review")
    val review: Int,

    @SerialName("storage_type")
    val storageType: String,

    @SerialName("created_at")
    val createdAt: String,

    @SerialName("updated_at")
    val updatedAt: String,

    @SerialName("is_owned")
    val isOwned: Boolean = false
)