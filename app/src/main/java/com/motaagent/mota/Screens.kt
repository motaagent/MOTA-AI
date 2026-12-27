package com.motaagent.mota

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.sin

private val Background = Color(0xFF070A1F)
private val Violet = Color(0xFF8B6CFF)
private val Sky = Color(0xFF5AD1FF)
private val Card = Color(0xFF161B36)
private val Soft = Color(0xFFA9AECF)
private val Red = Color(0xFFFF4D5E)

private val MotaColors = darkColorScheme(
    primary = Violet,
    onPrimary = Color.White,
    secondary = Sky,
    background = Background,
    surface = Card,
    onBackground = Color.White,
    onSurface = Color.White,
    onSurfaceVariant = Soft
)

private enum class Screen { HOME, CHAT, HISTORY, MEMORY, TASKS, SETTINGS }

private val CardShape = RoundedCornerShape(20.dp)

private fun Modifier.card(onClick: (() -> Unit)? = null) =
    background(Card, CardShape)
        .border(1.dp, Color(0x33A9AECF), CardShape)
        .then(if (onClick == null) Modifier else Modifier.clickable(onClick = onClick))
        .padding(14.dp)

@Composable
fun MotaScreen(assistant: Assistant, host: Host) {
    var screen by rememberSaveable { mutableStateOf(Screen.HOME) }
    val live = assistant.handsFree
    MaterialTheme(colorScheme = MotaColors) {
        CompositionLocalProvider(LocalContentColor provides Color.White) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Background, Background, Color(0xFF15103A))))
                    .safeDrawingPadding()
                    .imePadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BackHandler(enabled = screen != Screen.HOME) { screen = Screen.HOME }
                TopBar(screen, live) { screen = it }
                val body = Modifier.weight(1f)
                when (screen) {
                    Screen.HOME ->
                        if (live) LiveVoice(assistant, host, body) else Home(assistant, body) { screen = it }
                    Screen.CHAT -> Chat(assistant, body)
                    Screen.HISTORY -> History(assistant, body) { screen = Screen.CHAT }
                    Screen.MEMORY -> Items("বলুন: \"মনে রাখো ...\"। গল্পের মাঝেও নিজে থেকে মনে রাখব।", assistant.memories, assistant::removeMemory, body)
                    Screen.TASKS -> Items("বলুন: \"কাজ যোগ করো ...\"", assistant.tasks, assistant::removeTask, body)
                    Screen.SETTINGS -> SettingsPanel(assistant, host, body)
                }
                if (screen == Screen.CHAT || (screen == Screen.HOME && !live)) {
                    InputBar(assistant, host) { screen = Screen.CHAT }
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
}

@Composable
private fun RoundButton(icon: String, color: Color, size: Dp = 44.dp, onClick: () -> Unit) {
    Box(
        Modifier.size(size).background(color, CircleShape).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Text(icon, fontSize = (size.value * 0.42f).sp, color = Color.White) }
}

@Composable
private fun TopBar(screen: Screen, live: Boolean, open: (Screen) -> Unit) {
    val title = when (screen) {
        Screen.HOME -> if (live) "Live Voice" else "MOTA"
        Screen.CHAT -> "Chat"
        Screen.HISTORY -> "History"
        Screen.MEMORY -> "Memory"
        Screen.TASKS -> "কাজের তালিকা"
        Screen.SETTINGS -> "Settings"
    }
    Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        if (screen != Screen.HOME) {
            RoundButton("←", Card) { open(Screen.HOME) }
            Spacer(Modifier.width(10.dp))
        }
        Text(title, fontSize = 26.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        if (screen == Screen.HOME) {
            RoundButton("🕘", Card) { open(Screen.HISTORY) }
            Spacer(Modifier.width(8.dp))
            RoundButton("🔧", Color(0xFF3A2F7A)) { open(Screen.SETTINGS) }
        }
    }
}

/** Two flowing lines, drawn faster and taller while MOTA is busy. */
@Composable
private fun Waves(mode: Mode, modifier: Modifier) {
    val transition = rememberInfiniteTransition(label = "waves")
    val phase by transition.animateFloat(
        0f, 6.2832f, infiniteRepeatable(tween(2400, easing = LinearEasing)), label = "phase"
    )
    val strength = if (mode == Mode.IDLE) 0.25f else if (mode == Mode.THINKING) 0.5f else 1f
    Canvas(modifier) {
        listOf(Violet to 0f, Sky to 2.1f).forEach { (color, shift) ->
            val path = Path()
            for (step in 0..80) {
                val x = step / 80f
                val envelope = 1f - abs(x - 0.5f) * 2
                val y = size.height / 2 + sin(x * 12f + phase + shift) * size.height * 0.45f * strength * envelope
                if (step == 0) path.moveTo(0f, y) else path.lineTo(x * size.width, y)
            }
            drawPath(path, color.copy(alpha = 0.85f), style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
        }
    }
}

@Composable
private fun LiveVoice(assistant: Assistant, host: Host, modifier: Modifier) {
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.weight(1f))
        VideoOrb(assistant.mode, 280.dp, Background)
        Spacer(Modifier.height(16.dp))
        Text(assistant.status, fontSize = 18.sp, textAlign = TextAlign.Center, maxLines = 3)
        Waves(assistant.mode, Modifier.fillMaxWidth().height(70.dp))
        assistant.messages.lastOrNull()?.let {
            Text(it.text, color = Soft, maxLines = 3, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
        }
        Spacer(Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(28.dp), verticalAlignment = Alignment.CenterVertically) {
            RoundButton("🤫", Card, 60.dp, assistant::stopSpeaking)
            RoundButton("🎤", Violet, 72.dp, host::toggleMic)
            RoundButton("✕", Red, 60.dp) {
                if (assistant.background) host.toggleBackground() else host.toggleMic()
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun Home(assistant: Assistant, modifier: Modifier, open: (Screen) -> Unit) {
    val hour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
    val greeting = when (hour) {
        in 5..11 -> "শুভ সকাল"
        in 12..15 -> "শুভ দুপুর"
        in 16..18 -> "শুভ বিকেল"
        else -> "শুভ সন্ধ্যা"
    }
    Column(modifier.fillMaxWidth().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
        VideoOrb(assistant.mode, 210.dp, Background)
        Text("$greeting, কী করতে পারি?", fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text(assistant.status, color = Soft, fontSize = 13.sp)
        Spacer(Modifier.height(16.dp))
        Suggestion("💬", "গল্প করি", "আজ কেমন গেল, বলুন") { assistant.handle("আমার সাথে একটু গল্প করো") }
        Suggestion("✅", "কাজের তালিকা", "${assistant.tasks.size}টি কাজ") { open(Screen.TASKS) }
        Suggestion("🧠", "Memory", "${assistant.memories.size}টি কথা মনে আছে") { open(Screen.MEMORY) }
    }
}

@Composable
private fun Suggestion(icon: String, title: String, detail: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(bottom = 10.dp).card(onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(42.dp).background(Color(0xFF2B2660), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) { Text(icon, fontSize = 20.sp) }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold)
            Text(detail, color = Soft, fontSize = 13.sp)
        }
        Text("›", color = Soft, fontSize = 24.sp)
    }
}

@Composable
private fun InputBar(assistant: Assistant, host: Host, onSent: () -> Unit) {
    var typed by rememberSaveable { mutableStateOf("") }
    if (assistant.attachments.isNotEmpty()) {
        Row(Modifier.fillMaxWidth().card(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "📎 " + assistant.attachments.joinToString { it.name },
                maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 13.sp, modifier = Modifier.weight(1f)
            )
            Text("✕", Modifier.clickable(onClick = assistant::clearAttachments).padding(6.dp))
        }
    }
    Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        RoundButton("＋", Card, 48.dp, host::pickFiles)
        Spacer(Modifier.width(8.dp))
        OutlinedTextField(
            value = typed,
            onValueChange = { typed = it },
            placeholder = { Text("MOTA-কে লিখুন...") },
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier.weight(1f),
            maxLines = 3
        )
        Spacer(Modifier.width(8.dp))
        val sending = typed.isNotBlank() || assistant.attachments.isNotEmpty()
        RoundButton(if (sending) "➤" else "🎤", Violet, 52.dp) {
            if (!sending) {
                host.toggleMic()
            } else if (assistant.mode != Mode.THINKING) {
                assistant.handle(typed)
                typed = ""
                onSent()
            }
        }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        TextButton(onClick = assistant::changeLanguage, contentPadding = PaddingValues(4.dp)) {
            Text(if (assistant.language == "bn-BD") "ভাষা: বাংলা" else "Language: English", color = Sky)
        }
        TextButton(onClick = host::toggleBackground, contentPadding = PaddingValues(4.dp)) {
            Text(if (assistant.background) "ব্যাকগ্রাউন্ড বন্ধ করো" else "ব্যাকগ্রাউন্ডে চালু করো", color = Sky)
        }
    }
}

@Composable
private fun Bubble(message: Message) {
    val clipboard = LocalClipboardManager.current
    Column(
        Modifier.fillMaxWidth().padding(vertical = 5.dp),
        horizontalAlignment = if (message.fromUser) Alignment.End else Alignment.Start
    ) {
        Text(
            message.text,
            modifier = Modifier
                .background(if (message.fromUser) Color(0xFF4B3BB8) else Card, CardShape)
                .clickable { clipboard.setText(AnnotatedString(message.text)) }
                .padding(14.dp)
        )
    }
}

@Composable
private fun Chat(assistant: Assistant, modifier: Modifier) {
    val state = rememberLazyListState()
    val messages = assistant.messages
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) state.scrollToItem(messages.lastIndex)
    }
    Column(modifier.fillMaxWidth()) {
        LazyColumn(Modifier.weight(1f).fillMaxWidth(), state = state) {
            items(messages) { Bubble(it) }
        }
        Text(if (assistant.mode == Mode.THINKING) "ভাবছি..." else "লেখায় চাপ দিলে Copy হবে", color = Soft, fontSize = 12.sp)
    }
}

@Composable
private fun History(assistant: Assistant, modifier: Modifier, openChat: () -> Unit) {
    var search by rememberSaveable { mutableStateOf("") }
    var confirming by remember { mutableStateOf(false) }
    val format = remember { SimpleDateFormat("d MMMM, h:mm a", Locale("bn", "BD")) }
    val asked = assistant.messages
        .filter { it.fromUser && it.text.contains(search, ignoreCase = true) }
        .reversed()
    Column(modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = search, onValueChange = { search = it }, placeholder = { Text("🔍 খুঁজুন") },
            shape = CardShape, singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        LazyColumn(Modifier.weight(1f)) {
            items(asked) { message ->
                Column(Modifier.fillMaxWidth().padding(bottom = 8.dp).card(openChat)) {
                    Text(message.text, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    if (message.time > 0) Text(format.format(Date(message.time)), color = Soft, fontSize = 12.sp)
                }
            }
        }
        OutlinedButton(onClick = { confirming = true }, enabled = assistant.messages.isNotEmpty()) {
            Text("History মুছুন")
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
private fun Items(hint: String, items: List<String>, remove: (Int) -> Unit, modifier: Modifier) {
    Column(modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
        Text(hint, color = Soft, fontSize = 13.sp)
        items.forEachIndexed { index, item ->
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth().card(), verticalAlignment = Alignment.CenterVertically) {
                Text(item, Modifier.weight(1f))
                Text("✕", Modifier.clickable { remove(index) }.padding(8.dp), color = Red)
            }
        }
    }
}

@Composable
private fun Section(title: String) {
    Spacer(Modifier.height(16.dp))
    Text(title, color = Sky, fontWeight = FontWeight.Bold)
}

@Composable
private fun SettingsPanel(assistant: Assistant, host: Host, modifier: Modifier) {
    var key by remember { mutableStateOf(assistant.store.apiKey) }
    var model by remember { mutableStateOf(assistant.store.model) }
    var saved by remember { mutableStateOf("") }
    var askFirst by remember { mutableStateOf(assistant.store.askBeforeOpen) }
    Column(modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
        Section("AI (Groq বা Gemini)")
        Text(
            "gsk_ দিয়ে শুরু হলে Groq, নাহলে Gemini ব্যবহার হবে। Key এই ফোনে রাখা হয়। আপনার কথা, ছবি, ফাইল ও " +
                "Memory ওই কোম্পানির সার্ভারে যায়, তাই গোপন কিছু বলবেন না।",
            fontSize = 13.sp, color = Soft
        )
        OutlinedTextField(
            value = key, onValueChange = { key = it }, label = { Text("API Key") },
            visualTransformation = PasswordVisualTransformation(), singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = model, onValueChange = { model = it }, label = { Text("Gemini Model (Groq-এ লাগে না)") },
            singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        Button(onClick = {
            assistant.store.apiKey = key
            assistant.store.model = model
            saved = "সংরক্ষণ করা হলো।"
        }) { Text("Save") }
        Text(saved, color = Sky, fontSize = 13.sp)

        Section("অনুমতি")
        OutlinedButton(onClick = host::allowOverlay) { Text("ভাসমান আইকন ও বাইরে থেকে App খোলা") }
        OutlinedButton(onClick = host::allowPhotos) { Text("ছবি (Gallery) দেখা") }

        Section("App খোলার আগে জিজ্ঞেস করবে")
        Switch(checked = askFirst, onCheckedChange = {
            askFirst = it
            assistant.store.askBeforeOpen = it
        })
        Section("শুধু \"ওই মোটা / Hey MOTA\" বললে সাড়া দেবে")
        Switch(checked = assistant.wakeWord, onCheckedChange = assistant::changeWakeWord)

        Section("কণ্ঠ")
        Row {
            OutlinedButton(onClick = {
                assistant.status = assistant.speaker.nextVoice()
                assistant.speaker.speak(INTRO)
            }) { Text("কণ্ঠ বদলাও") }
            Spacer(Modifier.width(8.dp))
            OutlinedButton(onClick = host::voiceSettings) { Text("কণ্ঠের Settings") }
        }
        Text(assistant.status, fontSize = 13.sp, color = Soft)
    }
}
