package com.anime.live_wallpapershd.screens.dashboard.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anime.live_wallpapershd.data.model.Category
import com.anime.live_wallpapershd.data.networking.Result
import com.anime.live_wallpapershd.data.repository.NetworkRepository
import kotlinx.coroutines.launch

class CategoryViewModel(
    private val networkRepository: NetworkRepository,
) : ViewModel() {
    private val _categories = MutableLiveData<List<Category>>()
    val categories: LiveData<List<Category>> = _categories

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading
    fun getCategories() {
        viewModelScope.launch {
            _isLoading.value = true
            when (val result = networkRepository.allCategories()) {
                is Result.Success -> {
                    _categories.value = result.value
                    _isLoading.value = false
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
}