package com.bookmate.app.util

/** Characters used in redeem codes: no I, L, O, 0, 1. The seed tool uses the same alphabet. */
const val REDEEM_CODE_ALPHABET = "ABCDEFGHJKMNPQRSTUVWXYZ23456789"
const val REDEEM_CODE_LENGTH = 12

/** Upper case, without spaces and dashes: "bbmt-nhgt 4gwz" becomes "BBMTNHGT4GWZ". */
fun normalizeRedeemCode(input: String): String =
    input.uppercase().filter { it.isLetterOrDigit() }

/** True for a normalized code that has the right length and only allowed characters. */
fun isValidRedeemCode(code: String): Boolean =
    code.length == REDEEM_CODE_LENGTH && code.all { it in REDEEM_CODE_ALPHABET }
