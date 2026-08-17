package com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.animestickerappforwhatsapp.anime_sticker.data.model.MeResponse
import com.animestickerappforwhatsapp.anime_sticker.data.model.isFollowing
import com.animestickerappforwhatsapp.anime_sticker.data.model.valueOf
import com.animestickerappforwhatsapp.anime_sticker.data.networking.Result
import com.animestickerappforwhatsapp.anime_sticker.data.repository.NetworkRepository
import com.pixplicity.easyprefs.library.Prefs
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

class ProfilePackViewModel(
    private val networkRepository: NetworkRepository,
): ViewModel() {
    private val _userId = MutableStateFlow(0)
    val userId = _userId.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val userPacks = _userId
        .flatMapLatest { id ->
            networkRepository.getPacksByUser("created", id)
        }
        .cachedIn(viewModelScope)

    fun setUserId(id: Int) {
        _userId.value = id
    }
    val meId = Prefs.getInt("ID_USER")
    private val _profile = MutableStateFlow<MeResponse?>(null)
    val profile = _profile.asStateFlow()

    private val _packs = MutableLiveData<String>()
    val packs: LiveData<String> = _packs

    private val _followers = MutableLiveData<String>()
    val followers: LiveData<String> = _followers

    private val _following = MutableLiveData<String>()
    val following: LiveData<String> = _following
    private val _isMeLoading = MutableLiveData(false)
    val isMeLoading: LiveData<Boolean> = _isMeLoading
    fun getMe(user: Int) {
        viewModelScope.launch {
            _isMeLoading.value = true
            when (val result = networkRepository.getUser(user, meId)) {
                is Result.Success -> {
                    _isMeLoading.value = false
                    val data = result.value
                    _profile.value = data
                    _packs.value = data.valueOf("packs").orEmpty()
                    _followers.value = data.valueOf("followers").orEmpty()
                    _following.value = data.valueOf("followings").orEmpty()
                }
                is Result.Loading -> {
                    Log.d("Get Me", "⏳ Loading...")
                }

                is Result.Error -> {
                    Log.d("Get Me", "❌ Error: $result")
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
}