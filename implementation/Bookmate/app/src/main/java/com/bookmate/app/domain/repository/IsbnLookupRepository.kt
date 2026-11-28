package com.bookmate.app.domain.repository

import com.bookmate.app.domain.model.IsbnLookupResult

interface IsbnLookupRepository {
    /**
     * Looks an ISBN up: catalog first, then Google Books, then Open Library.
     * A failure means the lookup could not reach the web (for example no internet).
     */
    suspend fun lookup(rawIsbn: String): Result<IsbnLookupResult>
}