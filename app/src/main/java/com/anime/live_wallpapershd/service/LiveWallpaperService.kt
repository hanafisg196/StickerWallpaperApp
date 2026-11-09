package com.anime.live_wallpapershd.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.SharedPreferences
import android.content.res.Configuration
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.service.wallpaper.WallpaperService
import android.util.Log
import android.view.SurfaceHolder
import androidx.core.content.ContextCompat
import java.io.File

// Extension aman untuk MediaPlayer: tidak pernah throw IllegalStateException
// walaupun dipanggil saat player sudah di state Error/End/released.
private fun MediaPlayer.isPlayingSafe(): Boolean {
    return try {
        isPlaying
    } catch (e: IllegalStateException) {
        Log.w("LiveWallpaper", "isPlaying() called on invalid state", e)
        false
    }
}

private fun MediaPlayer.startSafe() {
    try {
        start()
    } catch (e: IllegalStateException) {
        Log.w("LiveWallpaper", "start() called on invalid state", e)
    }
}

private fun MediaPlayer.pauseSafe() {
    try {
        pause()
    } catch (e: IllegalStateException) {
        Log.w("LiveWallpaper", "pause() called on invalid state", e)
    }
}

private fun MediaPlayer.stopSafe() {
    try {
        stop()
    } catch (e: IllegalStateException) {
        Log.w("LiveWallpaper", "stop() called on invalid state", e)
    }
}

private fun MediaPlayer.releaseSafe() {
    try {
        release()
    } catch (e: Exception) {
        Log.w("LiveWallpaper", "release() failed", e)
    }
}

class LiveWallpaperService : WallpaperService() {
    override fun onCreateEngine(): Engine = VideoWallpaperEngine()

    private inner class VideoWallpaperEngine : Engine() {
        private var mediaPlayer: MediaPlayer? = null
        private var videoFile: File? = null
        private var darkVideoFile: File? = null
        private val handler = Handler(Looper.getMainLooper())
        private var isPowerSaveMode = false
        private var currentVideoPath: String? = null
        private var sharedPreferences: SharedPreferences? = null
        private var prefsListener: SharedPreferences.OnSharedPreferenceChangeListener? = null

        // Flag eksplisit: begitu true, jangan sentuh mediaPlayer lagi dari callback manapun.
        private var isEngineDestroyed = false

        private val screenReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                if (isEngineDestroyed) return
                try {
                    when (intent?.action) {
                        Intent.ACTION_SCREEN_OFF -> {
                            Log.d(TAG, "Screen locked. Pausing playback.")
                            mediaPlayer?.pauseSafe()
                        }
                        Intent.ACTION_SCREEN_ON -> {
                            Log.d(TAG, "Screen unlocked. Resuming playback if allowed.")
                            if (!isPowerSaveMode) mediaPlayer?.startSafe()
                        }
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error handling screenReceiver: ${e.message}")
                }
            }
        }

        private val powerSaveReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                if (isEngineDestroyed) return
                if (intent?.action == PowerManager.ACTION_POWER_SAVE_MODE_CHANGED) {
                    isPowerSaveMode = isBatterySaverOn()
                    Log.d(TAG, "Power Save Mode Changed: $isPowerSaveMode")
                    if (isPowerSaveMode) {
                        mediaPlayer?.pauseSafe()
                    } else {
                        mediaPlayer?.startSafe()
                    }
                }
            }
        }

        private val uiModeChangeReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                if (isEngineDestroyed) return
                if (intent?.action == Intent.ACTION_CONFIGURATION_CHANGED) {
                    if (darkVideoFile?.exists() == true) {
                        val isDarkMode = (resources.configuration.uiMode and
                                Configuration.UI_MODE_NIGHT_MASK) ==
                                Configuration.UI_MODE_NIGHT_YES

                        val newVideoFile = if (isDarkMode) darkVideoFile else videoFile
                        newVideoFile?.let {
                            if (it.absolutePath != currentVideoPath) {
                                Log.d(TAG, "UI mode changed, switching video")
                                startVideo(it, surfaceHolder)
                            }
                        }
                    }
                }
            }
        }

        override fun onCreate(surfaceHolder: SurfaceHolder?) {
            super.onCreate(surfaceHolder)
            Log.d(TAG, "VideoWallpaperEngine onCreate")

            isEngineDestroyed = false
            isPowerSaveMode = isBatterySaverOn()

            // Setup SharedPreferences with listener
            sharedPreferences = applicationContext.getSharedPreferences(
                "video_wallpaper_prefs",
                Context.MODE_PRIVATE
            )

            // Listen for preference changes
            prefsListener = SharedPreferences.OnSharedPreferenceChangeListener { prefs, key ->
                Log.d(TAG, "SharedPreference changed: $key")
                when (key) {
                    "video_path", "dark_video_path" -> {
                        Log.d(TAG, "Video path changed, reloading...")
                        loadVideoPaths()
                        reloadCurrentVideo()
                    }
                }
            }
            sharedPreferences?.registerOnSharedPreferenceChangeListener(prefsListener)

            // Load initial paths
            loadVideoPaths()

            // Start playing
            handler.post {
                if (isEngineDestroyed) return@post
                val videoToPlay = selectVideoForCurrentMode()
                videoToPlay?.let { startVideo(it, surfaceHolder) }
            }

            registerReceivers()
        }

        private fun loadVideoPaths() {
            val videoPath = sharedPreferences?.getString("video_path", null)
            val darkVideoPath = sharedPreferences?.getString("dark_video_path", null)

            Log.d(TAG, "Loading video paths:")
            Log.d(TAG, "  Main video: $videoPath")
            Log.d(TAG, "  Dark video: $darkVideoPath")

            videoFile = videoPath?.let { path ->
                File(path).also { file ->
                    Log.d(TAG, "  Main video exists: ${file.exists()}")
                    if (!file.exists()) {
                        Log.e(TAG, "  WARNING: Main video file not found!")
                    }
                }
            }

            darkVideoFile = darkVideoPath?.let { path ->
                File(path).also { file ->
                    Log.d(TAG, "  Dark video exists: ${file.exists()}")
                    if (!file.exists()) {
                        Log.e(TAG, "  WARNING: Dark video file not found!")
                    }
                }
            }
        }

        private fun selectVideoForCurrentMode(): File? {
            val isDarkMode = (resources.configuration.uiMode and
                    Configuration.UI_MODE_NIGHT_MASK) ==
                    Configuration.UI_MODE_NIGHT_YES

            Log.d(TAG, "Selecting video for mode: isDarkMode=$isDarkMode")

            return if (isDarkMode && darkVideoFile?.exists() == true) {
                Log.d(TAG, "  Selected: Dark video")
                darkVideoFile
            } else {
                Log.d(TAG, "  Selected: Main video")
                videoFile
            }
        }

        private fun reloadCurrentVideo() {
            if (isEngineDestroyed) return
            Log.d(TAG, "Reloading current video")
            val videoToPlay = selectVideoForCurrentMode()

            if (videoToPlay != null && videoToPlay.absolutePath != currentVideoPath) {
                Log.d(TAG, "Video changed from $currentVideoPath to ${videoToPlay.absolutePath}")
                startVideo(videoToPlay, surfaceHolder)
            } else if (videoToPlay == null) {
                Log.e(TAG, "No video available to play")
                mediaPlayer?.releaseSafe()
                mediaPlayer = null
                currentVideoPath = null
            } else {
                Log.d(TAG, "Video unchanged, continuing playback")
            }
        }

        private fun registerReceivers() {
            try {
                // ContextCompat.registerReceiver menangani perbedaan API secara otomatis:
                // - API 33+ (Android 13+): wajib kasih flag RECEIVER_EXPORTED/RECEIVER_NOT_EXPORTED,
                //   kalau tidak akan SecurityException saat app targetSdk 33+ dijalankan.
                // - Di bawah API 33: flag ini diabaikan, aman untuk minSdk 24.
                // Semua broadcast di sini (SCREEN_OFF/ON, POWER_SAVE_MODE_CHANGED,
                // CONFIGURATION_CHANGED) adalah system broadcast internal, jadi pakai
                // RECEIVER_NOT_EXPORTED (tidak perlu diterima dari app lain).
                val screenFilter = IntentFilter().apply {
                    addAction(Intent.ACTION_SCREEN_OFF)
                    addAction(Intent.ACTION_SCREEN_ON)
                }
                ContextCompat.registerReceiver(
                    applicationContext,
                    screenReceiver,
                    screenFilter,
                    ContextCompat.RECEIVER_NOT_EXPORTED
                )
                Log.d(TAG, "Screen receiver registered")

                val powerSaveFilter = IntentFilter(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED)
                ContextCompat.registerReceiver(
                    applicationContext,
                    powerSaveReceiver,
                    powerSaveFilter,
                    ContextCompat.RECEIVER_NOT_EXPORTED
                )
                Log.d(TAG, "Power save receiver registered")

                val uiChangeFilter = IntentFilter(Intent.ACTION_CONFIGURATION_CHANGED)
                ContextCompat.registerReceiver(
                    applicationContext,
                    uiModeChangeReceiver,
                    uiChangeFilter,
                    ContextCompat.RECEIVER_NOT_EXPORTED
                )
                Log.d(TAG, "UI mode receiver registered")
            } catch (e: Exception) {
                Log.e(TAG, "Error registering receivers", e)
            }
        }

        private fun startVideo(file: File, surfaceHolder: SurfaceHolder?) {
            if (isEngineDestroyed) return
            try {
                Log.d(TAG, "===== START VIDEO =====")
                Log.d(TAG, "Video path: ${file.absolutePath}")
                Log.d(TAG, "File exists: ${file.exists()}")
                Log.d(TAG, "File size: ${file.length()} bytes")
                Log.d(TAG, "Power save mode: $isPowerSaveMode")

                if (!file.exists()) {
                    Log.e(TAG, "Video file does not exist!")
                    return
                }

                if (file.length() == 0L) {
                    Log.e(TAG, "Video file is empty!")
                    return
                }

                if (isPowerSaveMode) {
                    Log.d(TAG, "Skipping video start due to power save mode")
                    return
                }

                // Release old player
                try {
                    mediaPlayer?.stopSafe()
                    mediaPlayer?.releaseSafe()
                    Log.d(TAG, "Old MediaPlayer released")
                } catch (e: Exception) {
                    Log.w(TAG, "Error releasing old MediaPlayer", e)
                }

                mediaPlayer = null
                currentVideoPath = file.absolutePath

                // Create new player
                val newPlayer = MediaPlayer()
                mediaPlayer = newPlayer
                try {
                    Log.d(TAG, "Creating new MediaPlayer")
                    newPlayer.setSurface(surfaceHolder?.surface)
                    newPlayer.setDataSource(file.absolutePath)
                    newPlayer.setVolume(0f, 0f)
                    newPlayer.isLooping = true

                    newPlayer.setOnPreparedListener { mp ->
                        Log.d(TAG, "MediaPlayer prepared, starting playback")
                        // Pastikan engine belum destroyed & player ini masih yang aktif
                        if (!isEngineDestroyed && mediaPlayer === mp && !isPowerSaveMode) {
                            mp.startSafe()
                            Log.d(TAG, "Video started playing")
                        }
                    }

                    newPlayer.setOnErrorListener { mp, what, extra ->
                        Log.e(TAG, "MediaPlayer error: what=$what, extra=$extra")
                        mp.releaseSafe()
                        // PENTING: null-kan field mediaPlayer kalau ini memang player yang aktif,
                        // supaya callback lain (onVisibilityChanged dll) tidak akses objek yang
                        // sudah released dan menyebabkan IllegalStateException.
                        if (mediaPlayer === mp) {
                            mediaPlayer = null
                            currentVideoPath = null
                        }
                        true
                    }

                    newPlayer.setOnInfoListener { mp, what, extra ->
                        Log.d(TAG, "MediaPlayer info: what=$what, extra=$extra")
                        true
                    }

                    newPlayer.prepareAsync()
                    Log.d(TAG, "MediaPlayer prepareAsync called")

                } catch (e: Exception) {
                    Log.e(TAG, "Error setting up MediaPlayer", e)
                    newPlayer.releaseSafe()
                    if (mediaPlayer === newPlayer) {
                        mediaPlayer = null
                        currentVideoPath = null
                    }
                }

                Log.d(TAG, "===== VIDEO SETUP COMPLETE =====")

            } catch (e: Exception) {
                Log.e(TAG, "Fatal error in startVideo", e)
                mediaPlayer?.releaseSafe()
                mediaPlayer = null
                currentVideoPath = null
            }
        }

        override fun onVisibilityChanged(visible: Boolean) {
            super.onVisibilityChanged(visible)
            Log.d(TAG, "Visibility changed: $visible")

            if (isEngineDestroyed) return
            val mp = mediaPlayer ?: return

            if (visible && !isPowerSaveMode) {
                if (!mp.isPlayingSafe()) {
                    Log.d(TAG, "Starting playback")
                    mp.startSafe()
                }
            } else {
                if (mp.isPlayingSafe()) {
                    Log.d(TAG, "Pausing playback")
                    mp.pauseSafe()
                }
            }
        }

        override fun onDestroy() {
            super.onDestroy()
            Log.d(TAG, "VideoWallpaperEngine onDestroy")

            // 0. Set flag paling awal, supaya callback lain yang telat masuk langsung berhenti.
            isEngineDestroyed = true

            // 1. Remove handler callbacks FIRST
            handler.removeCallbacksAndMessages(null)

            // 2. Unregister preference listener
            try {
                prefsListener?.let { listener ->
                    sharedPreferences?.unregisterOnSharedPreferenceChangeListener(listener)
                }
            } catch (e: Exception) {
                Log.w(TAG, "Error unregistering preference listener", e)
            }

            // 3. Unregister receivers with individual try-catch
            try {
                applicationContext.unregisterReceiver(screenReceiver)
            } catch (e: IllegalArgumentException) {
                Log.d(TAG, "screenReceiver not registered")
            }

            try {
                applicationContext.unregisterReceiver(powerSaveReceiver)
            } catch (e: IllegalArgumentException) {
                Log.d(TAG, "powerSaveReceiver not registered")
            }

            try {
                applicationContext.unregisterReceiver(uiModeChangeReceiver)
            } catch (e: IllegalArgumentException) {
                Log.d(TAG, "uiModeChangeReceiver not registered")
            }

            // 4. Release MediaPlayer safely
            mediaPlayer?.let { mp ->
                if (mp.isPlayingSafe()) mp.stopSafe()
                mp.releaseSafe()
            }

            mediaPlayer = null
            currentVideoPath = null
            sharedPreferences = null
            prefsListener = null
        }

        override fun onSurfaceCreated(holder: SurfaceHolder?) {
            super.onSurfaceCreated(holder)
            Log.d(TAG, "Surface created")
        }

        override fun onSurfaceChanged(holder: SurfaceHolder?, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            Log.d(TAG, "Surface changed: ${width}x${height}, format=$format")

            if (isEngineDestroyed) return

            val videoToPlay = selectVideoForCurrentMode() ?: return

            if (mediaPlayer == null || videoToPlay.absolutePath != currentVideoPath) {
                // Video baru / belum ada player -> setup dari awal
                Log.d(TAG, "Reloading video due to surface/path change")
                startVideo(videoToPlay, holder)
            } else {
                // Video sama, tapi Surface fisiknya mungkin sudah di-recreate -> rebind
                Log.d(TAG, "Rebinding surface to existing MediaPlayer")
                try {
                    mediaPlayer?.setSurface(holder?.surface)
                    if (!isPowerSaveMode && mediaPlayer?.isPlayingSafe() == false) {
                        mediaPlayer?.startSafe()
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "setSurface failed, restarting video from scratch", e)
                    startVideo(videoToPlay, holder)
                }
            }
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder?) {
            super.onSurfaceDestroyed(holder)
            Log.d(TAG, "Surface destroyed")

            mediaPlayer?.pauseSafe()
            Log.d(TAG, "MediaPlayer paused on surface destroy")
        }

        private fun isBatterySaverOn(): Boolean {
            val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
            return powerManager.isPowerSaveMode
        }

        private val TAG = "LiveWallpaper"
    }
}