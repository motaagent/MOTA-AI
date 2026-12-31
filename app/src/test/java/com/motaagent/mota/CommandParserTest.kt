package com.motaagent.mota

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CommandParserTest {
    private fun parse(text: String) = CommandParser.parse(text)

    @Test fun timeAndDate() {
        assertEquals(Command.Time, parse("এখন কয়টা বাজে?"))
        assertEquals(Command.Time, parse("What time is it?"))
        assertEquals(Command.Date, parse("আজ কত তারিখ"))
    }

    @Test fun banglish() {
        assertEquals(Command.Identity, parse("tumi ke"))
        assertEquals(Command.Time, parse("ekhon koyta baje"))
    }

    @Test fun assistantControls() {
        assertEquals(Command.Sleep, parse("তুমি অফ হয়ে যাও"))
        assertEquals(Command.Wake, parse("অন হয়ে যাও"))
        assertEquals(Command.LastPhoto, parse("আমার শেষ ছবি দেখো"))
        assertEquals(Command.AddTask("buy rice"), parse("add task buy rice"))
        assertEquals(Command.Remember("my name is rana"), parse("remember that my name is Rana"))
        assertEquals(Command.Navigate(CommandParser.normalize("কক্সবাজার")), parse("কক্সবাজার যাওয়ার রাস্তা দেখাও"))
        assertEquals(true, CommandParser.yesNo("হ্যাঁ"))
        assertEquals(false, CommandParser.yesNo("না থাক"))
        assertNull(CommandParser.yesNo("কয়টা বাজে"))
    }

    @Test fun openingPhrases() {
        val app = Command.OpenApp(CommandParser.normalize("ফেসবুক"))
        listOf("ফেসবুক ওপেন করে দাও", "ফেসবুকটা", "আমার ফেসবুক একটু খুলে দাও তো", "ফেসবুক চালু কর")
            .filter { it.contains(" ") }
            .forEach { assertEquals(it, app, parse(it)) }
        assertEquals(Command.OpenApp("whatsapp"), parse("whatsapp kholo"))
        assertEquals(Command.OpenApp("facebook"), parse("facebook open koro"))
        assertTrue(parse("তুমি কখন ঘুমাও") is Command.Chat)
    }

    @Test fun chatGptAndClose() {
        val n = CommandParser::normalize
        assertEquals(Command.AskChatGpt(n("বাংলাদেশের ইতিহাস")), parse("চ্যাটজিপিটিতে বাংলাদেশের ইতিহাস সার্চ দাও"))
        assertEquals(Command.ChatGptImage(n("নদীর পাড়ে সূর্যাস্তের")), parse("চ্যাট জিপিটি তে নদীর পাড়ে সূর্যাস্তের একটা ছবি জেনারেট করো"))
        assertEquals(Command.OpenApp(n("চ্যাটজিপিটি")), parse("চ্যাটজিপিটি ওপেন করো"))
        assertEquals(Command.CloseApp, parse("ফেসবুক বন্ধ করো"))
        assertEquals(Command.Torch(false), parse("টর্চ বন্ধ করো"))
    }

    @Test fun alarmExtras() {
        assertEquals(Command.Alarm(14, 0), parse("আজকে দুপুর দুটার দিকে অ্যালার্ম দিবা"))
        assertEquals(Command.CancelAlarm, parse("অ্যালার্ম বন্ধ করো"))
        assertEquals(Command.ShowMota, parse("ওপেন হও"))
        assertEquals(Command.LastPhoto, parse("স্ক্রিনশট দেখো"))
    }

    @Test fun songsAndMessages() {
        val n = CommandParser::normalize
        assertEquals(Command.YouTube(n("হাবিবের গান")), parse("ইউটিউব ওপেন করে হাবিবের গান সার্চ দাও"))
        assertEquals(Command.YouTube(n("আইয়ুব বাচ্চুর গান"), true), parse("আইয়ুব বাচ্চুর গান চালাও"))
        assertEquals(Command.SendMessage(n("আমি আসছি"), true), parse("হোয়াটসঅ্যাপে লিখো আমি আসছি"))
        assertTrue(parse("বাগান নিয়ে কিছু বলো") is Command.Chat)
    }

    @Test fun cuttingIn() {
        val spoken = "আজ ঢাকার আবহাওয়া বেশ ভালো, রোদ থাকবে।"
        assertNull(CommandParser.userWords("ঢাকার আবহাওয়া বেশ ভালো", spoken))
        assertEquals(CommandParser.normalize("ইউটিউব খোলো"), CommandParser.userWords("বেশ ভালো ইউটিউব খোলো", spoken))
        assertEquals(CommandParser.normalize("থামো"), CommandParser.userWords("থামো", spoken))
    }

    @Test fun voiceKeys() {
        // "sk_" alone does not show the company, so the user chooses it.
        assertNull(VoiceApi.detect("sk_example"))
        assertEquals("Cartesia", VoiceApi.detect("sk_car_example"))
        assertEquals("Gemini", VoiceApi.detect("AIzaExample"))
        assertNull(VoiceApi.detect("gsk_example"))
    }

    @Test fun appNamesBySound() {
        listOf("ক্লড" to "Claude", "ক্লট" to "Claude", "হোয়াটসঅ্যাপ" to "WhatsApp", "ফেসবুক" to "Facebook",
            "মেসেঞ্জার" to "Messenger", "ক্রোম" to "Chrome", "জেমিনি" to "Gemini").forEach {
            assertEquals(it.first, CommandParser.soundKey(it.second), CommandParser.soundKey(it.first))
        }
        assertEquals(Command.OpenApp(CommandParser.normalize("ক্লড")), parse("ক্লড খুলে দিবা"))
    }

    @Test fun spokenReminders() {
        val five = parse("পাঁচটার দিকে আমাকে বলবা") as Command.Reminder
        assertEquals(5, five.hour)
        assertTrue(parse("১০ মিনিট পরে আমাকে বলবা") is Command.Reminder)
        assertEquals(600, CommandParser.delaySeconds("১০ মিনিট পরে আমাকে বলবা"))
        assertTrue(parse("তুমি আমাকে কী বলবা") is Command.Chat)
        assertEquals(Command.YouTube(CommandParser.normalize("মিউজিক"), true), parse("ইউটিউবে মিউজিক অন করো"))
        assertEquals(Command.OpenApp("ইউটিউব"), parse("ইউটিউব অন করো"))
    }

    @Test fun apiKeys() {
        assertEquals("Groq", Ai.detect("gsk_example")?.company)
        assertEquals("Gemini", Ai.detect("AIzaExample")?.company)
        assertEquals("OpenRouter", Ai.detect("sk-or-example")?.company)
        // An unknown key must not be sent to a guessed company.
        assertNull(Ai.detect("sk-example"))
    }

    @Test fun alarms() {
        assertEquals(Command.Alarm(7, 0), parse("সকাল ৭টায় অ্যালার্ম দাও"))
        assertEquals(Command.Alarm(19, 30), parse("সন্ধ্যা সাড়ে সাতটায় অ্যালার্ম দাও"))
        assertEquals(Command.Alarm(18, 15), parse("set an alarm for 6:15 p.m."))
        assertEquals(Command.Alarm(0, 0), parse("রাত ১২টায় অ্যালার্ম"))
        assertEquals(Command.Timer(300), parse("৫ মিনিটের টাইমার দাও"))
    }

    @Test fun appsAndSearch() {
        assertEquals(Command.OpenApp("হোয়াটসঅ্যাপ".let(CommandParser::normalize)), parse("হোয়াটসঅ্যাপ খোলো"))
        assertEquals(Command.OpenApp("youtube"), parse("open YouTube"))
        assertEquals(Command.YouTube(CommandParser.normalize("বাংলা গান"), true), parse("ইউটিউবে বাংলা গান চালাও"))
        assertEquals(Command.Search("weather dhaka"), parse("search for weather Dhaka"))
    }

    @Test fun systemActions() {
        assertEquals(Command.Torch(true), parse("টর্চ জ্বালাও"))
        assertEquals(Command.Torch(false), parse("torch off"))
        assertEquals(Command.Volume(true), parse("ভলিউম বাড়াও"))
        assertEquals(Command.SystemSettings("wifi"), parse("ওয়াইফাই সেটিংস খোলো"))
        assertEquals(Command.Dial("01712345678"), parse("01712345678 নম্বরে কল করো"))
    }

    @Test fun ordinaryQuestionsGoToChat() {
        assertTrue(parse("বাংলাদেশের রাজধানী কী?") is Command.Chat)
        assertTrue(parse("how do magnets work") is Command.Chat)
    }

    @Test fun wakeWords() {
        assertEquals("", CommandParser.afterWakeWord("Hey MOTA"))
        assertEquals(CommandParser.normalize("কয়টা বাজে"), CommandParser.afterWakeWord("ওই মোটা কয়টা বাজে"))
        assertNull(CommandParser.afterWakeWord("আজ আবহাওয়া ভালো"))
    }
}
