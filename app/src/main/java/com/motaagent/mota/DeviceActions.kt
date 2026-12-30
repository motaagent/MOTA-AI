package com.motaagent.mota

import android.app.SearchManager
import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.Uri
import android.provider.MediaStore
import android.provider.AlarmClock
import android.provider.CalendarContract
import android.provider.Settings
import java.util.Calendar

/** Phone actions. Every function returns false when the phone could not do it. */
class DeviceActions(private val context: Context) {

    private fun start(intent: Intent): Boolean = runCatching {
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }.isSuccess

    private val aliases = mapOf(
        "ইউটিউব" to "youtube", "হোয়াটসঅ্যাপ" to "whatsapp", "ফেসবুক" to "facebook",
        "মেসেঞ্জার" to "messenger", "ক্যামেরা" to "camera", "গ্যালারি" to "gallery",
        "ক্রোম" to "chrome", "সেটিংস" to "settings", "ক্যালকুলেটর" to "calculator",
        "ঘড়ি" to "clock", "ম্যাপ" to "maps", "ইমো" to "imo", "টিকটক" to "tiktok",
        "ইনস্টাগ্রাম" to "instagram", "টেলিগ্রাম" to "telegram", "বিকাশ" to "bkash",
        "নগদ" to "nagad", "প্লে স্টোর" to "play store", "জিমেইল" to "gmail",
        "ফেইসবুক" to "facebook", "হোয়াটস আপ" to "whatsapp", "ওয়াটসঅ্যাপ" to "whatsapp",
        "ইউ টিউব" to "youtube", "সেটিং" to "settings", "ফোন" to "phone", "কন্টাক্ট" to "contacts",
        "মেসেজ" to "messages", "ফাইল" to "files", "গুগল" to "google", "ম্যাপস" to "maps", "চ্যাটজিপিটি" to "chatgpt", "চ্যাট জিপিটি" to "chatgpt"
    ).mapKeys { CommandParser.normalize(it.key).replace(" ", "") }

    /** Finds an installed app by its visible name. Returns label and launch intent. */
    fun findApp(spoken: String): Pair<String, Intent>? {
        val joined = spoken.replace(" ", "")
        val wanted = (aliases[joined] ?: joined).replace(" ", "")
        if (wanted.length < 2) return null
        val manager = context.packageManager
        val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = manager.queryIntentActivities(launcher, 0).map {
            it.loadLabel(manager).toString() to it.activityInfo.packageName
        }
        fun key(label: String) = CommandParser.normalize(label).replace(" ", "")
        val match = apps.firstOrNull { key(it.first) == wanted }
            ?: apps.firstOrNull { key(it.first).startsWith(wanted) }
            ?: apps.firstOrNull { key(it.first).contains(wanted) }
            // Allow one or two misheard letters in longer names.
            ?: apps.filter { wanted.length >= 5 }
                .map { it to distance(key(it.first), wanted) }
                .filter { it.second <= wanted.length / 4 }
                .minByOrNull { it.second }?.first
            ?: CommandParser.soundKey(spoken).takeIf { it.length >= 2 }?.let { heard ->
                val named = apps.map { it to CommandParser.soundKey(it.first) }
                named.filter { it.second == heard }.minByOrNull { it.first.first.length }?.first
                    ?: named.filter { heard.length >= 4 && it.second.startsWith(heard) }
                        .minByOrNull { it.first.first.length }?.first
            }
            ?: return website(spoken)
        val intent = manager.getLaunchIntentForPackage(match.second) ?: return null
        return match.first to intent
    }

    /** Well-known services still open in the browser when their app is not installed. */
    private fun website(spoken: String): Pair<String, Intent>? {
        val heard = CommandParser.soundKey(spoken)
        val site = listOf(
            "ChatGPT" to "https://chatgpt.com", "Claude" to "https://claude.ai", "Gemini" to "https://gemini.google.com",
            "Facebook" to "https://facebook.com", "YouTube" to "https://youtube.com"
        ).firstOrNull { CommandParser.soundKey(it.first) == heard } ?: return null
        return site.first to Intent(Intent.ACTION_VIEW, Uri.parse(site.second))
    }

    private fun distance(a: String, b: String): Int {
        var row = IntArray(b.length + 1) { it }
        for (i in 1..a.length) {
            val next = IntArray(b.length + 1)
            next[0] = i
            for (j in 1..b.length) {
                val change = row[j - 1] + if (a[i - 1] == b[j - 1]) 0 else 1
                next[j] = minOf(change, row[j] + 1, next[j - 1] + 1)
            }
            row = next
        }
        return row[b.length]
    }

    fun open(intent: Intent) = start(intent)

    fun openPackage(name: String) = context.packageManager.getLaunchIntentForPackage(name)?.let { start(it) } == true

    /** Asks another app to search for the words; false if it cannot be asked. */
    fun searchIn(packageName: String, query: String): Boolean =
        if (packageName == "com.android.vending") start(Intent(Intent.ACTION_VIEW, Uri.parse("market://search?q=" + Uri.encode(query))).setPackage(packageName))
        else start(Intent(Intent.ACTION_SEARCH).setPackage(packageName).putExtra(android.app.SearchManager.QUERY, query))

    /** A search page of the app where it has one; otherwise just the app, with the words copied. */
    fun searchApp(app: Understand.App, query: String): Boolean {
        val words = Uri.encode(query)
        val address = when (app.id) {
            "youtube" -> "https://www.youtube.com/results?search_query=$words"
            "instagram" -> "https://www.instagram.com/explore/search/keyword/?q=$words"
            "facebook" -> "https://www.facebook.com/search/top/?q=$words"
            "tiktok" -> "https://www.tiktok.com/search?q=$words"
            "playstore" -> "market://search?q=$words"
            "maps" -> "geo:0,0?q=$words"
            else -> null
        }
        if (address != null && start(Intent(Intent.ACTION_VIEW, Uri.parse(address)).setPackage(app.packageName))) return true
        return openPackage(app.packageName)
    }

    /** Opens the chat with this person and the words already typed. */
    fun messageTo(number: String, text: String, whatsApp: Boolean): Boolean = start(
        if (whatsApp) Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/" + Contacts.international(number) + "?text=" + Uri.encode(text)))
            .setPackage("com.whatsapp")
        else Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:" + Uri.encode(number))).putExtra("sms_body", text)
    )

    fun copy(text: String) {
        context.getSystemService(android.content.ClipboardManager::class.java)
            .setPrimaryClip(android.content.ClipData.newPlainText("MOTA", text))
    }

    /** The foodpanda app if it is installed, otherwise its website. */
    fun foodApp() = findApp("foodpanda")?.let { start(it.second) }
        ?: start(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.foodpanda.com.bd")))

    /** Android does not let one app close another, so this returns to the home screen. */
    fun goHome() = start(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME))

    /** Puts the text into ChatGPT's message box; the user presses send. */
    fun chatGpt(text: String) =
        start(
            Intent(Intent.ACTION_SEND).setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, text)
                .setPackage("com.openai.chatgpt")
        ) || start(Intent(Intent.ACTION_VIEW, Uri.parse("https://chatgpt.com/?q=" + Uri.encode(text))))

    /** YouTube Music can start a song by itself; otherwise YouTube shows the results. */
    fun playSong(query: String) = start(
        Intent(MediaStore.INTENT_ACTION_MEDIA_PLAY_FROM_SEARCH)
            .setPackage("com.google.android.apps.youtube.music")
            .putExtra(SearchManager.QUERY, query)
    ) || youtube(query)

    /** Fills in the message; the user picks the person and presses send. */
    fun message(text: String, whatsApp: Boolean): Boolean {
        val intent = if (whatsApp) {
            Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text).setPackage("com.whatsapp")
        } else {
            Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:")).putExtra("sms_body", text)
        }
        return start(intent)
    }

    /** Opens an email draft; the user chooses the address and presses send. */
    fun mail(subject: String, body: String) = start(
        Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:?subject=" + Uri.encode(subject) + "&body=" + Uri.encode(body)))
    )

    fun youtube(query: String) = start(
        Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/results?search_query=" + Uri.encode(query)))
    )

    fun webSearch(query: String) =
        start(Intent(Intent.ACTION_WEB_SEARCH).putExtra(SearchManager.QUERY, query)) ||
            start(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=" + Uri.encode(query))))

    fun alarm(hour: Int, minute: Int) = start(
        Intent(AlarmClock.ACTION_SET_ALARM)
            .putExtra(AlarmClock.EXTRA_HOUR, hour)
            .putExtra(AlarmClock.EXTRA_MINUTES, minute)
            .putExtra(AlarmClock.EXTRA_MESSAGE, "MOTA")
    )

    fun timer(seconds: Int) = start(
        Intent(AlarmClock.ACTION_SET_TIMER)
            .putExtra(AlarmClock.EXTRA_LENGTH, seconds)
            .putExtra(AlarmClock.EXTRA_MESSAGE, "MOTA")
    )

    /** Opens the calendar's new event screen; the user reviews and saves it. */
    fun reminder(text: String, hour: Int?, minute: Int?): Boolean {
        val intent = Intent(Intent.ACTION_INSERT)
            .setData(CalendarContract.Events.CONTENT_URI)
            .putExtra(CalendarContract.Events.TITLE, text)
        if (hour != null && minute != null) {
            val time = Calendar.getInstance()
            val now = time.timeInMillis
            time.set(Calendar.HOUR_OF_DAY, hour)
            time.set(Calendar.MINUTE, minute)
            time.set(Calendar.SECOND, 0)
            if (time.timeInMillis <= now || text.contains(CommandParser.normalize("আগামীকাল")) || text.contains("tomorrow")) {
                time.add(Calendar.DAY_OF_YEAR, 1)
            }
            intent.putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, time.timeInMillis)
        }
        return start(intent)
    }

    fun torch(on: Boolean): Boolean = runCatching {
        val camera = context.getSystemService(CameraManager::class.java)
        val id = camera.cameraIdList.first {
            camera.getCameraCharacteristics(it).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
        }
        camera.setTorchMode(id, on)
    }.isSuccess

    fun volume(up: Boolean): Boolean = runCatching {
        val direction = if (up) AudioManager.ADJUST_RAISE else AudioManager.ADJUST_LOWER
        context.getSystemService(AudioManager::class.java)
            .adjustStreamVolume(AudioManager.STREAM_MUSIC, direction, AudioManager.FLAG_SHOW_UI)
    }.isSuccess

    fun settings(page: String) = start(
        Intent(
            when (page) {
                "wifi" -> Settings.ACTION_WIFI_SETTINGS
                "bluetooth" -> Settings.ACTION_BLUETOOTH_SETTINGS
                else -> Settings.ACTION_SETTINGS
            }
        )
    )

    fun navigate(place: String) =
        start(Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=" + Uri.encode(place))))

    fun canReadPhotos(): Boolean {
        val permission = if (android.os.Build.VERSION.SDK_INT >= 33) android.Manifest.permission.READ_MEDIA_IMAGES
        else android.Manifest.permission.READ_EXTERNAL_STORAGE
        return context.checkSelfPermission(permission) == android.content.pm.PackageManager.PERMISSION_GRANTED
    }

    /** Only fills in the dialer; the user presses the call button. */
    fun dial(number: String) = start(Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + Uri.encode(number))))
}
