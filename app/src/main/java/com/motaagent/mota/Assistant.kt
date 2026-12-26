package com.motaagent.mota

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.SpeechRecognizer
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

const val INTRO = "আসসালামু আলাইকুম! আমি মোটা। আপনাকে কীভাবে সাহায্য করতে পারি?"

enum class Mode { IDLE, LISTENING, THINKING, SPEAKING }

/** An action waiting for the user's yes. */
data class Pending(val question: String, val run: () -> Boolean)

/** MOTA's behaviour: listen, understand, ask before acting, answer and speak. */
class Assistant(context: Context) {
    val store = Store(context)
    private val actions = DeviceActions(context)
    private val listener = Listener(context)
    private val main = Handler(Looper.getMainLooper())

    var mode by mutableStateOf(Mode.IDLE)
        private set
    var status by mutableStateOf("কণ্ঠ প্রস্তুত হচ্ছে...")
    var messages by mutableStateOf(store.loadHistory())
        private set
    var pending by mutableStateOf<Pending?>(null)
        private set
    var language by mutableStateOf(store.language)
        private set
    var wakeWord by mutableStateOf(store.wakeWord)
        private set

    private var visible = false
    private var introduced = false
    private var requestId = 0
    private var wakeFailures = 0

    val speaker = Speaker(
        context,
        store,
        onReady = { label ->
            status = label
            if (!introduced) {
                introduced = true
                say(INTRO)
            }
        },
        onProblem = { status = it },
        onSpeaking = { speaking ->
            if (speaking && mode != Mode.LISTENING) {
                mode = Mode.SPEAKING
            } else if (!speaking && mode == Mode.SPEAKING) {
                mode = Mode.IDLE
                scheduleWake()
            }
        }
    )

    private val wakeTask = Runnable { listenForWakeWord() }

    fun onShow() {
        visible = true
        if (!speaker.ready) speaker.start()
        scheduleWake()
    }

    fun onHide() {
        visible = false
        main.removeCallbacks(wakeTask)
        listener.cancel()
        speaker.stop()
        if (mode != Mode.THINKING) mode = Mode.IDLE
    }

    fun destroy() {
        requestId++
        onHide()
        speaker.shutdown()
    }

    fun changeLanguage() {
        language = if (language == "bn-BD") "en-US" else "bn-BD"
        store.language = language
    }

    fun changeWakeWord(on: Boolean) {
        wakeWord = on
        store.wakeWord = on
        wakeFailures = 0
        if (on) {
            scheduleWake()
        } else {
            main.removeCallbacks(wakeTask)
            listener.cancel()
            mode = Mode.IDLE
        }
    }

    fun clearHistory() {
        requestId++
        messages = emptyList()
        store.saveHistory(messages)
        if (mode == Mode.THINKING) mode = Mode.IDLE
    }

    private fun scheduleWake(delay: Long = 800) {
        main.removeCallbacks(wakeTask)
        if (wakeWord && visible) main.postDelayed(wakeTask, delay)
    }

    private fun listenForWakeWord() {
        if (!wakeWord || !visible || mode != Mode.IDLE || pending != null || !listener.available()) return
        listener.listen(
            "bn-BD",
            onText = { heard ->
                wakeFailures = 0
                val rest = CommandParser.afterWakeWord(heard)
                when {
                    rest == null -> scheduleWake()
                    rest.isEmpty() -> startListening()
                    else -> handle(rest)
                }
            },
            onError = { error ->
                val silent = error == SpeechRecognizer.ERROR_NO_MATCH || error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT
                wakeFailures = if (silent) 0 else wakeFailures + 1
                if (wakeFailures >= 5) {
                    changeWakeWord(false)
                    status = "Wake Word বন্ধ করা হলো: কথা শোনা যাচ্ছে না (কোড $error)।"
                } else {
                    scheduleWake(1500)
                }
            }
        )
    }

    /** Call only after the microphone permission was granted. */
    fun startListening() {
        if (!listener.available()) {
            status = "এই ফোনে Speech Recognition পাওয়া যায়নি। Google App চালু আছে কি দেখুন।"
            return
        }
        main.removeCallbacks(wakeTask)
        speaker.stop()
        mode = Mode.LISTENING
        status = "শুনছি... বলুন"
        listener.listen(
            language,
            onText = {
                mode = Mode.IDLE
                status = ""
                handle(it)
            },
            onError = {
                mode = Mode.IDLE
                status = when (it) {
                    SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "বুঝতে পারিনি, আবার বলুন।"
                    SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "ইন্টারনেট সংযোগ দেখুন।"
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone-এর অনুমতি দিন।"
                    else -> "কথা শোনা যায়নি (কোড $it)।"
                }
                scheduleWake()
            }
        )
    }

    fun handle(input: String) {
        val text = input.trim()
        if (text.isEmpty()) return
        listener.cancel()
        main.removeCallbacks(wakeTask)
        mode = Mode.IDLE
        val command = CommandParser.parse(text)
        if (command is Command.Chat) {
            chat(text)
            return
        }
        add(Message(true, text))
        when (command) {
            Command.Time -> answer("এখন সময় " + now("h:mm a") + "।")
            Command.Date -> answer("আজ " + now("EEEE, d MMMM yyyy") + "।")
            Command.Greeting -> answer("ওয়ালাইকুম আসসালাম! কীভাবে সাহায্য করতে পারি?")
            Command.Identity -> answer("আমি মোটা, আপনার ব্যক্তিগত সহকারী।")
            is Command.Torch -> done(actions.torch(command.on), if (command.on) "টর্চ জ্বালালাম।" else "টর্চ বন্ধ করলাম।")
            is Command.Volume -> done(actions.volume(command.up), if (command.up) "ভলিউম বাড়ালাম।" else "ভলিউম কমালাম।")
            is Command.YouTube -> ask("ইউটিউবে \"${command.query}\" খুঁজব?") { actions.youtube(command.query) }
            is Command.Search -> ask("ইন্টারনেটে \"${command.query}\" খুঁজব?") { actions.webSearch(command.query) }
            is Command.OpenApp -> {
                val app = actions.findApp(command.name)
                if (app == null) answer("\"${command.name}\" নামে কোনো App পাইনি।")
                else ask("${app.first} খুলব?") { actions.open(app.second) }
            }
            is Command.Alarm -> ask("${clock(command.hour, command.minute)}-এ অ্যালার্ম দেব?") {
                actions.alarm(command.hour, command.minute)
            }
            is Command.Timer -> ask("${command.seconds / 60} মিনিট ${command.seconds % 60} সেকেন্ডের টাইমার দেব?") {
                actions.timer(command.seconds)
            }
            is Command.Reminder -> ask("Calendar-এ রিমাইন্ডার তৈরির পাতা খুলব? সেখানে Save চাপবেন।") {
                actions.reminder(command.text, command.hour, command.minute)
            }
            is Command.SystemSettings -> ask("ফোনের Settings খুলব?") { actions.settings(command.page) }
            is Command.Dial -> ask("${command.number} নম্বরটি Dialer-এ খুলব?") { actions.dial(command.number) }
            is Command.Chat -> Unit
        }
    }

    fun confirm(yes: Boolean) {
        val waiting = pending ?: return
        pending = null
        if (!yes) answer("ঠিক আছে, করলাম না।")
        else if (!waiting.run()) answer("দুঃখিত, এই ফোনে কাজটি করা গেল না।")
        else scheduleWake()
    }

    private fun chat(text: String) {
        add(Message(true, text, ai = true))
        val key = store.apiKey
        if (key.isEmpty()) {
            answer("AI উত্তরের জন্য Settings-এ আপনার বিনামূল্যের API Key দিন। সময়, অ্যালার্ম, App খোলা এসব Key ছাড়াই চলবে।")
            return
        }
        mode = Mode.THINKING
        status = "ভাবছি..."
        val request = ++requestId
        val history = messages
        val model = store.model
        Thread {
            val result = Gemini.reply(key, model, history)
            main.post {
                if (request != requestId) return@post
                mode = Mode.IDLE
                status = ""
                result.fold(
                    onSuccess = { answer(it, ai = true) },
                    onFailure = { error ->
                        val reason = if (error is IllegalStateException) error.message.orEmpty()
                        else "AI-র সাথে যোগাযোগ করা যায়নি। ইন্টারনেট দেখুন।"
                        answer(reason)
                    }
                )
            }
        }.start()
    }

    private fun ask(question: String, run: () -> Boolean) {
        pending = Pending(question, run)
        say(question)
    }

    private fun done(success: Boolean, message: String) =
        answer(if (success) message else "দুঃখিত, এই ফোনে কাজটি করা গেল না।")

    private fun answer(text: String, ai: Boolean = false) {
        add(Message(false, text, ai))
        say(text)
    }

    private fun say(text: String) {
        if (!visible || !speaker.speak(text)) scheduleWake() else mode = Mode.SPEAKING
    }

    private fun add(message: Message) {
        messages = (messages + message).takeLast(Store.MAX_HISTORY)
        store.saveHistory(messages)
    }

    private fun now(pattern: String) = SimpleDateFormat(pattern, Locale("bn", "BD")).format(Date())

    private fun clock(hour: Int, minute: Int) = String.format(Locale.US, "%02d:%02d", hour, minute)
}
