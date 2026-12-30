package com.motaagent.mota

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UnderstandTest {
    private fun n(text: String) = CommandParser.normalize(text)
    private fun parse(text: String) = CommandParser.parse(text)

    @Test fun theNamedAppWins() {
        assertEquals(Command.AppSearch("instagram", n("সাদিক")), parse("ইনস্টাগ্রামে সাদিক সার্চ দাও"))
        assertEquals(Command.AppSearch("facebook", n("করিম")), parse("ফেসবুকে গিয়ে করিম সার্চ করো"))
        assertEquals(Command.AppSearch("playstore", n("লুডু")), parse("প্লে স্টোরে লুডু সার্চ দাও"))
        assertTrue(parse("ইউটিউবে বাংলা গান সার্চ দাও") is Command.YouTube)
        assertTrue(parse("ইউটিউব খোলো") is Command.OpenApp)
    }

    @Test fun messages() {
        assertEquals(Command.AppMessage("instagram", n("সাদিক"), ""), parse("ইনস্টাগ্রামে সাদিককে মেসেজ করে দাও"))
        assertEquals(Command.AppMessage("messenger", n("সাদিক"), n("কাল আসব")), parse("মেসেঞ্জারে সাদিককে মেসেজ দাও কাল আসব"))
        assertEquals(Command.MessageTo(n("সাদিক"), "", false), parse("সাদিককে মেসেজ দাও"))
        assertEquals(Command.MessageTo(n("সাদিক"), "", true), parse("হোয়াটসঅ্যাপে সাদিককে মেসেজ দাও"))
    }

    @Test fun notes() {
        assertEquals(Command.AddNote(n("কাল বই আনব")), parse("নোট করে রাখো কাল বই আনব"))
        assertEquals(Command.AddNote(n("অ্যালার্ম বন্ধ করতে হবে")), parse("নোট করো অ্যালার্ম বন্ধ করতে হবে"))
        assertEquals(Command.StartNote, parse("নোট করো"))
        assertEquals(Command.ReadNotes, parse("আগের নোটগুলো পড়ো"))
    }

    @Test fun facts() {
        assertNotNull(Understand.fact("আমার নাম রিফাত"))
        assertNotNull(Understand.fact("আমি ক্রিকেট খেলতে পছন্দ করি"))
        assertNull(Understand.fact("আমার নাম কী"))
        assertNull(Understand.fact("আজ অনেক গরম পড়েছে"))
        assertNull(Understand.fact("আমার পছন্দের পাসওয়ার্ড 1234"))
    }

    @Test fun backupsJoin() {
        val one = Backup(listOf("a"), listOf("n1"), emptyList(), listOf(Message(true, "hi", time = 2)))
        val two = Backup(listOf("a", "b"), emptyList(), listOf("t"), listOf(Message(true, "hi", time = 2), Message(true, "yo", time = 1)))
        val both = Backup.read(one.merge(two).toJson())
        assertEquals(listOf("a", "b"), both.memories)
        assertEquals(listOf("yo", "hi"), both.talk.map { it.text })
    }

    @Test fun onlyABareNoCancels() {
        assertTrue(CommandParser.isCancel("না"))
        assertTrue(!CommandParser.isCancel("আমি আসব না"))
    }
}
