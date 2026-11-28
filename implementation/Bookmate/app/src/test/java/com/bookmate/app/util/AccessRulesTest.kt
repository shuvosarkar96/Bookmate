package com.bookmate.app.util

import com.bookmate.app.domain.model.AccessType
import com.bookmate.app.domain.model.Book
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AccessRulesTest {

    private fun book(accessType: AccessType) = Book(
        id = "b1", title = "T", author = "A", isbn = "", genre = "Classic", description = "",
        coverUrl = null, accessType = accessType, hasFullText = true, chapterCount = 3,
        searchKeywords = emptyList()
    )

    @Test
    fun a_free_book_can_be_read_without_a_subscription() {
        assertTrue(canReadBook(book(AccessType.FREE), hasActiveSubscription = false))
    }

    @Test
    fun a_premium_book_is_locked_without_a_subscription() {
        assertFalse(canReadBook(book(AccessType.PREMIUM), hasActiveSubscription = false))
    }

    @Test
    fun a_premium_book_can_be_read_with_an_active_subscription() {
        assertTrue(canReadBook(book(AccessType.PREMIUM), hasActiveSubscription = true))
    }

    @Test
    fun a_free_book_can_be_read_with_a_subscription() {
        assertTrue(canReadBook(book(AccessType.FREE), hasActiveSubscription = true))
    }
}