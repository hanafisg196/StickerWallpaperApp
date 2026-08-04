package com.animestickerappforwhatsapp.anime_sticker.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class StickerDetail(
    val identifier: Int,
    val name: String,
    val publisher: String,
    @SerialName("tray_image_file")
    val trayImageFile: String,
    @SerialName("publisher_email")
    val publisherEmail: String? = null,
    @SerialName("publisher_website")
    val publisherWebsite: String? = null,
    @SerialName("privacy_policy_website")
    val privacyPolicyWebsite: String? = null,
    @SerialName("license_agreement_website")
    val licenseAgreementWebsite: String? = null,
    val premium: String,
    val animated: String,
    val whatsapp: String,
    val telegram: String,
    val signal: String,
    @SerialName("signalurl")
    val signalUrl: String? = null,
    @SerialName("telegramurl")
    val telegramUrl: String? = null,
    val review: String,
    val trusted: String,
    val downloads: String,
    val size: String,
    val created: String,
    val user: String,
    val userid: String,
    val userimage: String,
    val stickers: List<Stickers>
){
    val isAnimated: Boolean
        get() = animated.toBoolean()

    val isPremium: Boolean
        get() = premium.toBoolean()

    val hasWhatsapp: Boolean
        get() = whatsapp.toBoolean()
}

@Serializable
data class Stickers(
    @SerialName("image_file_thum")
    val imageFileThumb: String,
    @SerialName("image_file")
    val imageFile: String,
    val emojis: List<String>
)