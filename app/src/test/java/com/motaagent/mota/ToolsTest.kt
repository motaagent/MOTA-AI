package com.motaagent.mota

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ToolsTest {
    @Test fun toolLine() {
        val call = Mcp.parseCall("TOOL: notes|add|{\"text\":\"a|b\"}")!!
        assertEquals("notes", call.server)
        assertEquals("add", call.tool)
        assertEquals("a|b", call.args.getString("text"))
        assertNull(Mcp.parseCall("TOOL: notes|add|not json"))
        assertNull(Mcp.parseCall("hello"))
    }

    @Test fun onlyHarmlessJobsRunTogether() {
        assertNotNull(CommandParser.harmlessSteps("CMD: টর্চ জ্বালাও\nCMD: ভলিউম বাড়াও"))
        assertNull(CommandParser.harmlessSteps("CMD: টর্চ জ্বালাও"))
        assertNull(CommandParser.harmlessSteps("CMD: টর্চ জ্বালাও\nCMD: রহিমকে মেসেজ দাও আমি আসছি"))
    }

    @Test fun talksLikeAFriend() {
        val mind = OfflineMind { 0 }
        assertNotNull(mind.reply("আমার খুব রাগ হচ্ছে", true, emptyList(), emptyList()))
        assertEquals("আচ্ছা, তারপর?", mind.chat("আজ বাজারে গিয়েছিলাম", true))
        assertTrue(mind.chat("চাঁদ কত দূরে", true).contains("অফলাইনে"))
    }

    @Test fun stopOnlyMeansQuiet() {
        assertTrue(CommandParser.isStop("থামো"))
        assertTrue(CommandParser.isStop("মোটা একটু থামো তো"))
        assertTrue(!CommandParser.isStop("গান থামাও কিভাবে"))
    }

    @Test fun whatGoesToTheInternet() {
        assertEquals(Web.Kind.FACT, Web.query("পদ্মা সেতু সম্পর্কে বলো")!!.kind)
        assertEquals(Web.Kind.NEWS, Web.query("আজকের খবর বলো")!!.kind)
        assertEquals(Web.Kind.WEATHER, Web.query("সিলেটের আবহাওয়া কেমন")!!.kind)
        assertNull(Web.query("আমার মেয়ে কে"))
        assertNull(Web.query("আজ বাজারে গিয়েছিলাম"))
        assertEquals(listOf("A & B"), Web.titles("<title>feed</title><item><title>A &amp; B</title></item>"))
    }
}
