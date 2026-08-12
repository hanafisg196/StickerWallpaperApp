package com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel

import android.annotation.SuppressLint
import android.content.Context
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.animestickerappforwhatsapp.anime_sticker.R
import com.animestickerappforwhatsapp.anime_sticker.data.networking.Result
import com.animestickerappforwhatsapp.anime_sticker.data.repository.NetworkRepository
import com.animestickerappforwhatsapp.anime_sticker.helper.GoogleAuthClient
import com.animestickerappforwhatsapp.anime_sticker.helper.PrefManagerCompat
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed interface LoginStep {
    data object ChooseMethod : LoginStep
    data object NameInput : LoginStep
}

data class LoginUiState(
    val step: LoginStep = LoginStep.ChooseMethod,
    val nameInput: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val loginSuccess: Boolean = false
)

class LoginViewModel(
    private val networkRepository: NetworkRepository,
    private val googleAuthClient: GoogleAuthClient,
    private val prefManager: PrefManagerCompat
) : ViewModel() {

    private val _images = mutableStateListOf(
        R.drawable.geto,
        R.drawable.gojo,
        R.drawable.naruto,
        R.drawable.eren,
        R.drawable.bochii,
        R.drawable.anya,
        R.drawable.kafka,
        R.drawable.kaiju,
        R.drawable.sukun,
        R.drawable.bochi,
    )
    @SuppressLint("MutableCollectionMutableState")
    val images: State<List<Int>> = mutableStateOf(_images)

    fun loadMoreImages() {
        _images.addAll(_images)
    }

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private var fcmToken: String = ""

    init {
        viewModelScope.launch {
            fcmToken = runCatching { FirebaseMessaging.getInstance().token.await() }
                .getOrDefault("")
        }
    }

    fun consumeLoginSuccess() {
        _uiState.update { it.copy(loginSuccess = false) }
    }

    fun onGoogleLoginClick(context: Context) {
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            val googleResult = googleAuthClient.signIn(context)
            val credential = googleResult.getOrElse {
                _uiState.update { s -> s.copy(isLoading = false, errorMessage = it.message) }
                return@launch
            }

            register(
                username = credential.id,
                password = credential.id,
                name = credential.displayName ?: "null",
                type = "google",
                image = credential.profilePictureUri?.toString() ?: DEFAULT_AVATAR
            )
        }
    }

    fun onNameInputChanged(name: String) {
        _uiState.update { it.copy(nameInput = name) }
    }

    fun onConfirmName() {
        val name = _uiState.value.nameInput
        if (name.length < 3) {
            _uiState.update { it.copy(errorMessage = "This name is very short") }
            return
        }
        val id = prefManager.getInt("ID_USER")
        val key = prefManager.getString("TOKEN_USER")
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            when (val result = networkRepository.editToken(id, key, fcmToken, name)) {
                is Result.Success -> {
                    prefManager.setString("NAME_USER", name)
                    _uiState.update { it.copy(isLoading = false, loginSuccess = true) }
                }
                is Result.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.throwable.message) }
                }
                is Result.Loading -> Unit
            }
        }
    }

    private suspend fun register(
        username: String,
        password: String,
        name: String,
        type: String,
        image: String
    ) {
        when (val result = networkRepository.register(name, username, password, type, image)) {
            is Result.Success -> {
                val response = result.value
                if (response.code != 200 || !response.isEnabled) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = if (response.code == 200) "Account disabled" else "Operation has been cancelled"
                        )
                    }
                    return
                }
                prefManager.saveSession(response)

                if (response.name.equals("null", ignoreCase = true)) {
                    _uiState.update { it.copy(isLoading = false, step = LoginStep.NameInput) }
                } else {
                    networkRepository.editToken(response.id, response.token, fcmToken, response.name)
                    _uiState.update { it.copy(isLoading = false, loginSuccess = true) }
                }
            }
            is Result.Error -> {
                _uiState.update { it.copy(isLoading = false, errorMessage = result.throwable.message) }
            }
            is Result.Loading -> Unit
        }
    }

    fun consumeError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun resetLoginState() {
        _uiState.update { it.copy(loginSuccess = false, step = LoginStep.ChooseMethod) }
    }

    companion object {
        private const val DEFAULT_AVATAR =
            "https://lh3.googleusercontent.com/-XdUIqdMkCWA/AAAAAAAAAAI/AAAAAAAAAAA/4252rscbv5M/photo.jpg"
    }
}