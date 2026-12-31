package com.motaagent.mota

/** Which app a sentence names, and small facts a person says about themselves. Pure Kotlin. */
object Understand {
    private fun n(text: String) = CommandParser.normalize(text)

    class App(val id: String, val label: String, val packageName: String, names: List<String>) {
        val spoken = names.map { CommandParser.normalize(it) }
    }

    // Longer names come first, so that "গুগল ম্যাপ" is not read as "গুগল".
    val apps = listOf(
        App("maps", "Maps", "com.google.android.apps.maps", listOf("গুগল ম্যাপ", "google maps", "ম্যাপ", "maps")),
        App("instagram", "Instagram", "com.instagram.android", listOf("ইনস্টাগ্রাম", "ইন্সটাগ্রাম", "instagram", "ইনস্টা", "insta")),
        App("facebook", "Facebook", "com.facebook.katana", listOf("ফেসবুক", "facebook")),
        App("messenger", "Messenger", "com.facebook.orca", listOf("মেসেঞ্জার", "messenger")),
        App("tiktok", "TikTok", "com.zhiliaoapp.musically", listOf("টিকটক", "tiktok")),
        App("playstore", "Play Store", "com.android.vending", listOf("প্লে স্টোর", "প্লেস্টোর", "play store", "playstore")),
        App("whatsapp", "WhatsApp", "com.whatsapp", listOf("হোয়াটসঅ্যাপ", "ওয়াটসঅ্যাপ", "whatsapp")),
        App("youtube", "YouTube", "com.google.android.youtube", listOf("ইউটিউব", "youtube"))
    )

    fun app(id: String) = apps.first { it.id == id }
    fun appFor(packageName: String) = apps.firstOrNull { it.packageName == packageName }

    private val endings = listOf("ে", "েতে", "তে", "য়", "-এ", " এ", "").map { if (it.startsWith(" ")) " এ" else n(it) }

    /** The first app named, and the sentence without its name. */
    fun mention(t: String): Pair<App, String>? {
        var best: Triple<Int, App, IntRange>? = null
        for (app in apps) for (name in app.spoken) {
            val tail = endings.joinToString("|") { Regex.escape(it) }
            val found = Regex("(?<= |^)${Regex.escape(name)}(?:$tail)(?= |$)").find(t) ?: continue
            if (best == null || found.range.first < best.first) best = Triple(found.range.first, app, found.range)
        }
        val (_, app, range) = best ?: return null
        return app to t.removeRange(range).replace(Regex("\\s+"), " ").trim()
    }

    private val starts = listOf(
        "আমার নাম ", "আমার বাড়ি ", "আমার বাসা ", "আমার জন্মদিন ", "আমার পছন্দের ", "আমার প্রিয় ", "আমি থাকি ",
        "my name is ", "my birthday is ", "my favourite ", "my favorite ", "i live in "
    ).map { n(it) + " " }
    private val endsWith = listOf("পছন্দ করি", "ভালো লাগে", "আমার পছন্দ", "আমি পছন্দ করি").map { " " + n(it) }
    private val asking = listOf("কী", "কি", "কে", "কেন", "কোথায়", "কবে", "কত", "কোন", "বলো", "what", "who", "where", "when", "which").map { n(it) }.toSet()

    /** "আমার নাম রিফাত" is worth remembering without being asked; a question is not. */
    fun fact(text: String): String? {
        val t = n(text)
        val words = t.split(" ")
        if (words.size !in 3..16 || text.contains('?') || words.any { it in asking } || Safety.secret(text)) return null
        val says = starts.any { t.startsWith(it) } ||
            (words.first() in listOf(n("আমি"), n("আমার")) && endsWith.any { t.endsWith(it) })
        return if (says) text.trim().trimEnd('।', '.') else null
    }
}
