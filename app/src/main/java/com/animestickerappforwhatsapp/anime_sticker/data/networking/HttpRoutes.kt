package com.animestickerappforwhatsapp.anime_sticker.data.networking

object HttpRoutes {
    //Sticker Route
    val SECURE_KEY : String  = "hm7237aOxvPxMBYR2ZdYQO0lRubrgvXU"
    var ITEM_PURCHASE_CODE: String = "ITEM_PURCHASE_CODE"
    var BASE_URL: String? = "https://stik.kyoani-publisher.xyz"
    val API_URL get() = "$BASE_URL/api"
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


    //Wallpaper Route
    const val BASE_URL_WP = "https://volt.kyoani-publisher.xyz"
    const val API_WP = "$BASE_URL_WP/api"
    val SLIDES = "$API_WP/slides"
    val WALLPAPERS_FREE = "$API_WP/wallpapers/free/new"
    val WALLPAPERS_FREE_RANDOM  = "$API_WP/wallpapers/free/random"
    val WALLPAPERS_PREMIUM = "$API_WP/wallpapers/premium/new"
    val WALLPAPERS_PREMIUM_RANDOM = "$API_WP/wallpapers/premium/random"
    val IMAGE_URL get() = "$API_WP/storage/"
    val IMAGE_GET get() = "$API_WP/get/"





}