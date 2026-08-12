package com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.animestickerappforwhatsapp.anime_sticker.data.model.RandomWallpaperTag
import com.animestickerappforwhatsapp.anime_sticker.data.model.WallpaperSlide
import com.animestickerappforwhatsapp.anime_sticker.data.model.WallpaperTags
import com.animestickerappforwhatsapp.anime_sticker.data.networking.Result
import com.animestickerappforwhatsapp.anime_sticker.data.repository.NetworkRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

class WallpaperViewModel(
    private val networkRepository: NetworkRepository,
): ViewModel() {

    val categories = networkRepository.getWallpaperCategories()
        .cachedIn(viewModelScope)

    val tags = networkRepository.getWallpaperTags()
        .cachedIn(viewModelScope)

    val wallpapersLatest = networkRepository.wallpaperLatest()
        .cachedIn(viewModelScope)
    val wallpapersRandom = networkRepository.wallpaperRandom()
        .cachedIn(viewModelScope)
    val wallpapersPremium = networkRepository.wallpaperPremium()
        .cachedIn(viewModelScope)
    val wallpapersPopular = networkRepository.wallpaperPopular()
        .cachedIn(viewModelScope)


    private val _isSlideLoading = MutableLiveData(false)
    val isSlideLoading: LiveData<Boolean> = _isSlideLoading

    private val _slide = MutableLiveData<List<WallpaperSlide>>()
    val slide: LiveData<List<WallpaperSlide>> = _slide

    fun wallpaperSlide(forceRefresh: Boolean = false) {
        if (_slide.value?.isNotEmpty() == true && !forceRefresh) return
        viewModelScope.launch {
            _isSlideLoading.value = true
            when (val result = networkRepository.wallpaperSlide()) {
                is Result.Success -> {
                    _isSlideLoading.value = false
                    _slide.value = result.value
                }
                is Result.Loading -> {
                    Log.d("WallpaperSlideVm", "⏳ Loading...")
                }
                is Result.Error -> {
                    _isSlideLoading.value = false
                    Log.d("WallpaperSlideVm", "❌ Error: $result")
                }
            }
        }
    }

    private val _wallpaperId = MutableLiveData<Int>()
    val wallpaperId: LiveData<Int> = _wallpaperId
    private val _isWallpaperLoading = MutableLiveData(false)
    val isWallpaperLoading: LiveData<Boolean> = _isWallpaperLoading

    private val _wallpaperUrl = MutableLiveData<String>()
    val wallpaperUrl: LiveData<String> = _wallpaperUrl

    private val _animated = MutableLiveData<Int>()
    val animated: LiveData<Int> = _animated

    private val _thumbnail = MutableLiveData<String>()
    val thumbnail: LiveData<String> = _thumbnail

    private val _resolution = MutableLiveData<String>()
    val resolution: LiveData<String> = _resolution

    private val _views = MutableLiveData<Int>()
    val views: LiveData<Int> = _views

    private val _downloads = MutableLiveData<Int>()
    val downloads: LiveData<Int> = _downloads

    private val _mimeType = MutableLiveData<String>()
    val mimeType: LiveData<String> = _mimeType

    private val _wallpaperTitle = MutableLiveData<String>()
    val wallpaperTitle: LiveData<String> = _wallpaperTitle
    private val _type = MutableLiveData<String>()
    val type: LiveData<String> = _type

    fun wallpaperDetail(id: Int) {
        viewModelScope.launch {
            _isWallpaperLoading.value = true

            when (val result = networkRepository.wallpaperDetail(id)) {
                is Result.Success -> {
                    _wallpaperUrl.value = result.value.url
                    _animated.value = result.value.animated
                    _thumbnail.value = result.value.thumbUrl
                    _resolution.value = result.value.resolution
                    _views.value = result.value.viewCount
                    _mimeType.value = result.value.mimeType
                    _views.value = result.value.viewCount
                    _downloads.value = result.value.downloadCount
                    _wallpaperTitle.value = result.value.title
                    _type.value = result.value.type
                    _wallpaperId.value = result.value.id
                    _isWallpaperLoading.value = false
                }
                is Result.Loading -> {
                    Log.d("WallpaperDetailVm", "⏳ Loading...")
                }
                is Result.Error -> {
                    _isWallpaperLoading.value = false
                    Log.d("WallpaperDetailVm", "❌ Error: $result")
                }
            }
        }
    }

    private val _categoryId = MutableStateFlow(0)
    val categoryId = _categoryId.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val wallpaperByCategory = _categoryId
        .flatMapLatest { id ->
            networkRepository.wallpaperByCategories( id)
        }.cachedIn(viewModelScope)

    fun setCategoryId(id: Int) {
        _categoryId.value = id
    }


    private val _tagName = MutableStateFlow("")
    val tagName = _tagName.asStateFlow()
    @OptIn(ExperimentalCoroutinesApi::class)
    val wallpaperByTag = _tagName
        .flatMapLatest { tagName ->
            networkRepository.wallpaperByTag( tagName)
        }.cachedIn(viewModelScope)

    fun setTagName(tagName: String) {
        _tagName.value = tagName
    }

    private val _search = MutableStateFlow("")
    val search = _search.asStateFlow()
    @OptIn(ExperimentalCoroutinesApi::class)
    val wallpaperBySearch = _search
        .flatMapLatest { search ->
            networkRepository.wallpaperSearch(search)
        }.cachedIn(viewModelScope)

    fun setSearchKeyword(search: String) {
        _search.value = search
    }


    private val _isWallpaperTagLoading = MutableLiveData(false)
    val isWallpaperTagLoading: LiveData<Boolean> = _isWallpaperTagLoading

    private val _randomTags = MutableLiveData<List<RandomWallpaperTag>>(emptyList())
    val randomTags: LiveData<List<RandomWallpaperTag>> = _randomTags

    fun wallpaperRandomTag() {
        viewModelScope.launch {
            _isWallpaperTagLoading.value = true
            when (val result = networkRepository.wallpaperRandomTag()) {
                is Result.Success -> {
                    _isWallpaperTagLoading.value = false
                    _randomTags.value = result.value
                }
                is Result.Loading -> {
                    Log.d("RandomTagVm", "⏳ Loading...")
                }
                is Result.Error -> {
                    _isWallpaperTagLoading.value = false
                    Log.d("RandomTagVm", "❌ Error: $result")
                }
            }
        }
    }


}