package com.azdownl.oaderapp

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.Environment
import android.os.IBinder
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.core.app.NotificationCompat
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import java.io.File

class DownloadService : Service() {

    companion object {
        const val EXTRA_URL = "extra_url"
        const val EXTRA_FORMAT = "extra_format"
        const val EXTRA_TITLE = "extra_title"
        const val CHANNEL_ID = "download_channel"
        const val NOTIFICATION_ID = 101
    }

    private val mainHandler = Handler(Looper.getMainLooper())

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val url = intent?.getStringExtra(EXTRA_URL) ?: return START_NOT_STICKY
        val format = intent?.getStringExtra(EXTRA_FORMAT) ?: "Best"
        val videoTitle = intent?.getStringExtra(EXTRA_TITLE) ?: "Video"

        createNotificationChannel()
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Az Downloader")
            .setContentText("Starting download: $videoTitle")
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setProgress(100, 0, true)
            .setOngoing(true)
            .build()

        startForeground(NOTIFICATION_ID, notification)

        Thread {
            executeDownload(url, format, videoTitle)
        }.start()

        return START_NOT_STICKY
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Video Downloads",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    private fun executeDownload(url: String, format: String, videoTitle: String) {
        val notificationManager = getSystemService(NotificationManager::class.java)

        if (!NetworkUtils.isNetworkAvailable(applicationContext)) {
            mainHandler.post {
                Toast.makeText(applicationContext, "No internet connection.", Toast.LENGTH_LONG).show()
            }
            stopSelf()
            return
        }

        try {
            val dir = File(Environment.getExternalStorageDirectory(), "Az-Downloader")
            if (!dir.exists()) {
                dir.mkdirs()
            }

            DownloaderUtil.init(applicationContext)

            val existingFiles = dir.listFiles { file ->
                file.name.contains(videoTitle.take(15).replace(Regex("[^A-Za-z0-9]"), ""), ignoreCase = true)
            }

            if (!existingFiles.isNullOrEmpty()) {
                mainHandler.post {
                    Toast.makeText(applicationContext, "File already downloaded!", Toast.LENGTH_LONG).show()
                }
                val existNotification = NotificationCompat.Builder(this, CHANNEL_ID)
                    .setContentTitle("Already Downloaded")
                    .setContentText(videoTitle)
                    .setSmallIcon(android.R.drawable.stat_sys_download_done)
                    .setAutoCancel(true)
                    .build()
                notificationManager?.notify(NOTIFICATION_ID, existNotification)
                stopSelf()
                return
            }

            val formatOption = when (format) {
                "4K" -> "bestvideo[height<=2160]+bestaudio/best[height<=2160]"
                "1080p" -> "bestvideo[height<=1080]+bestaudio/best[height<=1080]"
                "720p" -> "bestvideo[height<=720]+bestaudio/best[height<=720]"
                "480p" -> "bestvideo[height<=480]+bestaudio/best[height<=480]"
                else -> "bestvideo+bestaudio/best"
            }

            val request = YoutubeDLRequest(url).apply {
                addOption("-f", formatOption)
                addOption("--merge-output-format", "mp4")
                addOption("--no-playlist")
                addOption("--no-check-certificates")
                addOption("--restrict-filenames")
                addOption("-o", "${dir.absolutePath}/%(title)s [%(resolution)s].%(ext)s")
            }

            var lastProgress = -1
            YoutubeDL.getInstance().execute(request) { progress, etaInSeconds, line ->
                val parsedProg = parseProgress(line)
                val currentProgress = if (parsedProg >= 0) parsedProg else progress.toInt()

                if (currentProgress != lastProgress && currentProgress <= 100) {
                    lastProgress = currentProgress
                    val speed = parseSpeed(line)
                    val etaText = if (etaInSeconds > 0) "${etaInSeconds}s" else "Calculating..."

                    val notification = NotificationCompat.Builder(this, CHANNEL_ID)
                        .setContentTitle(videoTitle)
                        .setContentText("$currentProgress% • $speed • ETA: $etaText")
                        .setSmallIcon(android.R.drawable.stat_sys_download)
                        .setProgress(100, currentProgress, false)
                        .setOngoing(true)
                        .build()
                    notificationManager?.notify(NOTIFICATION_ID, notification)
                }
            }

            mainHandler.post {
                Toast.makeText(applicationContext, "Download completed!", Toast.LENGTH_LONG).show()
            }

            val successNotification = NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Download Complete")
                .setContentText(videoTitle)
                .setSmallIcon(android.R.drawable.stat_sys_download_done)
                .setAutoCancel(true)
                .build()
            notificationManager?.notify(NOTIFICATION_ID, successNotification)

        } catch (e: Exception) {
            e.printStackTrace()
            val errorMsg = e.localizedMessage ?: "Download failed"
            mainHandler.post {
                Toast.makeText(applicationContext, "Error: $errorMsg", Toast.LENGTH_LONG).show()
            }
            val errorNotification = NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Download Failed")
                .setContentText(errorMsg)
                .setSmallIcon(android.R.drawable.stat_notify_error)
                .setAutoCancel(true)
                .build()
            notificationManager?.notify(NOTIFICATION_ID, errorNotification)
        } finally {
            stopSelf()
        }
    }

    private fun parseProgress(line: String): Int {
        try {
            if (line.contains("%")) {
                val idx = line.indexOf("%")
                val sub = line.substring(maxOf(0, idx - 6), idx).trim()
                val numStr = sub.replace(Regex("[^0-9.]"), "")
                if (numStr.isNotEmpty()) {
                    return numStr.toFloat().toInt().coerceIn(0, 100)
                }
            }
        } catch (_: Exception) {
        }
        return -1
    }

    private fun parseSpeed(line: String): String {
        return try {
            if (line.contains("at ")) {
                val parts = line.split("at ")
                if (parts.size > 1) {
                    parts[1].trim().split(" ")[0]
                } else "Active"
            } else "Downloading..."
        } catch (_: Exception) {
            "Downloading..."
        }
    }
}