package com.motaagent.mota

import org.json.JSONObject
import org.json.JSONArray
import org.junit.Assert.assertArrayEquals
import org.junit.Test
import java.io.File

/** Compares with the numbers the original Python code made for the same text. */
class BanglaFrontendTest {
    @Test fun sameTokensAsPython() {
        val cases = JSONArray(javaClass.getResource("/swara_fixtures.json")!!.readText())
        val words = JSONObject(File("src/main/assets/swara/lexicon.json").readText())
        val lexicon = words.keys().asSequence().associateWith { words.getString(it as String) }
        for (i in 0 until cases.length()) {
            val case: JSONObject = cases.getJSONObject(i)
            val espeak = case.getJSONObject("espeak")
            val tokens = BanglaFrontend(lexicon) { text, voice -> espeak.getString("$voice|$text") }
                .tokens(case.getString("text"))!!
            fun longs(name: String) = case.getJSONArray(name).let { a -> LongArray(a.length()) { a.getLong(it) } }
            assertArrayEquals(case.getString("text"), longs("ids"), tokens.ids)
            assertArrayEquals(case.getString("text"), longs("stress"), tokens.stress)
        }
    }
}
