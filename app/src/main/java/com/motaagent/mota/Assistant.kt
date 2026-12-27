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

val INTRO: String
    get() = tr(
        "আসসালামু আলাইকুম! আমি মোটা। আপনাকে কীভাবে সাহায্য করতে পারি?",
        "Assalamu alaikum! I am MOTA. How can I help you?"
    )

enum class Mode { IDLE, LISTENING, THINKING, SPEAKING }

/** An action waiting for the user's yes. */
data class Pending(val question: String, val run: () -> Boolean)

/** MOTA's behaviour: listen, understand, ask before acting, answer and speak. */
class Assistant(context: Context) {
    private val app = context
    val store = Store(context)

    init {
        Ui.english = store.english
        Ui.accent = store.accent
        AiServer.url = store.serverUrl
        AiServer.model = store.serverModel
    }
    private val actions = DeviceActions(context)
    private val listener = Listener(context)
    private val main = Handler(Looper.getMainLooper())

    var mode by mutableStateOf(Mode.IDLE)
        private set
    var status by mutableStateOf(tr("কণ্ঠ প্রস্তুত হচ্ছে...", "Preparing voice..."))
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

    /** How loud the microphone hears the user, 0 to 1. */
    var level by mutableStateOf(0f)
        private set

    /** The background service shows these on top of other apps. */
    var onNotice: ((String) -> Unit)? = null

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
            status = tr("ব্যাকগ্রাউন্ডে চালু আছে।", "Running in the background.")
            scheduleListen()
        } else {
            handsFree = false
            stopListening()
            status = tr("বন্ধ করা হলো।", "Stopped.")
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
            status = tr("Mic বন্ধ।", "Mic off.")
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

    fun changeUiLanguage(english: Boolean) {
        Ui.english = english
        store.english = english
        status = ""
        language = if (english) "en-US" else "bn-BD"
        store.language = language
        if (handsFree) {
            stopListening()
            scheduleListen()
        }
    }

    fun changeAccent(index: Int) {
        Ui.accent = index
        store.accent = index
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
        if (read.any { it == null }) status = tr("কিছু File নেওয়া যায়নি (ছবি, PDF বা লেখা, ৪ MB-র মধ্যে দিন)।", "Some files could not be added (photo, PDF or text, up to 4 MB).")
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
            status = tr("এই ফোনে Speech Recognition পাওয়া যায়নি। Google App চালু আছে কি দেখুন।", "Speech recognition is not available. Check that the Google app is enabled.")
            return
        }
        mode = Mode.LISTENING
        status = tr("মাইক প্রস্তুত হচ্ছে...", "Getting the mic ready...")
        listener.listen(
            language,
            onReady = {
                status = if (asleep) tr("ঘুমিয়ে আছি। বলুন \"অন হয়ে যাও\"", "Sleeping. Say \"wake up\"")
                else tr("🟢 এখন বলুন", "🟢 Speak now")
            },
            onLevel = { level = it },
            onPartial = { status = tr("শুনছি: ", "Hearing: ") + it },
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
                    status = tr("কথা শোনা যাচ্ছে না (কোড $error)। Mic বন্ধ করলাম।", "Cannot hear (code $error). Mic turned off.")
                } else {
                    scheduleListen(if (silent) 300 else 2000)
                }
            }
        )
    }

    private fun understand(guesses: List<String>) {
        // Prefer a guess that is a known command over the recogniser's first choice.
        val heard = guesses.firstOrNull {
            CommandParser.parse(CommandParser.afterWakeWord(it) ?: it) !is Command.Chat
        } ?: guesses.first()
        status = tr("শুনলাম: ", "Heard: ") + heard
        val afterWake = CommandParser.afterWakeWord(heard)
        val said = afterWake?.takeIf { it.isNotEmpty() } ?: heard
        val command = CommandParser.parse(said)
        if (!asleep && (afterWake != null || !wakeWord)) onNotice?.invoke(heard)
        when {
            asleep -> if (command is Command.Wake) handle(said) else scheduleListen()
            pending != null && CommandParser.yesNo(said) != null -> confirm(CommandParser.yesNo(said) == true)
            wakeWord && afterWake == null && command !is Command.Sleep -> scheduleListen()
            afterWake != null && afterWake.isEmpty() -> answer(tr("জি, বলুন।", "Yes, tell me."))
            else -> handle(said)
        }
    }

    fun handle(input: String) {
        val text = input.trim()
        if (text.isEmpty() && attachments.isEmpty()) return
        stopListening()
        mode = Mode.IDLE
        pending = null
        val command = CommandParser.parse(text)
        if (attachments.isNotEmpty() || command is Command.Chat) {
            val files = attachments
            attachments = emptyList()
            chat(text.ifEmpty { "এই ফাইলটি দেখে বুঝিয়ে বলো।" }, files)
            return
        }
        add(Message(true, text))
        when (command) {
            Command.Time -> answer(tr("এখন সময় " + now("h:mm a") + "।", "It is " + now("h:mm a") + "."))
            Command.Date -> answer(tr("আজ " + now("EEEE, d MMMM yyyy") + "।", "Today is " + now("EEEE, d MMMM yyyy") + "."))
            Command.Greeting -> answer(tr("ওয়ালাইকুম আসসালাম! কীভাবে সাহায্য করতে পারি?", "Walaikum assalam! How can I help?"))
            Command.Identity -> answer(tr("আমি মোটা, আপনার ব্যক্তিগত সহকারী।", "I am MOTA, your personal assistant."))
            is Command.Torch -> done(actions.torch(command.on), if (command.on) tr("টর্চ জ্বালালাম।", "Torch on.") else tr("টর্চ বন্ধ করলাম।", "Torch off."))
            is Command.Volume -> done(actions.volume(command.up), if (command.up) tr("ভলিউম বাড়ালাম।", "Volume up.") else tr("ভলিউম কমালাম।", "Volume down."))
            is Command.YouTube -> openNow(tr("ইউটিউব", "YouTube")) { actions.youtube(command.query) }
            is Command.Search -> openNow(tr("ইন্টারনেট সার্চ", "web search")) { actions.webSearch(command.query) }
            is Command.OpenApp -> {
                val app = actions.findApp(command.name)
                if (app == null) answer(tr("\"${command.name}\" নামে কোনো App পাইনি।", "I found no app named \"${command.name}\"."))
                else if (store.askBeforeOpen) ask(tr("${app.first} খুলব?", "Open ${app.first}?")) { actions.open(app.second) }
                else openNow(app.first) { actions.open(app.second) }
            }
            is Command.Alarm -> {
                val set = Alarms.set(app, command.hour, command.minute, "")
                val at = clock(command.hour, command.minute)
                done(set, tr("$at-এ অ্যালার্ম দিলাম। তখন আমি ডেকে দেব।", "Alarm set for $at. I will call you."))
            }
            Command.CancelAlarm -> {
                RingService.stop(app)
                Alarms.cancelAll(app)
                answer(tr("অ্যালার্ম বন্ধ করলাম।", "Alarms turned off."))
            }
            Command.ShowMota -> {
                if (!visible && Settings.canDrawOverlays(app)) {
                    actions.open(android.content.Intent(app, MainActivity::class.java))
                }
                answer(tr("জি বস, বলুন।", "Yes boss, tell me."))
            }
            is Command.Timer -> ask(tr("${command.seconds / 60} মিনিট ${command.seconds % 60} সেকেন্ডের টাইমার দেব?", "Set a ${command.seconds / 60} min ${command.seconds % 60} sec timer?")) {
                actions.timer(command.seconds)
            }
            is Command.Reminder -> {
                val hour = command.hour
                val minute = command.minute
                if (hour != null && minute != null) {
                    val tomorrow = command.text.contains(CommandParser.normalize("আগামীকাল")) || command.text.contains("tomorrow")
                    done(
                        Alarms.set(app, hour, minute, command.text, tomorrow),
                        tr("${clock(hour, minute)}-এ মনে করিয়ে দেব।", "I will remind you at ${clock(hour, minute)}.")
                    )
                } else {
                    answer(tr("কয়টায় মনে করাব, সময়সহ বলুন।", "Tell me the time for the reminder."))
                }
            }
            is Command.SystemSettings -> ask(tr("ফোনের Settings খুলব?", "Open phone settings?")) { actions.settings(command.page) }
            is Command.Dial -> ask(tr("${command.number} নম্বরটি Dialer-এ খুলব?", "Open ${command.number} in the dialer?")) { actions.dial(command.number) }
            is Command.Chat -> Unit
            Command.Sleep -> {
                asleep = true
                answer(tr("ঠিক আছে, চুপ থাকছি। \"অন হয়ে যাও\" বললে আবার সাড়া দেব।", "Okay, I will stay quiet until you say \"wake up\"."))
            }
            Command.Wake -> {
                asleep = false
                answer(tr("জি, আমি চালু আছি।", "Yes, I am on."))
            }
            is Command.Remember -> {
                memories = memories + command.text
                store.memories = memories
                answer(tr("মনে রাখলাম।", "I will remember that."))
            }
            is Command.AddTask -> {
                tasks = tasks + command.text
                store.tasks = tasks
                answer(tr("কাজটি তালিকায় যোগ করলাম।", "Task added."))
            }
            is Command.Navigate -> ask(tr("ম্যাপে ${command.place} যাওয়ার রাস্তা খুলব?", "Open directions to ${command.place} in Maps?")) { actions.navigate(command.place) }
            Command.LastPhoto -> lastPhoto()
            Command.CloseApp ->
                openNow(tr("হোম স্ক্রিন", "home screen")) { actions.goHome() }
            is Command.AskChatGpt -> openNow("ChatGPT") { actions.chatGpt(command.query) }
            is Command.ChatGptImage -> chatGptImage(command.subject)
        }
    }

    fun confirm(yes: Boolean) {
        val waiting = pending ?: return
        pending = null
        if (!yes) answer(tr("ঠিক আছে, করলাম না।", "Okay, cancelled."))
        else if (!waiting.run()) answer(tr("দুঃখিত, এই ফোনে কাজটি করা গেল না।", "Sorry, this phone could not do that."))
        else scheduleListen()
    }

    private fun chat(text: String, files: List<Attachment>) {
        val shown = if (files.isEmpty()) text else text + "\n📎 " + files.joinToString { it.name }
        add(Message(true, shown, ai = true))
        val history = messages
        val memory = memories
        think({ key, model -> Gemini.reply(key, model, history, memory, files) }) { answer(remember(it), ai = true) }
    }

    /** Saves the facts the AI marked and removes those lines from the spoken answer. */
    private fun remember(reply: String): String {
        val (marked, rest) = reply.lines().partition { it.trim().startsWith("MEMORY:") }
        val facts = marked.map { it.trim().removePrefix("MEMORY:").trim() }
            .filter { it.isNotEmpty() && it !in memories }
        if (facts.isNotEmpty()) {
            memories = (memories + facts).takeLast(30)
            store.memories = memories
        }
        return rest.joinToString("\n").trim().ifEmpty { tr("মনে রাখলাম।", "I will remember that.") }
    }

    private fun chatGptImage(subject: String) {
        fun send(prompt: String) = openNow("ChatGPT") { actions.chatGpt("Generate an image: $prompt") }
        if (store.apiKey.isEmpty()) {
            send(subject)
            return
        }
        val request = "Write one detailed English image generation prompt for this idea: $subject. Output only the prompt."
        think({ key, model -> Gemini.reply(key, model, listOf(Message(true, request, ai = true))) }) { send(it) }
    }

    /** Runs one AI request off the main thread. */
    private fun think(work: (String, String) -> Result<String>, onText: (String) -> Unit) {
        val key = store.apiKey
        if (key.isEmpty()) {
            answer(tr("AI-র জন্য Settings-এ আপনার বিনামূল্যের API Key দিন।", "Add your free API key in Settings for AI answers."))
            return
        }
        mode = Mode.THINKING
        status = tr("ভাবছি...", "Thinking...")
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
                        else tr("AI-র সাথে যোগাযোগ করা যায়নি। ইন্টারনেট দেখুন।", "Could not reach the AI. Check the internet.")
                        answer(reason)
                    }
                )
            }
        }.start()
    }

    private fun lastPhoto() {
        if (!actions.canReadPhotos()) {
            answer(tr("আগে Settings থেকে ছবি দেখার অনুমতি দিন।", "Allow photo access in Settings first."))
            return
        }
        ask(tr("আপনার শেষ ছবিটি AI-কে (Google) পাঠিয়ে দেখব?", "Send your latest photo to the AI?")) {
            val photo = Attachments.latestPhoto(app)?.let { Attachments.read(app, it) }
            if (photo != null) chat("এই ছবিতে কী আছে বুঝিয়ে বলো।", listOf(photo))
            photo != null
        }
    }

    /** For harmless actions the user just asked for by name. */
    private fun openNow(name: String, run: () -> Boolean) {
        if (!visible && !Settings.canDrawOverlays(app)) {
            answer(tr("অ্যাপের বাইরে থেকে কিছু খুলতে Settings-এ ভাসমান আইকনের অনুমতি দিন।", "Allow the floating icon in Settings to open things from outside the app."))
        } else {
            done(run(), tr("$name খুলছি।", "Opening $name."))
        }
    }

    private fun ask(question: String, run: () -> Boolean) {
        // Android blocks opening screens from the background without this permission.
        if (!visible && !Settings.canDrawOverlays(app)) {
            answer(tr("অ্যাপের বাইরে থেকে কিছু খুলতে Settings-এ ভাসমান আইকনের অনুমতি দিন।", "Allow the floating icon in Settings to open things from outside the app."))
            return
        }
        pending = Pending(question, run)
        say(question)
    }

    private fun done(success: Boolean, message: String) =
        answer(if (success) message else tr("দুঃখিত, এই ফোনে কাজটি করা গেল না।", "Sorry, this phone could not do that."))

    private fun answer(text: String, ai: Boolean = false) {
        add(Message(false, text, ai))
        onNotice?.invoke(text)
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

    private fun now(pattern: String) = SimpleDateFormat(pattern, if (Ui.english) Locale.US else Locale("bn", "BD")).format(Date())

    private fun clock(hour: Int, minute: Int) = String.format(Locale.US, "%02d:%02d", hour, minute)
}
