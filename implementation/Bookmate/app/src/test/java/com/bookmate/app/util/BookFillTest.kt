package com.bookmate.app.util

import com.bookmate.app.domain.model.BookInfo
import com.bookmate.app.ui.onboarding.Genre
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BookFillTest {

    private val info = BookInfo(
        isbn = "9780441172719",
        title = "Dune",
        author = "Frank Herbert",
        description = "Desert planet.",
        coverUrl = "https://x.test/c.jpg",
        category = "Fiction / Science Fiction"
    )
    private val empty = BookFields("", "", "", "", "")

    @Test
    fun empty_fields_are_filled_from_the_online_data() {
        val expected = BookFields("Dune", "Frank Herbert", "Science", "Desert planet.", "https://x.test/c.jpg")
        assertEquals(expected, fillEmptyFields(empty, info))
    }

    @Test
    fun fields_that_have_text_are_kept() {
        val typed = BookFields("My title", "My author", "Classic", "My text", "https://my.test/c.jpg")
        assertEquals(typed, fillEmptyFields(typed, info))
    }

    @Test
    fun a_typed_genre_is_kept_while_other_fields_are_filled() {
        val result = fillEmptyFields(empty.copy(genre = "Horror"), info)
        assertEquals("Horror", result.genre)
        assertEquals("Dune", result.title)
    }

    @Test
    fun an_unknown_category_leaves_the_genre_empty() {
        val result = fillEmptyFields(empty, info.copy(category = "Juvenile Fiction"))
        assertEquals("", result.genre)
    }

    @Test
    fun a_missing_cover_and_category_leave_those_fields_empty() {
        val result = fillEmptyFields(empty, info.copy(coverUrl = null, category = null))
        assertEquals("", result.coverUrl)
        assertEquals("", result.genre)
    }

    @Test
    fun categories_are_mapped_to_genres() {
        assertEquals("Technology", genreForCategory("Computers"))
        assertEquals("Biography", genreForCategory("Biography & Autobiography"))
        assertEquals("Self-help", genreForCategory("Self-Help"))
        assertNull(genreForCategory("Juvenile Fiction"))
        assertNull(genreForCategory(null))
    }

    @Test
    fun every_genre_can_be_reached_and_only_real_genre_ids_are_returned() {
        val samples = listOf(
            "Classics", "Mystery & Detective", "Science", "Fantasy", "Romance", "History",
            "Adventure", "Poetry", "Biography", "Horror", "Computers", "Self-Help"
        )
        assertEquals(Genre.entries.map { it.id }.toSet(), samples.mapNotNull { genreForCategory(it) }.toSet())
    }
}