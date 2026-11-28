package com.bookmate.app.util

import androidx.annotation.StringRes
import com.bookmate.app.R

/** Tells whether the device is online. The app sets it at start; tests replace it. */
object NetworkStatus {
    @Volatile
    var isOnline: () -> Boolean = { true }
}

/** The message for a failed load or save: "No internet" when the device is offline, else "Something went wrong". */
@StringRes
fun failureMessageRes(): Int =
    if (NetworkStatus.isOnline()) R.string.error_unknown else R.string.error_network