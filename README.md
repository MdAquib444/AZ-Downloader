# 🚀 Az Downloader - Download Videos in UHD

<p align="center">
  <img src="docs/app_icon.png" width="120" height="120" alt="Az Downloader App Icon">
</p>

**Az Downloader** is a high-performance, modern Android application built with **WebView (Tailwind CSS & jQuery)**, **Kotlin**, and an embedded Python & `yt-dlp` engine. It empowers users to download UHD/HD videos from over 1,000+ supported websites (YouTube, Instagram, Facebook, TikTok, X/Twitter, etc.) directly to device storage (`/storage/emulated/0/Az-Downloader`).

---

## ✨ Key Features
 
- **1000+ Supported Sites**: Powered by an embedded `yt-dlp` and Python runtime.
- **UHD & Multi-Resolution Support**: Selectable download qualities (4K, 1080p, 720p, 480p, Best).
- **Foreground Download Service**: Runs securely in the background with real-time notification progress bars, speeds, and ETAs.
- **Smart Duplicate Prevention**: Automatically checks if a video already exists in storage before downloading.
- **Offline Detection**: Proactively validates internet connectivity before requests.
- **Immersive Full-Screen UI**: Clean, distraction-free modern UI with hidden system navigation bars.

---

## 📦 Libraries & Dependencies

- **[youtubedl-android](https://github.com/JunkFood02/youtubedl-android)** (`v0.18.1`): Core Android wrapper for Python runtime and `yt-dlp`.
- **FFmpeg**: Video and audio transcoding / merging (`bestvideo+bestaudio/best`).
- **Jackson Databind**: JSON serialization/deserialization for video info mappers.
- **Tailwind CSS & FontAwesome**: Modern responsive UI framework and icons.
- **jQuery**: DOM manipulation and event handling.

---

## 📂 App Structure & Architecture

```text
com.azdownl.oaderapp/
├── App.kt                  # Application class for global initialization on startup
├── MainActivity.kt         # Immersive full-screen container hosting WebView & JS Bridge
├── DownloadService.kt      # Foreground Service handling background downloads & notifications
├── DownloaderUtil.kt       # Core utility managing yt-dlp binary, info fetching & execution
└── NetworkUtils.kt         # Active internet connectivity validation utility
```

---

## 🛠️ Troubleshooting & Future Problem Resolution

1. **`yt-dlp` Outdated / Extraction Errors**:
   - Video platforms frequently update their scripts. The app automatically checks and updates `yt-dlp` to the latest stable release in the background on startup (`YoutubeDL.UpdateChannel.STABLE`).
2. **Download Auto-Cancelled / Killed by System**:
   - Solved by executing downloads inside a `ForegroundService` with `FOREGROUND_SERVICE_TYPE_DATA_SYNC`.
3. **Duplicate Downloads**:
   - The download service inspects the `/Az-Downloader` folder before downloading; if a matching title already exists, it skips and notifies the user.
4. **Offline Detection**:
   - `NetworkUtils` proactively validates active internet connection (`NET_CAPABILITY_INTERNET`) before initiating network operations.
