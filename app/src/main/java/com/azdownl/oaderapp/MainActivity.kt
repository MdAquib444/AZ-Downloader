package com.azdownl.oaderapp

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.view.View
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import org.json.JSONObject

class MainActivity : ComponentActivity() {

    companion object {
        private const val STORAGE_PERMISSION_CODE = 1001
        private const val NOTIFICATION_PERMISSION_CODE = 1002
    }

    lateinit var webView: WebView
    private lateinit var splashOverlay: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // Hide bottom navigation bar completely
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.navigationBars())
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        webView = findViewById<WebView>(R.id.webView)
        splashOverlay = findViewById<View>(R.id.splashOverlay)

        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.cacheMode = android.webkit.WebSettings.LOAD_NO_CACHE
        webView.settings.allowFileAccess = true
        webView.settings.allowContentAccess = true
        webView.settings.allowFileAccessFromFileURLs = true
        webView.settings.allowUniversalAccessFromFileURLs = true
        webView.settings.useWideViewPort = true
        webView.settings.loadWithOverviewMode = true

        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                if (splashOverlay.visibility == View.VISIBLE) {
                    splashOverlay.animate()
                        .alpha(0f)
                        .setDuration(300)
                        .withEndAction {
                            splashOverlay.visibility = View.GONE
                        }
                        .start()
                }
            }
        }

        webView.addJavascriptInterface(WebAppInterface(this), "Android")

        webView.loadUrl("file:///android_asset/Az%20Downloader%20-%20Download%20Videos%20in%20UHD/app.html")

        checkAndRequestPermissions()
    }

    private fun checkAndRequestPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (!Environment.isExternalStorageManager()) {
                try {
                    val intent = Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
                    startActivity(intent)
                } catch (e: Exception) {
                    val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, Uri.parse("package:$packageName"))
                    startActivity(intent)
                }
            }
        } else {
            val write = ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
            val read = ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
            if (write != PackageManager.PERMISSION_GRANTED || read != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE),
                    STORAGE_PERMISSION_CODE
                )
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    NOTIFICATION_PERMISSION_CODE
                )
            }
        }
    }

    class WebAppInterface(private val activity: MainActivity) {
        @JavascriptInterface
        fun showToast(message: String) {
            activity.runOnUiThread {
                Toast.makeText(activity, message, Toast.LENGTH_LONG).show()
            }
        }

        @JavascriptInterface
        fun fetchVideo(url: String) {
            if (!NetworkUtils.isNetworkAvailable(activity)) {
                activity.runOnUiThread {
                    Toast.makeText(activity, "No internet connection. Please check your network.", Toast.LENGTH_LONG).show()
                    activity.webView.evaluateJavascript("javascript:onVideoInfoError('No internet connection.')", null)
                }
                return
            }

            activity.lifecycleScope.launch {
                val info = DownloaderUtil.fetchVideoInfo(activity, url)
                activity.runOnUiThread {
                    if (info != null) {
                        val json = JSONObject().apply {
                            put("title", info.title)
                            put("uploader", info.uploader ?: "Unknown Channel")
                            put("duration", info.duration ?: 0)
                            put("thumbnail", info.thumbnail ?: "")
                            put("ext", info.ext ?: "mp4")
                            put("format", info.format ?: "UHD")
                            put("url", info.url)
                        }
                        activity.webView.evaluateJavascript("javascript:onVideoInfoFetched(${json.toString()})", null)
                    } else {
                        activity.webView.evaluateJavascript("javascript:onVideoInfoError('Failed to fetch video details. Please check the link and try again.')", null)
                    }
                }
            }
        }

        @JavascriptInterface
        fun startDownload(url: String, format: String, title: String) {
            activity.runOnUiThread {
                val intent = Intent(activity, DownloadService::class.java).apply {
                    putExtra(DownloadService.EXTRA_URL, url)
                    putExtra(DownloadService.EXTRA_FORMAT, format)
                    putExtra(DownloadService.EXTRA_TITLE, title)
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    activity.startForegroundService(intent)
                } else {
                    activity.startService(intent)
                }

                Toast.makeText(activity, "Download started", Toast.LENGTH_SHORT).show()
                activity.webView.evaluateJavascript("javascript:resetApp()", null)
            }
        }
    }
}