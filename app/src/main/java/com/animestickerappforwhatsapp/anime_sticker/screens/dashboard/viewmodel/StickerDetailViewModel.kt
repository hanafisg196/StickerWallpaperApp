package com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.animestickerappforwhatsapp.anime_sticker.data.model.RateResponse
import com.animestickerappforwhatsapp.anime_sticker.data.model.StickerPackWhatsapp
import com.animestickerappforwhatsapp.anime_sticker.data.model.StickerWhatsapp
import com.animestickerappforwhatsapp.anime_sticker.data.model.Stickers
import com.animestickerappforwhatsapp.anime_sticker.data.model.isFollowing
import com.animestickerappforwhatsapp.anime_sticker.data.networking.Result
import com.animestickerappforwhatsapp.anime_sticker.data.repository.NetworkRepository
import com.animestickerappforwhatsapp.anime_sticker.data.repository.StickerPackRepository
import com.animestickerappforwhatsapp.anime_sticker.provider.StickerContentProvider
import com.animestickerappforwhatsapp.anime_sticker.provider.StickerFileUtils
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.sticker.StickerItem
import com.pixplicity.easyprefs.library.Prefs
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import java.io.File

class StickerDetailViewModel(
    private val networkRepository: NetworkRepository,
) : ViewModel() {

    private val _isReportLoading = MutableLiveData(false)
    val isReportLoading: LiveData<Boolean> = _isReportLoading

    fun reportSticker(
        email: String,
        name: String,
        message: String,
    ){
        viewModelScope.launch {
            _isReportLoading.value = true
            when (val result = networkRepository.reportSticker(
                email,
                name,
                message,
            )) {
                is Result.Success -> {
                    _isReportLoading.value = false
                }
                is Result.Loading -> {
                    Log.d("Report Process", "⏳ Loading...")
                }
                is Result.Error -> {

                    Log.d("Report Process", "❌ Error: $result")
                }
            }
        }
    }


    private val _isFollowing = MutableLiveData(false)
    val isFollowing: LiveData<Boolean> = _isFollowing

    private val _isFollowLoading = MutableLiveData(false)
    val isFollowLoading: LiveData<Boolean> = _isFollowLoading

    private val _code = MutableLiveData<Int>()
    val code: LiveData<Int> = _code

    fun doFollow(user: Int) {
        val wasFollowing = _isFollowing.value ?: false
        _isFollowing.value = !wasFollowing

        viewModelScope.launch {
            _isFollowLoading.value = true
            when (val result = networkRepository.doFollow(
                user, Prefs.getInt("ID_USER"), Prefs.getString("TOKEN_USER")
            )) {
                is Result.Success -> {
                    _isFollowLoading.value = false
                    _code.postValue(result.value.code)
                }
                is Result.Loading -> Log.d("Follow Process", "⏳ Loading...")
                is Result.Error -> {
                    _isFollowLoading.value = false
                    _isFollowing.value = wasFollowing
                    Log.d("Follow Process", "❌ Error: $result")
                }
            }
        }
    }

    fun fetchFollowStatus(targetUserId : Int) {
        val follower = Prefs.getInt("ID_USER")
        if (follower == targetUserId) return

        viewModelScope.launch {
            _isFollowLoading.value = true
            when (val result = networkRepository.getUser(targetUserId, follower)) {
                is Result.Success -> {
                    _isFollowing.postValue(result.value.isFollowing())
                    _isFollowLoading.postValue(false)
                }
                is Result.Error -> {
                    _isFollowLoading.postValue(false)
                    Log.d("Follow Process", "❌ Error: $result")
                }
                is Result.Loading -> Log.d("Follow Process", "⏳ Loading...")
            }
        }
    }
    private val _isUploadingSticker = MutableLiveData(false)
    val isUploadingSticker: LiveData<Boolean> = _isUploadingSticker


    private val _uploadSuccess = MutableLiveData<Boolean>(false)
    val uploadSuccess: LiveData<Boolean> = _uploadSuccess
    private val _uploadError = MutableLiveData<String?>(null)
    val uploadError: LiveData<String?> = _uploadError
    fun uploadStickers(
        trayFile: File,
        stickerFiles: List<File>,
        size: Int,
        id: String,
        key: String,
        name: String,
        publisher: String,
        email: String,
        website: String,
        privacy: String,
        license: String,
        categories: String
    ) {
        viewModelScope.launch {
            _isUploadingSticker.value = true
            when (val result = networkRepository.uploadPack(
                trayFile, stickerFiles, size, id, key, name,
                publisher, email, website, privacy, license, categories
            )) {
                is Result.Success -> {
                    _isUploadingSticker.value = false
                    _uploadSuccess.value = true
                }
                is Result.Loading -> {
                    Log.d("UploadingVM", "⏳ Loading...")
                }
                is Result.Error -> {
                    _isUploadingSticker.value = false
                    Log.d("UploadingVM", "❌ Error: ${result.throwable.message ?: "Unknown error"}", result.throwable)
                }
            }
        }
    }
    fun resetUploadState() {
        _uploadSuccess.value = false
        _uploadError.value = null
    }

    private val _isPackLoading = MutableLiveData(false)
    val isPackLoading: LiveData<Boolean> = _isPackLoading
    private val _isRateLoading = MutableLiveData(false)
    val isRateLoading: LiveData<Boolean> = _isRateLoading
    private val _title = MutableLiveData<String>()
    val title: LiveData<String> = _title
    private val _username = MutableLiveData<String>()
    val username: LiveData<String> = _username
    private val _publisher = MutableLiveData<String>()
    val publisher: LiveData<String> = _publisher
    private val _avatar = MutableLiveData<String>()
    val avatar: LiveData<String> = _avatar
    private val _downloads = MutableLiveData<String>()
    val downloads: LiveData<String> = _downloads
    private val _sizes = MutableLiveData<String>()
    val sizes: LiveData<String> = _sizes
    private val _created = MutableLiveData<String>()
    val created: LiveData<String> = _created
    private val _stickers = MutableLiveData<List<Stickers>>()
    val stickers: LiveData<List<Stickers>> = _stickers
    private val _stickerThumb = MutableLiveData<String>()
    val stickerThumb: LiveData<String> = _stickerThumb
    private val _userId = MutableLiveData<String>()
    val userId: LiveData<String> = _userId
    private val _packId = MutableLiveData<Int>()
    val packId: LiveData<Int> = _packId
    private val _animated = MutableLiveData(false)
    val animated: LiveData<Boolean> = _animated
    private val _premium = MutableLiveData("")
        val premium: LiveData<String> = _premium
    private val _trusted = MutableLiveData(false)
    val trusted: LiveData<Boolean> = _trusted
    fun getStickerDetail(identifier: Int) {
        viewModelScope.launch {
            _isPackLoading.value = true
            when (val result = networkRepository.getStickerDetail(identifier)) {
                is Result.Success -> {
                    _isPackLoading.value = false
                    _title.postValue(result.value.name)
                    _publisher.postValue(result.value.publisher)
                    _avatar.postValue(result.value.userimage)
                    _downloads.postValue(result.value.downloads)
                    _sizes.postValue(result.value.size)
                    _created.postValue(result.value.created)
                    _stickers.postValue(result.value.stickers)
                    _username.postValue(result.value.user)
                    _stickerThumb.postValue(result.value.trayImageFile)
                    _userId.postValue(result.value.userid)
                    _packId.postValue(result.value.identifier)
                    _animated.postValue(result.value.isAnimated)
                    _premium.postValue(result.value.premium)
                }
                is Result.Loading -> Log.d("Sticker Detail", "⏳ Loading...")
                is Result.Error -> Log.d("Sticker Detail", "❌ Error: $result")
            }
        }
    }


    private val _rate = MutableLiveData<RateResponse>()
    val rate: LiveData<RateResponse> = _rate

    fun getRate(userId: String, packId: Int) {
        viewModelScope.launch {
            _isRateLoading.value = true
            when (val result = networkRepository.getRate(userId, packId)) {
                is Result.Success -> {
                    _isRateLoading.value = false
                    _rate.postValue(result.value)
                }
                is Result.Loading -> Log.d("Rate Detail", "⏳ Loading...")
                is Result.Error -> Log.d("Rate Detail", "❌ Error: $result")
            }
        }
    }

    private val _rateSubmittedEvent = MutableLiveData<String>()
    val rateSubmittedEvent: LiveData<String> = _rateSubmittedEvent
    fun addRate(userId: String, packId: Int, value: Float) {
        viewModelScope.launch {
            when (val result = networkRepository.addRate(userId, packId, value)) {
                is Result.Success -> {
                    getRate(userId, packId)
                    _rateSubmittedEvent.postValue(result.value.message)
                }
                is Result.Loading -> Log.d("Add Rate", "⏳ Loading...")
                is Result.Error -> {
                    Log.d("Add Rate", "❌ Error: ${result.throwable.message}")
                    result.throwable.printStackTrace()
                }
            }
        }
    }

    private val _resultDownload = MutableLiveData<Int>()
    val resultDownload: LiveData<Int> = _resultDownload
    fun packDownload(id: Int) {
        viewModelScope.launch {
            when (val result = networkRepository.packDownload(id)) {
                is Result.Success -> {
                    _resultDownload.postValue(result.value)
                    Log.d("Download Pack", "✅ Success: ${result.value}")
                }
                is Result.Loading -> Log.d("Download Pack", "⏳ Loading...")
                is Result.Error -> {
                    Log.d("Download Pack", "❌ Error: ${result.throwable.message}")
                    result.throwable.printStackTrace()
                }
            }
        }
    }

    sealed class AddToWhatsAppState {
        object Idle : AddToWhatsAppState()
        object Preparing : AddToWhatsAppState()
        data class Ready(val pack: StickerPackWhatsapp) : AddToWhatsAppState()
        data class Failed(val message: String) : AddToWhatsAppState()
    }

    private val _addToWhatsAppState = MutableLiveData<AddToWhatsAppState>(AddToWhatsAppState.Idle)
    val addToWhatsAppState: LiveData<AddToWhatsAppState> = _addToWhatsAppState

    fun addToWhatsApp(context: Context, id: Int) {
        viewModelScope.launch {
            _addToWhatsAppState.postValue(AddToWhatsAppState.Preparing)
            try {
                val packIdentifier = _packId.value?.toString()
                val packName = _title.value
                val publisherName = _publisher.value
                val trayUrl = _stickerThumb.value
                val stickerList = _stickers.value
                val isAnimatedPack = _animated.value ?: false

                if (packIdentifier == null || packName == null || publisherName == null
                    || trayUrl == null || stickerList.isNullOrEmpty()
                ) {
                    _addToWhatsAppState.postValue(
                        AddToWhatsAppState.Failed("Data pack incomplete,please wait for loading to finish.")
                    )
                    return@launch
                }

                when (val result = networkRepository.packDownload(id)) {
                    is Result.Success -> Log.d("Download Pack", "✅ Success: ${result.value}")
                    is Result.Error -> Log.d("Download Pack", "❌ Error: ${result.throwable.message}")
                    is Result.Loading -> {}
                }

                val trayFile = StickerFileUtils.downloadAndConvertToWebp(
                    context, trayUrl, packIdentifier, "tray.webp", isTrayIcon = true
                )

                val stickers = coroutineScope {
                    stickerList.mapIndexed { index, sticker ->
                        async {
                            val fileName = "sticker_$index.webp"
                            if (isAnimatedPack) {
                                StickerFileUtils.downloadAnimatedWebp(
                                    context, sticker.imageFile, packIdentifier, fileName
                                )
                            } else {
                                StickerFileUtils.downloadAndConvertToWebp(
                                    context, sticker.imageFile, packIdentifier, fileName
                                )
                            }

                            StickerWhatsapp(
                                imageFileName = fileName,
                                emojis = StickerFileUtils.decodeEmojis(sticker.emojis)
                            )
                        }
                    }.awaitAll()
                }

                if (stickers.size < 3) {
                    _addToWhatsAppState.postValue(
                        AddToWhatsAppState.Failed("The pack requires a minimum of 3 stickers (WhatsApp requirement).")
                    )
                    return@launch
                }
                if (stickers.size > 30) {
                    _addToWhatsAppState.postValue(
                        AddToWhatsAppState.Failed("Pack maksimal 30 sticker (WhatsApp requirement)")
                    )
                    return@launch
                }

                val pack = StickerPackWhatsapp(
                    identifier = packIdentifier,
                    name = packName,
                    publisher = publisherName,
                    trayImageFile = trayFile.name,
                    stickers = stickers,
                    animatedStickerPack = isAnimatedPack
                )
                StickerPackRepository.putPack(pack)

                val authority = "${context.packageName}.stickercontentprovider"
                StickerContentProvider.ensureMatcher(authority)

                _addToWhatsAppState.postValue(AddToWhatsAppState.Ready(pack))
            } catch (e: Exception) {
                Log.e("AddToWhatsApp", "❌  Failed to set up pack", e)
                _addToWhatsAppState.postValue(AddToWhatsAppState.Failed(e.message ?: "Unknown error"))
            }
        }
    }

    fun addLocalPackToWhatsApp(
        context: Context,
        packName: String,
        publisher: String,
        trayIconUri: Uri?,
        stickers: List<StickerItem>,
        emojisPerSticker: Map<String, List<String>> = emptyMap()
    ) {
        viewModelScope.launch {
            _addToWhatsAppState.postValue(AddToWhatsAppState.Preparing)
            try {
                if (packName.isBlank()) {
                    _addToWhatsAppState.postValue(AddToWhatsAppState.Failed("The pack name cannot be empty."))
                    return@launch
                }
                if (publisher.isBlank()) {
                    _addToWhatsAppState.postValue(AddToWhatsAppState.Failed("The publisher cannot be empty."))
                    return@launch
                }
                if (trayIconUri == null) {
                    _addToWhatsAppState.postValue(AddToWhatsAppState.Failed("The tray icon must be selected."))
                    return@launch
                }
                if (stickers.size < 3) {
                    _addToWhatsAppState.postValue(
                        AddToWhatsAppState.Failed("A minimum of 3 stickers is required. (Now ${stickers.size}).")
                    )
                    return@launch
                }
                if (stickers.size > 30) {
                    _addToWhatsAppState.postValue(
                        AddToWhatsAppState.Failed("Maximum of 30 stickers per pack (saat ini ${stickers.size}).")
                    )
                    return@launch
                }

                val packIdentifier = java.util.UUID.randomUUID().toString()

                val trayFile = StickerFileUtils.convertLocalUriToWebp(
                    context, trayIconUri, packIdentifier, "tray.webp", isTrayIcon = true
                )

                val convertedStickers = coroutineScope {
                    stickers.mapIndexed { index, item ->
                        async {
                            val fileName = "sticker_$index.webp"
                            StickerFileUtils.convertLocalUriToWebp(
                                context, item.uri, packIdentifier, fileName
                            )
                            StickerWhatsapp(
                                imageFileName = fileName,
                                emojis = emojisPerSticker[item.id] ?: listOf("😊")
                            )
                        }
                    }.awaitAll()
                }

                val pack = StickerPackWhatsapp(
                    identifier = packIdentifier,
                    name = packName,
                    publisher = publisher,
                    trayImageFile = trayFile.name,
                    stickers = convertedStickers,
                    animatedStickerPack = false
                )
                StickerPackRepository.putPack(pack)

                val authority = "${context.packageName}.stickercontentprovider"
                StickerContentProvider.ensureMatcher(authority)

                _addToWhatsAppState.postValue(AddToWhatsAppState.Ready(pack))
            } catch (e: Exception) {
                Log.e("AddLocalPack", "❌ Failed to build local pack", e)
                _addToWhatsAppState.postValue(AddToWhatsAppState.Failed(e.message ?: "Unknown error"))
            }
        }
    }
}