package com.animestickerappforwhatsapp.anime_sticker.utils

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.pixplicity.easyprefs.library.Prefs

private const val PREF_NOTIFICATION_ASKED = "notification_permission_asked"
private const val PREF_STORAGE_ASKED = "storage_permission_asked"

@Composable
fun RequestNotificationPermissionDialog(
    onNotificationResult: (Boolean) -> Unit = {},
    onStorageResult: (Boolean) -> Unit = {}
) {
    lateinit var storagePermissionLauncher: ActivityResultLauncher<String>

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            Prefs.putBoolean(PREF_NOTIFICATION_ASKED, true)
            onNotificationResult(isGranted)
            // baru trigger storage SETELAH dialog notification beneran selesai
            launchStorageIfNeeded(storagePermissionLauncher, onStorageResult)
        }
    )

    storagePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            Prefs.putBoolean(PREF_STORAGE_ASKED, true)
            onStorageResult(isGranted)
        }
    )

    LaunchedEffect(Unit) {
        val notificationAlreadyAsked = Prefs.getBoolean(PREF_NOTIFICATION_ASKED, false)
        val needsNotificationPrompt =
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notificationAlreadyAsked

        if (needsNotificationPrompt) {
            // storage akan menyusul otomatis lewat callback onResult di atas
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            // notification dialog di-skip (API lama / udah pernah ditanya) -> langsung lanjut storage
            onNotificationResult(true)
            launchStorageIfNeeded(storagePermissionLauncher, onStorageResult)
        }
    }
}

private fun launchStorageIfNeeded(
    launcher: ActivityResultLauncher<String>,
    onStorageResult: (Boolean) -> Unit
) {
    val storageAlreadyAsked = Prefs.getBoolean(PREF_STORAGE_ASKED, false)
    if (storageAlreadyAsked) {
        onStorageResult(true)
        return
    }
    when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
            launcher.launch(Manifest.permission.READ_MEDIA_IMAGES)
        }
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> {
            launcher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        else -> {
            launcher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }
    }
}