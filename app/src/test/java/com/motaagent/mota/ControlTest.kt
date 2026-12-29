package com.motaagent.mota

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ControlTest {
    private fun n(text: String) = CommandParser.normalize(text)
    private fun parse(text: String) = CommandParser.parse(text)

    @Test fun people() {
        assertEquals(Command.MessageTo(n("রহিম"), n("আমি আসছি"), true), parse("রহিমকে হোয়াটসঅ্যাপে মেসেজ দাও আমি আসছি"))
        assertEquals(Command.MessageTo(n("রহিম"), n("আমি আসছি"), true), parse("হোয়াটসঅ্যাপে ঢুকে রহিমকে লিখো যে আমি আসছি"))
        assertEquals(Command.MessageTo(n("মা"), n("আমি পরে ফোন দিব"), false), parse("মাকে আমি পরে ফোন দিব এসএমএস করে দাও"))
        assertEquals(Command.CallName(n("রহিম")), parse("রহিমকে ফোন দাও"))
        assertTrue(parse("আমাকে একটা গল্প বলো") is Command.Chat)
    }

    @Test fun screen() {
        assertEquals(Command.Screen(ScreenAction.DOWN), parse("নিচে স্ক্রল করো"))
        assertEquals(Command.Screen(ScreenAction.LOOK), parse("স্ক্রিন দেখো"))
        assertEquals(Command.Screen(ScreenAction.TAP, n("সাবস্ক্রাইব")), parse("সাবস্ক্রাইব বাটনে চাপ দাও"))
        assertEquals(Command.OpenApp(n("ফেসবুক")), parse("ফেসবুকে ঢুকো"))
        assertEquals(Command.OpenApp(n("ইউটিউব")), parse("ইউটিউব খুলো"))
        assertEquals(Command.Search(n("মিউজিক")), parse("মিউজিক সার্চ দাও"))
    }

    @Test fun safety() {
        assertTrue(Safety.moneyApp("com.bKash.customerapp"))
        assertFalse(Safety.moneyApp("com.facebook.katana"))
        assertTrue(Safety.risky("Send"))
        assertTrue(Safety.risky("এখনই পেমেন্ট করুন"))
        assertFalse(Safety.risky("Subscriptions"))
        assertTrue(Safety.secret("আমার পাসওয়ার্ড 1234"))
        assertFalse(Safety.secret("পিন্টু আমার বন্ধু"))
    }

    @Test fun contacts() {
        val all = listOf(Contact("Rahim", "01711111111"), Contact("রহিম ভাই", "01822222222"), Contact("Karim", "01933333333"))
        assertEquals("01822222222", Contacts.match(all, "রহিম").single().number)
        assertEquals("01933333333", Contacts.match(all, "করিম").single().number)
        assertEquals("8801933333333", Contacts.international("01933333333"))
    }

    @Test fun longMemory() {
        val day = 86_400_000L
        val now = 1000 * day
        val talk = listOf(
            Message(true, "আমার বোনের বিয়ে ফাল্গুনে", time = now - 370 * day),
            Message(true, "আজ অনেক গরম", time = now - 2 * day),
            Message(false, "বিয়ে নিয়ে অভিনন্দন", time = now - 370 * day)
        )
        assertEquals(talk[0].text, ArchiveSearch.find(talk, "বিয়ে নিয়ে কী বলেছিলাম", now).single().text)
        assertEquals(talk[0].text, ArchiveSearch.find(talk, "এক বছর আগে কী বলেছিলাম", now).single().text)
        assertTrue(ArchiveSearch.find(talk, "ক্রিকেট নিয়ে কী বলেছিলাম", now).isEmpty())
    }
}
