package com.animestickerappforwhatsapp.anime_sticker.data.model

data class StickerPackWhatsapp(
    val identifier: String,
    val name: String,
    val publisher: String,
    val trayImageFile: String,
    val stickers: List<StickerWhatsapp>,
    val androidPlayStoreLink: String = "",
    val iosAppStoreLink: String = "",
    val publisherEmail: String = "",
    val publisherWebsite: String = "",
    val privacyPolicyWebsite: String = "",
    val licenseAgreementWebsite: String = "",
    val imageDataVersion: String = "1",
    val avoidCache: Boolean = true,
    val animatedStickerPack: Boolean = false
)

data class StickerWhatsapp(
    val imageFileName: String,
    val emojis: List<String>,
    val accessibilityText: String? = null
)