package com.bookmate.app.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AiAccessRulesTest {

    @Test
    fun activeSubscriptionCanUseAi() {
        assertTrue(canUseAi(hasActiveSubscription = true))
    }

    @Test
    fun noActiveSubscriptionCannotUseAi() {
        assertFalse(canUseAi(hasActiveSubscription = false))
    }
}
