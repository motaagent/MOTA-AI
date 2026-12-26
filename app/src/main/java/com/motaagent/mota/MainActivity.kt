package com.motaagent.mota

import android.content.Intent
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

private const val INTRO = "আসসালামু আলাইকুম! আমি মোটা। আপনাকে কীভাবে সাহায্য করতে পারি?"
private const val PREF_VOICE = "voice_name"
// Voices the owner picked by ear: numbers 4 and 8 in the name-sorted list.
private val CHOSEN_NUMBERS = listOf(4, 8)

class MainActivity : ComponentActivity() {
    private var tts: TextToSpeech? = null
    private var voices: List<Voice> = emptyList()
    private var numbers: List<Int> = emptyList()
    private var ready by mutableStateOf(false)
    private var status by mutableStateOf("কণ্ঠ প্রস্তুত হচ্ছে...")

    private var speaking by mutableStateOf(false)

    private val prefs by lazy { getSharedPreferences("mota", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HomeScreen(
                ready = ready,
                status = status,
                speaking = speaking,
                onMic = { status = "কথা শোনার ব্যবস্থা পরের ধাপে আসবে।" },
                onSpeak = ::speakIntro,
                onChangeVoice = ::nextVoice,
                onOpenSettings = ::openVoiceSettings
            )
        }
        startTts()
    }

    override fun onRestart() {
        super.onRestart()
        // The user may have installed a Bengali voice in Settings.
        if (!ready) startTts()
    }

    override fun onStop() {
        tts?.stop()
        super.onStop()
    }

    override fun onDestroy() {
        tts?.shutdown()
        super.onDestroy()
    }

    private fun startTts() {
        tts?.shutdown()
        tts = TextToSpeech(this) { result -> onTtsReady(result) }
    }

    private fun onTtsReady(result: Int) {
        val engine = tts
        if (result != TextToSpeech.SUCCESS || engine == null) {
            status = "ফোনের Text-to-Speech চালু করা যায়নি।"
            return
        }
        val locale = listOf(Locale("bn", "BD"), Locale("bn", "IN"))
            .firstOrNull { engine.isLanguageAvailable(it) >= TextToSpeech.LANG_AVAILABLE }
        if (locale == null) {
            status = "ফোনে বাংলা কণ্ঠ পাওয়া যায়নি।"
            return
        }
        engine.language = locale
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) { speaking = true }
            override fun onDone(utteranceId: String?) { speaking = false }
            override fun onStop(utteranceId: String?, interrupted: Boolean) { speaking = false }
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) { speaking = false }
        })

        val allVoices = runCatching { engine.voices.orEmpty().toList() }
            .getOrDefault(emptyList())
            .filter { it.locale.language == "bn" }
            .filterNot { TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED in it.features }
            .sortedBy { it.name }

        // Phones with fewer voices keep the full list.
        val chosen = CHOSEN_NUMBERS.mapNotNull { allVoices.getOrNull(it - 1) }
        val useChosen = chosen.size == CHOSEN_NUMBERS.size
        voices = if (useChosen) chosen else allVoices
        numbers = if (useChosen) CHOSEN_NUMBERS else (1..allVoices.size).toList()

        val saved = prefs.getString(PREF_VOICE, null)
        (voices.firstOrNull { it.name == saved } ?: voices.firstOrNull())
            ?.let { engine.voice = it }

        ready = true
        status = voiceLabel(engine.voice)
        speakIntro()
    }

    private fun speakIntro() {
        tts?.speak(INTRO, TextToSpeech.QUEUE_FLUSH, null, "intro")
    }

    private fun nextVoice() {
        val engine = tts ?: return
        if (voices.size < 2) {
            status = "এই ফোনে আর কোনো বাংলা কণ্ঠ নেই।"
            return
        }
        val current = voices.indexOfFirst { it.name == engine.voice?.name }
        val index = (current + 1) % voices.size
        val voice = voices[index]
        engine.voice = voice
        prefs.edit().putString(PREF_VOICE, voice.name).apply()
        status = voiceLabel(voice)
        speakIntro()
    }

    private fun voiceLabel(voice: Voice?): String {
        val index = voices.indexOfFirst { it.name == voice?.name }
        if (voice == null || index < 0) return ""
        val net = if (voice.isNetworkConnectionRequired) " (ইন্টারনেট লাগবে)" else ""
        return "কণ্ঠ নম্বর ${numbers[index]}$net"
    }

    private fun openVoiceSettings() {
        runCatching { startActivity(Intent("com.android.settings.TTS_SETTINGS")) }
            .onFailure { status = "ফোনের Settings-এ Text-to-speech খুঁজুন।" }
    }
}

@Composable
private fun HomeScreen(
    ready: Boolean,
    status: String,
    speaking: Boolean,
    onMic: () -> Unit,
    onSpeak: () -> Unit,
    onChangeVoice: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050B14))
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "MOTA",
            color = Color(0xFF00E5FF),
            fontSize = 48.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(16.dp))
        VoiceOrb(speaking = speaking)
        Spacer(Modifier.height(16.dp))
        Text(
            text = INTRO,
            color = Color.White,
            fontSize = 18.sp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(24.dp))
        Button(onClick = onMic, shape = CircleShape, modifier = Modifier.size(80.dp)) {
            Text("🎤", fontSize = 28.sp)
        }
        Spacer(Modifier.height(16.dp))
        Button(onClick = onSpeak, enabled = ready) { Text("আবার বলো") }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = onChangeVoice, enabled = ready) { Text("কণ্ঠ বদলাও") }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = onOpenSettings) { Text("কণ্ঠের Settings") }
        Spacer(Modifier.height(16.dp))
        Text(text = status, color = Color.LightGray, fontSize = 14.sp, textAlign = TextAlign.Center)
    }
}
