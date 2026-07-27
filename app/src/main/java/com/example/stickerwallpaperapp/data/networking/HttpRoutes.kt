package com.example.stickerwallpaperapp.data.networking

object HttpRoutes {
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




}