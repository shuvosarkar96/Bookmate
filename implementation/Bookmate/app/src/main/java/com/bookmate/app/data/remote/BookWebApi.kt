package com.bookmate.app.data.remote

import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.Url

/** One call that reads any full URL. The URLs are built in IsbnLookupRules. */
interface BookWebApi {
    @GET
    suspend fun get(@Url url: String): ResponseBody
}