package com.motaagent.mota

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.Shader
import android.os.SystemClock
import android.view.View
import android.view.WindowManager
import kotlin.math.sin

/** Soft moving light along the sides of the screen while MOTA hears or talks. No words. */
class EdgeGlow(context: Context) : View(context) {
    /** 0 to 1: how loud the voice is now. */
    var level = 0f

    private val paint = Paint()
    private val hues = intArrayOf(Color.rgb(64, 156, 255), Color.rgb(139, 108, 255), Color.rgb(0, 229, 255), Color.rgb(64, 156, 255))
    private var shownLevel = 0f

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        if (w == 0f || h == 0f) return
        val time = SystemClock.uptimeMillis()
        shownLevel += (level - shownLevel) * 0.2f
        val breath = 0.5f + 0.5f * sin(time / 260f)
        val wide = resources.displayMetrics.density * (16f + 10f * breath + 22f * shownLevel)
        val shift = (time % 2400L) / 2400f * h
        fun strip(left: Float, top: Float, right: Float, bottom: Float, fromX: Float, fromY: Float, toX: Float, toY: Float) {
            // The colour runs along the edge and fades towards the middle of the screen.
            val vertical = fromY == toY
            val colours = if (vertical) {
                LinearGradient(0f, -shift, 0f, h - shift, hues, null, Shader.TileMode.REPEAT)
            } else {
                LinearGradient(-shift, 0f, w - shift, 0f, hues, null, Shader.TileMode.REPEAT)
            }
            val fade = LinearGradient(fromX, fromY, toX, toY, Color.BLACK, Color.TRANSPARENT, Shader.TileMode.CLAMP)
            paint.shader = android.graphics.ComposeShader(colours, fade, android.graphics.PorterDuff.Mode.DST_IN)
            canvas.drawRect(left, top, right, bottom, paint)
        }
        strip(0f, 0f, wide, h, 0f, 0f, wide, 0f)
        strip(w - wide, 0f, w, h, w, 0f, w - wide, 0f)
        strip(0f, h - wide, w, h, 0f, h, 0f, h - wide)
        postInvalidateDelayed(33)
    }

    companion object {
        /** A window over other apps that never takes a touch. */
        fun window() = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            // Android lets touches pass only through windows that are not fully solid.
            alpha = 0.8f
        }
    }
}
