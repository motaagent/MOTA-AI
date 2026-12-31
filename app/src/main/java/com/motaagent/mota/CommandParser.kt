package com.motaagent.mota

import java.text.Normalizer
import java.util.Locale

sealed class Command {
    object Time : Command()
    object Date : Command()
    object Greeting : Command()
    object Identity : Command()
    data class YouTube(val query: String, val play: Boolean = false) : Command()
    data class SendMessage(val text: String, val whatsApp: Boolean) : Command()
    data class Search(val query: String, val web: Boolean = false) : Command()
    data class MessageTo(val name: String, val text: String, val whatsApp: Boolean) : Command()
    data class CallName(val name: String) : Command()
    data class Recall(val query: String) : Command()
    data class AppSearch(val app: String, val query: String) : Command()
    data class AppMessage(val app: String, val name: String, val text: String) : Command()
    data class AddNote(val text: String) : Command()
    object StartNote : Command()
    object ReadNotes : Command()
    object DeleteNote : Command()
    data class Screen(val action: ScreenAction, val text: String = "") : Command()
    data class OpenApp(val name: String) : Command()
    data class Alarm(val hour: Int, val minute: Int) : Command()
    data class Timer(val seconds: Int) : Command()
    data class Reminder(val text: String, val hour: Int?, val minute: Int?) : Command()
    data class Torch(val on: Boolean) : Command()
    data class Volume(val up: Boolean) : Command()
    data class SystemSettings(val page: String) : Command()
    data class Dial(val number: String) : Command()
    data class Chat(val text: String) : Command()
    object CloseApp : Command()
    object CancelAlarm : Command()
    object ShowMota : Command()
    data class AskChatGpt(val query: String) : Command()
    data class ChatGptImage(val subject: String) : Command()
    object Sleep : Command()
    object Wake : Command()
    object LastPhoto : Command()
    object Camera : Command()
    data class Remember(val text: String) : Command()
    data class AddTask(val text: String) : Command()
    data class Navigate(val place: String) : Command()
    data class Food(val item: String) : Command()
    data class Model3d(val subject: String) : Command()
    data class Steps(val list: List<Command>) : Command()
    object GoodMorning : Command()
    object GoodNight : Command()
}

enum class ScreenAction { READ, LOOK, DOWN, UP, BACK, RECENTS, NOTIFICATIONS, TAP, TYPE, FIRST_VIDEO }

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

    /** A second name the user chose for calling the assistant. */
    var nickname = ""

    /** Returns the words after the wake phrase, or null when no wake phrase was said. */
    fun afterWakeWord(text: String): String? {
        val clean = normalize(text)
        val name = normalize(nickname)
        val own = if (name.isEmpty()) emptyList()
        else words("hey", "oi", "ওই", "ঐ", "এই", "হেই", "হে", "হাই").map { "$it $name" } + name
        for (phrase in wakePhrases + own) {
            val start = clean.indexOf(phrase)
            if (start >= 0) return clean.substring(start + phrase.length).trim()
        }
        return null
    }

    fun parse(input: String): Command {
        val t = normalize(input)
        val tokens = t.split(" ")

        parseNote(t)?.let { return it }
        parseControl(t)?.let { return it }
        parseSteps(t)?.let { return it }
        if (t in words("শুভ সকাল", "গুড মর্নিং", "good morning", "shuvo sokal")) return Command.GoodMorning
        if (t in words("শুভ রাত্রি", "শুভ রাত", "গুড নাইট", "good night", "shuvo ratri")) return Command.GoodNight
        if (t.hasAny(words("অ্যালার্ম", "এলার্ম", "alarm")) &&
            t.hasAny(words("বাতিল", "বন্ধ", "cancel", "stop", "off"))
        ) {
            return Command.CancelAlarm
        }
        if (t in words("ওপেন হও", "ওপেন হয়ে যাও", "সামনে আসো", "open hou", "open hoye jao", "open yourself", "show yourself")) {
            return Command.ShowMota
        }
        parseChatGpt(t)?.let { return it }
        parseAppAsk(t)?.let { return it }
        parse3d(t)?.let { return it }
        parseFood(t)?.let { return it }
        if (t.hasAny(words("ক্যামেরা দিয়ে দেখ", "ক্যামেরায় দেখ", "সামনে কি আছে দেখ", "সামনে কী আছে দেখ", "look through camera", "camera diye dekho"))) {
            return Command.Camera
        }
        parseScreen(t)?.let { return it }
        parsePerson(t)?.let { return it }
        parseRecall(t)?.let { return it }
        parseNotes(t)?.let { return it }
        parseMessage(t)?.let { return it }
        parseTorch(t, tokens)?.let { return it }
        parseVolume(t)?.let { return it }
        parseTimerOrAlarm(t)?.let { return it }
        parseReminder(t)?.let { return it }
        parseDial(t)?.let { return it }
        parseSettingsPage(t)?.let { return it }
        parseYouTube(t)?.let { return it }
        parseSearch(t)?.let { return it }
        parseCloseApp(t)?.let { return it }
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
        if (t.split(" ").size > 5) return null
        val asking = t.hasAny(words("কখন", "কেন", "কীভাবে", "কিভাবে", "when", "why", "how"))
        if (!asking && t.hasAny(sleepPhrases)) return Command.Sleep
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
        if (t.hasAny(words("শেষ ছবি", "শেষ ফটো", "স্ক্রিনশট দেখো", "screenshot dekho", "সর্বশেষ ছবি", "last photo", "latest photo"))) return Command.LastPhoto
        val way = words("যাওয়ার রাস্তা দেখাও", "যাওয়ার রাস্তা", "এর রাস্তা দেখাও").firstOrNull { t.endsWith(" $it") }
        if (way != null) return Command.Navigate(t.removeSuffix(way).trim())
        afterAny(t, words("navigate to", "directions to"))?.takeIf { it.isNotEmpty() }?.let { return Command.Navigate(it) }
        return null
    }

    private val stopWords = words("থামো", "থাম", "থামুন", "থামেন", "থেমে", "থামাও", "চুপ", "শোনো", "শুনো", "দাঁড়াও", "wait", "মোটা", "stop", "mota", "रुको", "رکو")

    /**
     * The microphone also hears MOTA's own voice. Returns what the user said over it,
     * or null when the words are only MOTA's.
     */
    /** Whether the microphone caught any word that MOTA is not saying itself. */
    fun otherVoice(heard: String, spoken: String): Boolean {
        val own = normalize(spoken).split(" ")
        return normalize(heard).split(" ").any { word ->
            word.length > 1 && own.none { it == word || (word.length > 3 && it.startsWith(word.take(3))) }
        }
    }

    fun userWords(heard: String, spoken: String, answering: Boolean = false): String? {
        val tokens = normalize(heard).split(" ").filter { it.isNotEmpty() }
        val own = normalize(spoken).split(" ")
        fun isOwn(word: String) = own.any { it == word || (word.length > 3 && it.startsWith(word.take(3))) }
        val foreign = tokens.filterNot { isOwn(it) }
        if (foreign.isEmpty()) return null
        val urgent = foreign.any { it in stopWords } || (answering && yesNo(foreign.joinToString(" ")) != null)
        val rest = tokens.drop(tokens.indexOf(foreign.first()))
        if (!urgent && (foreign.size < 2 || foreign.size * 2 < rest.size)) return null
        return rest.joinToString(" ")
    }

    private val sounds = mapOf(
        'ক' to "k", 'খ' to "k", 'গ' to "j", 'ঘ' to "j", 'ঙ' to "n", 'চ' to "c", 'ছ' to "c", 'জ' to "j", 'ঝ' to "j",
        'ঞ' to "n", 'ট' to "t", 'ঠ' to "t", 'ড' to "t", 'ঢ' to "t", 'ণ' to "n", 'ত' to "t", 'থ' to "t", 'দ' to "t",
        'ধ' to "t", 'ন' to "n", 'প' to "p", 'ফ' to "f", 'ব' to "b", 'ভ' to "b", 'ম' to "m", 'য' to "j", 'র' to "r",
        'ল' to "l", 'শ' to "s", 'ষ' to "s", 'স' to "s", 'ং' to "n", 'ৎ' to "t"
    )

    /**
     * How a name sounds, consonants only, so that a name heard in Bengali letters
     * matches an app written in English ("ক্লড" and "Claude").
     */
    fun soundKey(name: String): String {
        // য-ফলা and য় are vowel sounds, ড় and ঢ় are r sounds.
        var t = normalize(name).replace(" ", "")
            .replace("\u09cd\u09af", "").replace("\u09af\u09bc", "")
            .replace("\u09a1\u09bc", "র").replace("\u09a2\u09bc", "র")
        listOf("ph" to "f", "sh" to "s", "chr" to "kr", "ch" to "C", "th" to "t", "ck" to "k", "x" to "ks")
            .forEach { t = t.replace(it.first, it.second) }
        t = t.replace(Regex("c(?=[eiy])"), "s").replace("c", "k").replace("C", "c").replace("q", "k")
            .replace("g", "j").replace("z", "j").replace("d", "t").replace("v", "b")
        val key = t.map { sounds[it] ?: if (it in 'a'..'z' && it !in "aeiouhwy") it.toString() else "" }.joinToString("")
        return key.replace(Regex("(.)\\1+"), "$1")
    }

    /** true = yes, false = no, null = neither. Used to confirm actions by voice. */
    /** Only a bare "no" cancels; "আমি আসব না" is a real message. */
    fun isCancel(text: String): Boolean =
        normalize(text) in listOf("না", "থাক", "না থাক", "বাতিল", "বাদ দাও", "no", "cancel").map(::normalize)

    /** Two or more CMD lines that are all safe to run without asking, else null. */
    fun harmlessSteps(reply: String): List<Command>? {
        val lines = reply.lines().map { it.trim() }.filter { it.startsWith("CMD:") }
        if (lines.size < 2) return null
        val steps = lines.take(6).map { parse(it.removePrefix("CMD:")) }
        val safe = steps.withIndex().all { (i, c) ->
            c is Command.Torch || c is Command.Volume || c is Command.Alarm || c is Command.AddNote ||
                (c is Command.OpenApp && i == steps.lastIndex)
        }
        return if (safe) steps else null
    }

    private val stops = words("থামো", "থাম", "থামুন", "থামেন", "থামাও", "থামবে", "থেমে", "চুপ", "stop", "thamo", "रुको", "رکو")
    private val stopFillers = words("করো", "কর", "করুন", "যাও", "যান", "তো", "একটু", "এবার", "এখন", "মোটা", "প্লিজ", "please", "mota", "it")

    /** "থামো" and the like: MOTA only has to be quiet, not answer. */
    fun isStop(text: String): Boolean {
        val tokens = normalize(text).split(" ").filter { it.isNotEmpty() }
        return tokens.any { it in stops } && tokens.all { it in stops || it in stopFillers }
    }

    fun yesNo(text: String): Boolean? {
        val tokens = normalize(text).split(" ")
        if (tokens.size > 4) return null
        if (tokens.any { it in words("না", "নাহ", "বাতিল", "থাক", "no", "na", "cancel", "नहीं", "ना", "نہیں", "نہ") }) return false
        if (tokens.any { it in words("হ্যাঁ", "হ্যা", "হা", "জি", "আচ্ছা", "করো", "পাঠাও", "yes", "ok", "okay", "ha", "haa", "sure", "हाँ", "हां", "जी", "ہاں", "جی") }) {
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
        "এক" to 1, "দুই" to 2, "দু" to 2, "তিন" to 3, "চার" to 4, "পাঁচ" to 5, "ছয়" to 6,
        "সাত" to 7, "আট" to 8, "নয়" to 9, "দশ" to 10, "এগারো" to 11, "বারো" to 12,
        "পনেরো" to 15, "বিশ" to 20, "ত্রিশ" to 30
    ).associate { normalize(it.first) to it.second }

    private val clockSuffixes = words("টায়", "টার", "টা", "টোয়", "টোর", "টো")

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

    /** Seconds meant by "১০ মিনিট পরে" or "in 2 hours", or null. */
    fun delaySeconds(input: String): Int? {
        val t = digitsForWords(normalize(input))
        val match = Regex("(\\d+) ?(মিনিট|ঘণ্টা|ঘন্টা|minutes?|hours?) ?(পর|বাদে|later)").find(t)
            ?: Regex("in (\\d+) ?(minutes?|hours?)").find(t) ?: return null
        val amount = match.groupValues[1].toIntOrNull()?.takeIf { it in 1..1000 } ?: return null
        val unit = match.groupValues[2]
        return amount * if (unit.startsWith("hour") || unit.startsWith("ঘ")) 3600 else 60
    }

    private fun parseReminder(t: String): Command? {
        val asked = t.hasAny(words("রিমাইন্ডার", "মনে করিয়ে", "remind me", "reminder"))
        val tell = t.hasAny(words("বলবা", "বলবে", "বলিও", "বলে দিবা", "ডাকবা", "ডাক দিবা", "ডেকে দিবা", "ডেকে দিও", "জানাবা", "মনে করাবা", "তুলে দিবা"))
        if (delaySeconds(t) != null && (asked || tell)) return Command.Reminder(t, null, null)
        val timed = Regex("\\d ?(টায়|টার|টা|টোয়|টোর)".let { normalize(it) }).containsMatchIn(digitsForWords(t))
        if (!asked && !(tell && timed)) return null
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
        "search", "for", "on", "in", "please", "open", "খোলো", "খুলো", "খুলে", "ওপেন", "থেকে", "এ", "তে",
        "করে", "করবে", "দিয়ে", "দে", "দিন", "দেন", "দিবা", "গিয়ে", "যাও", "একটা", "একটি", "আমাকে", "চালু", "অন", "তো", "একটু", "প্লিজ", "বস", "মোটা"
    )

    private val playWords = words("চালাও", "চালান", "বাজাও", "বাজান", "শোনাও", "শুনাও", "প্লে", "play", "chalao", "bajao", "shonao")

    /** YouTube is meant when it is named, or when a song is asked for. */
    private fun parseYouTube(t: String): Command? {
        val names = words("ইউটিউবে", "ইউটিউবের", "ইউটিউব", "youtube")
        val tokens = t.split(" ")
        val song = tokens.any { token -> words("গান", "gaan", "song", "music").any { token.startsWith(it) } }
        if (!t.hasAny(names) && !song) return null
        val play = tokens.any { it in playWords } ||
            t.hasAny(words("অন করো", "অন করে", "চালু করো", "চালু করে দাও"))
        if (!play && !t.hasAny(words("সার্চ", "খুঁজ", "খোঁজ", "দেখাও", "search"))) return null
        val query = t.without(searchFiller + playWords + names)
        return if (query.isEmpty()) null else Command.YouTube(query, play)
    }

    /** "হোয়াটসঅ্যাপে লিখো ..." or "মেসেজ লিখো ...": only prepares the text. */
    private fun parseMessage(t: String): Command? {
        val whatsApp = words("হোয়াটসঅ্যাপে ", "ওয়াটসঅ্যাপে ", "whatsapp e ", "whatsapp ").firstOrNull { t.startsWith(it.trim() + " ") }
        val rest = if (whatsApp == null) t else t.removePrefix(whatsApp.trim()).trim()
        val verbs = if (whatsApp == null) words("মেসেজ লিখো", "মেসেজ লেখো", "write message", "write a message")
        else words("মেসেজ লিখো", "মেসেজ লেখো", "মেসেজ দাও", "মেসেজ পাঠাও", "লিখো", "লেখো", "likho", "write")
        val text = afterAny(rest, verbs)
        return if (text.isNullOrEmpty()) null else Command.SendMessage(text, whatsApp != null)
    }

    private fun parseSearch(t: String): Command? {
        val asks = t.startsWith("search ") || t.startsWith("google ") ||
            t.hasAny(words("সার্চ কর", "সার্চ দাও", "গুগলে", "ইন্টারনেটে খ"))
        if (!asks) return null
        val query = t.without(searchFiller + words("গুগলে", "গুগল", "google", "ইন্টারনেটে", "internet"))
        val web = t.hasAny(words("গুগল", "google", "ব্রাউজার", "browser", "ইন্টারনেট"))
        val clean = query.without(words("ব্রাউজারে", "ব্রাউজার", "browser"))
        return if (clean.isEmpty()) null else Command.Search(clean, web)
    }

    private val gptNames = words(
        "চ্যাট জিপিটিতে", "চ্যাটজিপিটিতে", "চ্যাট জিপিটি", "চ্যাটজিপিটি", "চ্যাট জিবিটি", "chat gpt", "chatgpt"
    )

    private fun parseChatGpt(t: String): Command? {
        val name = gptNames.firstOrNull { t.contains(it) } ?: return null
        var rest = t.replace(name, " ")
        val picture = rest.hasAny(words("ছবি", "ফটো", "photo", "image", "picture")) &&
            rest.hasAny(words("বানাও", "বানিয়ে", "তৈরি", "জেনারেট", "আঁকো", "generate", "banao", "make", "create"))
        val asks = picture || rest.hasAny(words("সার্চ", "জিজ্ঞেস", "বলো", "লিখে", "search", "ask", "write"))
        if (!asks) return null
        val phrases = words(
            "সার্চ দাও", "সার্চ করো", "সার্চ কর", "জিজ্ঞেস করো", "জেনারেট করে দাও", "জেনারেট করো",
            "তৈরি করে দাও", "তৈরি করো", "বানিয়ে দাও", "বানাও", "search for", "search", "ask", "generate", "create", "make"
        )
        phrases.forEach { rest = rest.replace(it, " ") }
        val drop = words("তে", "এ", "কে", "যে", "গিয়ে", "একটা", "একটি", "a", "an", "on", "in", "te", "করো", "দাও", "koro", "dao") +
            if (picture) words("ছবি", "ফটো", "ছবির", "photo", "image", "picture", "of", "banao") else emptyList()
        val query = normalize(rest).without(drop)
        if (query.isEmpty()) return null
        return if (picture) Command.ChatGptImage(query) else Command.AskChatGpt(query)
    }

    private fun parseCloseApp(t: String): Command? {
        if (t.hasAny(words("অ্যালার্ম", "টাইমার", "alarm", "timer"))) return null
        if (t in words("হোমে যাও", "হোম স্ক্রিনে যাও", "বের হয়ে যাও", "go home", "home screen", "close app")) {
            return Command.CloseApp
        }
        val endings = words("বন্ধ করো", "বন্ধ করে দাও", "বন্ধ কর", "কেটে দাও", "close koro", "bondho koro", "bondho kore dao")
        val closes = endings.any { t.endsWith(" $it") } || t.startsWith("close ")
        return if (closes && t.split(" ").size <= 6) Command.CloseApp else null
    }

    /** "টর্চ জ্বালাও আর ভলিউম বাড়াও": only for harmless actions, and an app only as the last one. */
    private fun parseSteps(t: String): Command? {
        val joiners = words("তারপরে", "তারপর", "এবং", "আর", "and then", "and").joinToString("|")
        val parts = t.split(Regex(" (?:$joiners) "))
        if (parts.size !in 2..4) return null
        val list = parts.map { parse(it) }
        val safe = list.withIndex().all { (i, c) ->
            c is Command.Torch || c is Command.Volume || c is Command.Alarm || c == Command.Time || c == Command.Date ||
                (c is Command.OpenApp && i == list.lastIndex)
        }
        return if (safe) Command.Steps(list) else null
    }

    private val threeD = words("থ্রিডি", "থ্রি ডি", "ত্রিমাত্রিক", "3ডি", "3 ডি", "3d", "3 d")

    private fun parse3d(t: String): Command? {
        val name = threeD.firstOrNull { t.contains(it) } ?: return null
        val verbs = words("বানাও", "বানিয়ে", "বানিয়ে", "দেখাও", "তৈরি", "আঁকো", "make", "show", "create", "banao", "dekhao")
        if (t.split(" ").size > 9 || !t.hasAny(verbs)) return null
        val drop = verbs + words("করো", "কর", "করে", "দাও", "দে", "একটা", "একটি", "আমাকে", "মডেল", "model", "a", "an", "me", "of", "বস", "মোটা")
        return Command.Model3d(t.replace(name, " ").replace(Regex("\\s+"), " ").trim().without(drop))
    }

    private val orderEndings = words(
        "অর্ডার করে দাও", "অর্ডার করো", "অর্ডার কর", "অর্ডার করুন", "অর্ডার দাও", "অর্ডার দে", "অর্ডার দিন",
        "order koro", "order kore dao", "order dao"
    )
    private val foods = words(
        "খাবার", "বিরিয়ানি", "বিরিয়ানি", "কাচ্চি", "তেহারি", "খিচুড়ি", "বার্গার", "পিজ্জা", "পিৎজা", "চিকেন", "ফ্রাই", "নুডলস", "চাউমিন",
        "শর্মা", "কাবাব", "রোল", "স্যান্ডউইচ", "মিষ্টি", "আইসক্রিম", "কফি", "জুস", "পরোটা", "নান", "ভাত", "মাছ", "ফুচকা",
        "ফুডপান্ডা", "foodpanda", "food", "biryani", "burger", "pizza", "chicken", "kacchi"
    )

    /** Only finds the food; the user chooses, orders and pays in the delivery app. */
    private fun parseFood(t: String): Command? {
        val ending = orderEndings.firstOrNull { t.endsWith(" $it") }
        val rest = ending?.let { t.removeSuffix(it) }
            ?: if (t.startsWith("order ")) t.removePrefix("order ") else return null
        if (rest.split(" ").size > 7 || !rest.hasAny(foods)) return null
        val item = rest.trim().without(
            words("খাবার", "ফুডপান্ডা", "ফুডপান্ডায়", "ফুডপান্ডাতে", "foodpanda", "food", "থেকে", "তে", "একটা", "একটি", "আমার", "জন্য", "আমাকে", "বস", "মোটা", "a", "an", "some", "from", "on")
        )
        return Command.Food(item)
    }

    private fun parseScreen(t: String): Command? {
        fun oneOf(vararg list: String) = t in words(*list)
        fun screen(action: ScreenAction, text: String = "") = Command.Screen(action, text)
        return when {
            oneOf("স্ক্রিনে কী আছে", "স্ক্রিনে কি আছে", "স্ক্রিন পড়ো", "স্ক্রিন পড়ে শোনাও", "স্ক্রিনটা পড়ো", "read screen", "read the screen") -> screen(ScreenAction.READ)
            oneOf("স্ক্রিন দেখো", "স্ক্রিন টা দেখো", "স্ক্রিনটা দেখো", "স্ক্রিন দেখে বলো", "স্ক্রিন দেখে বুঝাও", "স্ক্রিন দেখে বোঝাও", "স্ক্রিনে কী দেখছ", "স্ক্রিনে কি দেখছো", "look at the screen", "screen dekho") -> screen(ScreenAction.LOOK)
            oneOf("নিচে স্ক্রল করো", "স্ক্রল করো", "নিচে যাও", "নিচে নামাও", "scroll down", "niche jao") -> screen(ScreenAction.DOWN)
            oneOf("উপরে স্ক্রল করো", "উপরে যাও", "উপরে ওঠাও", "scroll up", "upore jao") -> screen(ScreenAction.UP)
            oneOf("পেছনে যাও", "পিছনে যাও", "ব্যাক করো", "ব্যাক যাও", "go back", "back koro") -> screen(ScreenAction.BACK)
            oneOf("রিসেন্ট অ্যাপ দেখাও", "চালু অ্যাপগুলো দেখাও", "recent apps") -> screen(ScreenAction.RECENTS)
            oneOf("নোটিফিকেশন দেখাও", "নোটিফিকেশন খোলো", "show notifications") -> screen(ScreenAction.NOTIFICATIONS)
            oneOf("প্রথম ভিডিও চালাও", "প্রথম ভিডিওটা চালাও", "প্রথম ভিডিওটা দেখাও", "play the first video") -> screen(ScreenAction.FIRST_VIDEO)
            else -> {
                val ending = listOf(" বাটনে চাপ দাও", " বাটনে ক্লিক করো", " এ চাপ দাও", " এ ক্লিক করো", " তে চাপ দাও", " তে ক্লিক করো", " চাপ দাও", " ক্লিক করো")
                    .map { " " + normalize(it) }.firstOrNull { t.endsWith(it) }
                val english = listOf("click on ", "tap on ", "click ", "tap ").firstOrNull { t.startsWith(it) }
                val typing = words("এখানে লেখো", "এখানে লিখো", "টাইপ করো", "type ").firstOrNull { t.startsWith("$it ") }
                when {
                    ending != null -> screen(ScreenAction.TAP, t.removeSuffix(ending).trim())
                    english != null -> screen(ScreenAction.TAP, t.removePrefix(english).trim())
                    typing != null -> screen(ScreenAction.TYPE, t.removePrefix(typing).trim())
                    else -> null
                }
            }
        }
    }

    private val noteStarts = words(
        "আমার নোটে লিখে রাখো", "নোটে লিখে রাখো", "নোট করে রাখো", "নোট করে রাখ", "নোট করে রাখবে", "নোট লিখে রাখো",
        "নোট করো", "নোট কর", "নোট রাখো", "লিখে রাখো", "take a note", "make a note", "note koro"
    )

    private fun parseNote(t: String): Command? {
        if (t in words("নোট পড়ো", "আমার নোট পড়ো", "নোটগুলো পড়ো", "আমার নোটগুলো পড়ো", "আগের নোটগুলো পড়ো", "নোট দেখাও", "আমার নোট দেখাও", "নোটগুলো দেখাও", "read my notes", "show my notes")) {
            return Command.ReadNotes
        }
        if (t in words("শেষ নোট মুছো", "শেষ নোট মুছে দাও", "শেষ নোট ডিলিট করো", "delete last note")) return Command.DeleteNote
        if (t in noteStarts) return Command.StartNote
        noteStarts.firstOrNull { t.startsWith("$it ") }?.let { return Command.AddNote(t.removePrefix(it).trim()) }
        noteStarts.firstOrNull { t.endsWith(" $it") }?.let { return Command.AddNote(t.removeSuffix(it).trim()) }
        return null
    }

    private val searchVerbs = words("সার্চ করে দাও", "সার্চ দাও", "সার্চ দে", "সার্চ করো", "সার্চ কর", "সার্চ", "খুঁজে দাও", "খুঁজে বের করো", "খোঁজো", "search for", "search")
    private val appFillers = words("গিয়ে", "ঢুকে", "ভিতরে", "ভেতরে", "থেকে", "যেয়ে")
    private val textVerbs = words(
        "মেসেজ করে দাও", "মেসেজ করে দিবা", "মেসেজ করো", "মেসেজ কর", "মেসেজ দাও", "মেসেজ পাঠাও", "মেসেজ লিখো", "মেসেজ লিখে দাও", "message", "dm"
    )

    /** "ইনস্টাগ্রামে সাদিক সার্চ দাও" searches in Instagram, whatever app is open now. */
    private fun parseAppAsk(t: String): Command? {
        val (app, rest) = Understand.mention(t) ?: return null
        if (app.id == "youtube") return null
        val tokens = rest.split(" ").filterNot { it in appFillers }
        val clean = tokens.joinToString(" ")

        if (app.id in listOf("instagram", "facebook", "messenger")) {
            val to = tokens.indexOfFirst { it.length > 2 && it.endsWith(normalize("কে")) }
            if (to in 0..3) {
                val after = tokens.drop(to + 1).joinToString(" ")
                val verb = textVerbs.firstOrNull { after == it || after.startsWith("$it ") || after.endsWith(" $it") }
                if (verb != null) {
                    val name = (tokens.take(to) + tokens[to].dropLast(normalize("কে").length)).joinToString(" ")
                    val body = after.removePrefix(verb).removeSuffix(verb).trim().removePrefix(normalize("যে") + " ")
                    return Command.AppMessage(app.id, name, body)
                }
            }
        }
        val verb = searchVerbs.firstOrNull { clean.endsWith(" $it") || clean.startsWith("$it ") } ?: return null
        val query = clean.removeSuffix(verb).removePrefix(verb).trim().removeSuffix(" on").removeSuffix(" in").trim()
        return if (query.isEmpty()) null else Command.AppSearch(app.id, query)
    }

    private val messageVerbs = words(
        "হোয়াটসঅ্যাপ মেসেজ পাঠাও", "মেসেজ করে দাও", "মেসেজ করে দিবা", "মেসেজ করো", "মেসেজ দাও", "মেসেজ পাঠাও", "মেসেজ লিখো",
        "এসএমএস করে দাও", "এসএমএস করো", "এসএমএস দাও", "এসএমএস পাঠাও", "লিখে পাঠাও", "লিখে দাও", "লিখো", "লেখো", "পাঠাও"
    )
    private val whatsAppWords = words("হোয়াটসঅ্যাপে", "হোয়াটসঅ্যাপ", "ওয়াটসঅ্যাপে", "whatsapp")

    /** "রহিমকে হোয়াটসঅ্যাপে মেসেজ দাও আমি আসছি" or "রহিমকে কল করো". */
    private fun parsePerson(t: String): Command? {
        val tokens = t.split(" ")
        val whatsApp = tokens.any { it in whatsAppWords }
        val rest = tokens.filterNot { it in whatsAppWords || it == normalize("ঢুকে") || it == normalize("গিয়ে") }
        val to = rest.indexOfFirst { it.length > 2 && it.endsWith(normalize("কে")) && it != normalize("থেকে") }
        val alone = if (to < 0) rest.indexOf(normalize("কে")) else -1
        val at = if (to >= 0) to else alone
        if (at < 0 || at > 3) return null
        val name = (rest.take(at) + if (to >= 0) listOf(rest[to].dropLast(normalize("কে").length)) else emptyList()).joinToString(" ")
        if (name.isBlank() || name in words("আমা", "তোমা", "আপনা", "তা", "ওকে", "কা")) return null
        val after = rest.drop(at + 1).joinToString(" ")
        if (after in words("কল করো", "কল দাও", "ফোন করো", "ফোন দাও", "কল কর", "ফোন দে")) return Command.CallName(name)
        val mentions = whatsApp || t.hasAny(words("মেসেজ", "এসএমএস", "লিখে"))
        if (!mentions) return null
        // "সাদিককে মেসেজ দাও" says nothing to write yet; MOTA asks for it.
        if (after in messageVerbs && t.hasAny(words("মেসেজ", "এসএমএস"))) return Command.MessageTo(name, "", whatsApp)
        val first = messageVerbs.firstOrNull { after.startsWith("$it ") }
        val last = messageVerbs.firstOrNull { after.endsWith(" $it") }
        val body = when {
            first != null -> after.removePrefix(first)
            last != null -> after.removeSuffix(last)
            else -> return null
        }.trim().removePrefix(normalize("যে") + " ").trim()
        return if (body.isEmpty()) null else Command.MessageTo(name, body, whatsApp)
    }

    private fun parseRecall(t: String): Command? {
        val asks = t.hasAny(words("বলেছিলাম", "বলছিলাম", "what did i say", "আগে কী কথা", "আগে কি কথা")) ||
            (t.hasAny(words("মনে আছে")) && t.hasAny(words("আগে", "গতকাল", "গত ")))
        return if (asks) Command.Recall(t) else null
    }

    private val politeWords = words("তো", "একটু", "প্লিজ", "আমার", "দয়া করে", "please", "ektu", "amar", "to")

    private val openPhrases = words(
        "ওপেন করে দিবা", "ওপেন করে দিবেন", "ওপেন করে দিও", "খুলে দিবা", "খুলে দিবেন", "খুলে দিও",
        "চালু করে দিবা", "খুলতে পারবা", "খুলতে পারবে", "ওপেন করতে পারবা", "ওপেন করতে পারবে", "বের করো", "বের করে দাও",
        "ওপেন করে দাও", "ওপেন করে দে", "ওপেন করো", "ওপেন করুন", "ওপেন কর", "ওপেন",
        "চালু করে দাও", "চালু করো", "চালু করুন", "চালু কর",
        "অন করে দাও", "অন করো", "খুলে দাও", "খুলে দে", "খোলো", "খুলো", "খুলুন", "খোল",
        "open koro", "open kore dao", "open", "on koro", "chalu koro", "kholo", "khulo", "khule dao"
    )

    private fun parseOpenApp(t: String): Command? {
        val clean = t.without(politeWords)
        // "ফেসবুকে ঢুকো": the app name carries the ending "ে".
        val into = words("ঢুকে পড়ো", "ঢুকো", "ঢোকো").firstOrNull { clean.endsWith(" $it") }
        if (into != null) {
            val name = clean.removeSuffix(into).trim().removeSuffix(" " + normalize("ভিতরে")).removeSuffix(normalize("ে"))
            return if (name.isEmpty()) null else Command.OpenApp(name)
        }
        val name = listOf("open ", "launch ", words("ওপেন করো")[0] + " ")
            .firstOrNull { clean.startsWith(it) }?.let { clean.removePrefix(it) }
            ?: openPhrases.firstOrNull { clean.endsWith(" $it") }?.let { clean.removeSuffix(it) }
            ?: return null
        val app = name.trim()
            .removeSuffix(" app")
            .removeSuffix(" " + normalize("অ্যাপটা"))
            .removeSuffix(" " + normalize("অ্যাপ"))
            .removeSuffix(" " + normalize("টা"))
            .trim()
        return if (app.isEmpty()) null else Command.OpenApp(app)
    }

}
