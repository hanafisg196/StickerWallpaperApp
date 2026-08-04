package com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.animestickerappforwhatsapp.anime_sticker.data.repository.NetworkRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest

class PackDetailViewModel(
    private val networkRepository: NetworkRepository,
) : ViewModel() {

    private val _categoryId = MutableStateFlow(0)
    val categoryId = _categoryId.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val listPack = _categoryId
        .flatMapLatest { id ->
            networkRepository.getPackByCategory("created", id)
        }
        .cachedIn(viewModelScope)

    fun setCategoryId(id: Int) {
        _categoryId.value = id
    }
}