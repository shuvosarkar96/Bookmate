package com.bookmate.app.ui.ai

import com.bookmate.app.R
import com.bookmate.app.domain.ai.AiError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Test

class AiCapMessagesTest {

    @Test
    fun the_daily_cap_has_its_own_message() {
        assertEquals(R.string.ai_error_daily_cap, AiError.DAILY_CAP.messageRes())
    }

    @Test
    fun the_daily_cap_and_the_provider_limit_show_different_messages() {
        assertNotEquals(AiError.LIMIT.messageRes(), AiError.DAILY_CAP.messageRes())
    }

    @Test
    fun the_daily_cap_cannot_be_retried() {
        assertFalse(AiError.DAILY_CAP.retryable)
    }
}