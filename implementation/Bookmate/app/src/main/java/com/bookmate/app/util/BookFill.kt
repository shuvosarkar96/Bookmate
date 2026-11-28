package com.bookmate.app.util

import com.bookmate.app.domain.model.BookInfo

/** The fields of the Add a book form that Fill by ISBN can fill. */
data class BookFields(
    val title: String,
    val author: String,
    val genre: String,
    val description: String,
    val coverUrl: String
)

/** Words in an online category and the genre id (see ui.onboarding.Genre) they stand for. The first match wins. */
private val genreRules = listOf(
    "self-help" to "Self-help", "self help" to "Self-help", "personal growth" to "Self-help",
    "biograph" to "Biography", "memoir" to "Biography",
    "computer" to "Technology", "software" to "Technology", "programming" to "Technology", "technolog" to "Technology",
    "poetry" to "Poetry", "poem" to "Poetry",
    "fantasy" to "Fantasy",
    "horror" to "Horror", "ghost" to "Horror",
    "mystery" to "Mystery", "detective" to "Mystery", "crime" to "Mystery", "thriller" to "Mystery",
    "romance" to "Romance", "love stories" to "Romance",
    "adventure" to "Adventure",
    "history" to "History",
    "science" to "Science", "physics" to "Science", "mathematics" to "Science", "nature" to "Science",
    "classic" to "Classic"
)

/** The genre id for an online category such as "Computers", or null when none of our genres fits. */
fun genreForCategory(category: String?): String? {
    val text = category?.lowercase() ?: return null
    return genreRules.firstOrNull { text.contains(it.first) }?.second
}

/** Fills the empty fields from [info]. A field that already has text is never changed. */
fun fillEmptyFields(current: BookFields, info: BookInfo): BookFields = BookFields(
    title = current.title.ifBlank { info.title },
    author = current.author.ifBlank { info.author },
    genre = current.genre.ifBlank { genreForCategory(info.category).orEmpty() },
    description = current.description.ifBlank { info.description },
    coverUrl = current.coverUrl.ifBlank { info.coverUrl.orEmpty() }
)