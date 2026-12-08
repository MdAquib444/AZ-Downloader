# 🚀 Az Downloader - Download Videos in UHD

<p align="center">
  <img src="docs/app_icon.png" width="120" height="120" alt="Az Downloader App Icon">
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Platform Android">
  <img src="https://img.shields.io/badge/Language-Kotlin-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Language Kotlin">
  <img src="https://img.shields.io/badge/Engine-yt--dlp%20%2B%20FFmpeg-FF0000?style=flat-square" alt="Engine yt-dlp + FFmpeg">
  <img src="https://img.shields.io/badge/PRs-Welcome-brightgreen?style=flat-square" alt="PRs Welcome">
</p>

**Az Downloader** is a high-performance, modern Android application built with **WebView (Tailwind CSS & jQuery)**, **Kotlin**, and an embedded Python & `yt-dlp` engine. It empowers users to download UHD/HD videos from over 1,000+ supported websites (YouTube, Instagram, Facebook, TikTok, X/Twitter, etc.) directly to device storage (`/storage/emulated/0/Az-Downloader`).

> **👋 Developers & Contributors Welcome!**  
> Whether you're an Android developer, UI/UX designer, or open-source enthusiast, your ideas, bug fixes, and pull requests are welcome here. Let's build a cleaner, faster, and better open-source media downloader together!

---

## ✨ Key Features

- **1000+ Supported Sites**: Powered by an embedded `yt-dlp` and Python runtime.
- **UHD & Multi-Resolution Support**: Selectable download qualities (4K, 1080p, 720p, 480p, Best).
- **Background Downloads**: Reliable foreground service with real-time progress notifications.
- **Modern WebView UI**: Responsive, clean interface styled with Tailwind CSS and FontAwesome.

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
