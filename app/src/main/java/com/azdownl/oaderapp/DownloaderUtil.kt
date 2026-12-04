package com.azdownl.oaderapp

import android.content.Context
import android.os.Environment
import com.yausername.ffmpeg.FFmpeg
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import kotlin.time.Duration.Companion.seconds

data class VideoInfo(
    val title: String,
    val url: String,
    val thumbnail: String? = null,
    val duration: Long? = null,
    val uploader: String? = null,
    val format: String? = null,
    val ext: String? = null
)

object DownloaderUtil {
    private var isInitialized = false
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val metadataCache = ConcurrentHashMap<String, VideoInfo>()

    fun init(context: Context) {
        if (isInitialized) return
        scope.launch {
            try {
                YoutubeDL.getInstance().init(context.applicationContext)
                FFmpeg.getInstance().init(context.applicationContext)
                isInitialized = true
                android.util.Log.d("DownloaderUtil", "Successfully initialized YoutubeDL and FFmpeg")

                // Automatically check and update yt-dlp to latest stable version in background
                try {
                    YoutubeDL.getInstance().updateYoutubeDL(context.applicationContext, YoutubeDL.UpdateChannel.STABLE)
                } catch (e: Exception) {
                    android.util.Log.e("DownloaderUtil", "Failed to update yt-dlp", e)
                }
            } catch (e: Exception) {
                android.util.Log.e("DownloaderUtil", "Failed to initialize YoutubeDL", e)
            }
        }
    }

    suspend fun fetchVideoInfo(context: Context, url: String): VideoInfo? = withContext(Dispatchers.IO) {
        init(context)

        // Check in-memory cache first for instant repeated fetches (0ms latency)
        metadataCache[url]?.let {
            return@withContext it
        }

        try {
            // Optimized flags for maximum extraction speed
            val request = YoutubeDLRequest(url).apply {
                addOption("--skip-download")
                addOption("--no-playlist")
                addOption("--no-warnings")
                addOption("--quiet")
                addOption("--socket-timeout", "8")
                addOption("--extractor-retries", "1")
            }

            // 12-second timeout support to prevent hanging requests
            val streamInfo = withTimeoutOrNull(12.seconds) {
                YoutubeDL.getInstance().getInfo(request)
            } ?: return@withContext null

            val videoInfo = VideoInfo(
                title = streamInfo.title ?: "Unknown Video",
                url = url,
                thumbnail = streamInfo.thumbnail,
                duration = streamInfo.duration.toLong(),
                uploader = streamInfo.uploader,
                format = streamInfo.format ?: "UHD/HD",
                ext = streamInfo.ext ?: "mp4"
            )

            // Cache result in memory
            metadataCache[url] = videoInfo
            videoInfo
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}