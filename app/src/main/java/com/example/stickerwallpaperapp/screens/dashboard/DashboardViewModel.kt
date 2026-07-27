package com.example.stickerwallpaperapp.screens.dashboard

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.example.stickerwallpaperapp.data.model.Slide
import com.example.stickerwallpaperapp.data.model.Category
import com.example.stickerwallpaperapp.data.repository.NetworkRepository
import kotlinx.coroutines.launch
import com.example.stickerwallpaperapp.data.networking.Result

class DashboardViewModel (
    private val networkRepository: NetworkRepository,
): ViewModel() {

    val latestPacks = networkRepository.getPacks("created")
        .cachedIn(viewModelScope)
    val popularPacks = networkRepository.getPacks("downloads")
        .cachedIn(viewModelScope)


    private val _isSlideLoading = MutableLiveData(false)
    val isSlideLoading: LiveData<Boolean> = _isSlideLoading

    private val _slides = MutableLiveData<List<Slide>>()
    val slides: LiveData<List<Slide>> = _slides

    fun getSlide() {
        viewModelScope.launch {
            _isSlideLoading.value = true
            when (val result = networkRepository.slide()) {
                is Result.Success -> {
                    _slides.value = result.value
                    _isSlideLoading.value = false
                }
                is Result.Loading -> {
                    Log.d("SlideVM", "⏳ Loading...")
                }

                is Result.Error -> {
                    Log.d("SlideVM", "❌ Error: ${result}")
                }
            }
        }
    }
    private val _categories = MutableLiveData<List<Category>>()
    val categories: LiveData<List<Category>> = _categories
    fun getCategories() {
        viewModelScope.launch {
            when (val result = networkRepository.allCategories()) {
                is Result.Success -> {
                    _categories.value = result.value
                }
                is Result.Loading -> {
                    Log.d("CategoriesVM", "⏳ Loading...")
                }

                is Result.Error -> {
                    Log.d("CategoriesVM", "❌ Error: ${result}")
                }
            }
        }
    }

    private val _isSlideCategoriesLoading = MutableLiveData(false)
    val isSlideCategoriesLoading: LiveData<Boolean> = _isSlideLoading

    private val _slideCategories = MutableLiveData<List<Category>>()
    val slideCategories: LiveData<List<Category>> = _slideCategories
    fun getSlideCategories() {
        viewModelScope.launch {
            when (val result = networkRepository.popularCategories()) {
                is Result.Success -> {
                    _slideCategories.value = result.value
                }
                is Result.Loading -> {
                    Log.d("CategoriesVM", "⏳ Loading...")
                }

                is Result.Error -> {
                    Log.d("CategoriesVM", "❌ Error: ${result}")
                }
            }
        }
    }



}