package com.motaagent.mota

import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Client for Groq's free plan, used when the saved key starts with "gsk_". Call off the main thread. */
object Groq {
    private const val TEXT_MODEL = "openai/gpt-oss-120b"
    private const val IMAGE_MODEL = "qwen/qwen3.8-27b"

    fun reply(apiKey: String, persona: String, history: List<Message>, files: List<Attachment>): Result<String> =
        runCatching {
            check(files.none { it.mime == "application/pdf" }) { "Groq দিয়ে PDF পড়া যায় না। ছবি বা লেখার File দিন।" }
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
                .put("model", if (images.isEmpty()) TEXT_MODEL else IMAGE_MODEL)
                .put("messages", messages)

            val connection = URL("https://api.groq.com/openai/v1/chat/completions").openConnection() as HttpURLConnection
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
                        401, 403 -> "Groq API Key ঠিক নেই বা অনুমতি নেই (কোড $code)।"
                        429 -> "বিনামূল্যের সীমা আপাতত শেষ। একটু পরে চেষ্টা করুন।"
                        else -> "AI সার্ভারে সমস্যা (কোড $code)।"
                    }
                    error(if (detail.isEmpty()) reason else "$reason\nGroq বলছে: $detail")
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
