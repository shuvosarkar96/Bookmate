package com.bookmate.app.data.remote

import javax.inject.Inject

class RetrofitBookWebSource @Inject constructor(
    private val api: BookWebApi
) : BookWebSource {
    override suspend fun fetch(url: String): String = api.get(url).string()
}