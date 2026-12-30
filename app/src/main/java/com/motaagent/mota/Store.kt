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

    /** Saved keys, tried from top to bottom. They stay in the app's private storage. */
    var accounts: List<Account>
        get() = readKeys("accounts")
        set(value) = writeKeys("accounts", value)

    var voiceAccounts: List<Account>
        get() = readKeys("voice_accounts")
        set(value) = writeKeys("voice_accounts", value)

    var apiVoice: Boolean
        get() = prefs.getBoolean("api_voice", false)
        set(value) = prefs.edit().putBoolean("api_voice", value).apply()

    private fun readKeys(name: String): List<Account> = runCatching {
        val array = JSONArray(prefs.getString(name, "[]"))
        List(array.length()) {
            val o = array.getJSONObject(it)
            Account(
                o.getString("name"), o.getString("company"), o.getString("key"),
                o.getString("url"), o.getString("model"), o.getString("image")
            )
        }
    }.getOrDefault(emptyList())

    private fun writeKeys(name: String, value: List<Account>) {
        val array = JSONArray()
        value.forEach {
            array.put(
                JSONObject().put("name", it.name).put("company", it.company).put("key", it.key)
                    .put("url", it.url).put("model", it.model).put("image", it.imageModel)
            )
        }
        prefs.edit().putString(name, array.toString()).apply()
    }

    var mcpServers: List<McpServer>
        get() = runCatching {
            val array = JSONArray(prefs.getString("mcp_servers", "[]"))
            List(array.length()) {
                val o = array.getJSONObject(it)
                McpServer(o.getString("name"), o.getString("url"), o.getString("token"))
            }
        }.getOrDefault(emptyList())
        set(value) {
            val array = JSONArray()
            value.forEach { array.put(JSONObject().put("name", it.name).put("url", it.url).put("token", it.token)) }
            prefs.edit().putString("mcp_servers", array.toString()).apply()
        }

    /** Moves a key saved by an older version into the list. */
    fun migrateKey() {
        val key = prefs.getString("api_key", "").orEmpty()
        if (key.isEmpty()) return
        Ai.detect(key)?.takeIf { it.model.isNotEmpty() }?.let {
            accounts = accounts + Account(it.company, it.company, key, it.url, it.model, it.imageModel)
        }
        prefs.edit().remove("api_key").apply()
    }

    var nickname: String
        get() = prefs.getString("nickname", "").orEmpty()
        set(value) = prefs.edit().putString("nickname", value).apply()

    var autoBackground: Boolean
        get() = prefs.getBoolean("auto_background", false)
        set(value) = prefs.edit().putBoolean("auto_background", value).apply()

    var camera: Boolean
        get() = prefs.getBoolean("camera", false)
        set(value) = prefs.edit().putBoolean("camera", value).apply()

    var lastSeen: Long
        get() = prefs.getLong("last_seen", 0L)
        set(value) = prefs.edit().putLong("last_seen", value).apply()

    /** "" for the phone's own voice, or an offline voice (OfflineVoice.SHOBDO / DHWANI). */
    var ownVoice: String
        get() = prefs.getString("offline_voice", OfflineVoice.SHOBDO).orEmpty()
        set(value) = prefs.edit().putString("offline_voice", value).apply()

    var colors: List<Int>
        get() = Ui.defaults.indices.map { prefs.getInt("color$it", Ui.defaults[it]) }
        set(value) {
            val edit = prefs.edit()
            value.forEachIndexed { index, color -> edit.putInt("color$index", color) }
            edit.apply()
        }

    var language: String
        get() = prefs.getString("language", "bn-BD")!!
        set(value) = prefs.edit().putString("language", value).apply()

    var wakeWord: Boolean
        get() = prefs.getBoolean("wake_word", false)
        set(value) = prefs.edit().putBoolean("wake_word", value).apply()

    var askBeforeOpen: Boolean
        get() = prefs.getBoolean("ask_before_open", false)
        set(value) = prefs.edit().putBoolean("ask_before_open", value).apply()

    var english: Boolean
        get() = prefs.getBoolean("english", true)
        set(value) = prefs.edit().putBoolean("english", value).apply()

    var memories: List<String>
        get() = readList("memories")
        set(value) = writeList("memories", value.takeLast(500))

    var notes: List<String>
        get() = readList("notes")
        set(value) = writeList("notes", value.takeLast(500))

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
        const val MAX_HISTORY = 100
    }
}
