package com.motaagent.mota

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** One saved API key. An empty url means Google Gemini. */
data class Account(
    val name: String,
    val company: String,
    val key: String,
    val url: String,
    val model: String,
    val imageModel: String = model
)

/** Recognises keys, tests them, and answers with the first saved key that works. */
object Ai {
    class Provider(val company: String, val url: String, val model: String = "", val imageModel: String = model)

    /**
     * Recognises a key by how it starts. A key is only ever sent to the company it belongs to,
     * so unknown keys are not tried against several companies.
     */
    fun detect(key: String): Provider? = when {
        key.startsWith("gsk_") ->
            Provider("Groq", "https://api.groq.com/openai/v1", "openai/gpt-oss-120b", "qwen/qwen3.8-27b")
        key.startsWith("AIza") || key.startsWith("AQ.") -> Provider("Gemini", "", "gemini-3.5-flash-lite")
        key.startsWith("sk-or-") -> Provider("OpenRouter", "https://openrouter.ai/api/v1", "openrouter/free")
        key.startsWith("sk-ant-") -> Provider("Anthropic", "https://api.anthropic.com/v1")
        key.startsWith("sk-proj-") || key.startsWith("sk-svcacct-") -> Provider("OpenAI", "https://api.openai.com/v1")
        key.startsWith("xai-") -> Provider("xAI", "https://api.x.ai/v1")
        key.startsWith("csk-") -> Provider("Cerebras", "https://api.cerebras.ai/v1")
        key.startsWith("nvapi-") -> Provider("NVIDIA", "https://integrate.api.nvidia.com/v1")
        key.startsWith("hf_") -> Provider("Hugging Face", "https://router.huggingface.co/v1")
        key.startsWith("pplx-") -> Provider("Perplexity", "https://api.perplexity.ai", "sonar")
        else -> null
    }

    /** Companies asked, only with the user's permission, about a key that does not show its owner. */
    val searched = listOf(
        Provider("OpenAI", "https://api.openai.com/v1"),
        Provider("DeepSeek", "https://api.deepseek.com"),
        Provider("Mistral", "https://api.mistral.ai/v1"),
        Provider("Together", "https://api.together.xyz/v1"),
        Provider("Moonshot", "https://api.moonshot.ai/v1")
    )

    private fun find(key: String): Provider = searched.firstOrNull { runCatching { modelsOf(it, key) }.isSuccess }
        ?: error(tr("কোনো পরিচিত কোম্পানি এই কী গ্রহণ করেনি।", "No known company accepted this key."))

    private fun modelsOf(provider: Provider, key: String): List<String> {
        val connection = URL(provider.url + "/models").openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 15000
            connection.readTimeout = 30000
            connection.setRequestProperty("Authorization", "Bearer $key")
            connection.setRequestProperty("User-Agent", "MOTA-Android")
            if (provider.company == "Anthropic") {
                connection.setRequestProperty("x-api-key", key)
                connection.setRequestProperty("anthropic-version", "2023-06-01")
            }
            if (connection.responseCode != 200) throw connection.failure(provider.company, key)
            val body = connection.inputStream.bufferedReader().use { it.readText() }.trim()
            val data = if (body.startsWith("[")) org.json.JSONArray(body) else JSONObject(body).getJSONArray("data")
            val other = Regex("embed|whisper|tts|image|audio|moderation|guard|rerank|dall|transcri|realtime|video")
            val small = Regex("mini|flash|small|instant|haiku|free")
            return (0 until data.length())
                .map { data.getJSONObject(it).getString("id") }
                .filterNot { other.containsMatchIn(it.lowercase()) }
                .sortedBy { if (small.containsMatchIn(it.lowercase())) 0 else 1 }
        } finally {
            connection.disconnect()
        }
    }

    /** Sends a tiny test message; the key is returned only if it really works. Call off the main thread. */
    fun connect(name: String, key: String): Result<Account> = runCatching {
        val provider = detect(key) ?: find(key)
        val models = if (provider.model.isNotEmpty()) listOf(provider.model) else modelsOf(provider, key).take(3)
        check(models.isNotEmpty()) { tr("কোনো চ্যাট মডেল পাওয়া যায়নি।", "No chat model was found.") }

        var problem: Throwable? = null
        for (model in models) {
            val account = Account(
                name.ifBlank { provider.company }, provider.company, key, provider.url, model,
                provider.imageModel.ifEmpty { model }
            )
            try {
                send(account, listOf(Message(true, "hi", ai = true)), emptyList(), emptyList())
                return@runCatching account
            } catch (error: HttpError) {
                // A limit that is used up still proves that the key is real.
                if (error.code == 429) return@runCatching account
                problem = error
            }
        }
        throw problem!!
    }

    private fun send(account: Account, history: List<Message>, memories: List<String>, files: List<Attachment>, tools: String = "") =
        if (account.url.isEmpty()) {
            Gemini.reply(account, history, memories, files, tools)
        } else {
            OpenAiCompatible.reply(account, Gemini.persona(memories, tools), history, files)
        }

    /** Tries the keys from top to bottom, so a used-up key does not stop the chat. */
    fun reply(
        accounts: List<Account>,
        history: List<Message>,
        memories: List<String> = emptyList(),
        files: List<Attachment> = emptyList(),
        tools: String = ""
    ): Result<String> {
        var first: Result<String>? = null
        for (account in accounts) {
            val result = runCatching { send(account, history, memories, files, tools) }
            if (result.isSuccess) return result
            if (first == null) first = result
        }
        return first ?: Result.failure(IllegalStateException(tr("কোনো এপিআই কী নেই।", "No API key.")))
    }
}
