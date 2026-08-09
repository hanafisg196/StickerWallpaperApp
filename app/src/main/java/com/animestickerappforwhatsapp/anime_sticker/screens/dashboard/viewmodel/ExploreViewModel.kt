package com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.animestickerappforwhatsapp.anime_sticker.data.model.Category
import com.animestickerappforwhatsapp.anime_sticker.data.model.UserFollow
import com.animestickerappforwhatsapp.anime_sticker.data.networking.Result
import com.animestickerappforwhatsapp.anime_sticker.data.repository.NetworkRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch


class ExploreViewModel(
    private val networkRepository: NetworkRepository,
) : ViewModel() {


    val popularPacks = networkRepository.getPacks("downloads")
        .cachedIn(viewModelScope)

    private val _slideCategories = MutableLiveData<List<Category>>()
    val slideCategories: LiveData<List<Category>> = _slideCategories


    private val _isCategoriesLoading = MutableLiveData(false)
    val isCategoriesLoading: LiveData<Boolean> = _isCategoriesLoading
    fun getSlideCategories() {
        viewModelScope.launch {
            _isCategoriesLoading.value = true
            when (val result = networkRepository.popularCategories()) {
                is Result.Success -> {
                    _slideCategories.value = result.value
                    _isCategoriesLoading.value = false
                }
                is Result.Loading -> {
                    Log.d("CategoriesVM", "⏳ Loading...")
                }

                is Result.Error -> {
                    Log.d("CategoriesVM", "❌ Error: $result")
                }
            }
        }
    }

    private val _userFollowing = MutableLiveData<List<UserFollow>>()
    val userFollowing: LiveData<List<UserFollow>> = _userFollowing


    private val _isStoriesLoading = MutableLiveData(false)
    val isStoriesLoading: LiveData<Boolean> = _isStoriesLoading
    fun getFollowing(userId : Int) {
        viewModelScope.launch {
            _isStoriesLoading.value = true
            when (val result = networkRepository.getFollowing(userId)) {
                is Result.Success -> {
                    _userFollowing.value = result.value
                    _isStoriesLoading.value = false
                }
                is Result.Loading -> {
                    Log.d("User Following", "⏳ Loading...")
                }

                is Result.Error -> {
                    Log.d("User Following", "❌ Error: ${result.throwable}")
                }
            }
        }
    }

    private val _keyword = MutableStateFlow("")
    val keyword = _keyword.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val searchPacks = _keyword
        .flatMapLatest { keyword ->
            networkRepository.getPackBySearch(keyword)
        }
        .cachedIn(viewModelScope)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = PagingData.empty()
        )

    fun searchKeyword(keyword: String) {
        _keyword.value = keyword
    }

}