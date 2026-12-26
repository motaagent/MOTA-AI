package com.motaagent.mota

import android.content.Intent
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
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

class MainActivity : ComponentActivity() {
    private var tts: TextToSpeech? = null
    private var voices: List<Voice> = emptyList()
    private var ready by mutableStateOf(false)
    private var status by mutableStateOf("কণ্ঠ প্রস্তুত হচ্ছে...")

    private val prefs by lazy { getSharedPreferences("mota", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HomeScreen(
                ready = ready,
                status = status,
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

        voices = runCatching { engine.voices.orEmpty().toList() }
            .getOrDefault(emptyList())
            .filter { it.locale.language == "bn" }
            .filterNot { TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED in it.features }
            .sortedBy { it.name }

        val saved = prefs.getString(PREF_VOICE, null)
        voices.firstOrNull { it.name == saved }?.let { engine.voice = it }

        ready = true
        status = if (voices.size > 1) "বাংলা কণ্ঠ: ${voices.size}টি" else ""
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
        val net = if (voice.isNetworkConnectionRequired) " (ইন্টারনেট লাগবে)" else ""
        status = "কণ্ঠ ${index + 1}/${voices.size}$net"
        speakIntro()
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
    onSpeak: () -> Unit,
    onChangeVoice: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050B14))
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
        Spacer(Modifier.height(24.dp))
        Text(
            text = INTRO,
            color = Color.White,
            fontSize = 18.sp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(32.dp))
        Button(onClick = onSpeak, enabled = ready) { Text("আবার বলো") }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = onChangeVoice, enabled = ready) { Text("কণ্ঠ বদলাও") }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = onOpenSettings) { Text("কণ্ঠের Settings") }
        Spacer(Modifier.height(16.dp))
        Text(text = status, color = Color.LightGray, fontSize = 14.sp, textAlign = TextAlign.Center)
    }
}
