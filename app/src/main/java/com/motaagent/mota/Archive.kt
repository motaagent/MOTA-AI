package com.motaagent.mota

import org.json.JSONObject
import java.io.File

/** Every conversation is kept on this phone, so that old talk can be found again. */
class Archive(private val file: File) {
    private var cache: MutableList<Message>? = null

    @Synchronized
    fun all(): List<Message> = cache ?: runCatching {
        file.readLines().mapNotNull { line ->
            runCatching {
                val o = JSONObject(line)
                Message(o.getBoolean("user"), o.getString("text"), o.optBoolean("ai"), o.getLong("time"))
            }.getOrNull()
        }
    }.getOrDefault(emptyList()).toMutableList().also { cache = it }

    @Synchronized
    fun add(message: Message) {
        if (Safety.secret(message.text)) return
        all()
        cache?.add(message)
        runCatching {
            file.appendText(
                JSONObject().put("user", message.fromUser).put("text", message.text).put("ai", message.ai)
                    .put("time", message.time).toString() + "\n"
            )
        }
    }

    @Synchronized
    fun replace(messages: List<Message>) {
        clear()
        messages.forEach(::add)
    }

    @Synchronized
    fun clear() {
        cache = mutableListOf()
        file.delete()
    }
}

/** Finds what was said before. Pure Kotlin, unit tested. */
object ArchiveSearch {
    private const val DAY = 86_400_000L
    private fun n(text: String) = CommandParser.normalize(text)

    private val common = listOf(
        "আমি", "আমার", "তুমি", "তোমার", "কী", "কি", "কে", "বলেছিলাম", "বলছিলাম", "বলেছি", "বলেছিলে", "মনে", "আছে", "আগে", "নিয়ে", "কথা",
        "সেই", "ওই", "একটা", "করে", "করো", "বলো", "দাও", "গতকাল", "সপ্তাহে", "সপ্তাহ", "মাসে", "মাস", "বছর", "গত", "এক", "দিন",
        "what", "did", "say", "about", "the", "i", "you", "my", "remember", "last", "yesterday", "week", "month", "year", "ago"
    ).map { n(it) }.toSet()

    fun keywords(query: String) = n(query).split(" ").filter { it.length > 1 && it !in common }

    private fun window(query: String, now: Long): LongRange? {
        val t = n(query)
        fun has(vararg list: String) = list.any { t.contains(n(it)) }
        return when {
            has("গতকাল", "yesterday") -> now - 2 * DAY..now - DAY / 2
            has("গত সপ্তাহ", "এক সপ্তাহ আগে", "last week") -> now - 14 * DAY..now - 5 * DAY
            has("গত মাস", "এক মাস আগে", "last month") -> now - 62 * DAY..now - 25 * DAY
            has("গত বছর", "এক বছর আগে", "last year", "a year ago") -> now - 800 * DAY..now - 300 * DAY
            else -> null
        }
    }

    /** The user's own sentences that match best, newest first among equals. */
    fun find(messages: List<Message>, query: String, now: Long, max: Int = 4): List<Message> {
        val wanted = keywords(query)
        val range = window(query, now)
        if (wanted.isEmpty() && range == null) return emptyList()
        return messages.asSequence()
            .filter { it.fromUser && n(it.text) != n(query) && (range == null || it.time in range) }
            .map { message ->
                val text = n(message.text)
                // Bengali words take endings, so the start of a word is enough.
                message to wanted.count { text.contains(if (it.length > 4) it.dropLast(1) else it) }
            }
            .filter { wanted.isEmpty() || it.second > 0 }
            .sortedWith(compareByDescending<Pair<Message, Int>> { it.second }.thenByDescending { it.first.time })
            .take(max).map { it.first }.toList()
    }
}
