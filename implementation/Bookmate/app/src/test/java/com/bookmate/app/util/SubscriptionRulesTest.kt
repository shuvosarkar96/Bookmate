package com.bookmate.app.util

import com.bookmate.app.domain.model.Subscription
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SubscriptionRulesTest {

    private val day = 24L * 60 * 60 * 1000
    private val now = 1_000_000_000_000L

    private fun sub(endDate: Long, status: String = Subscription.STATUS_ACTIVE) =
        Subscription("u1", now - 30 * day, endDate, status, "member")

    @Test
    fun a_subscription_is_active_while_the_end_date_is_in_the_future() {
        assertTrue(sub(now + day).isActive(now))
    }

    @Test
    fun a_subscription_is_not_active_when_the_end_date_is_exactly_now() {
        assertFalse(sub(now).isActive(now))
    }

    @Test
    fun a_subscription_is_not_active_after_the_end_date() {
        assertFalse(sub(now - 1).isActive(now))
    }

    @Test
    fun an_ended_subscription_is_not_active_even_with_a_future_end_date() {
        assertFalse(sub(now + day, Subscription.STATUS_ENDED).isActive(now))
    }

    @Test
    fun the_next_end_date_without_a_subscription_starts_now() {
        assertEquals(now + 30 * day, nextEndDate(null, 30, now))
    }

    @Test
    fun the_next_end_date_of_an_active_subscription_is_added_to_its_end() {
        assertEquals(now + 5 * day + 30 * day, nextEndDate(sub(now + 5 * day), 30, now))
    }

    @Test
    fun the_next_end_date_of_an_expired_subscription_starts_now() {
        assertEquals(now + 30 * day, nextEndDate(sub(now - day), 30, now))
    }

    @Test
    fun the_next_end_date_of_an_ended_subscription_starts_now() {
        assertEquals(now + 30 * day, nextEndDate(sub(now + 5 * day, Subscription.STATUS_ENDED), 30, now))
    }
}