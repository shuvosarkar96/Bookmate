package com.bookmate.app.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

/** A check that tells whether the device has a working internet connection right now. */
fun androidIsOnline(context: Context): () -> Boolean {
    val manager = context.getSystemService(ConnectivityManager::class.java) ?: return { true }
    return {
        val capabilities = manager.getNetworkCapabilities(manager.activeNetwork)
        capabilities != null &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }
}