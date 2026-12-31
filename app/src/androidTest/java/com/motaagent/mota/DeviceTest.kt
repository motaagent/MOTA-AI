package com.motaagent.mota

import android.app.UiAutomation
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.provider.Settings
import android.util.Base64
import android.util.Log
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import android.view.WindowManager
import org.junit.Ignore
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.ByteArrayOutputStream
import kotlin.math.abs

@RunWith(AndroidJUnit4::class)
class DeviceTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    // The usual test connection switches accessibility services off; this one leaves MOTA's on.
    private val automation by lazy { instrumentation.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES) }

    /** Both offline voices must make real sound from Bengali text. */
    /** Real requests to the free sources; the answers are logged for reading. */
    @Test fun internetWithoutKey() {
        listOf("পদ্মা সেতু সম্পর্কে বলো", "বাংলাদেশের রাজধানী কী", "আজকের খবর বলো", "ঢাকার আবহাওয়া কেমন").forEach {
            val answer = runCatching { Web.answer(Web.query(it)!!, true) }
            Log.i("MOTAWEB", "$it => ${answer.getOrElse { e -> "ERROR $e" }}")
        }
    }

    @Test fun offlineVoicesSpeak() {
        val voice = OfflineVoice(instrumentation.targetContext)
        val text = "হ্যালো বস! আমি মোটা। আজ সময় 5:30, আপনাকে কীভাবে সাহায্য করতে পারি?"
        for (name in listOf(OfflineVoice.SHOBDO, OfflineVoice.DHWANI)) {
            val began = System.currentTimeMillis()
            val (sound, rate) = voice.render(text, name)
            val seconds = sound.size.toFloat() / rate
            val peak = sound.maxOf { abs(it) }
            Log.i("MOTATEST", "$name seconds=$seconds peak=$peak took=${System.currentTimeMillis() - began}ms")
            assertTrue("$name was too short", seconds > 2f && seconds < 30f)
            assertTrue("$name was silent", peak > 0.01f)
            // How long until the first words of a new answer can be heard.
            val answer = "জি বস, এখনই দেখছি, একটু অপেক্ষা করুন। আর কিছু লাগবে?"
            for (part in listOf(answer, Chunks.split(answer).first())) {
                val start = System.currentTimeMillis()
                voice.render(part, name)
                Log.i("MOTATEST", "$name made ${part.length} letters in ${System.currentTimeMillis() - start}ms")
            }
        }
    }

    /** Prints small pictures of the opening animation and the home screen into the log. */
    @Test fun screens() {
        val context = instrumentation.targetContext
        automation.executeShellCommand("pm grant ${context.packageName} android.permission.RECORD_AUDIO")
        val intent = Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        // The emulator starts slowly, so the opening animation is photographed several times.
        for (i in 1..5) {
            Thread.sleep(700)
            shot("splash$i")
        }
        Thread.sleep(6000)
        shot("home")
        // Type a command the way the user would and photograph the 3D model.
        val box = find(automation.rootInActiveWindow) { it.isEditable }
        assertTrue("no text box", box != null)
        val text = Bundle().apply { putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, "3d house banao") }
        box!!.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, text)
        Thread.sleep(1500)
        val send = find(automation.rootInActiveWindow) {
            it.contentDescription?.toString() in listOf("পাঠাও", "Send")
        }
        assertTrue("no send button", send != null)
        var target = send
        while (target != null && !target.isClickable) target = target.parent
        target!!.performAction(AccessibilityNodeInfo.ACTION_CLICK)
        Thread.sleep(4000)
        assertTrue("no 3D dialog", find(automation.rootInActiveWindow) {
            it.text?.toString()?.contains("3D") == true || it.text?.toString()?.contains("থ্রিডি:") == true
        } != null)
        shot("model")
    }

    /** Screen control must read, tap, search and photograph a real app (the phone's settings). */
    @Ignore("Screen control is not declared, so that phones allow the app to be installed.")
    @Test fun screenControl() {
        val context = instrumentation.targetContext
        shell("settings put secure enabled_accessibility_services ${context.packageName}/${MotaAccess::class.java.name}")
        shell("settings put secure accessibility_enabled 1")
        for (i in 1..40) if (MotaAccess.instance == null) Thread.sleep(500)
        val access = MotaAccess.instance
        assertTrue("service did not start", access != null)
        context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
        Thread.sleep(5000)
        var text = ""
        var front: String? = null
        instrumentation.runOnMainSync {
            front = access!!.front()
            text = access.screenText()
        }
        Log.i("MOTATEST", "front=$front text=${text.replace('\n', '|').take(300)}")
        assertTrue("wrong app: $front", front == "com.android.settings")
        var tapped = false
        instrumentation.runOnMainSync { tapped = access!!.find("display")?.let { access.tap(it.second) } == true }
        Thread.sleep(3000)
        instrumentation.runOnMainSync { text = access!!.screenText() }
        Log.i("MOTATEST", "after tap=$tapped text=${text.replace('\n', '|').take(300)}")
        assertTrue("tap did nothing", tapped && text.contains("Brightness", ignoreCase = true))
        instrumentation.runOnMainSync { access!!.back() }
        Thread.sleep(2000)
        var scrolled = false
        instrumentation.runOnMainSync { scrolled = access!!.scroll(true) }
        Thread.sleep(1500)
        instrumentation.runOnMainSync { access!!.scroll(false) }
        Thread.sleep(2000)
        var searched: Boolean? = null
        instrumentation.runOnMainSync { access!!.search("battery") { searched = it } }
        Thread.sleep(6000)
        instrumentation.runOnMainSync { text = access!!.screenText() }
        var size = 0
        instrumentation.runOnMainSync { access!!.picture { size = it?.width ?: -1 } }
        Thread.sleep(3000)
        Log.i("MOTATEST", "scrolled=$scrolled searched=$searched picture=$size text=${text.replace('\n', '|').take(300)}")
        assertTrue("scroll failed", scrolled)
        assertTrue("search failed", searched == true)
        assertTrue("no screenshot", size > 0)
    }

    /** The side light over another app. */
    @Test fun sideLight() {
        val context = instrumentation.targetContext
        shell("appops set ${context.packageName} SYSTEM_ALERT_WINDOW allow")
        // Over the home screen: the phone's settings app hides other apps' windows.
        context.startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        Thread.sleep(4000)
        val windows = context.getSystemService(WindowManager::class.java)
        var view: EdgeGlow? = null
        instrumentation.runOnMainSync {
            view = EdgeGlow(context).also {
                it.level = 0.8f
                windows.addView(it, EdgeGlow.window())
            }
        }
        Thread.sleep(2000)
        shot("glow")
        val picture = automation.takeScreenshot()
        val corner = picture.getPixel(2, picture.height / 2)
        instrumentation.runOnMainSync { windows.removeView(view) }
        Thread.sleep(1500)
        val without = automation.takeScreenshot().getPixel(2, picture.height / 2)
        Log.i("MOTATEST", "edge with light=$corner without=$without")
        assertTrue("the light did not show", corner != without)
    }

    private fun shell(command: String) {
        ParcelFileDescriptor.AutoCloseInputStream(automation.executeShellCommand(command)).use { it.readBytes() }
    }

    private fun find(node: AccessibilityNodeInfo?, wanted: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo? {
        if (node == null) return null
        if (wanted(node)) return node
        for (i in 0 until node.childCount) find(node.getChild(i), wanted)?.let { return it }
        return null
    }

    private fun shot(name: String) {
        val full = automation.takeScreenshot() ?: return
        val small = Bitmap.createScaledBitmap(full, 360, full.height * 360 / full.width, true)
        val bytes = ByteArrayOutputStream().also { small.compress(Bitmap.CompressFormat.JPEG, 70, it) }.toByteArray()
        Base64.encodeToString(bytes, Base64.NO_WRAP).chunked(3000).forEachIndexed { i, part ->
            Log.i("MOTASHOT", "$name $i $part")
            Thread.sleep(20)
        }
    }
}
