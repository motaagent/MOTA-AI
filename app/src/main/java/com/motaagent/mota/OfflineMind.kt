package com.motaagent.mota

/**
 * A small mind that works without the internet or a key: fixed rules, sums and what MOTA
 * remembers. It is not an AI model and says so when it does not know. Pure Kotlin, unit tested.
 */
class OfflineMind(private val pick: (Int) -> Int = { (0 until it).random() }) {

    /** Set once the user talks of dying or self-harm; no jokes or stories after that. */
    var serious = false
        private set

    private fun words(vararg list: String) = list.map { CommandParser.normalize(it) }
    private fun String.hasAny(list: List<String>) = list.any { contains(it) }
    private fun one(vararg list: String) = list[pick(list.size)]

    private val crisis = words(
        "আত্মহত্যা", "সুইসাইড", "মরে যেতে চাই", "মরে যেতে ইচ্ছে", "মরে যেতে ইচ্ছা", "মরতে চাই", "মরতে ইচ্ছে", "মরতে ইচ্ছা",
        "বাঁচতে চাই না", "বাঁচতে ইচ্ছে করে না", "বাঁচতে ইচ্ছা করে না", "বেঁচে থাকতে চাই না", "নিজেকে শেষ করে", "নিজের ক্ষতি",
        "suicide", "kill myself", "want to die", "end my life", "hurt myself", "morte chai", "more jete chai", "bachte chai na"
    )

    /** Called for every sentence, also those the online AI answers. */
    fun listen(text: String) {
        if (CommandParser.normalize(text).hasAny(crisis)) serious = true
    }

    /** The answer, or null when this small mind has none. */
    fun reply(text: String, bengali: Boolean, memories: List<String>, tasks: List<String>): String? {
        listen(text)
        val t = CommandParser.normalize(text)
        fun say(bn: String, en: String) = if (bengali) bn else en

        if (t.hasAny(crisis)) {
            return say(
                "বস, এটা শুনে আমি চিন্তিত। আপনি একা থাকবেন না। এখনই বিশ্বাসের কাউকে ডাকুন বা ফোন করুন। কান পেতে রই: 09612-119911। বিপদ এখনই হলে 999-এ কল করুন। আপনি কি এখন নিজের ক্ষতি করার কথা ভাবছেন?",
                "Boss, I am worried to hear this. Please do not stay alone. Call someone you trust now. Kaan Pete Roi: 09612-119911. If you are in danger now, call 999. Are you thinking of hurting yourself right now?"
            )
        }
        sum(t)?.let { return say("উত্তর: $it", "The answer is $it.") }

        if (t.hasAny(words("আমার নাম কী", "আমার নাম কি", "what is my name", "what's my name", "amar nam ki"))) {
            val name = memories.lastOrNull { CommandParser.normalize(it).hasAny(words("নাম", "name")) }
            return if (name == null) say("এখনো জানি না। বলুন, \"মনে রাখো আমার নাম ...\"।", "I do not know yet. Say \"remember that my name is ...\".")
            else say("আমার মনে আছে: $name", "I remember: $name")
        }
        if (t.hasAny(words("আমার সম্পর্কে", "আমার কথা কী মনে", "about me", "do you remember"))) {
            return if (memories.isEmpty()) say("এখনো কিছু মনে রাখতে বলেননি। বলুন, \"মনে রাখো ...\"।", "You have not asked me to remember anything yet.")
            else say("আমার মনে আছে: ", "I remember: ") + memories.takeLast(5).joinToString("; ")
        }
        if (t.hasAny(words("আমার কাজ", "কাজের তালিকা", "কী কী কাজ", "কি কি কাজ", "my tasks", "to do list"))) {
            return if (tasks.isEmpty()) say("তালিকায় কোনো কাজ নেই।", "Your task list is empty.")
            else say("আপনার কাজ: ", "Your tasks: ") + tasks.joinToString("; ")
        }
        if (serious) {
            return say(
                "বস, আমি আপনার কথা শুনছি। কাছের কারও সাথে এখনই কথা বলুন। কান পেতে রই: 09612-119911, জরুরি হলে 999।",
                "Boss, I am listening. Please talk to someone close now. Kaan Pete Roi: 09612-119911, emergency 999."
            )
        }
        if (t.hasAny(words("কেমন আছ", "কেমন আছেন", "কি খবর", "কী খবর", "how are you", "kemon acho", "kemon achen"))) {
            return say(
                one("ভালো আছি বস। আপনার দিন কেমন যাচ্ছে?", "আমি ঠিক আছি। আপনি খেয়েছেন তো?"),
                "I am fine, boss. How is your day going?"
            )
        }
        if (t.hasAny(words("মন খারাপ", "মন ভালো নেই", "ভালো লাগছে না", "ভাল্লাগছে না", "একা লাগ", "কষ্ট লাগ", "টেনশন", "i am sad", "feeling sad", "lonely", "mon kharap"))) {
            return say(
                "আহা বস। কী হয়েছে, বলবেন? আমি শুনছি। কাছের কারও সাথেও একটু কথা বলতে পারেন।",
                "I am sorry, boss. What happened? I am listening. Talking to someone close may help too."
            )
        }
        if (t.hasAny(words("ক্লান্ত", "টায়ার্ড", "ঘুম পাচ্ছে", "tired"))) {
            return say("অনেক ধকল গেছে মনে হচ্ছে। একটু বিশ্রাম নিন, বস।", "Sounds like a long day. Get some rest, boss.")
        }
        if (t.hasAny(words("বোর", "সময় কাটছে না", "bored", "গল্প করো", "আড্ডা"))) {
            return say("চলুন আড্ডা দিই। আজ সবচেয়ে ভালো কী হলো? চাইলে একটা কৌতুক বা ধাঁধাও বলতে পারি।", "Let us chat. What was the best part of today? I can also tell a joke or a riddle.")
        }
        if (t.hasAny(words("কৌতুক", "জোকস", "হাসাও", "joke"))) {
            return say(
                one(
                    "শিক্ষক: বলো তো, পাঁচটা আম থেকে দুটো খেলে কয়টা থাকে? ছাত্র: স্যার, আগে আমগুলো দিন, হাতে-কলমে দেখাই।",
                    "রোগী: ডাক্তার সাহেব, আমি সব ভুলে যাই। ডাক্তার: কবে থেকে? রোগী: কী কবে থেকে?",
                    "বাবা: পরীক্ষা কেমন হলো? ছেলে: প্রশ্ন খুব সোজা ছিল, উত্তরগুলোই কঠিন।"
                ),
                "Why did the phone need glasses? It lost all its contacts."
            )
        }
        if (t.hasAny(words("ধাঁধা", "riddle"))) {
            return say("বলুন তো: কী যত বেশি নেবেন, তত বড় হয়? উত্তর: গর্ত।", "What gets bigger the more you take from it? A hole.")
        }
        if (t.hasAny(words("গল্প বল", "একটা গল্প", "story"))) {
            return say(
                "এক চাষি রোজ একটা করে গাছ লাগাত। লোকে হাসত, বলত ছায়া তো তুমি পাবে না। চাষি বলত, আমি যে ছায়ায় বসি সেটাও কেউ লাগিয়েছিল।",
                "A farmer planted a tree every day. People laughed that he would never sit in its shade. He said someone had planted the shade he sat in."
            )
        }
        if (t.hasAny(words("অনুপ্রেরণা", "সাহস দাও", "মোটিভেশন", "motivat"))) {
            return say("বস, আজ ছোট একটা কাজ শেষ করুন। ছোট জয় থেকেই বড় সাহস আসে।", "Finish one small thing today, boss. Small wins build courage.")
        }
        if (t.hasAny(words("ধন্যবাদ", "থ্যাংক", "thank"))) return say("আপনাকেও ধন্যবাদ, বস।", "You are welcome, boss.")
        if (t.hasAny(words("তুমি ভালো", "ভালোবাসি", "love you", "good job", "সাবাশ"))) return say("শুনে ভালো লাগল, বস।", "That is nice to hear, boss.")
        if (t.hasAny(words("বিদায়", "আল্লাহ হাফেজ", "খোদা হাফেজ", "টাটা", "bye"))) return say("আল্লাহ হাফেজ, বস। ভালো থাকবেন।", "Goodbye, boss. Take care.")
        if (t.hasAny(words("কী করতে পার", "কি করতে পার", "what can you do", "ki korte paro"))) return help(bengali)
        if (t.split(" ").size <= 3 && t.split(" ").any { it in words("হাই", "হ্যালো", "hello", "hi", "hey") }) {
            return say("হ্যালো বস! বলুন, কী করব?", "Hello boss! What shall I do?")
        }
        friend(t, bengali)?.let { return it }
        return null
    }

    /** Everyday feelings and life, answered like a friend. */
    private fun friend(t: String, bengali: Boolean): String? {
        fun say(bn: String, en: String) = if (bengali) bn else en
        fun has(vararg list: String) = t.hasAny(words(*list))
        return when {
            has("রাগ হচ্ছে", "রাগ লাগছে", "মেজাজ খারাপ", "angry") ->
                say("ওহ, কে রাগাল বস? আগে একটা লম্বা শ্বাস নিন, তারপর আমাকে খুলে বলুন।", "Who upset you, boss? Take a slow breath, then tell me.")
            has("ঝগড়া", "বকা দিছে", "বকেছে") ->
                say("খারাপই লাগার কথা। কী নিয়ে হলো? মাথা ঠান্ডা হলে আবার কথা বললে অনেক সময় মিটে যায়।", "That hurts. What was it about? Talking again once calm often helps.")
            has("কাজের চাপ", "অনেক চাপ", "অফিসে সমস্যা", "stress") ->
                say("চাপটা বেশি যাচ্ছে বুঝছি। সবচেয়ে জরুরি একটা কাজ বলুন, সেটা তালিকায় তুলে রাখি।", "That is a lot of pressure. Name the most urgent job and I will note it.")
            has("ঘুম আসছে না", "ঘুম আসে না", "cant sleep", "can't sleep") ->
                say("ঘুম আসছে না? ফোনের আলো কমিয়ে একটু শুয়ে থাকুন। মাথায় কিছু ঘুরলে আমাকে বলে হালকা হোন।", "Cannot sleep? Dim the screen and lie back. If something is on your mind, tell me.")
            has("জ্বর", "শরীর খারাপ", "মাথা ব্যথা", "অসুস্থ") ->
                say("আহা, শরীরের দিকে খেয়াল রাখুন বস। বিশ্রাম নিন, বেশি খারাপ লাগলে বা না কমলে ডাক্তার দেখান।", "Take care, boss. Rest, and see a doctor if it is bad or does not ease.")
            has("পরীক্ষা", "ইন্টারভিউ", "exam", "interview") ->
                say("আপনি পারবেন বস। কবে? তারিখটা বললে মনে করিয়ে দেব।", "You can do it, boss. When is it?")
            has("ভালো খবর", "খুব খুশি", "পাস করেছি", "চাকরি পেয়েছি", "good news") ->
                say("বাহ, দারুণ খবর বস! শুনে আমারও ভালো লাগল। কীভাবে হলো, বলুন তো!", "Wonderful news, boss! Tell me how it happened!")
            has("টাকা নেই", "টাকার সমস্যা", "অভাব") ->
                say("টাকার টান খুব চিন্তার। কোন খরচটা আগে সামলাতে হবে বলুন, একসাথে ভাবি।", "Money trouble is hard. Tell me the most urgent cost and let us think.")
            else -> null
        }
    }

    /** Keeps the talk going when nothing else matched; questions get an honest "I do not know". */
    fun chat(text: String, bengali: Boolean): String {
        val t = " " + CommandParser.normalize(text) + " "
        val asking = text.contains("?") || words("কী", "কি", "কেন", "কিভাবে", "কীভাবে", "কোথায়", "কখন", "কে", "কত", "what", "why", "how", "where", "who", "when")
            .any { t.contains(" $it ") }
        return when {
            asking -> unknown(bengali)
            !bengali -> one("I see. Then what happened?", "I am listening, boss. Tell me more.", "Hmm. How do you feel about it?")
            else -> one("আচ্ছা, তারপর?", "শুনছি বস, আরেকটু বলুন।", "হুম, বুঝলাম। আপনার কেমন লাগছে এতে?", "তাই নাকি! তারপর কী হলো?")
        }
    }

    fun help(bengali: Boolean) =
        if (bengali) "অফলাইনে আমি পারি: সময়-তারিখ, হিসাব, অ্যালার্ম, টর্চ, ভলিউম, অ্যাপ খোলা, মনে রাখা, কাজের তালিকা, থ্রিডি মডেল আর টুকটাক গল্প।"
        else "Offline I can do: time and date, sums, alarms, torch, volume, opening apps, memory, tasks, 3D models and small talk."

    fun unknown(bengali: Boolean) =
        (if (bengali) "বস, এটা অফলাইনে জানি না। ইন্টারনেট আর এআই কী থাকলে বলতে পারব। " else "Boss, I do not know that offline. With internet and an AI key I could. ") + help(bengali)

    /** "12 + 8 * 2" or "12 আর 8 যোগ করলে কত". */
    private fun sum(t: String): String? {
        var s = " $t "
        Regex("(\\d+(?:\\.\\d+)?) (?:আর|এবং|and) (\\d+(?:\\.\\d+)?) (যোগ|গুণ)").find(s)?.let {
            s = s.replace(it.value, "${it.groupValues[1]} ${it.groupValues[3]} ${it.groupValues[2]}")
        }
        listOf("যোগ" to "+", "প্লাস" to "+", "plus" to "+", "বিয়োগ" to "-", "মাইনাস" to "-", "minus" to "-",
            "গুণ" to "*", "ইন্টু" to "*", "into" to "*", "times" to "*", "×" to "*", " x " to " * ",
            "ভাগ" to "/", "divided by" to "/", "÷" to "/"
        ).forEach { s = s.replace(CommandParser.normalize(it.first).let { w -> if (it.first == " x ") " x " else w }, " ${it.second.trim()} ") }
        val chain = Regex("\\d+(?:\\.\\d+)?(?:\\s*[-+*/]\\s*\\d+(?:\\.\\d+)?)+").find(s) ?: return null
        val rest = s.removeRange(chain.range).split(" ").filter { it.isNotBlank() }
        val allowed = words("কত", "হয়", "হবে", "করলে", "করো", "কর", "দাও", "বলো", "=", "সমান", "koto", "hoy", "what", "is", "what's", "calculate", "হিসাব")
        if (rest.any { it !in allowed }) return null
        val tokens = Regex("\\d+(?:\\.\\d+)?|[-+*/]").findAll(chain.value).map { it.value }.toList()
        // Multiplication and division first, then addition and subtraction.
        val terms = mutableListOf(tokens[0].toDouble())
        var i = 1
        while (i < tokens.size) {
            val n = tokens[i + 1].toDouble()
            when (tokens[i]) {
                "+" -> terms.add(n)
                "-" -> terms.add(-n)
                "*" -> terms[terms.lastIndex] = terms.last() * n
                else -> {
                    if (n == 0.0) return null
                    terms[terms.lastIndex] = terms.last() / n
                }
            }
            i += 2
        }
        val result = terms.sum()
        if (result.isNaN() || result.isInfinite()) return null
        return if (result == Math.rint(result) && Math.abs(result) < 1e15) result.toLong().toString()
        else String.format(java.util.Locale.US, "%.2f", result)
    }
}
