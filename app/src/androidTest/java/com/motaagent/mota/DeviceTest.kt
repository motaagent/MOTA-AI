package com.motaagent.mota

import android.content.Intent
import android.graphics.Bitmap
import android.util.Base64
import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.ByteArrayOutputStream
import kotlin.math.abs

@RunWith(AndroidJUnit4::class)
class DeviceTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()

    /** Both offline voices must make real sound from Bengali text. */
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
        }
    }

    /** Prints small pictures of the opening animation and the home screen into the log. */
    @Test fun screens() {
        val context = instrumentation.targetContext
        instrumentation.uiAutomation.executeShellCommand("pm grant ${context.packageName} android.permission.RECORD_AUDIO")
        val intent = Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        // The emulator starts slowly, so the opening animation is photographed several times.
        for (i in 1..5) {
            Thread.sleep(700)
            shot("splash$i")
        }
        Thread.sleep(6000)
        shot("home")
    }

    private fun shot(name: String) {
        val full = instrumentation.uiAutomation.takeScreenshot() ?: return
        val small = Bitmap.createScaledBitmap(full, 360, full.height * 360 / full.width, true)
        val bytes = ByteArrayOutputStream().also { small.compress(Bitmap.CompressFormat.JPEG, 70, it) }.toByteArray()
        Base64.encodeToString(bytes, Base64.NO_WRAP).chunked(3000).forEachIndexed { i, part ->
            Log.i("MOTASHOT", "$name $i $part")
            Thread.sleep(20)
        }
    }
}
