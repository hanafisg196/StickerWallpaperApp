package com.animestickerappforwhatsapp.anime_sticker.provider



import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.animestickerappforwhatsapp.anime_sticker.data.model.StickerPackWhatsapp


const val WHATSAPP_ADD_PACK_REQUEST_CODE = 200
private const val WHATSAPP_CONSUMER_PACKAGE = "com.whatsapp"
private const val WHATSAPP_BUSINESS_PACKAGE = "com.whatsapp.w4b"
private const val ACTION_ENABLE_STICKER_PACK = "com.whatsapp.intent.action.ENABLE_STICKER_PACK"

const val EXTRA_STICKER_PACK_ID = "sticker_pack_id"
const val EXTRA_STICKER_PACK_AUTHORITY = "sticker_pack_authority"
const val EXTRA_STICKER_PACK_NAME = "sticker_pack_name"

fun addStickerPackToWhatsApp(activity: Activity, pack: StickerPackWhatsapp) {
    val authority = "${activity.packageName}.stickercontentprovider"
    val intent = Intent(ACTION_ENABLE_STICKER_PACK).apply {
        putExtra(EXTRA_STICKER_PACK_ID, pack.identifier)
        putExtra(EXTRA_STICKER_PACK_AUTHORITY, authority)
        putExtra(EXTRA_STICKER_PACK_NAME, pack.name)
        setPackage(resolveWhatsAppPackage(activity))
    }
    try {
        activity.startActivityForResult(intent, WHATSAPP_ADD_PACK_REQUEST_CODE)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(activity, "WhatsApp tidak terpasang di perangkat ini", Toast.LENGTH_SHORT).show()
    }
}

private fun resolveWhatsAppPackage(context: Context): String {
    val pm = context.packageManager
    return try {
        pm.getPackageInfo(WHATSAPP_CONSUMER_PACKAGE, 0)
        WHATSAPP_CONSUMER_PACKAGE
    } catch (e: Exception) {
        WHATSAPP_BUSINESS_PACKAGE
    }
}