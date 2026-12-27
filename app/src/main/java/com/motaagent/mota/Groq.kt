package com.motaagent.mota

import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** A service that follows the OpenAI chat format. */
data class Server(val name: String, val url: String, val textModel: String, val imageModel: String)

/** The server address and model typed in Settings, for companies not listed below. */
object AiServer {
    var url = ""
    var model = ""

    private val groq = Server(
        "Groq", "https://api.groq.com/openai/v1/chat/completions", "openai/gpt-oss-120b", "qwen/qwen3.8-27b"
    )

    /** Picks the server from the start of the key; null means Gemini. */
    fun forKey(key: String): Server? = when {
        key.startsWith("gsk_") -> groq
        key.startsWith("AIza") -> null
        key.startsWith("sk-or-") -> Server(
            "OpenRouter", "https://openrouter.ai/api/v1/chat/completions",
            model.ifEmpty { "openrouter/free" }, model.ifEmpty { "openrouter/free" }
        )
        url.isNotEmpty() -> Server("AI", endpoint(url), model, model)
        else -> null
    }

    fun endpoint(address: String): String {
        val clean = address.trim().trimEnd('/')
        return if (clean.endsWith("/chat/completions")) clean else "$clean/chat/completions"
    }
}

/** Client for every non-Gemini service. Call off the main thread. */
object OpenAiCompatible {
    fun reply(
        server: Server,
        apiKey: String,
        persona: String,
        history: List<Message>,
        files: List<Attachment>
    ): Result<String> =
        runCatching {
            // The key must never travel unencrypted.
            check(server.url.startsWith("https://")) { "Server URL অবশ্যই https:// দিয়ে শুরু হতে হবে।" }
            check(server.textModel.isNotEmpty()) { "Settings-এ Model-এর নাম দিন।" }
            check(files.none { it.mime == "application/pdf" }) { "এই AI দিয়ে PDF পড়া যায় না। ছবি বা লেখার File দিন।" }
            val images = files.filter { it.mime.startsWith("image/") }.take(3)

            // The free plan allows few words per minute, so only the latest turns are sent.
            val turns = history.filter { it.ai }.takeLast(8).dropWhile { !it.fromUser }
            val messages = JSONArray().put(JSONObject().put("role", "system").put("content", persona))
            turns.forEachIndexed { index, turn ->
                var text = turn.text.take(1500)
                var content: Any = text
                if (index == turns.lastIndex) {
                    files.filter { it.mime == "text/plain" }.forEach {
                        text += "\n\n${it.name}:\n" + String(Base64.decode(it.base64, Base64.DEFAULT)).take(8000)
                    }
                    content = if (images.isEmpty()) text else JSONArray()
                        .put(JSONObject().put("type", "text").put("text", text))
                        .apply {
                            images.forEach {
                                val url = JSONObject().put("url", "data:${it.mime};base64,${it.base64}")
                                put(JSONObject().put("type", "image_url").put("image_url", url))
                            }
                        }
                }
                messages.put(
                    JSONObject().put("role", if (turn.fromUser) "user" else "assistant").put("content", content)
                )
            }
            val body = JSONObject()
                .put("model", if (images.isEmpty()) server.textModel else server.imageModel)
                .put("messages", messages)

            val connection = URL(server.url).openConnection() as HttpURLConnection
            try {
                connection.requestMethod = "POST"
                connection.connectTimeout = 15000
                connection.readTimeout = 45000
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                connection.setRequestProperty("Authorization", "Bearer $apiKey")
                connection.setRequestProperty("User-Agent", "MOTA-Android")
                connection.outputStream.use { it.write(body.toString().toByteArray()) }

                val code = connection.responseCode
                if (code != 200) {
                    val detail = runCatching {
                        val raw = connection.errorStream.bufferedReader().use { it.readText() }
                        JSONObject(raw).getJSONObject("error").getString("message")
                    }.getOrDefault("").replace(apiKey, "***").take(300)
                    val reason = when (code) {
                        401, 403 -> "${server.name} API Key ঠিক নেই বা অনুমতি নেই (কোড $code)।"
                        404 -> "Server URL বা Model পাওয়া যায়নি (কোড 404)।"
                        429 -> "বিনামূল্যের সীমা আপাতত শেষ। একটু পরে চেষ্টা করুন।"
                        else -> "AI সার্ভারে সমস্যা (কোড $code)।"
                    }
                    error(if (detail.isEmpty()) reason else "$reason\n${server.name} বলছে: $detail")
                }
                val json = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
                val text = json.getJSONArray("choices").getJSONObject(0).getJSONObject("message")
                    .optString("content")
                    .replace(Regex("(?s)<think>.*?</think>"), "")
                    .replace("*", "")
                    .trim()
                check(text.isNotEmpty()) { "AI কোনো উত্তর দেয়নি।" }
                text
            } finally {
                connection.disconnect()
            }
        }
}
