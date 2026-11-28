package com.bookmate.app.util

/** Keeps only digits and the letter X (upper case), so "978-0-13 235088-4" becomes "9780132350884". */
fun cleanIsbn(raw: String): String = raw.filter { it.isDigit() || it == 'x' || it == 'X' }.uppercase()

/** True for a cleaned ISBN with 13 digits, or 10 characters (the last one may be X). */
fun isLookupIsbn(isbn: String): Boolean =
    (isbn.length == 13 && isbn.all { it.isDigit() }) ||
        (isbn.length == 10 && isbn.dropLast(1).all { it.isDigit() })

fun googleBooksUrl(isbn: String): String =
    "https://www.googleapis.com/books/v1/volumes?q=isbn:$isbn&maxResults=1"

fun openLibraryUrl(isbn: String): String =
    "https://openlibrary.org/api/books?bibkeys=ISBN:$isbn&format=json&jscmd=data"