package com.animestickerappforwhatsapp.anime_sticker.utils

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel.MainViewModel
import com.google.firebase.messaging.FirebaseMessaging

@Composable
fun FCMTokenHandler(viewModel: MainViewModel) {
    LaunchedEffect(Unit) {
        FirebaseMessaging.getInstance().subscribeToTopic("StickersAppTopic")
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d("FCM_TOPIC", "✅ Berhasil subscribe ke topik: StickersAppTopic")
                } else {
                    Log.e("FCM_TOPIC", "❌ Gagal subscribe ke topik", task.exception)
                }
            }
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val token = task.result
                token?.let {
                    viewModel.sendTokenToBackend(it)
                    Log.d("FCM_TOKEN_1", "Token Baru Diterima: $it")
                }
            } else {
                Log.e("FCM_TOKEN_1", "Gagal mendapatkan token FCM", task.exception)
            }
        }
    }
}