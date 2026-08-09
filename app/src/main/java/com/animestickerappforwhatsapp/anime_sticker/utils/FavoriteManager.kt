package com.animestickerappforwhatsapp.anime_sticker.utils

import com.animestickerappforwhatsapp.anime_sticker.data.model.FavoritePack
import com.pixplicity.easyprefs.library.Prefs
import org.json.JSONArray
import org.json.JSONObject

object FavoriteManager {

    private const val KEY_FAVORITES = "FAVORITE_PACKS_JSON"

    private fun getFavoritesMap(): LinkedHashMap<String, FavoritePack> {
        val json = Prefs.getString(KEY_FAVORITES, "[]")
        val result = LinkedHashMap<String, FavoritePack>()
        runCatching {
            val array = JSONArray(json)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val thumbsArray = obj.getJSONArray("thumbnails")
                val thumbs = mutableListOf<String>()
                for (j in 0 until thumbsArray.length()) {
                    thumbs.add(thumbsArray.getString(j))
                }
                val pack = FavoritePack(
                    id = obj.getInt("id"),
                    title = obj.getString("title"),
                    username = obj.getString("username"),
                    thumbnails = thumbs,
                    downloads = obj.optString("downloads", ""),
                    size = obj.optString("size", ""),
                    createdAgo = obj.optString("createdAgo", "")
                )
                result[pack.id.toString()] = pack
            }
        }
        return result
    }

    private fun saveFavoritesMap(map: LinkedHashMap<String, FavoritePack>) {
        val array = JSONArray()
        map.values.forEach { pack ->
            val obj = JSONObject().apply {
                put("id", pack.id)
                put("title", pack.title)
                put("username", pack.username)
                put("thumbnails", JSONArray(pack.thumbnails))
                put("downloads", pack.downloads)
                put("size", pack.size)
                put("createdAgo", pack.createdAgo)
            }
            array.put(obj)
        }
        Prefs.putString(KEY_FAVORITES, array.toString())
    }

    fun isFavorite(packId: Int): Boolean {
        return getFavoritesMap().containsKey(packId.toString())
    }

    /**
     * Toggle favorite. Kalau belum ada -> ditambahkan pakai data [pack].
     * Kalau sudah ada -> dihapus.
     * Return state baru (true = jadi favorite, false = dihapus).
     */
    fun toggleFavorite(pack: FavoritePack): Boolean {
        val map = getFavoritesMap()
        val idStr = pack.id.toString()
        val newState: Boolean

        if (map.containsKey(idStr)) {
            map.remove(idStr)
            newState = false
        } else {
            map[idStr] = pack
            newState = true
        }

        saveFavoritesMap(map)
        return newState
    }

    fun getAllFavorites(): List<FavoritePack> {
        // dibalik biar yang terakhir difavoritkan muncul paling atas
        return getFavoritesMap().values.toList().asReversed()
    }
}