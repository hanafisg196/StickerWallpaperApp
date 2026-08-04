package com.animestickerappforwhatsapp.anime_sticker.provider

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.core.graphics.scale
import com.animestickerappforwhatsapp.anime_sticker.data.repository.StickerPackRepository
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
    private const val MAX_ANIMATED_STICKER_BYTES = 500 * 1024 // batas WhatsApp untuk animated sticker

    private val client = OkHttpClient() // reuse, jangan bikin baru tiap call

    // ---------------------------------------------------------------------
    // STATIC STICKER (webp biasa / dari sumber non-webp yang perlu di-convert)
    // ---------------------------------------------------------------------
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

    // ---------------------------------------------------------------------
    // ANIMATED STICKER (animated webp)
    // PENTING: jangan lewat BitmapFactory/Bitmap.compress -> itu cuma ambil
    // 1 frame dan bakal mematikan animasinya. Simpan raw bytes langsung.
    // ---------------------------------------------------------------------
    suspend fun downloadAnimatedWebp(
        context: Context,
        imageUrl: String,
        packIdentifier: String,
        outputFileName: String
    ): File = withContext(Dispatchers.IO) {
        val bytes = downloadBytes(imageUrl)

        require(isWebp(bytes)) {
            "File dari $imageUrl bukan format WebP (RIFF/WEBP header tidak ditemukan)"
        }
        require(isAnimatedWebp(bytes)) {
            "File dari $imageUrl adalah WebP statis, bukan animated webp (flag ANIM tidak ditemukan)"
        }

        val (width, height) = getCanvasSize(bytes)
        require(width == STICKER_SIZE && height == STICKER_SIZE) {
            "Dimensi animated sticker $outputFileName (${width}x${height}) harus 512x512. " +
                    "Resize animated webp tidak didukung di client, minta backend kirim ukuran yang sudah benar."
        }

        require(bytes.size <= MAX_ANIMATED_STICKER_BYTES) {
            "Ukuran animated sticker $outputFileName (${bytes.size / 1024}KB) melebihi batas WhatsApp " +
                    "(${MAX_ANIMATED_STICKER_BYTES / 1024}KB). Minta backend kompres ulang " +
                    "(turunkan fps/jumlah frame/quality), client tidak bisa re-encode animated webp."
        }

        val dir = StickerPackRepository.getPackDir(context, packIdentifier)
        val outFile = File(dir, outputFileName)
        outFile.writeBytes(bytes)
        outFile
    }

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
                null
            }
        }
        return decoded.ifEmpty { listOf("🙂") }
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

    // ---------------------------------------------------------------------
    // WebP header parsing helpers (RIFF container)
    // ---------------------------------------------------------------------

    /** Cek signature RIFF....WEBP di 12 byte pertama. */
    private fun isWebp(bytes: ByteArray): Boolean {
        if (bytes.size < 12) return false
        val riff = String(bytes, 0, 4, Charsets.US_ASCII)
        val webp = String(bytes, 8, 4, Charsets.US_ASCII)
        return riff == "RIFF" && webp == "WEBP"
    }

    /**
     * Cek apakah webp ini animated: harus format extended (VP8X) dengan
     * animation flag menyala, ATAU langsung ketemu chunk ANIM/ANMF.
     */
    private fun isAnimatedWebp(bytes: ByteArray): Boolean {
        if (bytes.size < 21) return false
        val fourCc = String(bytes, 12, 4, Charsets.US_ASCII)
        if (fourCc != "VP8X") return false
        val flags = bytes[20].toInt()
        val animationFlag = (flags shr 1) and 1
        return animationFlag == 1
    }

    /** Ambil canvas width/height dari header VP8X (24 bit little-endian, minus 1). */
    private fun getCanvasSize(bytes: ByteArray): Pair<Int, Int> {
        require(bytes.size >= 30) { "File terlalu kecil untuk berisi header VP8X" }
        val w = (bytes[24].toInt() and 0xFF) or
                ((bytes[25].toInt() and 0xFF) shl 8) or
                ((bytes[26].toInt() and 0xFF) shl 16)
        val h = (bytes[27].toInt() and 0xFF) or
                ((bytes[28].toInt() and 0xFF) shl 8) or
                ((bytes[29].toInt() and 0xFF) shl 16)
        return (w + 1) to (h + 1)
    }
    // ---------------------------------------------------------------------
    // STATIC STICKER DARI URI LOKAL (galeri, hasil crop, hasil remove-bg)
    // Sama seperti downloadAndConvertToWebp, tapi skip proses download
    // karena gambar sudah ada di device.
    // ---------------------------------------------------------------------
    suspend fun convertLocalUriToWebp(
        context: Context,
        sourceUri: android.net.Uri,
        packIdentifier: String,
        outputFileName: String,
        isTrayIcon: Boolean = false
    ): File = withContext(Dispatchers.IO) {
        val bytes = context.contentResolver.openInputStream(sourceUri)?.use { it.readBytes() }
            ?: throw IllegalStateException("Tidak bisa membaca gambar dari $sourceUri")

        val original = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            ?: throw IllegalArgumentException("Gagal decode gambar dari $sourceUri")

        val targetSize = if (isTrayIcon) TRAY_SIZE else STICKER_SIZE
        val squared = cropToSquare(original)
        val resized = squared.scale(targetSize, targetSize)

        val dir = StickerPackRepository.getPackDir(context, packIdentifier)
        val outFile = File(dir, outputFileName)

        var quality = if (isTrayIcon) 90 else 80
        val maxBytes = if (isTrayIcon) MAX_TRAY_BYTES else MAX_STICKER_BYTES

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
}