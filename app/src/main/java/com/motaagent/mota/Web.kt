package com.motaagent.mota

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/** Answers from free public sources without any key. Call [answer] off the main thread. */
object Web {
    enum class Kind { FACT, NEWS, WEATHER }

    data class Lookup(val kind: Kind, val words: String)

    private fun list(vararg words: String) = words.map { CommandParser.normalize(it) }

    private val asking = list(
        "কী", "কি", "কে", "কেন", "কোথায়", "কখন", "কত", "কবে", "সম্পর্কে", "বিষয়ে", "তথ্য", "ইন্টারনেট", "নেট", "উইকিপিডিয়া",
        "what", "who", "where", "when", "wikipedia", "internet"
    )
    private val news = list("খবর", "সংবাদ", "নিউজ", "news")
    private val weather = list("আবহাওয়া", "বৃষ্টি", "তাপমাত্রা", "weather", "temperature")
    private val personal = list("আমার", "আমি", "আমাকে", "তোমার", "তুমি", "আপনার", "আপনি", "my", "i", "you", "your")
    private val filler = list(
        "কী", "কি", "কে", "সম্পর্কে", "বিষয়ে", "তথ্য", "ইন্টারনেট", "ইন্টারনেটে", "নেট", "থেকে", "উইকিপিডিয়া", "সার্চ", "দিয়ে",
        "খুঁজে", "দাও", "বলো", "বলুন", "বল", "জানাও", "জানো", "করে", "একটু", "মোটা", "আমাকে", "তো", "হলো", "আজকের", "আজ",
        "what", "who", "is", "are", "the", "a", "about", "tell", "me", "search", "please", "from", "internet", "wikipedia", "of", "today", "todays"
    )

    /** Districts MOTA can give the weather for; Dhaka when none is named. */
    private val places = listOf(
        "ঢাকা" to (23.81 to 90.41), "চট্টগ্রাম" to (22.36 to 91.78), "রাজশাহী" to (24.37 to 88.60),
        "খুলনা" to (22.85 to 89.54), "বরিশাল" to (22.70 to 90.35), "সিলেট" to (24.89 to 91.87),
        "রংপুর" to (25.74 to 89.28), "ময়মনসিংহ" to (24.75 to 90.41), "কুমিল্লা" to (23.46 to 91.18),
        "গাজীপুর" to (24.00 to 90.42), "নারায়ণগঞ্জ" to (23.62 to 90.50), "বগুড়া" to (24.85 to 89.37),
        "যশোর" to (23.17 to 89.21), "কক্সবাজার" to (21.43 to 92.01)
    )

    /** What to look up, or null when the sentence is not a question for the internet. */
    fun query(text: String): Lookup? {
        val t = CommandParser.normalize(text)
        val tokens = t.split(" ").filter { it.isNotEmpty() }
        if (tokens.any { it in weather }) return Lookup(Kind.WEATHER, t)
        // Questions about the two people talking are not for the internet.
        if (tokens.any { it in personal && it != CommandParser.normalize("আমাকে") }) return null
        if (tokens.any { it in news }) {
            return Lookup(Kind.NEWS, tokens.filterNot { it in filler || it in news }.joinToString(" "))
        }
        if (tokens.none { it in asking } && !text.contains("?")) return null
        val subject = tokens.filterNot { it in filler }.joinToString(" ")
        return if (subject.length < 2) null else Lookup(Kind.FACT, subject)
    }

    /** The answer to speak, or null when the source has none. Throws when there is no internet. */
    fun answer(lookup: Lookup, bengali: Boolean): String? = when (lookup.kind) {
        Kind.FACT -> fact(lookup.words, if (bengali) "bn" else "en")
        Kind.NEWS -> headlines(lookup.words, bengali)
        Kind.WEATHER -> forecast(lookup.words, bengali)
    }

    private fun get(address: String): String {
        val connection = URL(address).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 8000
            connection.readTimeout = 12000
            connection.setRequestProperty("User-Agent", "MOTA-Android (https://github.com/motaagent/MOTA-AI)")
            check(connection.responseCode == 200) { "code ${connection.responseCode}" }
            return connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    private fun encode(text: String) = URLEncoder.encode(text, "UTF-8")

    private fun fact(subject: String, language: String): String? {
        val json = JSONObject(
            get(
                "https://$language.wikipedia.org/w/api.php?action=query&format=json&generator=search&gsrlimit=1" +
                    "&prop=extracts&exintro=1&explaintext=1&exsentences=2&gsrsearch=" + encode(subject)
            )
        )
        val pages = json.optJSONObject("query")?.optJSONObject("pages") ?: return null
        val page = pages.getJSONObject(pages.keys().next())
        val text = page.optString("extract").replace(Regex("\\([^)]*\\)"), "").trim()
        if (text.isEmpty()) return null
        val from = if (language == "bn") "উইকিপিডিয়ায় \"${page.optString("title")}\" লেখায় আছে: " else "Wikipedia, \"${page.optString("title")}\": "
        return from + text.take(500)
    }

    /** Titles from a news feed. */
    fun titles(feed: String): List<String> =
        Regex("(?s)<item>.*?<title>(.*?)</title>").findAll(feed).map {
            it.groupValues[1].removePrefix("<![CDATA[").removeSuffix("]]>")
                .replace("&quot;", "\"").replace("&#39;", "'").replace("&apos;", "'")
                .replace("&lt;", "<").replace("&gt;", ">").replace("&amp;", "&").trim()
        }.filter { it.isNotEmpty() }.toList()

    private fun headlines(topic: String, bengali: Boolean): String? {
        val edition = if (bengali) "hl=bn&gl=BD&ceid=BD:bn" else "hl=en&gl=BD&ceid=BD:en"
        val path = if (topic.isBlank()) "rss?$edition" else "rss/search?q=" + encode(topic) + "&$edition"
        val top = titles(get("https://news.google.com/$path")).take(3)
        if (top.isEmpty()) return null
        return (if (bengali) "গুগল নিউজের শিরোনাম: " else "Google News headlines: ") + top.joinToString("। ")
    }

    private fun forecast(sentence: String, bengali: Boolean): String {
        val place = places.firstOrNull { sentence.contains(CommandParser.normalize(it.first)) } ?: places.first()
        val json = JSONObject(
            get(
                "https://api.open-meteo.com/v1/forecast?latitude=${place.second.first}&longitude=${place.second.second}" +
                    "&current=temperature_2m&daily=temperature_2m_max,precipitation_probability_max&forecast_days=1&timezone=auto"
            )
        )
        val now = Math.round(json.getJSONObject("current").getDouble("temperature_2m"))
        val daily = json.getJSONObject("daily")
        val high = Math.round(daily.getJSONArray("temperature_2m_max").getDouble(0))
        val rain = daily.getJSONArray("precipitation_probability_max").optInt(0)
        return if (bengali) "${place.first}-য় এখন $now ডিগ্রি, আজ সর্বোচ্চ $high ডিগ্রি, বৃষ্টির সম্ভাবনা $rain শতাংশ।"
        else "${place.first}: now $now degrees, today's high $high, chance of rain $rain percent."
    }
}
