package com.bookmate.app.data.di

import com.bookmate.app.data.remote.BookWebApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import retrofit2.Retrofit

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    /** The base address is required by Retrofit; every call passes a full URL. */
    @Provides
    @Singleton
    fun provideRetrofit(): Retrofit =
        Retrofit.Builder().baseUrl("https://www.googleapis.com/").build()

    @Provides
    @Singleton
    fun provideBookWebApi(retrofit: Retrofit): BookWebApi = retrofit.create(BookWebApi::class.java)
}