package com.azdownl.oaderapp

import android.app.Application

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        DownloaderUtil.init(this)
    }
}