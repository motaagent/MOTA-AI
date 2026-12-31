package com.motaagent.mota

import android.graphics.Color.HSVToColor
import android.graphics.Color.colorToHSV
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

// The user chooses four colours; the others are derived from them.
private val Background get() = Color(Ui.colors[0])
private val Accent get() = Color(Ui.colors[1])
private val IconColor get() = Color(Ui.colors[2])
private val TextColor get() = Color(Ui.colors[3])
private val Card get() = lerp(Background, if (Background.luminance() > 0.5f) Color.Black else Color.White, 0.09f)
private val Soft get() = lerp(TextColor, Background, 0.3f)
private val Red = Color(0xFFFF4D5E)

private fun motaColors() = darkColorScheme(
    primary = Accent,
    onPrimary = IconColor,
    secondary = Accent,
    background = Background,
    surface = Card,
    surfaceContainerHigh = Card,
    onBackground = TextColor,
    onSurface = TextColor,
    onSurfaceVariant = Soft,
    outline = Soft
)

private val Palette = listOf(
    0xFF070A1F, 0xFF000000, 0xFF1C1C1E, 0xFF0F2027, 0xFF0B3D2E, 0xFF3B0A45,
    0xFF4A0E0E, 0xFF10316B, 0xFFFFFFFF, 0xFFF5F0E1, 0xFFB0BEC5, 0xFF607D8B,
    0xFF8B6CFF, 0xFF3D5AFE, 0xFF2196F3, 0xFF00B8D4, 0xFF009688, 0xFF17A673,
    0xFF8BC34A, 0xFFFFEB3B, 0xFFFFC107, 0xFFFF9800, 0xFFFF5722, 0xFFF44336,
    0xFFE91E63, 0xFFE0488B, 0xFF9C27B0, 0xFF795548, 0xFF00E5FF, 0xFF76FF03
).map { it.toInt() }

private enum class Screen { HOME, CHAT, HISTORY, MEMORY, TASKS, SETTINGS }

private enum class Icon { MIC, SEND, PLUS, BACK, GEAR, CLOCK, MUTE, CLOSE, UP, DOWN }

private val CardShape = RoundedCornerShape(20.dp)

private fun Modifier.card(onClick: (() -> Unit)? = null) =
    background(Card, CardShape)
        .border(1.dp, Soft.copy(alpha = 0.2f), CardShape)
        .then(if (onClick == null) Modifier else Modifier.clickable(onClick = onClick))
        .padding(14.dp)

@Composable
fun MotaScreen(assistant: Assistant, host: Host) {
    var screen by rememberSaveable { mutableStateOf(Screen.HOME) }
    val live = assistant.handsFree
    MaterialTheme(colorScheme = motaColors()) {
        CompositionLocalProvider(LocalContentColor provides TextColor) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Background, Background, lerp(Background, Accent, 0.12f))))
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
                        if (live) LiveVoice(assistant, host, body) else Home(assistant, body)
                    Screen.CHAT -> Chat(assistant, body)
                    Screen.HISTORY -> History(assistant, body) { screen = Screen.CHAT }
                    Screen.MEMORY -> Items(
                        tr("বলুন: \"মনে রাখো ...\"। গল্পের মাঝেও নিজে থেকে মনে রাখব।", "Say: \"remember that ...\". I also note facts from our chats."),
                        assistant.memories, assistant::removeMemory, body
                    )
                    Screen.TASKS -> Items(tr("বলুন: \"কাজ যোগ করো ...\"", "Say: \"add task ...\""), assistant.tasks, assistant::removeTask, body)
                    Screen.SETTINGS -> SettingsPanel(assistant, host, body) { screen = it }
                }
                if (screen == Screen.CHAT || (screen == Screen.HOME && !live)) {
                    InputBar(assistant, host) { screen = Screen.CHAT }
                }
            }
            assistant.model?.let { ModelDialog(it, assistant::closeModel) }
            assistant.pending?.let { pending ->
                AlertDialog(
                    onDismissRequest = { assistant.confirm(false) },
                    title = { Text(tr("অনুমতি দিন", "Permission")) },
                    text = { Text(pending.question) },
                    confirmButton = { Button(onClick = { assistant.confirm(true) }) { Text(tr("হ্যাঁ", "Yes")) } },
                    dismissButton = { TextButton(onClick = { assistant.confirm(false) }) { Text(tr("না", "No")) } }
                )
            }
        }
    }
}

/** Icons are drawn here so that they take the chosen icon colour. */
@Composable
private fun Glyph(icon: Icon, color: Color, size: Dp) {
    Canvas(Modifier.size(size)) {
        val s = this.size.width
        val w = s * 0.09f
        fun line(x1: Float, y1: Float, x2: Float, y2: Float) =
            drawLine(color, Offset(x1 * s, y1 * s), Offset(x2 * s, y2 * s), w, StrokeCap.Round)
        fun arc(left: Float, top: Float, side: Float, from: Float, sweep: Float) =
            drawArc(
                color, from, sweep, false, Offset(left * s, top * s), Size(side * s, side * s),
                style = Stroke(w, cap = StrokeCap.Round)
            )
        when (icon) {
            Icon.MIC -> {
                drawRoundRect(color, Offset(0.36f * s, 0.08f * s), Size(0.28f * s, 0.5f * s), CornerRadius(0.14f * s))
                arc(0.23f, 0.19f, 0.54f, 0f, 180f)
                line(0.5f, 0.73f, 0.5f, 0.9f)
                line(0.34f, 0.9f, 0.66f, 0.9f)
            }
            Icon.SEND -> drawPath(Path().apply {
                moveTo(0.12f * s, 0.14f * s)
                lineTo(0.92f * s, 0.5f * s)
                lineTo(0.12f * s, 0.86f * s)
                lineTo(0.28f * s, 0.5f * s)
                close()
            }, color)
            Icon.PLUS -> {
                line(0.5f, 0.18f, 0.5f, 0.82f)
                line(0.18f, 0.5f, 0.82f, 0.5f)
            }
            Icon.BACK -> {
                line(0.15f, 0.5f, 0.85f, 0.5f)
                line(0.15f, 0.5f, 0.45f, 0.2f)
                line(0.15f, 0.5f, 0.45f, 0.8f)
            }
            Icon.GEAR -> {
                drawCircle(color, 0.24f * s, style = Stroke(w * 1.3f))
                for (i in 0 until 8) {
                    val a = (i * PI / 4).toFloat()
                    line(0.5f + 0.3f * cos(a), 0.5f + 0.3f * sin(a), 0.5f + 0.42f * cos(a), 0.5f + 0.42f * sin(a))
                }
            }
            Icon.CLOCK -> {
                drawCircle(color, 0.4f * s, style = Stroke(w))
                line(0.5f, 0.5f, 0.5f, 0.27f)
                line(0.5f, 0.5f, 0.68f, 0.58f)
            }
            Icon.MUTE -> {
                drawPath(Path().apply {
                    moveTo(0.12f * s, 0.36f * s)
                    lineTo(0.3f * s, 0.36f * s)
                    lineTo(0.52f * s, 0.16f * s)
                    lineTo(0.52f * s, 0.84f * s)
                    lineTo(0.3f * s, 0.64f * s)
                    lineTo(0.12f * s, 0.64f * s)
                    close()
                }, color)
                line(0.64f, 0.38f, 0.88f, 0.62f)
                line(0.88f, 0.38f, 0.64f, 0.62f)
            }
            Icon.CLOSE -> {
                line(0.22f, 0.22f, 0.78f, 0.78f)
                line(0.78f, 0.22f, 0.22f, 0.78f)
            }
            Icon.UP -> {
                line(0.2f, 0.62f, 0.5f, 0.32f)
                line(0.5f, 0.32f, 0.8f, 0.62f)
            }
            Icon.DOWN -> {
                line(0.2f, 0.38f, 0.5f, 0.68f)
                line(0.5f, 0.68f, 0.8f, 0.38f)
            }
        }
    }
}

@Composable
private fun RoundButton(icon: Icon, label: String, color: Color, size: Dp = 44.dp, onClick: () -> Unit) {
    Box(
        Modifier.size(size).background(color, CircleShape).clickable(onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center
    ) { Glyph(icon, IconColor, size * 0.5f) }
}

@Composable
private fun TopBar(screen: Screen, live: Boolean, open: (Screen) -> Unit) {
    val title = when (screen) {
        Screen.HOME -> if (live) tr("লাইভ ভয়েস", "Live Voice") else tr("মোটা", "MOTA")
        Screen.CHAT -> tr("চ্যাট", "Chat")
        Screen.HISTORY -> tr("ইতিহাস", "History")
        Screen.MEMORY -> tr("স্মৃতি", "Memory")
        Screen.TASKS -> tr("কাজের তালিকা", "Tasks")
        Screen.SETTINGS -> tr("সেটিংস", "Settings")
    }
    Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        if (screen != Screen.HOME) {
            RoundButton(Icon.BACK, tr("পেছনে", "Back"), Card) { open(Screen.HOME) }
            Spacer(Modifier.width(10.dp))
        }
        Text(title, fontSize = 26.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        if (screen == Screen.HOME) {
            RoundButton(Icon.CLOCK, tr("ইতিহাস", "History"), Card) { open(Screen.HISTORY) }
            Spacer(Modifier.width(8.dp))
            RoundButton(Icon.GEAR, tr("সেটিংস", "Settings"), Card) { open(Screen.SETTINGS) }
        }
    }
}

/** A selectable pill. */
@Composable
private fun Chip(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .background(if (selected) Accent else Card, CardShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) { Text(label, fontSize = 14.sp, maxLines = 1, color = if (selected) IconColor else TextColor) }
}

/** A small house button; the languages of the conversation show only when it is tapped. */
@Composable
private fun TalkChooser(assistant: Assistant) {
    var open by remember { mutableStateOf(false) }
    Box {
        Row(
            Modifier.background(Card, CardShape).border(1.dp, Accent.copy(alpha = 0.6f), CardShape)
                .clickable { open = true }.padding(horizontal = 10.dp, vertical = 8.dp)
                .semantics { contentDescription = tr("কথার ভাষা", "Conversation language") },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Canvas(Modifier.size(22.dp)) {
                val s = size.width
                val house = Path().apply {
                    moveTo(0.06f * s, 0.48f * s)
                    lineTo(0.5f * s, 0.1f * s)
                    lineTo(0.94f * s, 0.48f * s)
                    moveTo(0.2f * s, 0.42f * s)
                    lineTo(0.2f * s, 0.9f * s)
                    lineTo(0.8f * s, 0.9f * s)
                    lineTo(0.8f * s, 0.42f * s)
                }
                drawPath(house, Accent, style = Stroke(s * 0.09f, cap = StrokeCap.Round))
            }
            Spacer(Modifier.width(6.dp))
            Text(assistant.talk.label, fontSize = 13.sp, maxLines = 1)
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            Talk.values().forEach { talk ->
                DropdownMenuItem(
                    text = { Text((if (assistant.talk == talk) "✓ " else "    ") + talk.label) },
                    onClick = {
                        assistant.changeTalk(talk)
                        open = false
                    }
                )
            }
        }
    }
}

/** Two flowing lines, drawn faster and taller while MOTA is busy. */
@Composable
private fun Waves(mode: Mode, level: Float, modifier: Modifier) {
    val transition = rememberInfiniteTransition(label = "waves")
    val phase by transition.animateFloat(
        0f, 6.2832f, infiniteRepeatable(tween(2400, easing = LinearEasing)), label = "phase"
    )
    val strength = when (mode) {
        Mode.IDLE -> 0.2f
        Mode.THINKING -> 0.5f
        Mode.LISTENING -> 0.15f + 0.85f * level
        Mode.SPEAKING -> 1f
    }
    val colors = listOf(Accent to 0f, lerp(Accent, Color.White, 0.5f) to 2.1f)
    Canvas(modifier) {
        colors.forEach { (color, shift) ->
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
        VideoOrb(assistant.mode, 250.dp, Background) { assistant.stopTalking() }
        Spacer(Modifier.height(12.dp))
        Text(assistant.status, fontSize = 18.sp, textAlign = TextAlign.Center, maxLines = 3)
        Waves(assistant.mode, assistant.level, Modifier.fillMaxWidth().height(60.dp))
        if (assistant.note.isNotEmpty()) {
            Text(assistant.note, color = Accent, fontSize = 13.sp, maxLines = 2, textAlign = TextAlign.Center)
        }
        assistant.messages.lastOrNull()?.let {
            Text(it.text, color = Soft, maxLines = 3, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
        }
        Spacer(Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(28.dp), verticalAlignment = Alignment.CenterVertically) {
            RoundButton(Icon.MUTE, tr("চুপ করো", "Be quiet"), Card, 60.dp, assistant::stopSpeaking)
            RoundButton(Icon.MIC, tr("মাইক", "Microphone"), Accent, 72.dp, host::toggleMic)
            RoundButton(Icon.CLOSE, tr("বন্ধ করো", "Stop"), Red, 60.dp) {
                if (assistant.background) host.toggleBackground() else host.toggleMic()
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) { TalkChooser(assistant) }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun Home(assistant: Assistant, modifier: Modifier) {
    Column(
        modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        VideoOrb(assistant.mode, 250.dp, Background) { assistant.stopTalking() }
        Spacer(Modifier.height(12.dp))
        Text(tr("মোটা-কে জিজ্ঞেস করুন", "Ask MOTA"), fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(assistant.status, color = Soft, fontSize = 13.sp, textAlign = TextAlign.Center)
        Text(assistant.note, color = Accent, fontSize = 13.sp, textAlign = TextAlign.Center)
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
            Box(Modifier.clickable(onClick = assistant::clearAttachments).padding(6.dp)) {
                Glyph(Icon.CLOSE, TextColor, 18.dp)
            }
        }
    }
    Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        RoundButton(Icon.PLUS, tr("ফাইল যোগ করো", "Add file"), Card, 48.dp, host::pickFiles)
        Spacer(Modifier.width(8.dp))
        OutlinedTextField(
            value = typed,
            onValueChange = { typed = it },
            placeholder = { Text(tr("মোটা-কে লিখুন...", "Message MOTA...")) },
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier.weight(1f),
            maxLines = 3
        )
        Spacer(Modifier.width(8.dp))
        val sending = typed.isNotBlank() || assistant.attachments.isNotEmpty()
        RoundButton(
            if (sending) Icon.SEND else Icon.MIC,
            if (sending) tr("পাঠাও", "Send") else tr("মাইক", "Microphone"),
            Accent, 52.dp
        ) {
            if (!sending) {
                host.toggleMic()
            } else if (assistant.mode != Mode.THINKING) {
                assistant.handle(typed)
                typed = ""
                onSent()
            }
        }
    }
    Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            TextButton(onClick = host::toggleBackground, contentPadding = PaddingValues(4.dp)) {
                Text(
                    if (assistant.background) tr("ব্যাকগ্রাউন্ড বন্ধ করো", "Stop background")
                    else tr("ব্যাকগ্রাউন্ডে চালু করো", "Run in background"),
                    color = Accent
                )
            }
        }
        TalkChooser(assistant)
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
                .background(if (message.fromUser) lerp(Background, Accent, 0.4f) else Card, CardShape)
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
        Text(
            if (assistant.mode == Mode.THINKING) tr("ভাবছি...", "Thinking...")
            else assistant.note.ifEmpty { tr("লেখায় চাপ দিলে কপি হবে", "Tap a message to copy it") },
            color = Soft, fontSize = 12.sp, maxLines = 2
        )
    }
}

@Composable
private fun History(assistant: Assistant, modifier: Modifier, openChat: () -> Unit) {
    var search by rememberSaveable { mutableStateOf("") }
    var confirming by remember { mutableStateOf(false) }
    val format = remember(Ui.english) {
        SimpleDateFormat("d MMMM, h:mm a", if (Ui.english) Locale.US else Locale("bn", "BD"))
    }
    val asked = assistant.messages
        .filter { it.fromUser && it.text.contains(search, ignoreCase = true) }
        .reversed()
    Column(modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = search, onValueChange = { search = it }, placeholder = { Text(tr("🔍 খুঁজুন", "🔍 Search")) },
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
            Text(tr("ইতিহাস মুছুন", "Clear history"))
        }
    }
    if (confirming) {
        AlertDialog(
            onDismissRequest = { confirming = false },
            text = { Text(tr("সব কথোপকথন মুছে ফেলব? এটি ফেরত আনা যাবে না।", "Delete all conversations? This cannot be undone.")) },
            confirmButton = {
                Button(onClick = {
                    assistant.clearHistory()
                    confirming = false
                }) { Text(tr("মুছুন", "Delete")) }
            },
            dismissButton = { TextButton(onClick = { confirming = false }) { Text(tr("না", "No")) } }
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
                Box(Modifier.clickable { remove(index) }.padding(8.dp)) { Glyph(Icon.CLOSE, Red, 18.dp) }
            }
        }
    }
}

/** Adds, names, orders and removes the saved API keys. */
@Composable
private fun Keys(assistant: Assistant, voice: Boolean) {
    var name by rememberSaveable { mutableStateOf("") }
    var key by remember { mutableStateOf("") }
    var searching by remember { mutableStateOf(false) }
    var removing by remember { mutableStateOf<Account?>(null) }
    var company by rememberSaveable { mutableStateOf("") }
    var url by rememberSaveable { mutableStateOf("") }
    var model by rememberSaveable { mutableStateOf("") }
    var voiceId by rememberSaveable { mutableStateOf("") }
    val clean = key.filterNot { it.isWhitespace() }
    val accounts = if (voice) assistant.voiceAccounts else assistant.accounts
    val message = if (voice) assistant.voiceKeyMessage else assistant.keyMessage
    fun save() = assistant.addKey(voice, name, key, company, url, model, voiceId) {
        name = ""
        key = ""
    }

    Text(
        if (voice) tr(
            "ভয়েস কোম্পানির কী দিন। তালিকায় না থাকলে \"অন্য\" (OpenAI-ধাঁচের সেবা) বেছে নিন। MOTA-র উত্তরের লেখা ওই কোম্পানির কাছে যাবে। খরচ থাকতে পারে।",
            "Add a voice key. If the company is not listed, choose Other (OpenAI-style services). MOTA's answers are sent to that company. It may charge."
        ) else tr(
            "কী দিন, কাজ করলে সেভ হবে। উপরেরটা আগে ব্যবহার হবে। আপনার কথা ও ফাইল ওই কোম্পানির কাছে যায়।",
            "Add a key; it is saved if it works. The top one is used first. Your words and files go to that company."
        ),
        fontSize = 13.sp, color = Soft
    )
    OutlinedTextField(
        value = name, onValueChange = { name = it }, singleLine = true, modifier = Modifier.fillMaxWidth(),
        label = { Text(tr("আপনার দেওয়া নাম (ইচ্ছা হলে)", "Your name for it (optional)")) }
    )
    OutlinedTextField(
        value = key, onValueChange = { key = it }, singleLine = true, modifier = Modifier.fillMaxWidth(),
        label = { Text(tr("এপিআই কী", "API key")) },
        visualTransformation = PasswordVisualTransformation()
    )
    if (voice) {
        val choices = listOf("" to tr("নিজে বুঝবে", "Detect")) + VoiceApi.companies.map { it to it } +
            (VoiceApi.OTHER to tr("অন্য", "Other"))
        choices.chunked(3).forEach { line ->
            Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                line.forEach { (value, label) -> Chip(label, company == value, Modifier.weight(1f)) { company = value } }
                repeat(3 - line.size) { Spacer(Modifier.weight(1f)) }
            }
        }
        if (company == VoiceApi.OTHER) {
            OutlinedTextField(
                value = url, onValueChange = { url = it }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                label = { Text(tr("ঠিকানা (https://.../v1)", "Address (https://.../v1)")) }
            )
            OutlinedTextField(
                value = model, onValueChange = { model = it }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                label = { Text(tr("মডেলের নাম", "Model name")) }
            )
        }
        OutlinedTextField(
            value = voiceId, onValueChange = { voiceId = it }, singleLine = true, modifier = Modifier.fillMaxWidth(),
            label = { Text(tr("কণ্ঠের নাম বা আইডি (ইচ্ছা হলে)", "Voice name or ID (optional)")) }
        )
    }
    Button(
        enabled = clean.isNotEmpty() && !assistant.testing,
        onClick = { if (!voice && Ai.detect(clean) == null) searching = true else save() }
    ) { Text(if (assistant.testing) tr("পরীক্ষা হচ্ছে...", "Testing...") else tr("সেভ", "Save")) }
    if (message.isNotEmpty()) Text(message, color = Accent, fontSize = 13.sp)
    if (searching) {
        val names = Ai.searched.joinToString { it.company }
        AlertDialog(
            onDismissRequest = { searching = false },
            text = {
                Text(tr(
                    "এই কী কার তা বোঝা যাচ্ছে না। খুঁজতে কী-টি একে একে এদের কাছে পাঠানো হবে: $names। রাজি?",
                    "This key does not show its company. To find it, the key will be sent in turn to: $names. Continue?"
                ))
            },
            confirmButton = {
                Button(onClick = {
                    searching = false
                    save()
                }) { Text(tr("হ্যাঁ", "Yes")) }
            },
            dismissButton = { TextButton(onClick = { searching = false }) { Text(tr("না", "No")) } }
        )
    }

    accounts.forEachIndexed { index, account ->
        Spacer(Modifier.height(8.dp))
        Column(Modifier.fillMaxWidth().card()) {
            Text("${index + 1}. ${account.name}", fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("${account.company} · ••••${account.key.takeLast(4)}", color = Soft, fontSize = 12.sp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (index > 0) {
                    RoundButton(Icon.UP, tr("উপরে নাও", "Move up"), Accent, 36.dp) { assistant.moveKey(voice, index, -1) }
                    Spacer(Modifier.width(8.dp))
                }
                if (index < accounts.lastIndex) {
                    RoundButton(Icon.DOWN, tr("নিচে নাও", "Move down"), Accent, 36.dp) { assistant.moveKey(voice, index, 1) }
                }
                Spacer(Modifier.weight(1f))
                TextButton(onClick = { removing = account }) { Text(tr("সরাও", "Remove"), color = Red) }
            }
        }
    }
    removing?.let { account ->
        AlertDialog(
            onDismissRequest = { removing = null },
            text = { Text(tr("\"${account.name}\" কী-টি সরিয়ে ফেলব?", "Remove the key \"${account.name}\"?")) },
            confirmButton = {
                Button(onClick = {
                    assistant.removeKey(voice, accounts.indexOf(account))
                    removing = null
                }) { Text(tr("সরাও", "Remove")) }
            },
            dismissButton = { TextButton(onClick = { removing = null }) { Text(tr("না", "No")) } }
        )
    }
}

private fun toHsv(color: Int) = FloatArray(3).also { colorToHSV(color, it) }

private fun contrast(a: Int, b: Int): Float {
    val x = Color(a).luminance() + 0.05f
    val y = Color(b).luminance() + 0.05f
    return maxOf(x, y) / minOf(x, y)
}

/** Swatches plus hue, saturation and brightness sliders for each part of the screen. */
@Composable
private fun Colours(assistant: Assistant) {
    var part by rememberSaveable { mutableStateOf(0) }
    val parts = listOf(tr("পেছন", "Background"), tr("বোতাম", "Buttons"), tr("আইকন", "Icons"), tr("লেখা", "Text"))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        parts.forEachIndexed { index, label -> Chip(label, part == index, Modifier.weight(1f)) { part = index } }
    }
    val current = Ui.colors[part]
    Palette.chunked(6).forEach { row ->
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            row.forEach { color ->
                Box(
                    Modifier.size(40.dp)
                        .background(Color(color), CircleShape)
                        .border(if (color == current) 4.dp else 1.dp, if (color == current) Accent else Soft, CircleShape)
                        .clickable { assistant.changeColor(part, color) }
                )
            }
        }
    }
    // Remembered while sliding, so the hue is not lost when the colour turns grey or black.
    var picked by remember(part) { mutableStateOf(toHsv(current)) }
    val hsv = if (HSVToColor(picked) == current) picked else toHsv(current)
    val names = listOf(tr("রঙের ধরন", "Hue"), tr("গাঢ়তা", "Saturation"), tr("উজ্জ্বলতা", "Brightness"))
    names.forEachIndexed { index, label ->
        Text(label, fontSize = 13.sp, color = Soft)
        Slider(
            value = hsv[index],
            valueRange = 0f..(if (index == 0) 359f else 1f),
            onValueChange = { value ->
                val next = hsv.copyOf().also { it[index] = value }
                picked = next
                assistant.changeColor(part, HSVToColor(next))
            }
        )
    }
    if (contrast(Ui.colors[3], Ui.colors[0]) < 2f) {
        Text(
            tr("লেখা আর পেছনের রং প্রায় এক, পড়া কঠিন হবে।", "Text and background are too alike to read."),
            color = Red, fontSize = 13.sp
        )
    }
    // Fixed colours, so this button can always be found again.
    Box(
        Modifier.background(Color.White, CardShape).clickable(onClick = assistant::resetColors)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) { Text(tr("আগের রঙে ফিরে যাও", "Reset colours"), color = Color.Black) }
}

private enum class Page { BACKUP, CONTROL, MIND, MCP, VOICE_KEY, THEME, NAME, LANGUAGE, VOICE, CAMERA, PERMISSIONS }

@Composable
private fun title(page: Page) = when (page) {
    Page.BACKUP -> tr("গুগল দিয়ে ডেটা সেভ", "Google sign-in and backup")
    Page.CONTROL -> tr("কন্টাক্ট ও সাইড লাইট", "Contacts and side light")
    Page.MIND -> tr("মাইন্ড এপিআই কী", "Mind API key")
    Page.MCP -> tr("এমসিপি টুল", "MCP tools")
    Page.VOICE_KEY -> tr("ভয়েসের এপিআই কী", "Voice API key")
    Page.THEME -> tr("থিম ও রং পরিবর্তন করুন", "Theme and colours")
    Page.NAME -> tr("নাম সেভ করুন", "Save a name")
    Page.LANGUAGE -> tr("স্ক্রিনের ভাষা", "Screen language")
    Page.VOICE -> tr("কণ্ঠ", "Voice")
    Page.CAMERA -> tr("ক্যামেরা", "Camera")
    Page.PERMISSIONS -> tr("অনুমতি ও চালু-বন্ধ", "Permissions and switches")
}

@Composable
private fun McpServers(assistant: Assistant) {
    var name by rememberSaveable { mutableStateOf("") }
    var url by rememberSaveable { mutableStateOf("") }
    var token by remember { mutableStateOf("") }
    Text(
        tr(
            "MCP সার্ভারের ঠিকানা দিলে MOTA নতুন কাজ পারবে। এর জন্য মাইন্ড এপিআই কী লাগবে। প্রতিবার চালানোর আগে অনুমতি চাইবে। শুধু বিশ্বাসযোগ্য সার্ভার যোগ করুন।",
            "Add an MCP server to give MOTA new abilities. Needs a Mind API key. It asks before every use. Add only servers you trust."
        ),
        fontSize = 13.sp, color = Soft
    )
    OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), singleLine = true, label = { Text(tr("নাম", "Name")) })
    OutlinedTextField(url, { url = it }, Modifier.fillMaxWidth(), singleLine = true, label = { Text("https://...") })
    OutlinedTextField(
        token, { token = it }, Modifier.fillMaxWidth(), singleLine = true,
        label = { Text(tr("টোকেন (থাকলে)", "Token (if any)")) }, visualTransformation = PasswordVisualTransformation()
    )
    Button(onClick = { assistant.addMcp(name, url, token) { name = ""; url = ""; token = "" } }) {
        Text(tr("যুক্ত করুন", "Connect"))
    }
    Text(assistant.mcpMessage, fontSize = 13.sp, color = Accent)
    assistant.mcpServers.forEach { server ->
        MenuRow(server.name + tr("  (সরাতে চাপুন)", "  (tap to remove)")) { assistant.removeMcp(server) }
    }
}

@Composable
private fun MenuRow(text: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(top = 10.dp).card(onClick), verticalAlignment = Alignment.CenterVertically) {
        Text(text, Modifier.weight(1f), fontSize = 17.sp)
        Text("›", fontSize = 22.sp, color = Accent)
    }
}

@Composable
private fun SwitchRow(text: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(top = 10.dp).card(), verticalAlignment = Alignment.CenterVertically) {
        Text(text, Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun SettingsPanel(assistant: Assistant, host: Host, modifier: Modifier, open: (Screen) -> Unit) {
    var page by rememberSaveable { mutableStateOf<Page?>(null) }
    var askFirst by remember { mutableStateOf(assistant.store.askBeforeOpen) }
    var camera by remember { mutableStateOf(assistant.store.camera) }
    var auto by remember { mutableStateOf(assistant.store.autoBackground) }
    var voiceMessage by remember { mutableStateOf("") }
    BackHandler(enabled = page != null) { page = null }
    key(page) {
        Column(modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
            val current = page
            if (current == null) {
                Page.values().forEach { MenuRow(title(it)) { page = it } }
                MenuRow(tr("কাজের তালিকা", "Tasks")) { open(Screen.TASKS) }
                MenuRow(tr("স্মৃতি", "Memory")) { open(Screen.MEMORY) }
            } else {
                TextButton(onClick = { page = null }) { Text(tr("‹ সব সেটিংস", "‹ All settings"), color = Accent) }
                Text(title(current), color = Accent, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(Modifier.height(8.dp))
            }
            when (current) {
                null -> Unit
                Page.BACKUP -> {
                    Text(
                        tr(
                            "স্মৃতি, নোট, কাজ আর কথা আপনার নিজের Google Drive-এর লুকানো ফোল্ডারে থাকে। অন্য ফোনে একই অ্যাকাউন্ট দিয়ে \"ফেরত আনুন\" চাপুন। এপিআই কী পাঠানো হয় না।",
                            "Memories, notes, tasks and talk are kept in a hidden folder of your own Google Drive. On another phone, sign in with the same account and press Restore. API keys are not sent."
                        ),
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(onClick = { host.google(true) }) { Text(tr("Google-এ সেভ করুন", "Sign in and save to Google")) }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(onClick = { host.google(false) }) { Text(tr("Google থেকে ফেরত আনুন", "Sign in and restore from Google")) }
                    Text(assistant.status, fontSize = 13.sp, color = Accent)
                }
                Page.CONTROL -> {
                    Button(onClick = host::allowContacts) { Text(tr("কন্টাক্টের অনুমতি (নাম বলে মেসেজ ও কল)", "Contacts (message and call by name)")) }
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(onClick = host::allowOverlay) { Text(tr("অন্য অ্যাপের উপরে আলো ও বাটন দেখানোর অনুমতি", "Allow the side light and button over other apps")) }
                }
                Page.MIND -> Keys(assistant, false)
                Page.MCP -> McpServers(assistant)
                Page.VOICE_KEY -> {
                    SwitchRow(
                        if (assistant.apiVoice) tr("চালু: এপিআই-এর কণ্ঠ", "On: API voice") else tr("বন্ধ: ফোনের কণ্ঠ", "Off: phone voice"),
                        assistant.apiVoice
                    ) { if (!it || assistant.voiceAccounts.isNotEmpty()) assistant.switchApiVoice(it) }
                    Spacer(Modifier.height(8.dp))
                    Keys(assistant, true)
                }
                Page.THEME -> Colours(assistant)
                Page.NAME -> {
                    var name by rememberSaveable { mutableStateOf(assistant.nickname) }
                    var saved by remember { mutableStateOf(false) }
                    Text(
                        tr("\"হেই মোটা\" ছাড়াও যে নামে ডাকতে চান:", "Another name to call, besides \"Hey MOTA\":"),
                        fontSize = 13.sp, color = Soft
                    )
                    OutlinedTextField(
                        value = name, onValueChange = {
                            name = it
                            saved = false
                        }, singleLine = true, modifier = Modifier.fillMaxWidth()
                    )
                    Button(onClick = {
                        assistant.changeNickname(name)
                        saved = true
                    }) { Text(tr("সেভ", "Save")) }
                    if (saved) Text(tr("✓ সেভ হয়েছে", "✓ Saved"), color = Accent)
                }
                Page.LANGUAGE -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Chip("বাংলা", !Ui.english, Modifier.width(120.dp)) { assistant.changeUiLanguage(false) }
                    Chip("English", Ui.english, Modifier.width(120.dp)) { assistant.changeUiLanguage(true) }
                }
                Page.VOICE -> {
                    var pick by rememberSaveable { mutableStateOf(assistant.ownVoice) }
                    Text(tr("মোবাইলের নিজস্ব কণ্ঠ", "The phone's own voice"), fontWeight = FontWeight.Bold)
                    Chip(tr("মোবাইলের কণ্ঠ", "Phone voice"), pick == "", Modifier.fillMaxWidth()) { pick = "" }
                    OutlinedButton(onClick = {
                        voiceMessage = assistant.speaker.nextVoice()
                        assistant.tryVoice("")
                    }) { Text(tr("মোবাইলের কণ্ঠ বদলাও", "Change the phone voice")) }
                    OutlinedButton(onClick = host::voiceSettings) { Text(tr("কণ্ঠ ডাউনলোড ও সেটিংস", "Download voices")) }
                    Text(voiceMessage, fontSize = 13.sp, color = Soft)

                    Spacer(Modifier.height(14.dp))
                    Text(tr("মোটা-র অফলাইন কণ্ঠ (বাংলা, মেয়ে)", "MOTA's offline voice (Bengali, female)"), fontWeight = FontWeight.Bold)
                    Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Chip("Shobdo", pick == OfflineVoice.SHOBDO, Modifier.weight(1f)) { pick = OfflineVoice.SHOBDO }
                        Chip("Dhwani", pick == OfflineVoice.DHWANI, Modifier.weight(1f)) { pick = OfflineVoice.DHWANI }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { assistant.tryVoice(pick) }) { Text(tr("শুনুন", "Listen")) }
                        Button(onClick = { assistant.saveVoice(pick) }) { Text(tr("সেভ", "Save")) }
                    }
                    Text(
                        tr("এখন সেভ আছে: ", "Saved now: ") + assistant.ownVoice.replaceFirstChar { it.uppercase() }.ifEmpty { tr("মোবাইলের কণ্ঠ", "phone voice") },
                        fontSize = 13.sp, color = Accent
                    )
                    if (assistant.apiVoice) {
                        Text(tr("ভয়েস এপিআই চালু আছে, তাই আগে সেটাই বলবে।", "The voice API is on, so it is used first."), fontSize = 13.sp, color = Red)
                    }
                }
                Page.CAMERA -> {
                    SwitchRow(tr("ক্যামেরা দিয়ে দেখা", "Let MOTA use the camera"), camera) {
                        camera = it
                        assistant.store.camera = it
                    }
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = assistant::openCamera, enabled = camera) { Text(tr("ছবি তুলে দেখাও", "Take a photo")) }
                    Text(
                        tr("ছবিটি এআই কোম্পানির কাছে যায়। বলতেও পারেন: \"ক্যামেরা দিয়ে দেখো\"।", "The photo is sent to the AI company."),
                        fontSize = 13.sp, color = Soft
                    )
                }
                Page.PERMISSIONS -> {
                    SwitchRow(tr("অ্যাপ খুললেই ব্যাকগ্রাউন্ডে চালু হবে", "Run in background when the app opens"), auto) {
                        auto = it
                        assistant.store.autoBackground = it
                        if (it && !assistant.background) host.toggleBackground()
                    }
                    SwitchRow(tr("অ্যাপ খোলার আগে জিজ্ঞেস করবে", "Ask before opening apps"), askFirst) {
                        askFirst = it
                        assistant.store.askBeforeOpen = it
                    }
                    SwitchRow(tr("শুধু \"হেই মোটা\" বললে সাড়া দেবে", "Respond only to \"Hey MOTA\""), assistant.wakeWord, assistant::changeWakeWord)
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(onClick = host::allowOverlay) { Text(tr("ভাসমান আইকন ও বাইরে থেকে অ্যাপ খোলা", "Floating icon and opening apps")) }
                    OutlinedButton(onClick = host::allowPhotos) { Text(tr("ছবি (গ্যালারি) দেখা", "Photo access")) }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
