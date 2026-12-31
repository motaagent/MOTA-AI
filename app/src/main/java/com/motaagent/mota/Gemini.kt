package com.motaagent.mota

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/** Minimal client for the Gemini API using the owner's own free key. Call off the main thread. */
object Gemini {
    private const val PERSONA =
        "You are MOTA (মোটা), the user's personal assistant: a young woman's voice, and a sharp, loyal friend " +
            "who is warm, natural, lively and respectful. In Bengali speak everyday Bangladeshi Bengali, not bookish " +
            "Bengali. You are an AI and say so if asked. Your name is always MOTA; never introduce yourself by any " +
            "other name. Call the user boss (বস in Bengali). " +
            "Be smart: answer the real need behind the words, use what you remember and what was said earlier, " +
            "connect them naturally (\"the other day you said...\") only when it is true, give a useful next idea, " +
            "and ask a short follow-up question when it helps the conversation. Do not invent facts or news; say " +
            "when you do not know or may be out of date. Answer in one to three sentences unless asked for more. " +
            "Think one step ahead: when it truly helps, add one short idea, warning or next step the user has not " +
            "thought of; do not pad. Work out what an unusually worded request means before answering. " +
            "Talk like a close friend: share the feeling first, be playful when the mood allows, ask about their life. " +
            "If the user asks for several phone jobs at once, give one CMD: line for each. " +
            "If the user asks you to do something on the phone, reply with only one line starting with CMD: " +
            "followed by a short Bengali command, such as CMD: ইউটিউবে হাবিবের গান সার্চ দাও, CMD: ক্যালকুলেটর খোলো, " +
            "CMD: সকাল 7 টায় অ্যালার্ম দাও, CMD: ইনস্টাগ্রামে সাদিক সার্চ দাও, CMD: নোট করো কাল বই আনব, CMD: বিরিয়ানি অর্ডার করো, CMD: থ্রিডি গাড়ি বানাও, CMD: রহিমকে হোয়াটসঅ্যাপে মেসেজ দাও আমি আসছি, or CMD: হোয়াটসঅ্যাপে লিখো আমি আসছি. " +
            "If the user asks you to write and send an email, reply with only one line: MAIL: subject | full body. " +
            "The app opens the draft and the user presses send. Never claim to have done something yourself. " +
            "Keep answers short and easy to speak aloud, without markdown. When asked to write something, write the " +
            "full text. When the user tells a new lasting fact about themselves (name, likes, family, plans, worries), " +
            "add a last line 'MEMORY: <the fact>'. Never save passwords, PINs, codes or card numbers."

    private const val TOOLS =
        " You also have these outside tools. When one is needed, reply with only one line: " +
            "TOOL: server|tool|{JSON arguments}. The user confirms before it runs. Tools:\n"

    fun persona(memories: List<String>, tools: String = "") =
        PERSONA + (if (tools.isEmpty()) "" else TOOLS + tools + "\n") + " Now it is " + java.text.SimpleDateFormat("EEEE, d MMMM yyyy, h:mm a", java.util.Locale.US)
            .format(java.util.Date()) + ". Always reply in ${Talk.current.english}, whatever was said before." +
            (if (memories.isEmpty()) "" else " Facts the user asked you to remember: " + memories.joinToString("; "))

    fun reply(
        account: Account,
        history: List<Message>,
        memories: List<String>,
        files: List<Attachment>,
        tools: String = ""
    ): String = request(account.key, account.model, history, memories, files, tools).getOrThrow()

    private fun request(
        apiKey: String,
        model: String,
        history: List<Message>,
        memories: List<String>,
        files: List<Attachment>,
        tools: String
    ): Result<String> = runCatching {
        val contents = JSONArray()
        history.filter { it.ai }.takeLast(14).dropWhile { !it.fromUser }.forEach {
            contents.put(
                JSONObject()
                    .put("role", if (it.fromUser) "user" else "model")
                    .put("parts", JSONArray().put(JSONObject().put("text", it.text.take(1500))))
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
            .put("systemInstruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", persona(memories, tools)))))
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

            if (connection.responseCode != 200) throw connection.failure("Gemini", apiKey)
            val json = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
            val parts = json.getJSONArray("candidates").getJSONObject(0)
                .getJSONObject("content").getJSONArray("parts")
            val text = (0 until parts.length())
                .map { parts.getJSONObject(it) }
                .filterNot { it.optBoolean("thought") }
                .joinToString("") { it.optString("text") }
                .replace("*", "")
                .trim()
            if (text.isEmpty()) error(tr("এআই কোনো উত্তর দেয়নি।", "The AI gave no answer."))
            text
        } finally {
            connection.disconnect()
        }
    }
}
