package com.motaagent.mota

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Bitmap
import android.graphics.Path
import android.graphics.Rect
import android.os.Build
import android.os.Bundle
import android.view.Display
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

/**
 * Lets MOTA see and use the screen. It runs only after the user switches it on in the phone's
 * accessibility settings, and does nothing by itself: every action comes from a command.
 */
class MotaAccess : AccessibilityService() {

    override fun onServiceConnected() {
        instance = this
    }

    override fun onUnbind(intent: android.content.Intent?): Boolean {
        instance = null
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        instance = null
        super.onDestroy()
    }

    override fun onInterrupt() = Unit

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    /** The app in front, or null. */
    fun front(): String? = rootInActiveWindow?.packageName?.toString()

    private fun all(): List<AccessibilityNodeInfo> {
        val found = ArrayList<AccessibilityNodeInfo>()
        fun walk(node: AccessibilityNodeInfo, depth: Int) {
            if (found.size > 1500 || depth > 60) return
            found.add(node)
            for (i in 0 until node.childCount) node.getChild(i)?.let { walk(it, depth + 1) }
        }
        rootInActiveWindow?.let { walk(it, 0) }
        return found.filter { it.isVisibleToUser }
    }

    private fun label(node: AccessibilityNodeInfo) =
        listOfNotNull(node.text, node.contentDescription).joinToString(" ").trim()

    /** The words on screen. Password boxes are never read. */
    fun screenText(limit: Int = 3000): String =
        all().filterNot { it.isPassword }.map { label(it) }.filter { it.isNotEmpty() }.distinct().joinToString("\n").take(limit)

    private fun clickNode(node: AccessibilityNodeInfo): Boolean {
        var target: AccessibilityNodeInfo? = node
        while (target != null && !target.isClickable) target = target.parent
        if (target != null && target.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return true
        val box = Rect().also { node.getBoundsInScreen(it) }
        if (box.isEmpty) return false
        return gesture(box.exactCenterX(), box.exactCenterY(), box.exactCenterX(), box.exactCenterY(), 60)
    }

    private fun gesture(x1: Float, y1: Float, x2: Float, y2: Float, millis: Long): Boolean {
        val path = Path().apply {
            moveTo(x1, y1)
            if (x1 != x2 || y1 != y2) lineTo(x2, y2)
        }
        val stroke = GestureDescription.StrokeDescription(path, 0, millis)
        return dispatchGesture(GestureDescription.Builder().addStroke(stroke).build(), null, null)
    }

    /** The full label of the thing on screen that best matches the words, or null. */
    fun find(words: String): Pair<String, AccessibilityNodeInfo>? {
        val wanted = CommandParser.normalize(words)
        if (wanted.isEmpty()) return null
        val named = all().map { CommandParser.normalize(label(it)) to it }.filter { it.first.isNotEmpty() }
        val match = named.firstOrNull { it.first == wanted }
            ?: named.firstOrNull { it.first.startsWith(wanted) }
            ?: named.firstOrNull { it.first.contains(wanted) }
            ?: return null
        return label(match.second) to match.second
    }

    fun tap(node: AccessibilityNodeInfo) = clickNode(node)

    fun scroll(down: Boolean): Boolean {
        val screen = resources.displayMetrics
        val x = screen.widthPixels / 2f
        val low = screen.heightPixels * 0.75f
        val high = screen.heightPixels * 0.30f
        return gesture(x, if (down) low else high, x, if (down) high else low, 280)
    }

    fun back() = performGlobalAction(GLOBAL_ACTION_BACK)
    fun recents() = performGlobalAction(GLOBAL_ACTION_RECENTS)
    fun notifications() = performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS)

    private fun box(): AccessibilityNodeInfo? {
        val boxes = all().filter { it.isEditable && !it.isPassword }
        return boxes.firstOrNull { it.isFocused } ?: boxes.firstOrNull()
    }

    fun type(text: String): Boolean {
        val box = box() ?: return false
        val value = Bundle().apply { putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text) }
        return box.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, value)
    }

    /** Opens the app's own search if needed, types and presses enter. Runs on the main thread. */
    fun search(query: String, done: (Boolean) -> Unit) {
        val handler = android.os.Handler(mainLooper)
        val opened = if (box() != null) true else {
            val button = all().firstOrNull { node ->
                val name = (label(node) + " " + (node.viewIdResourceName ?: "")).lowercase()
                listOf("search", "সার্চ", "খুঁজ", "অনুসন্ধান").any { name.contains(it) }
            }
            button != null && clickNode(button)
        }
        if (!opened) {
            done(false)
            return
        }
        handler.postDelayed({
            val typed = type(query)
            if (!typed) done(false)
            else handler.postDelayed({
                if (Build.VERSION.SDK_INT >= 30) box()?.performAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_IME_ENTER.id)
                done(true)
            }, 500)
        }, 900)
    }

    /** The send button of WhatsApp or the SMS app. */
    fun pressSend(): Boolean {
        val button = all().firstOrNull { it.viewIdResourceName?.endsWith(":id/send") == true }
            ?: all().firstOrNull { label(it).lowercase() in listOf("send", "send sms", "পাঠান", "পাঠাও") }
        return button != null && clickNode(button)
    }

    /** Opens the first video of a YouTube results page. */
    fun playFirstVideo(): Boolean {
        val video = all().firstOrNull {
            val name = label(it).lowercase()
            name.contains("play video") || name.contains(" views") || name.contains("ভিউ")
        }
        return video != null && clickNode(video)
    }

    /** A picture of the screen; Android 11 and later. */
    fun picture(done: (Bitmap?) -> Unit) {
        if (Build.VERSION.SDK_INT < 30) {
            done(null)
            return
        }
        takeScreenshot(Display.DEFAULT_DISPLAY, mainExecutor, object : TakeScreenshotCallback {
            override fun onSuccess(result: ScreenshotResult) {
                val buffer = result.hardwareBuffer
                val bitmap = Bitmap.wrapHardwareBuffer(buffer, result.colorSpace)?.copy(Bitmap.Config.ARGB_8888, false)
                buffer.close()
                done(bitmap)
            }

            override fun onFailure(errorCode: Int) = done(null)
        })
    }

    companion object {
        @Volatile
        var instance: MotaAccess? = null
            private set
    }
}
