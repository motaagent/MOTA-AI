package com.motaagent.mota

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Matches the dark navy around the orb video.
private val Background = Color(0xFF00001E)
private val Cyan = Color(0xFF00E5FF)
private val Blue = Color(0xFF2979FF)
private val Panel = Color(0xCC07123A)

private val MotaColors = darkColorScheme(
    primary = Cyan,
    onPrimary = Background,
    secondary = Blue,
    background = Background,
    surface = Color(0xFF0A1440),
    onBackground = Color.White,
    onSurface = Color.White
)

private enum class Screen { HOME, CHAT, MEMORY, TASKS, SETTINGS }

private val CardShape = CutCornerShape(topStart = 14.dp, bottomEnd = 14.dp)

private fun Modifier.grid() = drawBehind {
    val step = 32.dp.toPx()
    val line = Color(0x222979FF)
    var x = 0f
    while (x < size.width) {
        drawLine(line, Offset(x, 0f), Offset(x, size.height))
        x += step
    }
    var y = 0f
    while (y < size.height) {
        drawLine(line, Offset(0f, y), Offset(size.width, y))
        y += step
    }
}

@Composable
private fun Panel(modifier: Modifier = Modifier, accent: Color = Blue, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier
            .background(Panel, CardShape)
            .border(1.dp, accent, CardShape)
            .padding(12.dp),
        content = content
    )
}

@Composable
fun MotaScreen(assistant: Assistant, host: Host) {
    var screen by rememberSaveable { mutableStateOf(Screen.HOME) }
    MaterialTheme(colorScheme = MotaColors) {
        CompositionLocalProvider(LocalContentColor provides Color.White) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Background)
                .grid()
                .safeDrawingPadding()
                .imePadding()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BackHandler(enabled = screen != Screen.HOME) { screen = Screen.HOME }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                if (screen != Screen.HOME) TextButton(onClick = { screen = Screen.HOME }) { Text("←") }
                Text("MOTA AI", color = Cyan, fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text(
                    if (assistant.background) "● চালু" else "○ বন্ধ",
                    color = if (assistant.background) Color(0xFF1DE9B6) else Color.Gray
                )
            }
            val body = Modifier.weight(1f)
            when (screen) {
                Screen.HOME -> Home(assistant, host, body) { screen = it }
                Screen.CHAT -> Chat(assistant, body)
                Screen.MEMORY -> Items("Memory", "বলুন: \"মনে রাখো ...\"", assistant.memories, assistant::removeMemory, body)
                Screen.TASKS -> Items("কাজের তালিকা", "বলুন: \"কাজ যোগ করো ...\"", assistant.tasks, assistant::removeTask, body)
                Screen.SETTINGS -> SettingsPanel(assistant, host, body)
            }
            if (screen == Screen.HOME || screen == Screen.CHAT) {
                InputBar(assistant, host) { screen = Screen.CHAT }
            }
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
private fun Home(assistant: Assistant, host: Host, modifier: Modifier, open: (Screen) -> Unit) {
    Column(modifier.fillMaxWidth().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
        val last = assistant.messages.lastOrNull()
        Panel(Modifier.fillMaxWidth().clickable { open(Screen.CHAT) }, accent = Cyan) {
            Text("TRANSCRIPT", color = Cyan, fontSize = 11.sp)
            Text(last?.text ?: INTRO, maxLines = 3, overflow = TextOverflow.Ellipsis, color = Color.White)
        }
        Spacer(Modifier.height(6.dp))
        VideoOrb(assistant.mode, 250.dp, Background)
        Text(assistant.status, color = Color.LightGray, fontSize = 13.sp)
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = host::toggleBackground,
            shape = CardShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (assistant.background) Color(0xFFE53958) else Cyan
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (assistant.background) "MOTA বন্ধ করো" else "MOTA চালু করো (ব্যাকগ্রাউন্ডেও)", fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Tile("💬 Chat", Cyan, Modifier.weight(1f)) { open(Screen.CHAT) }
            Tile("🧠 Memory", Color(0xFFB388FF), Modifier.weight(1f)) { open(Screen.MEMORY) }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Tile("✅ কাজ (${assistant.tasks.size})", Color(0xFF1DE9B6), Modifier.weight(1f)) { open(Screen.TASKS) }
            Tile("🔧 Settings", Color(0xFFFFAB40), Modifier.weight(1f)) { open(Screen.SETTINGS) }
        }
        Spacer(Modifier.height(8.dp))
        Panel(Modifier.fillMaxWidth().clickable { open(Screen.TASKS) }) {
            Text("আজকের কাজ", color = Cyan, fontSize = 12.sp)
            if (assistant.tasks.isEmpty()) Text("কোনো কাজ নেই", color = Color.Gray)
            assistant.tasks.take(3).forEach { Text("• $it", maxLines = 1, overflow = TextOverflow.Ellipsis) }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun Tile(label: String, accent: Color, modifier: Modifier, onClick: () -> Unit) {
    Panel(modifier.clickable(onClick = onClick), accent) { Text(label, fontWeight = FontWeight.Bold) }
}

@Composable
private fun InputBar(assistant: Assistant, host: Host, onSent: () -> Unit) {
    var typed by rememberSaveable { mutableStateOf("") }
    if (assistant.attachments.isNotEmpty()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "📎 " + assistant.attachments.joinToString { it.name },
                maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 12.sp, modifier = Modifier.weight(1f)
            )
            TextButton(onClick = assistant::clearAttachments) { Text("সরাও") }
        }
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        TextButton(onClick = host::pickFiles) { Text("📎", fontSize = 22.sp) }
        OutlinedTextField(
            value = typed,
            onValueChange = { typed = it },
            placeholder = { Text("লিখুন...") },
            modifier = Modifier.weight(1f),
            maxLines = 3
        )
        Spacer(Modifier.width(6.dp))
        val sending = typed.isNotBlank() || assistant.attachments.isNotEmpty()
        Button(
            onClick = {
                if (sending) {
                    assistant.handle(typed)
                    typed = ""
                    onSent()
                } else {
                    host.toggleMic()
                }
            },
            enabled = !(sending && assistant.mode == Mode.THINKING),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (!sending && assistant.handsFree) Color(0xFFE53958) else Cyan
            ),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
            modifier = Modifier.size(56.dp)
        ) {
            Text(if (sending) "➤" else if (assistant.handsFree) "■" else "🎤", fontSize = 22.sp)
        }
    }
    Row {
        TextButton(onClick = assistant::changeLanguage) {
            Text(if (assistant.language == "bn-BD") "ভাষা: বাংলা" else "Language: English")
        }
        TextButton(onClick = assistant::stopSpeaking) { Text("কথা থামাও") }
    }
}

@Composable
private fun Chat(assistant: Assistant, modifier: Modifier) {
    val state = rememberLazyListState()
    val clipboard = LocalClipboardManager.current
    var confirming by remember { mutableStateOf(false) }
    val messages = assistant.messages
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) state.scrollToItem(messages.lastIndex)
    }
    Column(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("লেখায় চাপ দিলে Copy হবে", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.weight(1f))
            TextButton(onClick = { confirming = true }, enabled = messages.isNotEmpty()) { Text("History মুছুন") }
        }
        LazyColumn(Modifier.weight(1f).fillMaxWidth(), state = state) {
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
                                if (message.fromUser) Color(0xFF17307A) else Panel,
                                RoundedCornerShape(14.dp)
                            )
                            .clickable { clipboard.setText(AnnotatedString(message.text)) }
                            .padding(12.dp)
                    )
                }
            }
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
private fun Items(title: String, hint: String, items: List<String>, remove: (Int) -> Unit, modifier: Modifier) {
    Column(modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
        Text(title, color = Cyan, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(hint, color = Color.Gray, fontSize = 13.sp)
        items.forEachIndexed { index, item ->
            Spacer(Modifier.height(8.dp))
            Panel(Modifier.fillMaxWidth()) {
                Text(item)
                TextButton(onClick = { remove(index) }) { Text("সরাও") }
            }
        }
    }
}

@Composable
private fun SettingsPanel(assistant: Assistant, host: Host, modifier: Modifier) {
    var key by remember { mutableStateOf(assistant.store.apiKey) }
    var model by remember { mutableStateOf(assistant.store.model) }
    var saved by remember { mutableStateOf("") }
    Column(modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
        Text("AI (Gemini)", color = Cyan, fontWeight = FontWeight.Bold)
        Text(
            "Key শুধু এই ফোনে থাকে। বিনামূল্যের Tier-এ আপনার পাঠানো কথা, ছবি, ফাইল ও Memory Google দেখতে ও " +
                "ব্যবহার করতে পারে, তাই গোপন কিছু পাঠাবেন না।",
            fontSize = 13.sp, color = Color.LightGray
        )
        OutlinedTextField(
            value = key, onValueChange = { key = it }, label = { Text("API Key") },
            visualTransformation = PasswordVisualTransformation(), singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = model, onValueChange = { model = it }, label = { Text("Model") },
            singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        Button(onClick = {
            assistant.store.apiKey = key
            assistant.store.model = model
            saved = "সংরক্ষণ করা হলো।"
        }) { Text("Save") }
        Text(saved, color = Cyan, fontSize = 13.sp)

        Spacer(Modifier.height(12.dp))
        Text("অনুমতি (যেটা দরকার শুধু সেটা দিন)", color = Cyan, fontWeight = FontWeight.Bold)
        OutlinedButton(onClick = host::allowOverlay) { Text("ভাসমান আইকন ও বাইরে থেকে App খোলা") }
        OutlinedButton(onClick = host::allowPhotos) { Text("ছবি (Gallery) দেখা") }

        Spacer(Modifier.height(12.dp))
        Text("App খোলার আগে জিজ্ঞেস করবে", color = Cyan, fontWeight = FontWeight.Bold)
        var askFirst by remember { mutableStateOf(assistant.store.askBeforeOpen) }
        Switch(checked = askFirst, onCheckedChange = {
            askFirst = it
            assistant.store.askBeforeOpen = it
        })

        Spacer(Modifier.height(12.dp))
        Text("শুধু \"ওই মোটা / Hey MOTA\" বললে সাড়া দেবে", color = Cyan, fontWeight = FontWeight.Bold)
        Switch(checked = assistant.wakeWord, onCheckedChange = assistant::changeWakeWord)

        Spacer(Modifier.height(12.dp))
        Text("কণ্ঠ", color = Cyan, fontWeight = FontWeight.Bold)
        Row {
            OutlinedButton(onClick = {
                assistant.status = assistant.speaker.nextVoice()
                assistant.speaker.speak(INTRO)
            }) { Text("কণ্ঠ বদলাও") }
            Spacer(Modifier.width(8.dp))
            OutlinedButton(onClick = host::voiceSettings) { Text("কণ্ঠের Settings") }
        }
        Text(assistant.status, fontSize = 13.sp, color = Color.LightGray)
    }
}
