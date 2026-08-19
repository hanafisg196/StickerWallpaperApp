package com.animestickerappforwhatsapp.anime_sticker.utils

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.pixplicity.easyprefs.library.Prefs

private const val PREF_NOTIFICATION_ASKED = "notification_permission_asked"

@Composable
fun RequestNotificationPermissionDialog(
    onNotificationResult: (Boolean) -> Unit = {}
) {
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            Prefs.putBoolean(PREF_NOTIFICATION_ASKED, true)
            onNotificationResult(isGranted)
        }
    )

    LaunchedEffect(Unit) {
        val notificationAlreadyAsked = Prefs.getBoolean(PREF_NOTIFICATION_ASKED, false)
        val needsNotificationPrompt =
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notificationAlreadyAsked

        if (needsNotificationPrompt) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            onNotificationResult(true)
        }
    }
}