package com.bookmate.app.util

import com.bookmate.app.domain.model.BookInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class IsbnParsersTest {

    private val isbn = "9780132350884"

    @Test
    fun google_books_answer_is_read_and_the_cover_becomes_https() {
        val json = """
            {"kind":"books#volumes","totalItems":1,"items":[{"volumeInfo":{
              "title":"Clean Code","authors":["Robert C. Martin","Dean Wampler"],
              "description":"A handbook of agile software craftsmanship.",
              "categories":["Computers"],
              "imageLinks":{"thumbnail":"http://books.google.com/books/content?id=abc&zoom=1"}}}]}
        """.trimIndent()
        val expected = BookInfo(
            isbn = isbn,
            title = "Clean Code",
            author = "Robert C. Martin, Dean Wampler",
            description = "A handbook of agile software craftsmanship.",
            coverUrl = "https://books.google.com/books/content?id=abc&zoom=1",
            category = "Computers"
        )
        assertEquals(expected, parseGoogleBooks(json, isbn))
    }

    @Test
    fun google_books_without_items_gives_null() {
        assertNull(parseGoogleBooks("""{"kind":"books#volumes","totalItems":0}""", isbn))
    }

    @Test
    fun google_books_invalid_json_gives_null() {
        assertNull(parseGoogleBooks("not json", isbn))
    }

    @Test
    fun google_books_without_a_title_gives_null() {
        assertNull(parseGoogleBooks("""{"items":[{"volumeInfo":{"authors":["A"]}}]}""", isbn))
    }

    @Test
    fun open_library_answer_is_read() {
        val json = """
            {"ISBN:9780132350884":{"title":"Clean Code","authors":[{"name":"Robert C. Martin"}],
              "cover":{"medium":"https://covers.openlibrary.org/b/id/1-M.jpg"},
              "subjects":[{"name":"Software engineering"}]}}
        """.trimIndent()
        val expected = BookInfo(
            isbn = isbn,
            title = "Clean Code",
            author = "Robert C. Martin",
            description = "",
            coverUrl = "https://covers.openlibrary.org/b/id/1-M.jpg",
            category = "Software engineering"
        )
        assertEquals(expected, parseOpenLibrary(json, isbn))
    }

    @Test
    fun open_library_empty_answer_gives_null() {
        assertNull(parseOpenLibrary("{}", isbn))
    }
}