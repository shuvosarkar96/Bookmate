package com.bookmate.app.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IsbnLookupRulesTest {

    @Test
    fun cleaning_keeps_digits_and_an_upper_case_x() {
        assertEquals("9780132350884", cleanIsbn(" 978-0-13 235088-4 "))
        assertEquals("080442957X", cleanIsbn("0-8044-2957-x"))
    }

    @Test
    fun only_ten_or_thirteen_character_isbns_are_looked_up() {
        assertTrue(isLookupIsbn("9780132350884"))
        assertTrue(isLookupIsbn("080442957X"))
        assertFalse(isLookupIsbn("12345"))
        assertFalse(isLookupIsbn("97801323508X4"))
        assertFalse(isLookupIsbn(""))
    }

    @Test
    fun the_google_books_url_asks_for_one_result_for_the_isbn() {
        assertEquals(
            "https://www.googleapis.com/books/v1/volumes?q=isbn:9780132350884&maxResults=1",
            googleBooksUrl("9780132350884")
        )
    }

    @Test
    fun the_open_library_url_asks_for_the_data_of_the_isbn() {
        assertEquals(
            "https://openlibrary.org/api/books?bibkeys=ISBN:9780132350884&format=json&jscmd=data",
            openLibraryUrl("9780132350884")
        )
    }
}