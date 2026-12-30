package com.motaagent.mota

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import kotlin.math.abs

/** Keeps MOTA listening outside the app. Started only by the user's button. */
class AssistantService : Service() {
    private var bubble: View? = null
    private val assistant get() = (application as MotaApplication).assistant

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            assistant.switchBackground(false)
            stopSelf()
            return START_NOT_STICKY
        }
        val started = runCatching {
            if (Build.VERSION.SDK_INT >= 30) {
                startForeground(1, notification(), ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE)
            } else {
                startForeground(1, notification())
            }
        }.isSuccess
        if (!started) {
            assistant.status = tr("ব্যাকগ্রাউন্ড চালু করা গেল না।", "Could not start in the background.")
            stopSelf()
            return START_NOT_STICKY
        }
        assistant.switchBackground(true)
        showBubble()
        main.removeCallbacks(watch)
        main.post(watch)
        return START_NOT_STICKY
    }

    private fun notification(): Notification {
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel("mota", "MOTA", NotificationManager.IMPORTANCE_LOW)
        )
        val open = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
        )
        val stop = PendingIntent.getService(
            this, 1, Intent(this, javaClass).setAction(ACTION_STOP), PendingIntent.FLAG_IMMUTABLE
        )
        return Notification.Builder(this, "mota")
            .setSmallIcon(R.drawable.ic_foreground)
            .setContentTitle(tr("মোটা শুনছে", "MOTA is listening"))
            .setContentText(tr("বন্ধ করতে নিচের বোতাম চাপুন", "Use the button below to stop"))
            .setContentIntent(open)
            .addAction(Notification.Action.Builder(null, tr("বন্ধ করো", "Stop"), stop).build())
            .setOngoing(true)
            .build()
    }

    private var glow: EdgeGlow? = null
    private val main = Handler(Looper.getMainLooper())

    private val watch = object : Runnable {
        override fun run() {
            val active = assistant.glowing
            if (active) showGlow() else removeGlow()
            glow?.level = assistant.level
            main.postDelayed(this, if (active) 80L else 200L)
        }
    }

    private fun showGlow() {
        if (glow != null || !Settings.canDrawOverlays(this)) return
        val view = EdgeGlow(this)
        if (runCatching { getSystemService(WindowManager::class.java).addView(view, EdgeGlow.window()) }.isSuccess) glow = view
    }

    private fun removeGlow() {
        glow?.let { runCatching { getSystemService(WindowManager::class.java).removeView(it) } }
        glow = null
    }

    /** A small draggable icon over other apps; tapping it opens MOTA. */
    private fun showBubble() {
        if (bubble != null || !Settings.canDrawOverlays(this)) return
        val windows = getSystemService(WindowManager::class.java)
        val size = (56 * resources.displayMetrics.density).toInt()
        val params = WindowManager.LayoutParams(
            size, size,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            y = size * 4
        }
        val view = TextView(this).apply {
            text = "M"
            textSize = 22f
            gravity = Gravity.CENTER
            setTextColor(Ui.colors[2])
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Ui.colors[1])
                setStroke(4, Ui.colors[2])
            }
        }
        var downX = 0f
        var downY = 0f
        var startX = 0
        var startY = 0
        view.setOnTouchListener { v, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    downX = event.rawX
                    downY = event.rawY
                    startX = params.x
                    startY = params.y
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = startX + (event.rawX - downX).toInt()
                    params.y = startY + (event.rawY - downY).toInt()
                    windows.updateViewLayout(v, params)
                }
                MotionEvent.ACTION_UP -> if (abs(event.rawX - downX) < 20 && abs(event.rawY - downY) < 20 && !assistant.stopTalking()) {
                    runCatching {
                        startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    }
                }
            }
            true
        }
        if (runCatching { windows.addView(view, params) }.isSuccess) bubble = view
    }

    override fun onDestroy() {
        main.removeCallbacks(watch)
        removeGlow()
        bubble?.let { runCatching { getSystemService(WindowManager::class.java).removeView(it) } }
        bubble = null
        assistant.switchBackground(false)
        super.onDestroy()
    }

    companion object {
        private const val ACTION_STOP = "stop"
        fun start(context: Context) =
            context.startForegroundService(Intent(context, AssistantService::class.java))
        fun stop(context: Context) = context.stopService(Intent(context, AssistantService::class.java))
    }
}
