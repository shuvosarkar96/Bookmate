package com.bookmate.app.domain.model

/** The answer of an ISBN lookup. */
sealed interface IsbnLookupResult {
    /** The book is already in the Bookmate catalog. */
    data class InCatalog(val book: Book) : IsbnLookupResult

    /** Not in the catalog, but found online. */
    data class Online(val info: BookInfo) : IsbnLookupResult

    data object NotFound : IsbnLookupResult
}