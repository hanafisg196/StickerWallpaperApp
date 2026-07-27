package com.example.stickerwallpaperapp.provider

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.core.graphics.scale
import com.example.stickerwallpaperapp.data.repository.StickerPackRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream

object StickerFileUtils {

    private const val STICKER_SIZE = 512
    private const val TRAY_SIZE = 96
    private const val CONNECT_TIMEOUT_MS = 15_000
    private const val READ_TIMEOUT_MS = 15_000

    private const val MAX_STICKER_BYTES = 100 * 1024 // batas WhatsApp untuk static sticker
    private const val MAX_TRAY_BYTES = 50 * 1024      // batas WhatsApp untuk tray icon

    suspend fun downloadAndConvertToWebp(
        context: Context,
        imageUrl: String,
        packIdentifier: String,
        outputFileName: String,
        isTrayIcon: Boolean = false
    ): File = withContext(Dispatchers.IO) {
        val bytes = downloadBytes(imageUrl)
        val original = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            ?: throw IllegalArgumentException("Gagal decode gambar dari $imageUrl")

        val targetSize = if (isTrayIcon) TRAY_SIZE else STICKER_SIZE
        val squared = cropToSquare(original)
        val resized = squared.scale(targetSize, targetSize)

        val dir = StickerPackRepository.getPackDir(context, packIdentifier)
        val outFile = File(dir, outputFileName)

        var quality = if (isTrayIcon) 90 else 80
        val maxBytes = if (isTrayIcon) MAX_TRAY_BYTES else MAX_STICKER_BYTES

        // Kompres, dan kalau masih kelewat besar, turunkan kualitas bertahap.
        var finalBytesSize = compressAndWrite(resized, outFile, quality)
        while (finalBytesSize > maxBytes && quality > 40) {
            quality -= 15
            finalBytesSize = compressAndWrite(resized, outFile, quality)
        }

        if (finalBytesSize > maxBytes) {
            outFile.delete()
            if (!squared.isRecycled) squared.recycle()
            if (!resized.isRecycled && resized !== squared) resized.recycle()
            if (!original.isRecycled && original !== squared) original.recycle()
            throw IllegalStateException(
                "Ukuran file $outputFileName (${finalBytesSize / 1024}KB) masih melebihi batas WhatsApp (${maxBytes / 1024}KB) walau kualitas sudah diturunkan."
            )
        }

        if (!original.isRecycled && original !== squared) original.recycle()
        if (!squared.isRecycled && squared !== resized) squared.recycle()
        if (!resized.isRecycled) resized.recycle()

        outFile
    }

    private val client = OkHttpClient() // reuse, jangan bikin baru tiap call

    private fun downloadBytes(imageUrl: String): ByteArray {
        val request = Request.Builder().url(imageUrl).build()
        client.newCall(request).execute().use { response ->
            return response.body?.bytes() ?: throw IllegalStateException("Empty body")
        }
    }

    /** Crop ke tengah supaya jadi persegi sebelum di-resize, biar tidak distorsi. */
    private fun cropToSquare(bitmap: Bitmap): Bitmap {
        val size = minOf(bitmap.width, bitmap.height)
        if (bitmap.width == bitmap.height) return bitmap
        val x = (bitmap.width - size) / 2
        val y = (bitmap.height - size) / 2
        return Bitmap.createBitmap(bitmap, x, y, size, size)
    }

    private fun compressAndWrite(bitmap: Bitmap, outFile: File, quality: Int): Long {
        FileOutputStream(outFile).use { out ->
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                bitmap.compress(Bitmap.CompressFormat.WEBP_LOSSY, quality, out)
            } else {
                @Suppress("DEPRECATION")
                bitmap.compress(Bitmap.CompressFormat.WEBP, quality, out)
            }
        }
        return outFile.length()
    }

    /** Emoji dari API kamu ter-encode base64 (misal "8J+YgA==" = 😀). Decode + fallback wajib. */
    fun decodeEmojis(base64Emojis: List<String>): List<String> {
        val decoded = base64Emojis.mapNotNull { encoded ->
            if (encoded.isBlank()) return@mapNotNull null
            try {
                val text = String(Base64.decode(encoded, Base64.DEFAULT), Charsets.UTF_8)
                text.takeIf { it.isNotBlank() }
            } catch (e: Exception) {
                // Tangkap semua exception decode (IllegalArgumentException, ArrayIndexOutOfBoundsException, dll)
                null
            }
        }
        return decoded.ifEmpty { listOf("🙂") } // WhatsApp wajib minimal 1 emoji per sticker
    }
    private fun decodeSampled(bytes: ByteArray, targetSize: Int): Bitmap {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)

        var inSampleSize = 1
        val halfSize = minOf(options.outWidth, options.outHeight) / 2
        while (halfSize / inSampleSize >= targetSize) {
            inSampleSize *= 2
        }

        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, BitmapFactory.Options().apply {
            this.inSampleSize = inSampleSize
        }) ?: throw IllegalArgumentException("Gagal decode gambar")
    }
}