package com.motaagent.mota

import android.content.Context
import android.net.Uri
import android.provider.Settings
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
    private val app = context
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
    var handsFree by mutableStateOf(false)
        private set
    var background by mutableStateOf(false)
        private set
    var asleep by mutableStateOf(false)
        private set
    var tasks by mutableStateOf(store.tasks)
        private set
    var memories by mutableStateOf(store.memories)
        private set
    var attachments by mutableStateOf(listOf<Attachment>())
        private set

    private var visible = false
    private var introduced = false
    private var requestId = 0
    private var failures = 0

    val speaker: Speaker = Speaker(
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
                scheduleListen()
            }
        }
    )

    private val listenTask = Runnable { listenOnce() }

    fun onShow() {
        visible = true
        tasks = store.tasks
        if (!speaker.ready) speaker.start()
        scheduleListen()
    }

    fun onHide() {
        visible = false
        if (background) return
        handsFree = false
        stopListening()
        speaker.stop()
        if (mode != Mode.THINKING) mode = Mode.IDLE
    }

    /** Called by the background service when it starts and stops. */
    fun switchBackground(on: Boolean) {
        if (background == on) return
        background = on
        asleep = false
        if (on) {
            handsFree = true
            failures = 0
            status = "ব্যাকগ্রাউন্ডে চালু আছে।"
            scheduleListen()
        } else {
            handsFree = false
            stopListening()
            status = "বন্ধ করা হলো।"
            if (!visible) speaker.stop()
        }
    }

    /** One tap keeps the microphone on until the next tap. */
    fun switchHandsFree(on: Boolean) {
        handsFree = on
        asleep = false
        failures = 0
        if (on) {
            speaker.stop()
            mode = Mode.IDLE
            listenOnce()
        } else {
            stopListening()
            status = "Mic বন্ধ।"
        }
    }

    fun stopSpeaking() {
        speaker.stop()
        if (mode == Mode.SPEAKING) mode = Mode.IDLE
        scheduleListen()
    }

    private fun stopListening() {
        main.removeCallbacks(listenTask)
        listener.cancel()
        if (mode == Mode.LISTENING) mode = Mode.IDLE
    }

    fun changeLanguage() {
        language = if (language == "bn-BD") "en-US" else "bn-BD"
        store.language = language
        if (handsFree) {
            stopListening()
            scheduleListen()
        }
    }

    fun changeWakeWord(on: Boolean) {
        wakeWord = on
        store.wakeWord = on
    }

    fun clearHistory() {
        requestId++
        messages = emptyList()
        store.saveHistory(messages)
        if (mode == Mode.THINKING) mode = Mode.IDLE
    }

    fun removeTask(index: Int) {
        tasks = tasks.filterIndexed { i, _ -> i != index }
        store.tasks = tasks
    }

    fun removeMemory(index: Int) {
        memories = memories.filterIndexed { i, _ -> i != index }
        store.memories = memories
    }

    fun attach(uris: List<Uri>) {
        val read = uris.take(4).map { Attachments.read(app, it) }
        attachments = (attachments + read.filterNotNull()).take(4)
        if (read.any { it == null }) status = "কিছু File নেওয়া যায়নি (ছবি, PDF বা লেখা, ৪ MB-র মধ্যে দিন)।"
    }

    fun clearAttachments() {
        attachments = emptyList()
    }

    private fun scheduleListen(delay: Long = 500) {
        main.removeCallbacks(listenTask)
        if (handsFree && (visible || background)) main.postDelayed(listenTask, delay)
    }

    /** Listens for one sentence; hands-free mode calls it again and again. */
    private fun listenOnce() {
        if (!handsFree || !(visible || background)) return
        if (mode == Mode.SPEAKING || mode == Mode.THINKING) return
        if (!listener.available()) {
            handsFree = false
            status = "এই ফোনে Speech Recognition পাওয়া যায়নি। Google App চালু আছে কি দেখুন।"
            return
        }
        mode = Mode.LISTENING
        status = if (asleep) "ঘুমিয়ে আছি। বলুন \"অন হয়ে যাও\"" else "শুনছি... বলুন"
        listener.listen(
            language,
            onText = { heard ->
                failures = 0
                mode = Mode.IDLE
                understand(heard)
            },
            onError = { error ->
                mode = Mode.IDLE
                val silent = error == SpeechRecognizer.ERROR_NO_MATCH || error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT
                failures = if (silent) 0 else failures + 1
                if (failures >= 8) {
                    handsFree = false
                    status = "কথা শোনা যাচ্ছে না (কোড $error)। Mic বন্ধ করলাম।"
                } else {
                    scheduleListen(if (silent) 300 else 2000)
                }
            }
        )
    }

    private fun understand(heard: String) {
        val afterWake = CommandParser.afterWakeWord(heard)
        val said = afterWake?.takeIf { it.isNotEmpty() } ?: heard
        val command = CommandParser.parse(said)
        when {
            asleep -> if (command is Command.Wake) handle(said) else scheduleListen()
            pending != null -> {
                val yes = CommandParser.yesNo(said)
                if (yes == null) scheduleListen() else confirm(yes)
            }
            wakeWord && afterWake == null && command !is Command.Sleep -> scheduleListen()
            afterWake != null && afterWake.isEmpty() -> answer("জি, বলুন।")
            else -> handle(said)
        }
    }

    fun handle(input: String) {
        val text = input.trim()
        if (text.isEmpty() && attachments.isEmpty()) return
        stopListening()
        mode = Mode.IDLE
        val command = CommandParser.parse(text)
        if (attachments.isNotEmpty() || command is Command.Chat) {
            val files = attachments
            attachments = emptyList()
            chat(text.ifEmpty { "এই ফাইলটি দেখে বুঝিয়ে বলো।" }, files)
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
            Command.Sleep -> {
                asleep = true
                answer("ঠিক আছে, চুপ থাকছি। \"অন হয়ে যাও\" বললে আবার সাড়া দেব।")
            }
            Command.Wake -> {
                asleep = false
                answer("জি, আমি চালু আছি।")
            }
            is Command.Remember -> {
                memories = memories + command.text
                store.memories = memories
                answer("মনে রাখলাম।")
            }
            is Command.AddTask -> {
                tasks = tasks + command.text
                store.tasks = tasks
                answer("কাজটি তালিকায় যোগ করলাম।")
            }
            is Command.Navigate -> ask("ম্যাপে ${command.place} যাওয়ার রাস্তা খুলব?") { actions.navigate(command.place) }
            Command.ReadMessages -> readMessages()
            is Command.Reply -> reply(command.text)
            Command.LastPhoto -> lastPhoto()
        }
    }

    fun confirm(yes: Boolean) {
        val waiting = pending ?: return
        pending = null
        if (!yes) answer("ঠিক আছে, করলাম না।")
        else if (!waiting.run()) answer("দুঃখিত, এই ফোনে কাজটি করা গেল না।")
        else scheduleListen()
    }

    private fun chat(text: String, files: List<Attachment>) {
        val shown = if (files.isEmpty()) text else text + "\n📎 " + files.joinToString { it.name }
        add(Message(true, shown, ai = true))
        val history = messages
        val memory = memories
        think({ key, model -> Gemini.reply(key, model, history, memory, files) }) { answer(it, ai = true) }
    }

    /** Runs one AI request off the main thread. */
    private fun think(work: (String, String) -> Result<String>, onText: (String) -> Unit) {
        val key = store.apiKey
        if (key.isEmpty()) {
            answer("AI-র জন্য Settings-এ আপনার বিনামূল্যের API Key দিন।")
            return
        }
        mode = Mode.THINKING
        status = "ভাবছি..."
        val request = ++requestId
        val model = store.model
        Thread {
            val result = work(key, model)
            main.post {
                if (request != requestId) return@post
                mode = Mode.IDLE
                status = ""
                result.fold(
                    onSuccess = onText,
                    onFailure = { error ->
                        val reason = if (error is IllegalStateException) error.message.orEmpty()
                        else "AI-র সাথে যোগাযোগ করা যায়নি। ইন্টারনেট দেখুন।"
                        answer(reason)
                    }
                )
            }
        }.start()
    }

    private fun readMessages() {
        val latest = MessageService.latest().take(3)
        when {
            !MessageService.enabled(app) -> answer("আগে Settings থেকে মেসেজ পড়ার অনুমতি দিন।")
            latest.isEmpty() -> answer("নতুন কোনো মেসেজ পাইনি।")
            else -> answer(latest.joinToString("\n") { "${it.app}, ${it.sender}: ${it.text}" })
        }
    }

    /** Nothing is ever sent without the user's yes. */
    private fun reply(text: String) {
        val message = MessageService.latest().firstOrNull()
        if (message == null) {
            answer("উত্তর দেওয়ার মতো কোনো মেসেজ পাইনি।")
            return
        }
        fun offer(draft: String) = ask("${message.sender}-কে পাঠাব: \"$draft\"?") {
            val sent = MessageService.send(app, message, draft)
            if (sent) answer("পাঠিয়ে দিলাম।")
            sent
        }
        if (text.isNotEmpty()) {
            offer(text)
            return
        }
        ask("${message.sender}-এর মেসেজটি AI-কে পাঠিয়ে উত্তর লিখিয়ে নেব?") {
            val prompt = "Write only a short, polite reply, in the same language, to this message: ${message.text}"
            think({ key, model -> Gemini.reply(key, model, listOf(Message(true, prompt, ai = true))) }) { offer(it) }
            true
        }
    }

    private fun lastPhoto() {
        if (!actions.canReadPhotos()) {
            answer("আগে Settings থেকে ছবি দেখার অনুমতি দিন।")
            return
        }
        ask("আপনার শেষ ছবিটি AI-কে (Google) পাঠিয়ে দেখব?") {
            val photo = Attachments.latestPhoto(app)?.let { Attachments.read(app, it) }
            if (photo != null) chat("এই ছবিতে কী আছে বুঝিয়ে বলো।", listOf(photo))
            photo != null
        }
    }

    private fun ask(question: String, run: () -> Boolean) {
        // Android blocks opening screens from the background without this permission.
        if (!visible && !Settings.canDrawOverlays(app)) {
            answer("অ্যাপের বাইরে থেকে কিছু খুলতে Settings-এ ভাসমান আইকনের অনুমতি দিন।")
            return
        }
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
        stopListening()
        if ((visible || background) && speaker.speak(text)) mode = Mode.SPEAKING
        else {
            mode = Mode.IDLE
            scheduleListen()
        }
    }

    private fun add(message: Message) {
        messages = (messages + message).takeLast(Store.MAX_HISTORY)
        store.saveHistory(messages)
    }

    private fun now(pattern: String) = SimpleDateFormat(pattern, Locale("bn", "BD")).format(Date())

    private fun clock(hour: Int, minute: Int) = String.format(Locale.US, "%02d:%02d", hour, minute)
}
