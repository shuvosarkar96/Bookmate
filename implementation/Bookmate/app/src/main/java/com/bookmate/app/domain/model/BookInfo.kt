package com.bookmate.app.domain.model

/** Book data found online for an ISBN (Google Books or Open Library). */
data class BookInfo(
    val isbn: String,
    val title: String,
    val author: String,
    val description: String,
    val coverUrl: String?,
    val category: String?
)