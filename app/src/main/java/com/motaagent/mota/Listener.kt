package com.motaagent.mota

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer

/**
 * Wraps the phone's speech recogniser. Use from the main thread only.
 * The recogniser is reused between sentences so that less speech is lost while restarting.
 */
class Listener(private val context: Context) {
    private var recognizer: SpeechRecognizer? = null
    private var session = 0
    private var active = false

    fun available() = SpeechRecognizer.isRecognitionAvailable(context)

    /** onText receives all guesses, best first. */
    fun listen(
        language: String,
        onPartial: (String) -> Unit,
        onText: (List<String>) -> Unit,
        onError: (Int) -> Unit
    ) {
        cancel()
        val mine = ++session
        val engine = recognizer ?: SpeechRecognizer.createSpeechRecognizer(context).also { recognizer = it }
        var partial = ""

        fun guesses(bundle: Bundle?) =
            bundle?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty().filter { it.isNotBlank() }

        engine.setRecognitionListener(object : RecognitionListener {
            override fun onResults(results: Bundle?) {
                if (mine != session) return
                active = false
                val all = guesses(results).ifEmpty { listOf(partial).filter { it.isNotBlank() } }
                if (all.isEmpty()) onError(SpeechRecognizer.ERROR_NO_MATCH) else onText(all)
            }

            override fun onError(error: Int) {
                if (mine != session) return
                active = false
                // A failed recogniser is often unusable, so start fresh next time.
                destroy()
                // Keep words that were already heard when the recogniser gives up.
                if (error == SpeechRecognizer.ERROR_NO_MATCH && partial.isNotBlank()) onText(listOf(partial))
                else onError(error)
            }

            override fun onPartialResults(partialResults: Bundle?) {
                if (mine != session) return
                val text = guesses(partialResults).firstOrNull() ?: return
                partial = text
                onPartial(text)
            }

            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        active = true
        engine.startListening(
            Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE, language)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, language)
                .putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                .putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
                // Give the speaker time to pause inside a sentence.
                .putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 1800L)
                .putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 1500L)
                .putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)
        )
    }

    fun cancel() {
        session++
        if (active) recognizer?.cancel()
        active = false
    }

    fun destroy() {
        session++
        active = false
        recognizer?.destroy()
        recognizer = null
    }
}
