package com.motaagent.mota

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** ai = true marks chat turns that may be sent to the AI again as context. */
data class Message(
    val fromUser: Boolean,
    val text: String,
    val ai: Boolean = false,
    val time: Long = System.currentTimeMillis()
)

/** Everything is kept in the app's private storage on this phone. */
class Store(context: Context) {
    private val prefs = context.getSharedPreferences("mota", Context.MODE_PRIVATE)

    var voiceName: String?
        get() = prefs.getString("voice_name", null)
        set(value) = prefs.edit().putString("voice_name", value).apply()

    var apiKey: String
        get() = prefs.getString("api_key", "").orEmpty()
        set(value) = prefs.edit().putString("api_key", value.filterNot { it.isWhitespace() }).apply()

    var model: String
        get() = prefs.getString("model", null)?.takeIf { it.isNotBlank() } ?: DEFAULT_MODEL
        set(value) = prefs.edit().putString("model", value.trim()).apply()

    var language: String
        get() = prefs.getString("language", "bn-BD")!!
        set(value) = prefs.edit().putString("language", value).apply()

    var wakeWord: Boolean
        get() = prefs.getBoolean("wake_word", false)
        set(value) = prefs.edit().putBoolean("wake_word", value).apply()

    var askBeforeOpen: Boolean
        get() = prefs.getBoolean("ask_before_open", false)
        set(value) = prefs.edit().putBoolean("ask_before_open", value).apply()

    var serverUrl: String
        get() = prefs.getString("server_url", "").orEmpty()
        set(value) = prefs.edit().putString("server_url", value.filterNot { it.isWhitespace() }).apply()

    var serverModel: String
        get() = prefs.getString("server_model", "").orEmpty()
        set(value) = prefs.edit().putString("server_model", value.trim()).apply()

    var english: Boolean
        get() = prefs.getBoolean("english", false)
        set(value) = prefs.edit().putBoolean("english", value).apply()

    var accent: Int
        get() = prefs.getInt("accent", 0)
        set(value) = prefs.edit().putInt("accent", value).apply()

    var memories: List<String>
        get() = readList("memories")
        set(value) = writeList("memories", value.takeLast(30))

    var tasks: List<String>
        get() = readList("tasks")
        set(value) = writeList("tasks", value.takeLast(30))

    private fun readList(name: String): List<String> = runCatching {
        val array = JSONArray(prefs.getString(name, "[]"))
        List(array.length()) { array.getString(it) }
    }.getOrDefault(emptyList())

    private fun writeList(name: String, value: List<String>) =
        prefs.edit().putString(name, JSONArray(value).toString()).apply()

    fun loadHistory(): List<Message> = runCatching {
        val array = JSONArray(prefs.getString("history", "[]"))
        List(array.length()) { i ->
            val item = array.getJSONObject(i)
            Message(item.getBoolean("user"), item.getString("text"), item.optBoolean("ai"), item.optLong("time"))
        }
    }.getOrDefault(emptyList())

    fun saveHistory(messages: List<Message>) {
        val array = JSONArray()
        messages.takeLast(MAX_HISTORY).forEach {
            array.put(JSONObject().put("user", it.fromUser).put("text", it.text).put("ai", it.ai).put("time", it.time))
        }
        prefs.edit().putString("history", array.toString()).apply()
    }

    companion object {
        const val DEFAULT_MODEL = "gemini-3.5-flash-lite"
        const val MAX_HISTORY = 100
    }
}
