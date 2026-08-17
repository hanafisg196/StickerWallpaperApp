package com.animestickerappforwhatsapp.anime_sticker.utils

import android.app.DownloadManager
import android.content.Context
import android.os.Environment
import android.webkit.MimeTypeMap
import android.widget.Toast
import androidx.core.net.toUri

fun downloadWallpaper(
    context: Context,
    mediaUrl: String,
    customFileName: String? = null
): Boolean {
    if (mediaUrl.isBlank()) {
        Toast.makeText(context, "Invalid media URL", Toast.LENGTH_SHORT).show()
        return false
    }

    return try {
        val uri = mediaUrl.toUri()

        val fileExtension = MimeTypeMap.getFileExtensionFromUrl(mediaUrl)
            ?.lowercase()
            ?.ifEmpty { null }
            ?: "jpg"
        val mimeType = MimeTypeMap.getSingleton().getMimeTypeFromExtension(fileExtension)
            ?: if (fileExtension in listOf("mp4", "mkv", "webm", "avi")) "video/*" else "image/*"
        val finalFileName = customFileName ?: "anime_wallpaper_${System.currentTimeMillis()}.$fileExtension"

        val request = DownloadManager.Request(uri).apply {
            setTitle("Downloading Wallpaper")
            setDescription("File is being saved to the gallery...")
            setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            setDestinationInExternalPublicDir(Environment.DIRECTORY_PICTURES, "AnimeWallpaper/$finalFileName")
            setMimeType(mimeType)
            setAllowedOverMetered(true)
            setAllowedOverRoaming(true)
        }

        val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager
        downloadManager?.enqueue(request)
        true
    } catch (e: Exception) {
        Toast.makeText(context, "Failed to download: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        false
    }
}