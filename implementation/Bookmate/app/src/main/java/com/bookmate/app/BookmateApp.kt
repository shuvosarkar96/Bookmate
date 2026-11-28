package com.bookmate.app


import android.app.Application
import com.bookmate.app.util.NetworkStatus
import com.bookmate.app.util.androidIsOnline
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class BookmateApp : Application() {

    override fun onCreate() {
        super.onCreate()
        AppCheckInstaller.install(this)
        NetworkStatus.isOnline = androidIsOnline(this)
    }
}