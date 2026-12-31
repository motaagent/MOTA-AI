package com.motaagent.mota

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PiperTextTest {
    private val map = mapOf(
        "_" to listOf(0L), "^" to listOf(1L), "$" to listOf(2L), " " to listOf(3L),
        "." to listOf(4L), "," to listOf(5L), "a" to listOf(6L), "b" to listOf(7L)
    )

    @Test fun keepsPunctuationAndTimes() {
        assertEquals("ab, ba.", PiperText.phonemes("ক, খ।") { if (it.trim() == "ক") "a_b" else "(en)b_a(bn)" })
        assertEquals("ab", PiperText.phonemes("5:30") { "ab" })
    }

    @Test fun padsEverySymbol() {
        assertArrayEquals(longArrayOf(1, 0, 6, 0, 4, 0, 2), PiperText.ids("az.", map))
        assertNull(PiperText.ids(".", map))
    }
}
