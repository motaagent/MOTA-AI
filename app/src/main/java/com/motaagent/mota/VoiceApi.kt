package com.motaagent.mota

import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Speech made by an online service, with the user's own key. Call off the main thread. */
object VoiceApi {
    private const val ELEVEN = "https://api.elevenlabs.io"

    /** Voice services all work differently, so only these can be used. */
    fun detect(key: String): String? = when {
        key.startsWith("sk_") -> "ElevenLabs"
        key.startsWith("AIza") || key.startsWith("AQ.") -> "Gemini"
        key.startsWith("sk-proj-") || key.startsWith("sk-svcacct-") -> "OpenAI"
        else -> null
    }

    /** The key is saved only if it can really make sound. */
    fun connect(name: String, key: String): Result<Account> = runCatching {
        val company = checkNotNull(detect(key)) {
            tr("ভয়েসের জন্য শুধু ElevenLabs, Gemini বা OpenAI-এর কী চলে।", "Voice works with ElevenLabs, Gemini or OpenAI keys only.")
        }
        // For voice accounts "model" holds the voice.
        val voice = when (company) {
            "ElevenLabs" -> femaleVoice(key)
            "Gemini" -> "Kore"
            else -> "nova"
        }
        val account = Account(name.ifBlank { company }, company, key, "", voice)
        try {
            speech(account, "Hello")
        } catch (error: HttpError) {
            if (error.code != 429) throw error
        }
        account
    }

    private fun open(address: String, header: String, value: String): HttpURLConnection {
        val connection = URL(address).openConnection() as HttpURLConnection
        connection.connectTimeout = 10000
        connection.readTimeout = 30000
        connection.setRequestProperty(header, value)
        return connection
    }

    private fun femaleVoice(key: String): String {
        val connection = open("$ELEVEN/v1/voices", "xi-api-key", key)
        try {
            if (connection.responseCode != 200) throw connection.failure("ElevenLabs", key)
            val voices = JSONObject(connection.inputStream.bufferedReader().use { it.readText() }).getJSONArray("voices")
            val all = (0 until voices.length()).map { voices.getJSONObject(it) }
            check(all.isNotEmpty()) { tr("কোনো কণ্ঠ পাওয়া যায়নি।", "No voice was found.") }
            val female = all.firstOrNull { it.optJSONObject("labels")?.optString("gender") == "female" }
            return (female ?: all.first()).getString("voice_id")
        } finally {
            connection.disconnect()
        }
    }

    private fun post(connection: HttpURLConnection, account: Account, body: JSONObject): ByteArray {
        try {
            connection.requestMethod = "POST"
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            connection.outputStream.use { it.write(body.toString().toByteArray()) }
            if (connection.responseCode != 200) throw connection.failure(account.company, account.key)
            return connection.inputStream.use { it.readBytes() }
        } finally {
            connection.disconnect()
        }
    }

    /** Returns a sound file (MP3 or WAV). */
    fun speech(account: Account, text: String): ByteArray = when (account.company) {
        "ElevenLabs" -> post(
            open("$ELEVEN/v1/text-to-speech/${account.model}", "xi-api-key", account.key), account,
            JSONObject().put("text", text).put("model_id", "eleven_v3")
        )
        "OpenAI" -> post(
            open("https://api.openai.com/v1/audio/speech", "Authorization", "Bearer ${account.key}"), account,
            JSONObject().put("model", "gpt-4o-mini-tts").put("voice", account.model).put("input", text)
        )
        else -> {
            val parts = JSONArray().put(JSONObject().put("text", text))
            val config = JSONObject().put("responseModalities", JSONArray().put("AUDIO"))
                .put("speechConfig", JSONObject().put("voiceConfig", JSONObject().put("voice", account.model)))
            val json = JSONObject(String(post(
                open("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.8-flash-lite-tts:generateContent",
                    "x-goog-api-key", account.key), account,
                JSONObject().put("contents", JSONArray().put(JSONObject().put("parts", parts)))
                    .put("generationConfig", config)
            )))
            val data = json.getJSONArray("candidates").getJSONObject(0).getJSONObject("content")
                .getJSONArray("parts").getJSONObject(0).getJSONObject("inlineData").getString("data")
            val sound = Base64.decode(data, Base64.DEFAULT)
            if (String(sound.copyOf(4)) == "RIFF") sound else wav(sound)
        }
    }

    /** Adds the header a player needs to bare 24 kHz, 16-bit mono sound. */
    private fun wav(pcm: ByteArray): ByteArray {
        val header = java.nio.ByteBuffer.allocate(44).order(java.nio.ByteOrder.LITTLE_ENDIAN)
        header.put("RIFF".toByteArray()).putInt(36 + pcm.size).put("WAVEfmt ".toByteArray())
        header.putInt(16).putShort(1).putShort(1).putInt(24000).putInt(48000).putShort(2).putShort(16)
        header.put("data".toByteArray()).putInt(pcm.size)
        return header.array() + pcm
    }
}
