package com.motaagent.mota

import android.content.Context
import android.os.Handler
import android.os.Looper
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
            onProblem("ফোনের Text-to-Speech চালু করা যায়নি।")
            return
        }
        val locale = listOf(Locale("bn", "BD"), Locale("bn", "IN"))
            .firstOrNull { engine.isLanguageAvailable(it) >= TextToSpeech.LANG_AVAILABLE }
        if (locale == null) {
            onProblem("ফোনে বাংলা কণ্ঠ পাওয়া যায়নি।")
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
        voices = if (useChosen) chosen else all
        numbers = if (useChosen) CHOSEN_NUMBERS else (1..all.size).toList()
        (voices.firstOrNull { it.name == store.voiceName } ?: voices.firstOrNull())?.let { engine.voice = it }

        ready = true
        onReady(label())
    }

    private fun report(id: String?, speaking: Boolean) {
        main.post { if (id == utterance.toString()) onSpeaking(speaking) }
    }

    /** Returns false when nothing will be spoken. */
    fun speak(text: String): Boolean {
        if (!ready) return false
        utterance++
        // Text without Bengali letters is read with an English voice.
        tts?.let { engine ->
            if (text.none { it in '\u0980'..'\u09FF' }) {
                engine.language = Locale.US
            } else if (engine.voice?.locale?.language != "bn") {
                engine.language = Locale("bn", "BD")
                (voices.firstOrNull { it.name == store.voiceName } ?: voices.firstOrNull())?.let { engine.voice = it }
            }
        }
        return tts?.speak(text.take(3900), TextToSpeech.QUEUE_FLUSH, null, utterance.toString()) == TextToSpeech.SUCCESS
    }

    fun nextVoice(): String {
        val engine = tts ?: return ""
        if (voices.size < 2) return "এই ফোনে আর কোনো বাংলা কণ্ঠ নেই।"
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
        val net = if (voice.isNetworkConnectionRequired) " (ইন্টারনেট লাগবে)" else ""
        return "কণ্ঠ নম্বর ${numbers[index]}$net"
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        tts?.shutdown()
    }
}
