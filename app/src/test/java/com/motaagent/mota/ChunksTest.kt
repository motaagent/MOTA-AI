package com.motaagent.mota

import org.junit.Assert.assertEquals
import org.junit.Test

class ChunksTest {
    @Test fun pieces() {
        assertEquals(listOf("জি, বলুন।"), Chunks.split("জি, বলুন।"))
        assertEquals(
            listOf("বস, আজকের দিনটা,", "বেশ ভালো যাচ্ছে।", "আপনি কেমন আছেন?"),
            Chunks.split("বস, আজকের দিনটা, বেশ ভালো যাচ্ছে। আপনি কেমন আছেন?")
        )
        assertEquals(listOf("দাম 2.50 টাকা।"), Chunks.split("দাম 2.50 টাকা।"))
        assertEquals(emptyList<String>(), Chunks.split(" ... "))
    }
}
