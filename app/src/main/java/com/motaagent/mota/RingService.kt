package com.motaagent.mota

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.speech.tts.TextToSpeech
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Rings, then tells the user why, until stopped or after a few rounds. */
class RingService : Service() {
    private val main = Handler(Looper.getMainLooper())
    private var ringtone: Ringtone? = null
    private var tts: TextToSpeech? = null
    private var speakable = false
    private var message = ""
    private var round = 0

    private val alarmSound = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ALARM)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent == null || intent.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        val store = Store(this)
        Ui.english = store.english
        val locale = if (Ui.english) Locale.US else Locale("bn", "BD")
        val time = SimpleDateFormat("h:mm a", locale).format(Date())
        val label = intent.getStringExtra(Alarms.LABEL).orEmpty()
        val tasks = store.tasks.take(3).joinToString(", ")
        message = if (label.isEmpty()) {
            spoken("হ্যালো বস, এখন $time বাজে। আপনার ওঠার সময় হয়ে গেছে।", "Hello boss, it is $time. Time to get up.") +
                (if (tasks.isEmpty()) "" else spoken(" আজকের কাজ: ", " Today's tasks: ") + tasks)
        } else {
            spoken("বস, এখন $time বাজে। আপনি বলতে বলেছিলেন: ", "Boss, it is $time. You asked me to tell you: ") + label
        }
        startForeground(2, notification())
        tts?.shutdown()
        tts = TextToSpeech(this) { result ->
            speakable = result == TextToSpeech.SUCCESS
            tts?.language = locale
            tts?.setAudioAttributes(alarmSound)
        }
        round = 0
        main.removeCallbacksAndMessages(null)
        ring()
        return START_NOT_STICKY
    }

    private fun ring() {
        if (++round > 6) {
            stopSelf()
            return
        }
        ringtone?.stop()
        ringtone = RingtoneManager.getRingtone(this, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM))
        ringtone?.audioAttributes = alarmSound
        ringtone?.play()
        main.postDelayed({
            ringtone?.stop()
            if (speakable) tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "alarm")
        }, 5000)
        main.postDelayed({ ring() }, 18000)
    }

    private fun notification(): Notification {
        getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel("alarm", "MOTA Alarm", NotificationManager.IMPORTANCE_HIGH)
        )
        val stop = PendingIntent.getService(
            this, 2, Intent(this, javaClass).setAction(ACTION_STOP), PendingIntent.FLAG_IMMUTABLE
        )
        return Notification.Builder(this, "alarm")
            .setSmallIcon(R.drawable.ic_foreground)
            .setContentTitle(tr("মোটা অ্যালার্ম", "MOTA alarm"))
            .setContentText(message)
            .setStyle(Notification.BigTextStyle().bigText(message))
            .addAction(Notification.Action.Builder(null, tr("বন্ধ করো", "Stop"), stop).build())
            .setDeleteIntent(stop)
            .setOngoing(true)
            .build()
    }

    override fun onDestroy() {
        main.removeCallbacksAndMessages(null)
        ringtone?.stop()
        tts?.shutdown()
        super.onDestroy()
    }

    companion object {
        private const val ACTION_STOP = "stop_alarm"
        fun stop(context: Context) = context.stopService(Intent(context, RingService::class.java))
    }
}

/** The ringing message is spoken: Bengali unless the conversation is in English. */
private fun spoken(bn: String, en: String) = if (Talk.current == Talk.ENGLISH) en else bn
