package com.animestickerappforwhatsapp.anime_sticker.service

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.animestickerappforwhatsapp.anime_sticker.MainActivity
import com.animestickerappforwhatsapp.anime_sticker.R
import com.animestickerappforwhatsapp.anime_sticker.helper.PrefManagerCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL

@SuppressLint("MissingFirebaseInstanceTokenRefresh")
class NotifFirebaseMessagingService : FirebaseMessagingService() {

    private val job = SupervisorJob()
    private val serviceScope = CoroutineScope(Dispatchers.IO + job)

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        Log.d(TAG, "Payload Data FCM: ${remoteMessage.data}")
        Log.d(TAG, "Payload Notification FCM: ${remoteMessage.notification?.title} - ${remoteMessage.notification?.body}")

        // Cek Preferensi Pengguna
        val prf = PrefManagerCompat(applicationContext)
        if (prf.getString("notifications") == "false") return

        val data = remoteMessage.data
        val type = data["type"] ?: ""
        val idStr = data["id"] ?: "0"

        // Ambil title & message baik dari payload data maupun notification
        val title = data["title"]
            ?: remoteMessage.notification?.title
            ?: "Notifikasi Baru"

        val message = data["message"]
            ?: data["body"]
            ?: remoteMessage.notification?.body
            ?: ""

        val imageUri = data["image"] ?: remoteMessage.notification?.imageUrl?.toString()
        val iconUrl = data["icon"]

        serviceScope.launch {
            val notificationId = idStr.toIntOrNull() ?: System.currentTimeMillis().toInt()
            val bigImage = getBitmapFromUrl(imageUri)
            val iconImage = getBitmapFromUrl(iconUrl)

            withContext(Dispatchers.Main) {
                val intent: Intent = if (type == "link" && !data["link"].isNullOrEmpty()) {
                    Intent(Intent.ACTION_VIEW, Uri.parse(data["link"]))
                } else {
                    Intent(this@NotifFirebaseMessagingService, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                        putExtra("from", "notification")
                        putExtra("type", type)
                        putExtra("id", idStr)

                        when (type) {
                            "category" -> {
                                putExtra("category_title", data["title_category"])
                                putExtra("category_image", data["image_category"])
                            }
                            "user" -> {
                                putExtra("name_user", data["name_user"])
                                putExtra("image_user", data["image_user"])
                            }
                        }
                    }
                }

                showNotification(
                    notificationId = notificationId,
                    title = title,
                    message = message,
                    image = bigImage,
                    icon = iconImage,
                    intent = intent
                )
            }
        }
    }

    private fun showNotification(
        notificationId: Int,
        title: String,
        message: String,
        image: Bitmap?,
        icon: Bitmap?,
        intent: Intent
    ) {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "my_channel_01"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Notifikasi Utama",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Channel notifikasi stiker"
                enableLights(true)
                lightColor = Color.RED
                enableVibration(true)
                vibrationPattern = longArrayOf(100, 200, 300, 400, 500)
            }
            notificationManager.createNotificationChannel(channel)
        }

        val pendingIntentFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            notificationId,
            intent,
            pendingIntentFlags
        )

        val largeIcon = icon ?: BitmapFactory.decodeResource(resources, R.mipmap.ic_launcher)

        val builder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setLargeIcon(largeIcon)
            .setContentIntent(pendingIntent)

        if (image != null) {
            builder.setStyle(NotificationCompat.BigPictureStyle().bigPicture(image))
        }

        notificationManager.notify(notificationId, builder.build())
    }

    private fun getBitmapFromUrl(imageUrl: String?): Bitmap? {
        if (imageUrl.isNullOrEmpty()) return null
        return try {
            val url = URL(imageUrl)
            val connection = url.openConnection() as HttpURLConnection
            connection.doInput = true
            connection.connectTimeout = 5000
            connection.readTimeout = 5000
            connection.connect()
            val input: InputStream = connection.inputStream
            BitmapFactory.decodeStream(input)
        } catch (e: Exception) {
            Log.e(TAG, "Gagal mengunduh gambar: ${e.message}")
            null
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        job.cancel()
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("FCM_TOKEN", "========================================")
        Log.d("FCM_TOKEN_2", "Token Baru Diterima: $token")
        Log.d("FCM_TOKEN", "========================================")
    }

    companion object {
        private const val TAG = "FCM_SERVICE"
    }
}