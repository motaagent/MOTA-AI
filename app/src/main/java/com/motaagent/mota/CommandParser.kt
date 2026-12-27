package com.motaagent.mota

import java.text.Normalizer
import java.util.Locale

sealed class Command {
    object Time : Command()
    object Date : Command()
    object Greeting : Command()
    object Identity : Command()
    data class YouTube(val query: String) : Command()
    data class Search(val query: String) : Command()
    data class OpenApp(val name: String) : Command()
    data class Alarm(val hour: Int, val minute: Int) : Command()
    data class Timer(val seconds: Int) : Command()
    data class Reminder(val text: String, val hour: Int?, val minute: Int?) : Command()
    data class Torch(val on: Boolean) : Command()
    data class Volume(val up: Boolean) : Command()
    data class SystemSettings(val page: String) : Command()
    data class Dial(val number: String) : Command()
    data class Chat(val text: String) : Command()
    object Sleep : Command()
    object Wake : Command()
    object ReadMessages : Command()
    data class Reply(val text: String) : Command()
    object LastPhoto : Command()
    data class Remember(val text: String) : Command()
    data class AddTask(val text: String) : Command()
    data class Navigate(val place: String) : Command()
}

/** Turns what the user said (Bengali or English) into a command. Pure Kotlin, unit tested. */
object CommandParser {

    fun normalize(text: String): String {
        val digits = text.map { if (it in '০'..'৯') '0' + (it - '০') else it }.joinToString("")
        return Normalizer.normalize(digits, Normalizer.Form.NFC)
            .lowercase(Locale.ROOT)
            .replace(Regex("[?!।,\"“”]"), " ")
            .replace(Regex("\\.(?!\\d)"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun words(vararg list: String) = list.map { normalize(it) }

    private fun String.hasAny(list: List<String>) = list.any { contains(it) }

    private fun String.without(list: List<String>): String {
        val drop = list.toSet()
        return split(" ").filterNot { it in drop }.joinToString(" ").trim()
    }

    private val wakePhrases = words(
        "hey mota", "hi mota", "hey motta", "oi mota", "ওই মোটা", "ঐ মোটা", "এই মোটা",
        "হেই মোটা", "হে মোটা", "হাই মোটা"
    )

    /** Returns the words after the wake phrase, or null when no wake phrase was said. */
    fun afterWakeWord(text: String): String? {
        val clean = normalize(text)
        for (phrase in wakePhrases) {
            val start = clean.indexOf(phrase)
            if (start >= 0) return clean.substring(start + phrase.length).trim()
        }
        return null
    }

    fun parse(input: String): Command {
        val t = normalize(input)
        val tokens = t.split(" ")

        parseControl(t)?.let { return it }
        parseNotes(t)?.let { return it }
        parseMessages(t)?.let { return it }
        parseTorch(t, tokens)?.let { return it }
        parseVolume(t)?.let { return it }
        parseTimerOrAlarm(t)?.let { return it }
        parseReminder(t)?.let { return it }
        parseDial(t)?.let { return it }
        parseSettingsPage(t)?.let { return it }
        parseYouTube(t)?.let { return it }
        parseSearch(t)?.let { return it }
        parseOpenApp(t)?.let { return it }

        if (t.hasAny(words("কয়টা বাজে", "কটা বাজে", "সময় কত", "কত বাজে", "what time is it", "what's the time", "current time", "koyta baje", "koita baje"))) {
            return Command.Time
        }
        if (t.hasAny(words("কত তারিখ", "তারিখ কত", "আজ কী বার", "আজ কি বার", "what's the date", "what is the date", "today's date", "what day is it"))) {
            return Command.Date
        }
        if (t.hasAny(words("তোমার নাম", "আপনার নাম", "তুমি কে", "আপনি কে", "your name", "who are you", "tumi ke", "apni ke", "tomar nam", "apnar nam"))) {
            return Command.Identity
        }
        if (t in words("আসসালামু আলাইকুম", "আস্সালামু আলাইকুম", "সালাম", "assalamu alaikum")) {
            return Command.Greeting
        }
        return Command.Chat(input.trim())
    }

    private val sleepPhrases = words(
        "অফ হয়ে যাও", "অফ হও", "বন্ধ হয়ে যাও", "চুপ থাকো", "চুপ করো", "ঘুমিয়ে পড়ো", "ঘুমাও",
        "off hoye jao", "off hoye ja", "go to sleep", "stop listening"
    )
    private val wakeUpPhrases = words(
        "অন হয়ে যাও", "অন হও", "চালু হয়ে যাও", "চালু হও", "জেগে ওঠো", "উঠে পড়ো",
        "on hoye jao", "on hoye ja", "wake up"
    )

    private fun parseControl(t: String): Command? {
        // Short sentences only, so that a question containing these words still reaches the AI.
        if (t.split(" ").size > 6) return null
        if (t.hasAny(sleepPhrases)) return Command.Sleep
        if (t.hasAny(wakeUpPhrases)) return Command.Wake
        return null
    }

    private fun afterAny(t: String, prefixes: List<String>): String? =
        prefixes.firstOrNull { t == it || t.startsWith("$it ") }?.let { t.removePrefix(it).trim() }

    private fun parseNotes(t: String): Command? {
        afterAny(t, words("মনে রাখো", "মনে রাখবে", "remember that", "remember"))
            ?.takeIf { it.isNotEmpty() }?.let { return Command.Remember(it) }
        afterAny(t, words("কাজ যোগ করো", "টাস্ক যোগ করো", "add task", "add a task"))
            ?.takeIf { it.isNotEmpty() }?.let { return Command.AddTask(it) }
        if (t.hasAny(words("শেষ ছবি", "শেষ ফটো", "সর্বশেষ ছবি", "last photo", "latest photo"))) return Command.LastPhoto
        val way = words("যাওয়ার রাস্তা দেখাও", "যাওয়ার রাস্তা", "এর রাস্তা দেখাও").firstOrNull { t.endsWith(" $it") }
        if (way != null) return Command.Navigate(t.removeSuffix(way).trim())
        afterAny(t, words("navigate to", "directions to"))?.takeIf { it.isNotEmpty() }?.let { return Command.Navigate(it) }
        return null
    }

    private fun parseMessages(t: String): Command? {
        val read = words("মেসেজ পড়ো", "মেসেজ পড়ে শোনাও", "কি মেসেজ এসেছে", "কী মেসেজ এসেছে", "read message", "read messages", "read my messages")
        if (t in read) return Command.ReadMessages
        if (t in words("রিপ্লাই লিখে দাও", "মেসেজের উত্তর দাও", "মেসেজের রিপ্লাই দাও", "reply to the message")) {
            return Command.Reply("")
        }
        return afterAny(t, words("রিপ্লাই দাও", "রিপ্লাই করো", "উত্তর পাঠাও", "reply"))?.let { Command.Reply(it) }
    }

    /** true = yes, false = no, null = neither. Used to confirm actions by voice. */
    fun yesNo(text: String): Boolean? {
        val tokens = normalize(text).split(" ")
        if (tokens.size > 4) return null
        if (tokens.any { it in words("না", "নাহ", "বাতিল", "থাক", "no", "na", "cancel") }) return false
        if (tokens.any { it in words("হ্যাঁ", "হ্যা", "হা", "জি", "আচ্ছা", "করো", "পাঠাও", "yes", "ok", "okay", "ha", "haa", "sure") }) {
            return true
        }
        return null
    }

    private val offWords = words("বন্ধ", "নিভাও", "নেভাও", "off")

    private fun parseTorch(t: String, tokens: List<String>): Command? {
        if (!t.hasAny(words("টর্চ", "ফ্ল্যাশলাইট", "ফ্লাশলাইট", "torch", "flashlight"))) return null
        val off = tokens.any { it in offWords }
        val on = tokens.any { it in words("জ্বালাও", "চালু", "অন", "on") }
        return if (off || on) Command.Torch(!off) else null
    }

    private fun parseVolume(t: String): Command? {
        if (!t.hasAny(words("ভলিউম", "আওয়াজ", "volume"))) return null
        if (t.hasAny(words("বাড়াও", "বাড়িয়ে", "up", "increase"))) return Command.Volume(true)
        if (t.hasAny(words("কমাও", "কমিয়ে", "down", "decrease"))) return Command.Volume(false)
        return null
    }

    private val numberWords: Map<String, Int> = listOf(
        "এক" to 1, "দুই" to 2, "তিন" to 3, "চার" to 4, "পাঁচ" to 5, "ছয়" to 6,
        "সাত" to 7, "আট" to 8, "নয়" to 9, "দশ" to 10, "এগারো" to 11, "বারো" to 12,
        "পনেরো" to 15, "বিশ" to 20, "ত্রিশ" to 30
    ).associate { normalize(it.first) to it.second }

    private val clockSuffixes = words("টায়", "টার", "টা")

    /** "সাতটায়" -> "7 টায়" so that spoken number words behave like digits. */
    private fun digitsForWords(t: String): String = t.split(" ").joinToString(" ") { token ->
        val suffix = clockSuffixes.firstOrNull { token.endsWith(it) } ?: ""
        val number = numberWords[token.removeSuffix(suffix)]
        if (number == null) token else if (suffix.isEmpty()) "$number" else "$number $suffix"
    }

    private fun parseClock(t: String): Pair<Int, Int>? {
        val text = digitsForWords(t)
        val match = Regex("(\\d{1,2})(?:[:.](\\d{2}))?").find(text) ?: return null
        var hour = match.groupValues[1].toInt()
        var minute = match.groupValues[2].toIntOrNull() ?: 0
        if (text.contains(normalize("সাড়ে"))) minute = 30
        if (text.contains(normalize("সোয়া"))) minute = 15
        if (text.contains(normalize("পৌনে"))) {
            minute = 45
            hour = if (hour == 1) 12 else hour - 1
        }
        val night = text.contains(normalize("রাত"))
        val pm = Regex("(^|\\s|\\d)p ?m($|\\s)").containsMatchIn(text) ||
            text.hasAny(words("দুপুর", "বিকাল", "বিকেল", "সন্ধ্যা", "evening", "afternoon", "tonight"))
        val am = Regex("(^|\\s|\\d)a ?m($|\\s)").containsMatchIn(text) ||
            text.hasAny(words("সকাল", "ভোর", "morning"))
        if (night) {
            if (hour == 12) hour = 0 else if (hour in 5..11) hour += 12
        } else if (pm && hour in 1..11) {
            hour += 12
        } else if (am && hour == 12) {
            hour = 0
        }
        return if (hour in 0..23 && minute in 0..59) hour to minute else null
    }

    private fun parseTimerOrAlarm(t: String): Command? {
        if (t.hasAny(words("টাইমার", "timer"))) {
            val text = digitsForWords(t)
            val amount = Regex("\\d+").find(text)?.value?.toIntOrNull() ?: return null
            val unit = when {
                text.hasAny(words("সেকেন্ড", "second")) -> 1
                text.hasAny(words("ঘণ্টা", "ঘন্টা", "hour")) -> 3600
                else -> 60
            }
            val seconds = amount.toLong() * unit
            return if (seconds in 1..86400) Command.Timer(seconds.toInt()) else null
        }
        if (!t.hasAny(words("অ্যালার্ম", "এলার্ম", "alarm"))) return null
        val clock = parseClock(t) ?: return null
        return Command.Alarm(clock.first, clock.second)
    }

    private fun parseReminder(t: String): Command? {
        if (!t.hasAny(words("রিমাইন্ডার", "মনে করিয়ে", "remind me", "reminder"))) return null
        val clock = parseClock(t)
        return Command.Reminder(t, clock?.first, clock?.second)
    }

    private fun parseDial(t: String): Command? {
        if (!t.hasAny(words("কল করো", "কল দাও", "ফোন করো", "ফোন দাও", "call ", "dial "))) return null
        val number = Regex("\\+?\\d[\\d\\s-]{2,}").find(t)?.value?.filter { it.isDigit() || it == '+' }
        return number?.let { Command.Dial(it) }
    }

    private fun parseSettingsPage(t: String): Command? {
        if (!t.hasAny(words("সেটিং", "setting", "খোলো", "open", "চালু", "বন্ধ"))) return null
        return when {
            t.hasAny(words("ওয়াইফাই", "ওয়াই-ফাই", "wifi", "wi-fi")) -> Command.SystemSettings("wifi")
            t.hasAny(words("ব্লুটুথ", "bluetooth")) -> Command.SystemSettings("bluetooth")
            t.hasAny(words("ফোনের সেটিং", "phone settings")) -> Command.SystemSettings("main")
            else -> null
        }
    }

    private val searchFiller = words(
        "সার্চ", "খুঁজে", "খোঁজ", "খোঁজো", "করো", "কর", "করুন", "দাও", "দেখাও", "চালাও", "বাজাও",
        "search", "for", "on", "in", "play", "please", "open", "খোলো", "খুলো", "খুলে", "ওপেন", "থেকে", "এ", "তে"
    )

    private fun parseYouTube(t: String): Command? {
        val names = words("ইউটিউবে", "ইউটিউব", "youtube")
        if (!t.hasAny(names)) return null
        val wantsSomething = t.hasAny(words("সার্চ", "খুঁজ", "খোঁজ", "চালাও", "বাজাও", "দেখাও", "search", "play"))
        if (!wantsSomething) return null
        val query = t.without(searchFiller + names)
        return if (query.isEmpty()) null else Command.YouTube(query)
    }

    private fun parseSearch(t: String): Command? {
        val asks = t.startsWith("search ") || t.startsWith("google ") ||
            t.hasAny(words("সার্চ কর", "সার্চ দাও", "গুগলে", "ইন্টারনেটে খ"))
        if (!asks) return null
        val query = t.without(searchFiller + words("গুগলে", "গুগল", "google", "ইন্টারনেটে", "internet"))
        return if (query.isEmpty()) null else Command.Search(query)
    }

    private fun parseOpenApp(t: String): Command? {
        for (prefix in listOf("open ", "launch ")) {
            if (t.startsWith(prefix)) return Command.OpenApp(t.removePrefix(prefix).removeSuffix(" app").trim())
        }
        val endings = words("ওপেন করো", "চালু করো", "ওপেন করুন", "খোলো", "খুলো", "খুলুন", "খুলে দাও", "ওপেন")
        val ending = endings.firstOrNull { t.endsWith(" $it") } ?: return null
        val name = t.removeSuffix(ending).trim().removeSuffix(" " + normalize("অ্যাপটা")).removeSuffix(" " + normalize("অ্যাপ")).trim()
        return if (name.isEmpty()) null else Command.OpenApp(name)
    }
}
