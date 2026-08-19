package com.animestickerappforwhatsapp.anime_sticker.data.networking

import com.animestickerappforwhatsapp.anime_sticker.BuildConfig

object HttpRoutes {
    //Sticker Route
    val SECURE_KEY get() = BuildConfig.SECURE_KEY
    val ITEM_PURCHASE_CODE get() = BuildConfig.ITEM_PURCHASE_CODE

    val BASE_URL_STICKER get()  = BuildConfig.BASE_URL_STICKER
    val API_URL get() = "$BASE_URL_STICKER/api"
    val SLIDE get() = "${API_URL}/slide/all/${SECURE_KEY}/${ITEM_PURCHASE_CODE}"
    val CATEGORY get() = "${API_URL}/category/all/${SECURE_KEY}/${ITEM_PURCHASE_CODE}"
    val CATEGORY_POPULAR get() = "${API_URL}/category/popular/${SECURE_KEY}/${ITEM_PURCHASE_CODE}"
    val LATEST_PACK get() = "${API_URL}/pack/all/"
    val STICKER_DETAIL = "${API_URL}/pack/by/id/"
    val GET_RATE = "${API_URL}/rate/get/"
    val ADD_RATE = "${API_URL}/rate/add/"
    val PACK_DOWNLOAD = "${API_URL}/pack/add/download/"
    val PACK_BY_CATEGORY = "${API_URL}/pack/by/category/"
    val PACK_BY_SEARCH = "${API_URL}/pack/by/query/"
    val PACK_BY_USER = "${API_URL}/pack/by/user/"
    val PACK_BY_ME = "${API_URL}/pack/by/me/"
    val FOLLOWING_LIST = "${API_URL}/user/followings/"
    val REGISTER = "${API_URL}/user/register/"
    val EDIT_TOKEN = "${API_URL}/user/token/"
    val PACK_UPLOAD = "${API_URL}/pack/upload/"
    val DO_FOLLOWING = "${API_URL}/user/follow/"
    val GET_ME = "${API_URL}/user/get/"
    val DO_REPORT = "${API_URL}/support/add/"
    val FIREBASE_DEVICE_TOKEN = "${API_URL}/device/"
    val CHECK_VERSION = "${API_URL}/version/check/"
    val CHECK_USER = "${API_URL}/user/check/"



    //Wallpaper Route
    val BASE_URL_WP get() = BuildConfig.BASE_URL_WALLPAPER
    val API_WP get() = "$BASE_URL_WP/api"
    val IMAGE_URL get() = "${BASE_URL_WP}/storage/"
    val IMAGE_GET get() = "${API_URL}/get/"
    val IMGBB_URL get() = "https://i.ibb.co/"
    val IMGUR_URL get() = "https://i.imgur.com/"

     val WALLPAPER_DETAIL get()  = "$API_WP/wallpaper"
     val WALLPAPER_SLIDE get() = "$API_WP/slides"
     val WALLPAPER_CATEGORIES get() = "$API_WP/collection/all"
     val WALLPAPER_TAGS get() = "$API_WP/tags/all"
     val WALLPAPERS_LATEST get() = "$API_WP/wallpapers/free/new"
     val WALLPAPER_BY_CATEGORIES get()  = "$API_WP/collection/wallpapers/free"
     val WALLPAPER_BY_TAG get()  = "$API_WP/wallpapers/tag"
     val WALLPAPER_BY_SEARCH get()  = "$API_WP/search"
     val WALLPAPER_RANDOM_TAG get()  = "$API_WP/random/tag"

    val WALLPAPERS_FREE_RANDOM get()   = "$API_WP/wallpapers/free/random"
    val WALLPAPERS_PREMIUM get()  = "$API_WP/wallpapers/premium/new"
    val WALLPAPERS_POPULAR get()  = "$API_WP/wallpapers/popular"
    val DOWNLOAD_WALLPAPER get() = "$API_WP/download/wallpaper"






}