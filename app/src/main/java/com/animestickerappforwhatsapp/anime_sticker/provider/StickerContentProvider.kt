package com.animestickerappforwhatsapp.anime_sticker.provider

import android.content.ContentProvider
import android.content.ContentValues
import android.content.UriMatcher
import android.content.res.AssetFileDescriptor
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.ParcelFileDescriptor
import com.animestickerappforwhatsapp.anime_sticker.data.model.StickerPackWhatsapp
import com.animestickerappforwhatsapp.anime_sticker.data.repository.StickerPackRepository
import java.io.FileNotFoundException

class StickerContentProvider : ContentProvider() {

    companion object {
        const val STICKER_PACK_IDENTIFIER_IN_QUERY = "sticker_pack_identifier"
        const val STICKER_PACK_NAME_IN_QUERY = "sticker_pack_name"
        const val STICKER_PACK_PUBLISHER_IN_QUERY = "sticker_pack_publisher"
        const val STICKER_PACK_ICON_IN_QUERY = "sticker_pack_icon"
        const val ANDROID_APP_DOWNLOAD_LINK_IN_QUERY = "android_play_store_link"
        const val IOS_APP_DOWNLOAD_LINK_IN_QUERY = "ios_app_download_link"
        const val PUBLISHER_EMAIL = "sticker_pack_publisher_email"
        const val PUBLISHER_WEBSITE = "sticker_pack_publisher_website"
        const val PRIVACY_POLICY_WEBSITE = "sticker_pack_privacy_policy_website"
        const val LICENSE_AGREEMENT_WEBSITE = "sticker_pack_license_agreement_website"
        const val IMAGE_DATA_VERSION = "image_data_version"
        const val AVOID_CACHE = "whatsapp_will_not_cache_stickers"
        const val ANIMATED_STICKER_PACK = "animated_sticker_pack"

        const val STICKER_FILE_NAME_IN_QUERY = "sticker_file_name"
        const val STICKER_FILE_EMOJI_IN_QUERY = "sticker_emoji"
        const val STICKER_FILE_ACCESSIBILITY_TEXT_IN_QUERY = "sticker_accessibility_text"

        private const val METADATA = "metadata"
        private const val METADATA_CODE = 1
        private const val METADATA_CODE_FOR_SINGLE_PACK = 2
        private const val STICKERS = "stickers"
        private const val STICKERS_CODE = 3
        private const val STICKERS_ASSET = "stickers_asset"
        private const val STICKERS_ASSET_CODE = 4

        private lateinit var MATCHER: UriMatcher
        private var builtVersion = -1

        private fun buildMatcher(authority: String, packs: List<StickerPackWhatsapp>) {
            val matcher = UriMatcher(UriMatcher.NO_MATCH)
            matcher.addURI(authority, METADATA, METADATA_CODE)
            matcher.addURI(authority, "$METADATA/*", METADATA_CODE_FOR_SINGLE_PACK)
            matcher.addURI(authority, "$STICKERS/*", STICKERS_CODE)
            for (pack in packs) {
                matcher.addURI(
                    authority,
                    "$STICKERS_ASSET/${pack.identifier}/${pack.trayImageFile}",
                    STICKERS_ASSET_CODE
                )
                for (sticker in pack.stickers) {
                    matcher.addURI(
                        authority,
                        "$STICKERS_ASSET/${pack.identifier}/${sticker.imageFileName}",
                        STICKERS_ASSET_CODE
                    )
                }
            }
            MATCHER = matcher
        }

        /** Rebuild matcher kalau belum pernah dibuat ATAU kalau ada pack baru sejak terakhir build. */
        fun ensureMatcher(authority: String): UriMatcher {
            if (!::MATCHER.isInitialized || builtVersion != StickerPackRepository.version) {
                buildMatcher(authority, StickerPackRepository.getCachedPacks())
                builtVersion = StickerPackRepository.version
            }
            return MATCHER
        }
    }

    private fun authority(): String = "${context!!.packageName}.stickercontentprovider"

    override fun onCreate(): Boolean {
        ensureMatcher(authority())
        return true
    }

    override fun query(
        uri: Uri,
        projection: Array<String>?,
        selection: String?,
        selectionArgs: Array<String>?,
        sortOrder: String?
    ): Cursor {
        val matcher = ensureMatcher(authority())

        return when (matcher.match(uri)) {
            METADATA_CODE -> getStickerPackInfo(uri, StickerPackRepository.getCachedPacks())
            METADATA_CODE_FOR_SINGLE_PACK -> {
                val packIdentifier = uri.lastPathSegment
                val pack = StickerPackRepository.getCachedPacks()
                    .firstOrNull { it.identifier == packIdentifier }
                getStickerPackInfo(uri, if (pack != null) listOf(pack) else emptyList())
            }
            STICKERS_CODE -> getStickersForAPack(uri)
            else -> throw IllegalArgumentException("Unknown URI: $uri")
        }
    }

    private fun getStickerPackInfo(uri: Uri, packs: List<StickerPackWhatsapp>): Cursor {
        val columns = arrayOf(
            STICKER_PACK_IDENTIFIER_IN_QUERY, STICKER_PACK_NAME_IN_QUERY,
            STICKER_PACK_PUBLISHER_IN_QUERY, STICKER_PACK_ICON_IN_QUERY,
            ANDROID_APP_DOWNLOAD_LINK_IN_QUERY, IOS_APP_DOWNLOAD_LINK_IN_QUERY,
            PUBLISHER_EMAIL, PUBLISHER_WEBSITE, PRIVACY_POLICY_WEBSITE,
            LICENSE_AGREEMENT_WEBSITE, IMAGE_DATA_VERSION, AVOID_CACHE, ANIMATED_STICKER_PACK
        )
        val cursor = MatrixCursor(columns)
        for (pack in packs) {
            cursor.newRow()
                .add(pack.identifier).add(pack.name).add(pack.publisher)
                .add(pack.trayImageFile).add(pack.androidPlayStoreLink).add(pack.iosAppStoreLink)
                .add(pack.publisherEmail).add(pack.publisherWebsite)
                .add(pack.privacyPolicyWebsite).add(pack.licenseAgreementWebsite)
                .add(pack.imageDataVersion)
                .add(if (pack.avoidCache) 1 else 0)
                .add(if (pack.animatedStickerPack) 1 else 0)
        }
        cursor.setNotificationUri(context!!.contentResolver, uri)
        return cursor
    }

    private fun getStickersForAPack(uri: Uri): Cursor {
        val packIdentifier = uri.pathSegments[1]
        val cursor = MatrixCursor(
            arrayOf(STICKER_FILE_NAME_IN_QUERY, STICKER_FILE_EMOJI_IN_QUERY, STICKER_FILE_ACCESSIBILITY_TEXT_IN_QUERY)
        )
        val pack = StickerPackRepository.getCachedPacks().firstOrNull { it.identifier == packIdentifier }
        pack?.stickers?.forEach { sticker ->
            cursor.newRow()
                .add(sticker.imageFileName)
                .add(sticker.emojis.joinToString(","))
                .add(sticker.accessibilityText)
        }
        cursor.setNotificationUri(context!!.contentResolver, uri)
        return cursor
    }

    override fun openAssetFile(uri: Uri, mode: String): AssetFileDescriptor {
        val matcher = ensureMatcher(authority())

        return when (matcher.match(uri)) {
            STICKERS_ASSET_CODE -> {
                val packIdentifier = uri.pathSegments[1]
                val fileName = uri.pathSegments[2]
                val file = StickerPackRepository.getStickerFile(context!!, packIdentifier, fileName)
                    ?: throw FileNotFoundException("Sticker file not found: $fileName")
                AssetFileDescriptor(
                    ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY),
                    0, AssetFileDescriptor.UNKNOWN_LENGTH
                )
            }
            else -> throw FileNotFoundException("Unknown URI: $uri")
        }
    }

    override fun getType(uri: Uri): String? {
        val matcher = ensureMatcher(authority())
        val authority = authority()
        return when (matcher.match(uri)) {
            METADATA_CODE -> "vnd.android.cursor.dir/vnd.$authority.$METADATA"
            METADATA_CODE_FOR_SINGLE_PACK -> "vnd.android.cursor.item/vnd.$authority.$METADATA"
            STICKERS_CODE -> "vnd.android.cursor.dir/vnd.$authority.$STICKERS"
            STICKERS_ASSET_CODE -> "image/webp"
            else -> null
        }
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri = throw UnsupportedOperationException()
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<String>?): Int = throw UnsupportedOperationException()
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<String>?): Int = throw UnsupportedOperationException()
}