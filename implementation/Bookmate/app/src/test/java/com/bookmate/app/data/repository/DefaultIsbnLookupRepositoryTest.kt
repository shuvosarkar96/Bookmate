package com.bookmate.app.data.repository

import com.bookmate.app.data.remote.BookWebSource
import com.bookmate.app.domain.model.AccessType
import com.bookmate.app.domain.model.Book
import com.bookmate.app.domain.model.IsbnLookupResult
import com.bookmate.app.domain.model.NewBook
import com.bookmate.app.domain.repository.BookRepository
import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DefaultIsbnLookupRepositoryTest {

    private val isbn = "9780441172719"
    private val googleHit = """{"items":[{"volumeInfo":{"title":"Dune","authors":["Frank Herbert"]}}]}"""
    private val openLibraryHit = """{"ISBN:9780441172719":{"title":"Dune Classic","authors":[{"name":"Frank Herbert"}]}}"""
    private val googleEmpty = """{"totalItems":0}"""
    private val openLibraryEmpty = "{}"

    private fun book(isbn: String) = Book(
        id = "dune", title = "Dune", author = "Frank Herbert", isbn = isbn, genre = "Science",
        description = "", coverUrl = null, accessType = AccessType.FREE, hasFullText = false,
        chapterCount = 0, searchKeywords = emptyList()
    )

    private class FakeBooks(private val result: Result<List<Book>>) : BookRepository {
        override suspend fun getBooks() = result
        override suspend fun getBook(bookId: String): Result<Book?> = Result.success(null)
        override suspend fun addBook(book: NewBook): Result<String> = Result.success("id")
        override suspend fun updateBook(bookId: String, book: NewBook): Result<Unit> = Result.success(Unit)
        override suspend fun deleteBook(bookId: String): Result<Unit> = Result.success(Unit)
    }

    private class FakeWeb(
        private val google: () -> String,
        private val openLibrary: () -> String
    ) : BookWebSource {
        var calls = 0
        override suspend fun fetch(url: String): String {
            calls++
            return if ("googleapis" in url) google() else openLibrary()
        }
    }

    private fun repo(
        books: Result<List<Book>> = Result.success(emptyList()),
        web: FakeWeb
    ) = DefaultIsbnLookupRepository(FakeBooks(books), web)

    private fun fail(): Nothing = throw IOException("offline")

    @Test
    fun an_invalid_isbn_is_not_found_and_nothing_is_called() = runBlocking {
        val web = FakeWeb({ googleHit }, { openLibraryHit })
        val result = repo(web = web).lookup("123")
        assertEquals(IsbnLookupResult.NotFound, result.getOrNull())
        assertEquals(0, web.calls)
    }

    @Test
    fun a_book_in_the_catalog_is_found_even_when_the_isbn_has_hyphens() = runBlocking {
        val web = FakeWeb({ googleHit }, { openLibraryHit })
        val result = repo(books = Result.success(listOf(book("978-0-441-17271-9"))), web = web).lookup(isbn)
        assertTrue(result.getOrNull() is IsbnLookupResult.InCatalog)
        assertEquals(0, web.calls)
    }

    @Test
    fun google_books_is_used_first() = runBlocking {
        val web = FakeWeb({ googleHit }, { openLibraryHit })
        val result = repo(web = web).lookup(isbn).getOrNull() as IsbnLookupResult.Online
        assertEquals("Dune", result.info.title)
        assertEquals(1, web.calls)
    }

    @Test
    fun open_library_is_used_when_google_books_has_nothing() = runBlocking {
        val web = FakeWeb({ googleEmpty }, { openLibraryHit })
        val result = repo(web = web).lookup(isbn).getOrNull() as IsbnLookupResult.Online
        assertEquals("Dune Classic", result.info.title)
    }

    @Test
    fun open_library_is_used_when_google_books_fails() = runBlocking {
        val web = FakeWeb({ fail() }, { openLibraryHit })
        val result = repo(web = web).lookup(isbn).getOrNull()
        assertTrue(result is IsbnLookupResult.Online)
    }

    @Test
    fun nobody_knowing_the_book_gives_not_found() = runBlocking {
        val web = FakeWeb({ googleEmpty }, { openLibraryEmpty })
        assertEquals(IsbnLookupResult.NotFound, repo(web = web).lookup(isbn).getOrNull())
    }

    @Test
    fun every_web_call_failing_gives_a_failure() = runBlocking {
        val web = FakeWeb({ fail() }, { fail() })
        assertTrue(repo(web = web).lookup(isbn).isFailure)
    }

    @Test
    fun a_failing_catalog_gives_a_failure() = runBlocking {
        val web = FakeWeb({ googleHit }, { openLibraryHit })
        val result = repo(books = Result.failure(IOException("db")), web = web).lookup(isbn)
        assertTrue(result.isFailure)
        assertEquals(0, web.calls)
    }
}