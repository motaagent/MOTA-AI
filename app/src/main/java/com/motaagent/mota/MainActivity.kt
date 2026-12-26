package com.motaagent.mota

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts

class MainActivity : ComponentActivity() {
    private lateinit var assistant: Assistant
    private var afterPermission: (() -> Unit)? = null

    private val microphone = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) afterPermission?.invoke()
        else assistant.status = "Microphone-এর অনুমতি ছাড়া কথা শোনা যাবে না।"
        afterPermission = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        assistant = Assistant(applicationContext)
        setContent {
            MotaApp(
                assistant = assistant,
                onMic = { withMicrophone { assistant.startListening() } },
                onWakeWord = { on ->
                    if (on) withMicrophone { assistant.changeWakeWord(true) }
                    else assistant.changeWakeWord(false)
                },
                onVoiceSettings = ::openVoiceSettings
            )
        }
    }

    private fun withMicrophone(action: () -> Unit) {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            action()
        } else {
            afterPermission = action
            microphone.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    override fun onStart() {
        super.onStart()
        assistant.onShow()
    }

    override fun onStop() {
        assistant.onHide()
        super.onStop()
    }

    override fun onDestroy() {
        assistant.destroy()
        super.onDestroy()
    }

    private fun openVoiceSettings() {
        runCatching { startActivity(Intent("com.android.settings.TTS_SETTINGS")) }
            .onFailure { assistant.status = "ফোনের Settings-এ Text-to-speech খুঁজুন।" }
    }
}
