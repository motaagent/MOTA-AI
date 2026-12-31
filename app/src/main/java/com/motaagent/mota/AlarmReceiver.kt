package com.motaagent.mota

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            Alarms.restore(context)
        } else {
            runCatching {
                context.startForegroundService(
                    Intent(context, RingService::class.java)
                        .putExtra(Alarms.LABEL, intent.getStringExtra(Alarms.LABEL))
                )
            }
        }
    }
}
