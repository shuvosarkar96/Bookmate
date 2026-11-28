package com.bookmate.app.util

import com.bookmate.app.domain.model.BookInfo
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

private fun JsonElement?.obj(): JsonObject? = this as? JsonObject
private fun JsonElement?.arr(): JsonArray? = this as? JsonArray
private fun JsonElement?.text(): String? = (this as? JsonPrimitive)?.takeIf { it.isString }?.content

private fun parseObject(json: String): JsonObject? =
    try {
        Json.parseToJsonElement(json) as? JsonObject
    } catch (e: IllegalArgumentException) {
        null
    }

/** Android blocks plain http, so a cover link is changed to https. */
private fun httpsLink(url: String): String =
    if (url.startsWith("http://")) "https://" + url.removePrefix("http://") else url

/** Reads the answer of https://www.googleapis.com/books/v1/volumes?q=isbn:... Returns null when no book is found. */
fun parseGoogleBooks(json: String, isbn: String): BookInfo? {
    val root = parseObject(json) ?: return null
    val info = root["items"].arr()?.firstOrNull().obj()?.get("volumeInfo").obj() ?: return null
    val title = info["title"].text()?.trim().orEmpty()
    if (title.isEmpty()) return null
    return BookInfo(
        isbn = isbn,
        title = title,
        author = info["authors"].arr()?.mapNotNull { it.text() }?.joinToString(", ").orEmpty(),
        description = info["description"].text()?.trim().orEmpty(),
        coverUrl = info["imageLinks"].obj()?.get("thumbnail").text()?.let(::httpsLink),
        category = info["categories"].arr()?.firstOrNull().text()
    )
}

/** Reads the answer of https://openlibrary.org/api/books?bibkeys=ISBN:...&format=json&jscmd=data. Returns null when no book is found. */
fun parseOpenLibrary(json: String, isbn: String): BookInfo? {
    val root = parseObject(json) ?: return null
    val entry = root.values.firstOrNull().obj() ?: return null
    val title = entry["title"].text()?.trim().orEmpty()
    if (title.isEmpty()) return null
    val cover = entry["cover"].obj()
    return BookInfo(
        isbn = isbn,
        title = title,
        author = entry["authors"].arr()?.mapNotNull { it.obj()?.get("name").text() }?.joinToString(", ").orEmpty(),
        description = "",
        coverUrl = (cover?.get("medium").text() ?: cover?.get("large").text())?.let(::httpsLink),
        category = entry["subjects"].arr()?.firstOrNull().obj()?.get("name").text()
    )
}