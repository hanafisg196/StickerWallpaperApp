package com.animestickerappforwhatsapp.anime_sticker.data.repository

import android.content.Context
import com.animestickerappforwhatsapp.anime_sticker.data.model.StickerPackWhatsapp
import java.io.File
import java.util.concurrent.ConcurrentHashMap

object StickerPackRepository {

    private val cachedPacks = ConcurrentHashMap<String, StickerPackWhatsapp>()

    @Volatile
    var version: Int = 0
        private set

    fun putPack(pack: StickerPackWhatsapp) {
        cachedPacks[pack.identifier] = pack
        version++
    }

    fun removePack(packIdentifier: String) {
        if (cachedPacks.remove(packIdentifier) != null) {
            version++
        }
    }

    fun getCachedPacks(): List<StickerPackWhatsapp> = cachedPacks.values.toList()

    fun getPackDir(context: Context, packIdentifier: String): File {
        val dir = File(context.filesDir, "sticker_packs/$packIdentifier")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun getStickerFile(context: Context, packIdentifier: String, fileName: String): File? {
        val file = File(getPackDir(context, packIdentifier), fileName)
        return if (file.exists()) file else null
    }
}