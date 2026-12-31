package com.motaagent.mota

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.util.Calendar

/** MOTA's own alarms, so that it can speak when they ring. */
object Alarms {
    const val LABEL = "label"

    private fun prefs(context: Context) = context.getSharedPreferences("alarms", Context.MODE_PRIVATE)

    private fun pending(context: Context, id: Int, label: String) = PendingIntent.getBroadcast(
        context, id,
        Intent(context, AlarmReceiver::class.java).putExtra(LABEL, label),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    )

    /** Rings at the next time the clock shows hour:minute. */
    fun set(context: Context, hour: Int, minute: Int, label: String, tomorrow: Boolean = false): Boolean {
        val time = Calendar.getInstance()
        val now = time.timeInMillis
        time.set(Calendar.HOUR_OF_DAY, hour)
        time.set(Calendar.MINUTE, minute)
        time.set(Calendar.SECOND, 0)
        time.set(Calendar.MILLISECOND, 0)
        if (tomorrow || time.timeInMillis <= now) time.add(Calendar.DAY_OF_YEAR, 1)
        val id = hour * 60 + minute
        if (!schedule(context, id, time.timeInMillis, label)) return false
        prefs(context).edit().putString("$id", "${time.timeInMillis}|$label").apply()
        return true
    }

    private fun schedule(context: Context, id: Int, at: Long, label: String) = runCatching {
        val open = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
        )
        context.getSystemService(AlarmManager::class.java)
            .setAlarmClock(AlarmManager.AlarmClockInfo(at, open), pending(context, id, label))
    }.isSuccess

    fun cancelAll(context: Context) {
        val manager = context.getSystemService(AlarmManager::class.java)
        prefs(context).all.keys.forEach { key ->
            key.toIntOrNull()?.let { manager.cancel(pending(context, it, "")) }
        }
        prefs(context).edit().clear().apply()
    }

    /** Android forgets alarms when the phone restarts. */
    fun restore(context: Context) {
        prefs(context).all.forEach { (key, value) ->
            val id = key.toIntOrNull() ?: return@forEach
            val parts = (value as? String)?.split("|", limit = 2) ?: return@forEach
            val at = parts[0].toLongOrNull() ?: return@forEach
            if (at > System.currentTimeMillis()) schedule(context, id, at, parts.getOrElse(1) { "" })
        }
    }
}
