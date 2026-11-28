package com.bookmate.app.data.di

import com.bookmate.app.data.remote.BookWebSource
import com.bookmate.app.data.remote.RetrofitBookWebSource
import com.bookmate.app.data.repository.DefaultIsbnLookupRepository
import com.bookmate.app.domain.repository.IsbnLookupRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class LookupModule {

    @Binds
    abstract fun bindBookWebSource(impl: RetrofitBookWebSource): BookWebSource

    @Binds
    abstract fun bindIsbnLookupRepository(impl: DefaultIsbnLookupRepository): IsbnLookupRepository
}