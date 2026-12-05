package com.bookmate.app.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RedeemCodeTest {

    @Test
    fun `normalize makes upper case and removes spaces and dashes`() {
        assertEquals("BBMTNHGT4GWZ", normalizeRedeemCode("bbmt-nhgt 4gwz"))
    }

    @Test
    fun `a 12 character code from the alphabet is valid`() {
        assertTrue(isValidRedeemCode("BBMTNHGT4GWZ"))
    }

    @Test
    fun `a short code is not valid`() {
        assertFalse(isValidRedeemCode("BBMTNHGT4GW"))
    }

    @Test
    fun `a long code is not valid`() {
        assertFalse(isValidRedeemCode("BBMTNHGT4GWZA"))
    }

    @Test
    fun `characters that look alike are not valid`() {
        assertFalse(isValidRedeemCode("BBMTNHGT4GWO"))
        assertFalse(isValidRedeemCode("BBMTNHGT4GW0"))
        assertFalse(isValidRedeemCode("BBMTNHGT4GW1"))
        assertFalse(isValidRedeemCode("BBMTNHGT4GWI"))
        assertFalse(isValidRedeemCode("BBMTNHGT4GWL"))
    }

    @Test
    fun `an empty code is not valid`() {
        assertFalse(isValidRedeemCode(""))
    }
}
