package com.motaagent.mota

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.media.MediaPlayer
import java.io.File
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import java.util.Locale

// Voices the owner picked by ear: numbers 4 and 8 in the name-sorted list.
private val CHOSEN_NUMBERS = listOf(4, 8)

/** Bengali text-to-speech. All callbacks arrive on the main thread. */
class Speaker(
    private val context: Context,
    private val store: Store,
    private val onReady: (String) -> Unit,
    private val onProblem: (String) -> Unit,
    private val onSpeaking: (Boolean) -> Unit
) {
    private val main = Handler(Looper.getMainLooper())
    private var tts: TextToSpeech? = null
    private var voices: List<Voice> = emptyList()
    private var numbers: List<Int> = emptyList()
    private var utterance = 0
    var ready = false
        private set

    fun start() {
        tts?.shutdown()
        tts = TextToSpeech(context) { result -> main.post { setUp(result) } }
    }

    private fun setUp(result: Int) {
        val engine = tts
        if (result != TextToSpeech.SUCCESS || engine == null) {
            onProblem(tr("ফোনের কথা বলার ইঞ্জিন চালু করা যায়নি।", "Text-to-speech could not start."))
            return
        }
        val locale = listOf(Locale("bn", "BD"), Locale("bn", "IN"))
            .firstOrNull { engine.isLanguageAvailable(it) >= TextToSpeech.LANG_AVAILABLE }
        if (locale == null) {
            onProblem(tr("ফোনে বাংলা কণ্ঠ পাওয়া যায়নি।", "No Bengali voice on this phone."))
            return
        }
        engine.language = locale
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) = report(utteranceId, true)
            override fun onDone(utteranceId: String?) = report(utteranceId, false)
            override fun onStop(utteranceId: String?, interrupted: Boolean) = report(utteranceId, false)
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) = report(utteranceId, false)
        })

        val all = runCatching { engine.voices.orEmpty().toList() }
            .getOrDefault(emptyList())
            .filter { it.locale.language == "bn" }
            .filterNot { TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED in it.features }
            .sortedBy { it.name }
        // Phones with fewer voices keep the full list.
        val chosen = CHOSEN_NUMBERS.mapNotNull { all.getOrNull(it - 1) }
        val useChosen = chosen.size == CHOSEN_NUMBERS.size
        val base = if (useChosen) chosen else all
        val indian = all.filter { it.locale.country == "IN" && it !in base }
        voices = base + indian
        numbers = (if (useChosen) CHOSEN_NUMBERS else (1..all.size).toList()) + indian.map { all.indexOf(it) + 1 }
        (voices.firstOrNull { it.name == store.voiceName } ?: voices.firstOrNull())?.let { engine.voice = it }

        ready = true
        onReady(label())
    }

    private fun report(id: String?, speaking: Boolean) {
        main.post { if (id == utterance.toString()) onSpeaking(speaking) }
    }

    private val offline = OfflineVoice(context)

    fun retryOffline(name: String) = offline.retry(name)

    /** Speaks with an offline voice; false if the text is not Bengali. */
    fun speakOffline(text: String, name: String): Boolean {
        if (text.none { it in '\u0980'..'\u09FF' }) return false
        stop()
        val mine = utterance
        offline.speak(
            text.take(1500), name,
            onStart = { if (mine == utterance) onSpeaking(true) },
            onDone = { if (mine == utterance) onSpeaking(false) },
            onFail = {
                if (mine == utterance) {
                    onProblem(tr("অফলাইন কণ্ঠ চলেনি: ", "Offline voice failed: ") + it)
                    if (!ready || !speakOnPhone(text)) onSpeaking(false)
                }
            }
        )
        return true
    }

    /** Returns false when nothing will be spoken. */
    fun speak(text: String): Boolean {
        stop()
        val account = store.voiceAccounts
        if (store.apiVoice && account.isNotEmpty()) {
            speakOnline(account, text)
            return true
        }
        if (store.ownVoice.isNotEmpty() && speakOffline(text, store.ownVoice)) return true
        return ready && speakOnPhone(text)
    }

    private var player: MediaPlayer? = null
    private var fetching = false

    /** Tries the voice keys from the top; the phone's own voice is used if none works. */
    private fun speakOnline(accounts: List<Account>, text: String) {
        val mine = utterance
        fetching = true
        Thread {
            var problem = ""
            val sound = accounts.firstNotNullOfOrNull { account ->
                runCatching { VoiceApi.speech(account, text.take(1500)) }
                    .onFailure { problem = it.message.orEmpty() }.getOrNull()
            }
            main.post {
                if (mine != utterance) return@post
                fetching = false
                if (sound != null && play(sound, mine)) return@post
                onProblem(tr("এপিআই কণ্ঠ চলেনি, ফোনের কণ্ঠে বলছি। ", "The API voice failed, using the phone voice. ") + problem)
                if (!speakOnPhone(text)) onSpeaking(false)
            }
        }.start()
    }

    private fun play(sound: ByteArray, mine: Int): Boolean = runCatching {
        val file = File(context.cacheDir, "voice")
        file.writeBytes(sound)
        player = MediaPlayer().apply {
            setDataSource(file.path)
            setOnCompletionListener { if (mine == utterance) onSpeaking(false) }
            prepare()
            start()
        }
        onSpeaking(true)
    }.isSuccess

    fun speakPhone(text: String) {
        stop()
        speakOnPhone(text)
    }

    private fun speakOnPhone(text: String): Boolean {
        if (!ready) return false
        // Choose the voice language from the letters in the text.
        tts?.let { engine ->
            val locale = when {
                text.any { it in '\u0980'..'\u09FF' } -> Locale("bn", "BD")
                text.any { it in '\u0900'..'\u097F' } -> Locale("hi", "IN")
                text.any { it in '\u0600'..'\u06FF' } -> Locale("ur", "PK")
                else -> Locale.US
            }
            if (engine.voice?.locale?.language != locale.language) {
                if (engine.isLanguageAvailable(locale) < TextToSpeech.LANG_AVAILABLE) {
                    onProblem(tr("এই ভাষার কণ্ঠ ফোনে নেই: ", "No voice on this phone for ") + locale.displayLanguage)
                    return false
                }
                engine.language = locale
                if (locale.language == "bn") {
                    (voices.firstOrNull { it.name == store.voiceName } ?: voices.firstOrNull())?.let { engine.voice = it }
                }
            }
        }
        return tts?.speak(text.take(3900), TextToSpeech.QUEUE_FLUSH, null, utterance.toString()) == TextToSpeech.SUCCESS
    }

    fun nextVoice(): String {
        val engine = tts ?: return ""
        if (voices.size < 2) return tr("এই ফোনে আর কোনো বাংলা কণ্ঠ নেই।", "No other Bengali voice on this phone.")
        val current = voices.indexOfFirst { it.name == engine.voice?.name }
        val voice = voices[(current + 1) % voices.size]
        engine.voice = voice
        store.voiceName = voice.name
        return label()
    }

    private fun label(): String {
        val voice = tts?.voice ?: return ""
        val index = voices.indexOfFirst { it.name == voice.name }
        if (index < 0) return ""
        val net = if (voice.isNetworkConnectionRequired) tr(" (ইন্টারনেট লাগবে)", " (needs internet)") else ""
        val indian = if (voice.locale.country == "IN") tr(" (ভারতীয়)", " (Indian)") else ""
        return tr("কণ্ঠ নম্বর ", "Voice ") + numbers[index] + indian + net
    }

    private val louder = Runnable { volume(1f) }

    private fun volume(level: Float) {
        offline.volume = level
        runCatching { player?.setVolume(level, level) }
    }

    /** Softer for a moment, while someone else seems to be talking. */
    fun duck() {
        main.removeCallbacks(louder)
        volume(0.3f)
        main.postDelayed(louder, 1800)
    }

    val speaking get() = offline.speaking || fetching || runCatching { player?.isPlaying == true }.getOrDefault(false) || tts?.isSpeaking == true

    fun stop() {
        main.removeCallbacks(louder)
        offline.volume = 1f
        utterance++
        fetching = false
        offline.stop()
        runCatching { player?.release() }
        player = null
        tts?.stop()
    }

    fun shutdown() {
        stop()
        tts?.shutdown()
    }
}
