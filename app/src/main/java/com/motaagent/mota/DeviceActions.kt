package com.motaagent.mota

import android.app.SearchManager
import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.Uri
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
        "নগদ" to "nagad", "প্লে স্টোর" to "play store", "জিমেইল" to "gmail"
    ).mapKeys { CommandParser.normalize(it.key) }

    /** Finds an installed app by its visible name. Returns label and launch intent. */
    fun findApp(spoken: String): Pair<String, Intent>? {
        val wanted = (aliases[spoken] ?: spoken).replace(" ", "")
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
            ?: return null
        val intent = manager.getLaunchIntentForPackage(match.second) ?: return null
        return match.first to intent
    }

    fun open(intent: Intent) = start(intent)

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
