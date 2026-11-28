package com.bookmate.app.data.repository

import com.bookmate.app.data.remote.BookWebSource
import com.bookmate.app.domain.model.BookInfo
import com.bookmate.app.domain.model.IsbnLookupResult
import com.bookmate.app.domain.repository.BookRepository
import com.bookmate.app.domain.repository.IsbnLookupRepository
import com.bookmate.app.util.cleanIsbn
import com.bookmate.app.util.googleBooksUrl
import com.bookmate.app.util.isLookupIsbn
import com.bookmate.app.util.openLibraryUrl
import com.bookmate.app.util.parseGoogleBooks
import com.bookmate.app.util.parseOpenLibrary
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

class DefaultIsbnLookupRepository @Inject constructor(
    private val bookRepository: BookRepository,
    private val webSource: BookWebSource
) : IsbnLookupRepository {

    override suspend fun lookup(rawIsbn: String): Result<IsbnLookupResult> {
        val isbn = cleanIsbn(rawIsbn)
        if (!isLookupIsbn(isbn)) return Result.success(IsbnLookupResult.NotFound)

        val books = bookRepository.getBooks().getOrElse { return Result.failure(it) }
        books.firstOrNull { cleanIsbn(it.isbn) == isbn }?.let {
            return Result.success(IsbnLookupResult.InCatalog(it))
        }

        val google = fetch(googleBooksUrl(isbn)) { parseGoogleBooks(it, isbn) }
        google.getOrNull()?.let { return Result.success(IsbnLookupResult.Online(it)) }

        val openLibrary = fetch(openLibraryUrl(isbn)) { parseOpenLibrary(it, isbn) }
        openLibrary.getOrNull()?.let { return Result.success(IsbnLookupResult.Online(it)) }

        // Nobody knows the book. If every web call failed we report the failure (for example offline).
        val error = openLibrary.exceptionOrNull()
        return if (google.isFailure && error != null) {
            Result.failure(error)
        } else {
            Result.success(IsbnLookupResult.NotFound)
        }
    }

    private suspend fun fetch(url: String, parse: (String) -> BookInfo?): Result<BookInfo?> =
        try {
            Result.success(parse(webSource.fetch(url)))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
}