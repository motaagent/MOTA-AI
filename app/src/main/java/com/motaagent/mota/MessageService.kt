package com.motaagent.mota

import android.app.Notification
import android.app.RemoteInput
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationManagerCompat

/** A message that can be answered from its notification. Kept in memory only. */
data class Incoming(
    val key: String,
    val app: String,
    val sender: String,
    val text: String,
    val reply: Notification.Action
)

/** Works only after the user turns on notification access for MOTA. */
class MessageService : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val notification = sbn.notification
        if (sbn.packageName == packageName) return
        if (notification.flags and Notification.FLAG_GROUP_SUMMARY != 0) return
        val reply = notification.actions?.firstOrNull { !it.remoteInputs.isNullOrEmpty() } ?: return
        val extras = notification.extras
        val sender = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString() ?: return
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: return
        val app = runCatching {
            packageManager.getApplicationLabel(packageManager.getApplicationInfo(sbn.packageName, 0)).toString()
        }.getOrDefault(sbn.packageName)
        synchronized(recent) {
            recent.removeAll { it.key == sbn.key }
            recent.add(0, Incoming(sbn.key, app, sender, text, reply))
            while (recent.size > 5) recent.removeAt(recent.lastIndex)
        }
    }

    companion object {
        private val recent = mutableListOf<Incoming>()

        fun latest(): List<Incoming> = synchronized(recent) { recent.toList() }

        fun enabled(context: Context) =
            NotificationManagerCompat.getEnabledListenerPackages(context).contains(context.packageName)

        fun send(context: Context, message: Incoming, text: String): Boolean = runCatching {
            val inputs: Array<RemoteInput> = message.reply.remoteInputs
            val results = Bundle()
            inputs.forEach { results.putCharSequence(it.resultKey, text) }
            val intent = Intent()
            RemoteInput.addResultsToIntent(inputs, intent, results)
            message.reply.actionIntent.send(context, 0, intent)
        }.isSuccess

        fun component(context: Context) = ComponentName(context, MessageService::class.java)
    }
}
