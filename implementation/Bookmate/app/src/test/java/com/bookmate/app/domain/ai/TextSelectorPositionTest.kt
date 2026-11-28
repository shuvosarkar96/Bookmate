package com.bookmate.app.domain.ai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TextSelectorPositionTest {

    private fun paragraphs(count: Int) = List(count) { "PARA-$it-END" }

    @Test
    fun forPosition_combines_earlier_summaries_with_the_current_chapter_so_far() {
        val summaries = mapOf(1 to "S1", 2 to "S2", 3 to "S3")
        val selected = TextSelector.forPosition(summaries, currentChapter = 2, paragraphs = paragraphs(4), paragraphIndex = 1)
        assertEquals(listOf(ChapterSummary(1, "S1")), selected.earlierSummaries)
        assertEquals(listOf("PARA-0-END", "PARA-1-END"), selected.readSoFar)
    }

    @Test
    fun a_negative_position_is_clamped_to_the_first_paragraph() {
        assertEquals(listOf("PARA-0-END"), TextSelector.readSoFar(paragraphs(3), -3))
    }

    @Test
    fun lastParagraphs_respects_the_count() {
        assertEquals(listOf("PARA-8-END", "PARA-9-END"), TextSelector.lastParagraphs(paragraphs(10), 9, 2))
    }

    @Test
    fun nothing_after_the_position_is_ever_selected_at_any_position() {
        val chapter = paragraphs(8)
        for (index in -1..chapter.size + 1) {
            val allowed = chapter.take(index.coerceIn(0, chapter.lastIndex) + 1)
            assertEquals(allowed, TextSelector.readSoFar(chapter, index))
            assertEquals(allowed, TextSelector.forPosition(emptyMap(), 1, chapter, index).readSoFar)
            val last = TextSelector.lastParagraphs(chapter, index)
            assertTrue(last.size <= TextSelector.EXPLAIN_PARAGRAPH_COUNT)
            assertTrue(allowed.containsAll(last))
        }
    }
}