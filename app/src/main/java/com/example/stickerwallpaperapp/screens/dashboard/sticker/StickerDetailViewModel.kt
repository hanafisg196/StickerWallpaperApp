package com.example.stickerwallpaperapp.screens.dashboard.sticker

import android.content.Context
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stickerwallpaperapp.data.model.RateResponse
import com.example.stickerwallpaperapp.data.model.StickerPackWhatsapp
import com.example.stickerwallpaperapp.data.model.StickerWhatsapp
import com.example.stickerwallpaperapp.data.model.Stickers
import com.example.stickerwallpaperapp.data.networking.Result
import com.example.stickerwallpaperapp.data.repository.NetworkRepository
import com.example.stickerwallpaperapp.data.repository.StickerPackRepository
import com.example.stickerwallpaperapp.provider.StickerContentProvider
import com.example.stickerwallpaperapp.provider.StickerFileUtils
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

class StickerDetailViewModel(
    private val networkRepository: NetworkRepository,
) : ViewModel() {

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
    private val _premium = MutableLiveData(false)
    val premium: LiveData<Boolean> = _premium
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

                if (packIdentifier == null || packName == null || publisherName == null
                    || trayUrl == null || stickerList.isNullOrEmpty()
                ) {
                    _addToWhatsAppState.postValue(
                        AddToWhatsAppState.Failed("Data pack belum lengkap, tunggu loading selesai")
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
                            StickerFileUtils.downloadAndConvertToWebp(
                                context, sticker.imageFile, packIdentifier, fileName
                            )
                            StickerWhatsapp(
                                imageFileName = fileName,
                                emojis = StickerFileUtils.decodeEmojis(sticker.emojis)
                            )
                        }
                    }.awaitAll()
                }

                if (stickers.size < 3) {
                    _addToWhatsAppState.postValue(
                        AddToWhatsAppState.Failed("Pack butuh minimal 3 stiker (WhatsApp requirement)")
                    )
                    return@launch
                }

                val pack = StickerPackWhatsapp(
                    identifier = packIdentifier,
                    name = packName,
                    publisher = publisherName,
                    trayImageFile = trayFile.name,
                    stickers = stickers
                )
                StickerPackRepository.putPack(pack)

                // Ga perlu manggil buildMatcher manual (private & ga bisa diakses dari sini).
                // ensureMatcher otomatis rebuild karena version berubah di putPack().
                val authority = "${context.packageName}.stickercontentprovider"
                StickerContentProvider.ensureMatcher(authority)

                _addToWhatsAppState.postValue(AddToWhatsAppState.Ready(pack))
            } catch (e: Exception) {
                Log.e("AddToWhatsApp", "❌ Gagal menyiapkan pack", e)
                _addToWhatsAppState.postValue(AddToWhatsAppState.Failed(e.message ?: "Unknown error"))
            }
        }
    }
}