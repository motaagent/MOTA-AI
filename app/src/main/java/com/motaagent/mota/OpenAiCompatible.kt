package com.motaagent.mota

import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** A refusal from an AI server, with its HTTP code. */
class HttpError(val code: Int, message: String) : IllegalStateException(message)

/** Turns a failed connection into a readable error that never contains the key. */
fun HttpURLConnection.failure(company: String, apiKey: String): HttpError {
    val code = responseCode
    val detail = runCatching {
        val raw = errorStream.bufferedReader().use { it.readText() }
        JSONObject(raw).getJSONObject("error").getString("message")
    }.getOrDefault("").replace(apiKey, "***").take(300)
    val reason = when (code) {
        400, 401, 403 -> tr("$company কী গ্রহণ করেনি (কোড $code)।", "$company refused the key (code $code).")
        404 -> tr("$company-এ ঠিকানা বা মডেল পাওয়া যায়নি (কোড 404)।", "$company: address or model not found (404).")
        429 -> tr("$company-এর সীমা আপাতত শেষ।", "$company limit reached for now.")
        else -> tr("$company সার্ভারে সমস্যা (কোড $code)।", "$company server problem (code $code).")
    }
    return HttpError(code, if (detail.isEmpty()) reason else "$reason\n$detail")
}

/** Client for every service that follows the OpenAI chat format. Call off the main thread. */
object OpenAiCompatible {
    fun reply(account: Account, persona: String, history: List<Message>, files: List<Attachment>): String {
        check(files.none { it.mime == "application/pdf" }) {
            tr("এই এআই দিয়ে পিডিএফ পড়া যায় না। ছবি বা লেখার ফাইল দিন।", "This AI cannot read PDF. Send a photo or text file.")
        }
        val images = files.filter { it.mime.startsWith("image/") }.take(3)

        // Free plans allow few words per minute, so only the latest turns are sent.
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
            messages.put(JSONObject().put("role", if (turn.fromUser) "user" else "assistant").put("content", content))
        }
        val body = JSONObject()
            .put("model", if (images.isEmpty()) account.model else account.imageModel)
            .put("messages", messages)

        val connection = URL(account.url + "/chat/completions").openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "POST"
            connection.connectTimeout = 15000
            connection.readTimeout = 45000
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            connection.setRequestProperty("Authorization", "Bearer ${account.key}")
            connection.setRequestProperty("User-Agent", "MOTA-Android")
            connection.outputStream.use { it.write(body.toString().toByteArray()) }

            if (connection.responseCode != 200) throw connection.failure(account.company, account.key)
            val json = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
            val text = json.getJSONArray("choices").getJSONObject(0).getJSONObject("message")
                .optString("content")
                .replace(Regex("(?s)<think>.*?</think>"), "")
                .replace("*", "")
                .trim()
            check(text.isNotEmpty()) { tr("এআই কোনো উত্তর দেয়নি।", "The AI gave no answer.") }
            return text
        } finally {
            connection.disconnect()
        }
    }
}
