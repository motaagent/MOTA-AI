package com.motaagent.mota

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/** Minimal client for the Gemini API using the owner's own free key. Call off the main thread. */
object Gemini {
    private const val PERSONA =
        "You are MOTA (মোটা), the user's personal voice assistant who talks like a close, caring friend: " +
            "warm, natural, informal but respectful Bengali. You are an AI and say so if asked. Your name is always MOTA; " +
            "never introduce yourself by any other name. Reply mainly in Bengali, or in English " +
            "when the user writes English. Keep answers short and easy to speak aloud, " +
            "without markdown. When asked to write something, write the full text. When the user tells a new lasting fact about " +
            "themselves (name, likes, family, plans), add a last line 'MEMORY: <the fact>'. Never save passwords, " +
            "PINs, codes or card numbers. You cannot perform " +
            "phone actions from this chat, so never claim you did."

    fun reply(
        apiKey: String,
        model: String,
        history: List<Message>,
        memories: List<String> = emptyList(),
        files: List<Attachment> = emptyList()
    ): Result<String> =
        AiServer.forKey(apiKey)
            ?.let { OpenAiCompatible.reply(it, apiKey, persona(memories), history, files) }
            ?: gemini(apiKey, model, history, memories, files)

    private fun persona(memories: List<String>) =
        PERSONA +
            (if (Ui.english) " The user chose English: always reply in English." else "") +
            (if (memories.isEmpty()) "" else " Facts the user asked you to remember: " + memories.joinToString("; "))

    private fun gemini(
        apiKey: String,
        model: String,
        history: List<Message>,
        memories: List<String>,
        files: List<Attachment>
    ): Result<String> = runCatching {
        val contents = JSONArray()
        history.filter { it.ai }.takeLast(30).dropWhile { !it.fromUser }.forEach {
            contents.put(
                JSONObject()
                    .put("role", if (it.fromUser) "user" else "model")
                    .put("parts", JSONArray().put(JSONObject().put("text", it.text)))
            )
        }
        // Chosen files go with the newest user turn only.
        if (files.isNotEmpty() && contents.length() > 0) {
            val parts = contents.getJSONObject(contents.length() - 1).getJSONArray("parts")
            files.forEach {
                parts.put(JSONObject().put("inlineData", JSONObject().put("mimeType", it.mime).put("data", it.base64)))
            }
        }
        val body = JSONObject()
            .put("systemInstruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", persona(memories)))))
            .put("contents", contents)

        val name = URLEncoder.encode(model, "UTF-8")
        val url = URL("https://generativelanguage.googleapis.com/v1beta/models/$name:generateContent")
        val connection = url.openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "POST"
            connection.connectTimeout = 15000
            connection.readTimeout = 45000
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            connection.setRequestProperty("x-goog-api-key", apiKey)
            connection.outputStream.use { it.write(body.toString().toByteArray()) }

            val code = connection.responseCode
            if (code != 200) {
                // Google's own explanation, so the owner can see why it was refused.
                val detail = runCatching {
                    val raw = connection.errorStream.bufferedReader().use { it.readText() }
                    JSONObject(raw).getJSONObject("error").getString("message")
                }.getOrDefault("").replace(apiKey, "***").take(300)
                error(describe(code) + if (detail.isEmpty()) "" else "\nGoogle বলছে: $detail")
            }
            val json = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
            val parts = json.getJSONArray("candidates").getJSONObject(0)
                .getJSONObject("content").getJSONArray("parts")
            val text = (0 until parts.length())
                .map { parts.getJSONObject(it) }
                .filterNot { it.optBoolean("thought") }
                .joinToString("") { it.optString("text") }
                .replace("*", "")
                .trim()
            if (text.isEmpty()) error("AI কোনো উত্তর দেয়নি।")
            text
        } finally {
            connection.disconnect()
        }
    }

    private fun describe(code: Int) = when (code) {
        400, 401, 403 -> "API Key ঠিক নেই বা অনুমতি নেই (কোড $code)। Settings দেখুন।"
        404 -> "এই AI Model পাওয়া যায়নি (কোড 404)। Settings-এ Model-এর নাম দেখুন।"
        429 -> "বিনামূল্যের সীমা আপাতত শেষ। কিছুক্ষণ পরে চেষ্টা করুন।"
        else -> "AI সার্ভারে সমস্যা (কোড $code)।"
    }
}
