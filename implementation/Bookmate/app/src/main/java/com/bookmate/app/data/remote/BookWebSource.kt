package com.bookmate.app.data.remote

/** Reads a web address and returns the answer as text. Throws when the call fails. */
interface BookWebSource {
    suspend fun fetch(url: String): String
}