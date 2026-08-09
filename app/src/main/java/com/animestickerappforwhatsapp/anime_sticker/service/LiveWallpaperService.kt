package com.animestickerappforwhatsapp.anime_sticker.service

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
import java.io.File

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

        private val screenReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                try {
                    when (intent?.action) {
                        Intent.ACTION_SCREEN_OFF -> {
                            Log.d(TAG, "Screen locked. Pausing playback.")
                            mediaPlayer?.pause()
                        }
                        Intent.ACTION_SCREEN_ON -> {
                            Log.d(TAG, "Screen unlocked. Resuming playback if allowed.")
                            if (!isPowerSaveMode) mediaPlayer?.start()
                        }
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error handling screenReceiver: ${e.message}")
                }
            }
        }

        private val powerSaveReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                if (intent?.action == PowerManager.ACTION_POWER_SAVE_MODE_CHANGED) {
                    isPowerSaveMode = isBatterySaverOn()
                    Log.d(TAG, "Power Save Mode Changed: $isPowerSaveMode")
                    if (isPowerSaveMode) {
                        mediaPlayer?.pause()
                    } else {
                        mediaPlayer?.start()
                    }
                }
            }
        }

        private val uiModeChangeReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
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
            Log.d(TAG, "Reloading current video")
            val videoToPlay = selectVideoForCurrentMode()

            if (videoToPlay != null && videoToPlay.absolutePath != currentVideoPath) {
                Log.d(TAG, "Video changed from $currentVideoPath to ${videoToPlay.absolutePath}")
                startVideo(videoToPlay, surfaceHolder)
            } else if (videoToPlay == null) {
                Log.e(TAG, "No video available to play")
                mediaPlayer?.release()
                mediaPlayer = null
                currentVideoPath = null
            } else {
                Log.d(TAG, "Video unchanged, continuing playback")
            }
        }

        private fun registerReceivers() {
            try {
                val screenFilter = IntentFilter().apply {
                    addAction(Intent.ACTION_SCREEN_OFF)
                    addAction(Intent.ACTION_SCREEN_ON)
                }
                applicationContext.registerReceiver(screenReceiver, screenFilter)
                Log.d(TAG, "Screen receiver registered")

                val powerSaveFilter = IntentFilter(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED)
                applicationContext.registerReceiver(powerSaveReceiver, powerSaveFilter)
                Log.d(TAG, "Power save receiver registered")

                val uiChangeFilter = IntentFilter(Intent.ACTION_CONFIGURATION_CHANGED)
                applicationContext.registerReceiver(uiModeChangeReceiver, uiChangeFilter)
                Log.d(TAG, "UI mode receiver registered")
            } catch (e: Exception) {
                Log.e(TAG, "Error registering receivers", e)
            }
        }

        private fun startVideo(file: File, surfaceHolder: SurfaceHolder?) {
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
                    mediaPlayer?.stop()
                    mediaPlayer?.release()
                    Log.d(TAG, "Old MediaPlayer released")
                } catch (e: Exception) {
                    Log.w(TAG, "Error releasing old MediaPlayer", e)
                }

                mediaPlayer = null
                currentVideoPath = file.absolutePath

                // Create new player
                mediaPlayer = MediaPlayer().apply {
                    try {
                        Log.d(TAG, "Creating new MediaPlayer")
                        setSurface(surfaceHolder?.surface)
                        setDataSource(file.absolutePath)
                        setVolume(0f, 0f)
                        isLooping = true

                        setOnPreparedListener {
                            Log.d(TAG, "MediaPlayer prepared, starting playback")
                            if (!isPowerSaveMode) {
                                start()
                                Log.d(TAG, "Video started playing")
                            }
                        }

                        setOnErrorListener { mp, what, extra ->
                            Log.e(TAG, "MediaPlayer error: what=$what, extra=$extra")
                            try {
                                mp.release()
                            } catch (e: Exception) {
                                Log.e(TAG, "Error releasing MediaPlayer on error", e)
                            }
                            false
                        }

                        setOnInfoListener { mp, what, extra ->
                            Log.d(TAG, "MediaPlayer info: what=$what, extra=$extra")
                            true
                        }

                        prepareAsync()
                        Log.d(TAG, "MediaPlayer prepareAsync called")

                    } catch (e: Exception) {
                        Log.e(TAG, "Error setting up MediaPlayer", e)
                        release()
                        throw e
                    }
                }

                Log.d(TAG, "===== VIDEO SETUP COMPLETE =====")

            } catch (e: Exception) {
                Log.e(TAG, "Fatal error in startVideo", e)
                mediaPlayer?.release()
                mediaPlayer = null
                currentVideoPath = null
            }
        }

        override fun onVisibilityChanged(visible: Boolean) {
            super.onVisibilityChanged(visible)
            Log.d(TAG, "Visibility changed: $visible")

            if (visible && !isPowerSaveMode) {
                if (mediaPlayer?.isPlaying == false) {
                    Log.d(TAG, "Starting playback")
                    mediaPlayer?.start()
                }
            } else {
                if (mediaPlayer?.isPlaying == true) {
                    Log.d(TAG, "Pausing playback")
                    mediaPlayer?.pause()
                }
            }
        }

        override fun onDestroy() {
            super.onDestroy()
            Log.d(TAG, "VideoWallpaperEngine onDestroy")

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
            try {
                mediaPlayer?.apply {
                    if (isPlaying) stop()
                    release()
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error releasing mediaPlayer", e)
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

            // Reload video on surface change
            val videoToPlay = selectVideoForCurrentMode()
            videoToPlay?.let {
                if (mediaPlayer == null || it.absolutePath != currentVideoPath) {
                    Log.d(TAG, "Reloading video due to surface change")
                    startVideo(it, holder)
                }
            }
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder?) {
            super.onSurfaceDestroyed(holder)
            Log.d(TAG, "Surface destroyed")

            try {
                mediaPlayer?.pause()
                Log.d(TAG, "MediaPlayer paused on surface destroy")
            } catch (e: Exception) {
                Log.e(TAG, "Error pausing MediaPlayer", e)
            }
        }

        private fun isBatterySaverOn(): Boolean {
            val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
            return powerManager.isPowerSaveMode
        }

        private val TAG = "LiveWallpaper"
    }
}