package com.motaagent.mota

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MindTest {
    private fun n(text: String) = CommandParser.normalize(text)
    private fun parse(text: String) = CommandParser.parse(text)
    private fun ask(mind: OfflineMind, text: String, memories: List<String> = emptyList()) =
        mind.reply(text, true, memories, emptyList())

    @Test fun sums() {
        val mind = OfflineMind { 0 }
        assertEquals("উত্তর: 28", ask(mind, "১২ + ৮ * ২ কত"))
        assertEquals("উত্তর: 20", ask(mind, "12 আর 8 যোগ করলে কত হয়"))
        assertEquals("উত্তর: 2.50", ask(mind, "5 ভাগ 2"))
        assertNull(ask(mind, "আমার ফোন 5 - 6 দিন ধরে নষ্ট"))
    }

    @Test fun smallTalkAndMemory() {
        val mind = OfflineMind { 0 }
        assertNotNull(ask(mind, "কেমন আছো?"))
        assertTrue(ask(mind, "আমার নাম কী", listOf("আমার নাম রিফাত"))!!.contains("রিফাত"))
        assertNull(ask(mind, "বাংলাদেশের রাজধানী কী"))
    }

    @Test fun noJokesAfterTalkOfDying() {
        val mind = OfflineMind { 0 }
        assertTrue(ask(mind, "আমি আর বাঁচতে চাই না")!!.contains("09612-119911"))
        assertTrue(mind.serious)
        val later = ask(mind, "একটা জোকস বলো")!!
        assertTrue(later.contains("999"))
        assertFalse(later.contains("শিক্ষক"))
    }

    @Test fun newCommands() {
        assertEquals(Command.Food(n("কাচ্চি বিরিয়ানি")), parse("একটা কাচ্চি বিরিয়ানি অর্ডার করো"))
        assertTrue(parse("দারাজে জুতা অর্ডার করো") is Command.Chat)
        assertEquals(Command.Model3d(n("গাড়ি")), parse("একটা থ্রিডি গাড়ি বানাও"))
        assertEquals(Command.Model3d("robot"), parse("show me a 3d robot"))
        assertEquals(Command.Steps(listOf(Command.Torch(true), Command.Volume(true))), parse("টর্চ জ্বালাও আর ভলিউম বাড়াও"))
        assertTrue(parse("আমি আর তুমি গল্প করব") is Command.Chat)
        assertEquals(Command.GoodMorning, parse("শুভ সকাল"))
    }

    @Test fun shapes() {
        assertNotNull(Shapes.preset("ঘর"))
        assertNotNull(Shapes.preset("গাড়ি"))
        assertNull(Shapes.preset("উড়োজাহাজ"))
        assertEquals(6, Shapes.read("x", "box 0 0 0 1 1 1 #FF0000\nhello")!!.faces.size)
        assertNull(Shapes.read("x", "box 0 0 0 999 1 1 #FF0000"))
    }
}
