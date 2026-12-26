package com.motaagent.mota

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Background = Color(0xFF050B14)
private val Cyan = Color(0xFF00E5FF)

private val MotaColors = darkColorScheme(
    primary = Cyan,
    onPrimary = Background,
    secondary = Color(0xFF2979FF),
    background = Background,
    surface = Color(0xFF0D1826),
    onBackground = Color.White,
    onSurface = Color.White
)

private enum class Screen { HOME, HISTORY, SETTINGS }

@Composable
fun MotaApp(assistant: Assistant, onMic: () -> Unit, onWakeWord: (Boolean) -> Unit, onVoiceSettings: () -> Unit) {
    var screen by rememberSaveable { mutableStateOf(Screen.HOME) }
    MaterialTheme(colorScheme = MotaColors) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Background)
                .safeDrawingPadding()
                .imePadding()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BackHandler(enabled = screen != Screen.HOME) { screen = Screen.HOME }
            Text("MOTA", color = Cyan, fontSize = 32.sp, fontWeight = FontWeight.Bold)
            Row {
                if (screen == Screen.HOME) {
                    TextButton(onClick = { screen = Screen.HISTORY }) { Text("History") }
                    TextButton(onClick = { screen = Screen.SETTINGS }) { Text("Settings") }
                } else {
                    TextButton(onClick = { screen = Screen.HOME }) { Text("← ফিরে যান") }
                }
            }
            when (screen) {
                Screen.HOME -> Home(assistant, onMic, Modifier.weight(1f))
                Screen.HISTORY -> History(assistant, Modifier.weight(1f))
                Screen.SETTINGS -> SettingsPanel(assistant, onWakeWord, onVoiceSettings, Modifier.weight(1f))
            }
        }
        assistant.pending?.let { pending ->
            AlertDialog(
                onDismissRequest = { assistant.confirm(false) },
                title = { Text("অনুমতি দিন") },
                text = { Text(pending.question) },
                confirmButton = { Button(onClick = { assistant.confirm(true) }) { Text("হ্যাঁ") } },
                dismissButton = { TextButton(onClick = { assistant.confirm(false) }) { Text("না") } }
            )
        }
    }
}

@Composable
private fun Home(assistant: Assistant, onMic: () -> Unit, modifier: Modifier) {
    var typed by rememberSaveable { mutableStateOf("") }
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        VoiceOrb(assistant.mode, size = 130.dp)
        Text(assistant.status, color = Color.LightGray, fontSize = 13.sp)
        Chat(assistant.messages, Modifier.weight(1f))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = assistant::changeLanguage) {
                Text(if (assistant.language == "bn-BD") "বাংলা" else "English")
            }
            Spacer(Modifier.width(16.dp))
            Button(onClick = onMic, shape = CircleShape, modifier = Modifier.size(68.dp)) {
                Text("🎤", fontSize = 24.sp)
            }
            Spacer(Modifier.width(16.dp))
            OutlinedButton(onClick = { assistant.speaker.stop() }) { Text("থামো") }
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = typed,
                onValueChange = { typed = it },
                placeholder = { Text("অথবা এখানে লিখুন") },
                modifier = Modifier.weight(1f),
                maxLines = 3
            )
            Spacer(Modifier.width(8.dp))
            Button(
                enabled = typed.isNotBlank() && assistant.mode != Mode.THINKING,
                onClick = {
                    assistant.handle(typed)
                    typed = ""
                }
            ) { Text("পাঠাও") }
        }
    }
}

@Composable
private fun Chat(messages: List<Message>, modifier: Modifier) {
    val state = rememberLazyListState()
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) state.scrollToItem(messages.lastIndex)
    }
    LazyColumn(modifier.fillMaxWidth().padding(vertical = 8.dp), state = state) {
        if (messages.isEmpty()) {
            item { Text(INTRO, color = Color.White, fontSize = 17.sp) }
        }
        items(messages) { message ->
            Column(
                Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalAlignment = if (message.fromUser) Alignment.End else Alignment.Start
            ) {
                Text(
                    message.text,
                    color = Color.White,
                    modifier = Modifier
                        .background(
                            if (message.fromUser) Color(0xFF17396B) else Color(0xFF0D1F2D),
                            RoundedCornerShape(14.dp)
                        )
                        .padding(12.dp)
                )
            }
        }
    }
}

@Composable
private fun History(assistant: Assistant, modifier: Modifier) {
    var confirming by remember { mutableStateOf(false) }
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Chat(assistant.messages, Modifier.weight(1f))
        OutlinedButton(onClick = { confirming = true }, enabled = assistant.messages.isNotEmpty()) {
            Text("History মুছে ফেলুন")
        }
    }
    if (confirming) {
        AlertDialog(
            onDismissRequest = { confirming = false },
            text = { Text("সব কথোপকথন মুছে ফেলব? এটি ফেরত আনা যাবে না।") },
            confirmButton = {
                Button(onClick = {
                    assistant.clearHistory()
                    confirming = false
                }) { Text("মুছুন") }
            },
            dismissButton = { TextButton(onClick = { confirming = false }) { Text("না") } }
        )
    }
}

@Composable
private fun SettingsPanel(
    assistant: Assistant,
    onWakeWord: (Boolean) -> Unit,
    onVoiceSettings: () -> Unit,
    modifier: Modifier
) {
    var key by remember { mutableStateOf(assistant.store.apiKey) }
    var model by remember { mutableStateOf(assistant.store.model) }
    var saved by remember { mutableStateOf("") }
    Column(modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
        Text("AI (Gemini)", color = Cyan, fontWeight = FontWeight.Bold)
        Text(
            "Key শুধু এই ফোনে থাকে। বিনামূল্যের Tier-এ আপনার প্রশ্ন ও উত্তর Google দেখতে ও ব্যবহার করতে পারে, " +
                "তাই গোপন তথ্য লিখবেন না।",
            fontSize = 13.sp, color = Color.LightGray
        )
        OutlinedTextField(
            value = key,
            onValueChange = { key = it },
            label = { Text("API Key") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = model,
            onValueChange = { model = it },
            label = { Text("Model") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Button(onClick = {
            assistant.store.apiKey = key
            assistant.store.model = model
            saved = "সংরক্ষণ করা হলো।"
        }) { Text("Save") }
        Text(saved, color = Cyan, fontSize = 13.sp)

        Spacer(Modifier.height(16.dp))
        Text("Wake Word: Hey MOTA / ওই মোটা", color = Cyan, fontWeight = FontWeight.Bold)
        Text(
            "শুধু App পর্দায় খোলা থাকলে কাজ করে। বারবার beep শব্দ হতে পারে, Battery ও Data বেশি লাগে।",
            fontSize = 13.sp, color = Color.LightGray
        )
        Switch(checked = assistant.wakeWord, onCheckedChange = onWakeWord)

        Spacer(Modifier.height(16.dp))
        Text("কণ্ঠ", color = Cyan, fontWeight = FontWeight.Bold)
        Row {
            OutlinedButton(onClick = {
                assistant.status = assistant.speaker.nextVoice()
                assistant.speaker.speak(INTRO)
            }) { Text("কণ্ঠ বদলাও") }
            Spacer(Modifier.width(8.dp))
            OutlinedButton(onClick = onVoiceSettings) { Text("কণ্ঠের Settings") }
        }
        Text(assistant.status, fontSize = 13.sp, color = Color.LightGray)
    }
}
