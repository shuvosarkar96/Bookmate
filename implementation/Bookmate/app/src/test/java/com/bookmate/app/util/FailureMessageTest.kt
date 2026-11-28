package com.bookmate.app.util

import com.bookmate.app.R
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test

class FailureMessageTest {

    private val original = NetworkStatus.isOnline

    @After
    fun restore() {
        NetworkStatus.isOnline = original
    }

    @Test
    fun offline_gives_the_no_internet_message() {
        NetworkStatus.isOnline = { false }
        assertEquals(R.string.error_network, failureMessageRes())
    }

    @Test
    fun online_gives_the_generic_message() {
        NetworkStatus.isOnline = { true }
        assertEquals(R.string.error_unknown, failureMessageRes())
    }
}