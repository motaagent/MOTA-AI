package com.motaagent.mota

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts

/** Things only the screen can do: permissions, pickers and system pages. */
interface Host {
    fun toggleMic()
    fun toggleBackground()
    fun pickFiles()
    fun allowOverlay()
    fun allowMessages()
    fun allowPhotos()
    fun voiceSettings()
}

class MainActivity : ComponentActivity(), Host {
    private val assistant get() = (application as MotaApplication).assistant
    private var afterPermission: (() -> Unit)? = null

    private val permissions = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        afterPermission?.invoke()
        afterPermission = null
    }

    private val picker = registerForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) {
        assistant.attach(it)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MotaScreen(assistant, this) }
    }

    override fun onStart() {
        super.onStart()
        assistant.onShow()
    }

    override fun onStop() {
        assistant.onHide()
        super.onStop()
    }

    private fun granted(permission: String) =
        checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED

    private fun withMicrophone(action: () -> Unit) {
        if (granted(Manifest.permission.RECORD_AUDIO)) {
            action()
            return
        }
        afterPermission = {
            if (granted(Manifest.permission.RECORD_AUDIO)) action()
            else assistant.status = "Microphone-এর অনুমতি ছাড়া কথা শোনা যাবে না।"
        }
        val wanted = mutableListOf(Manifest.permission.RECORD_AUDIO)
        if (Build.VERSION.SDK_INT >= 33) wanted += Manifest.permission.POST_NOTIFICATIONS
        permissions.launch(wanted.toTypedArray())
    }

    override fun toggleMic() = withMicrophone { assistant.switchHandsFree(!assistant.handsFree) }

    override fun toggleBackground() {
        if (assistant.background) {
            AssistantService.stop(this)
            assistant.switchBackground(false)
        } else {
            withMicrophone { AssistantService.start(this) }
        }
    }

    override fun pickFiles() {
        runCatching { picker.launch(arrayOf("image/*", "application/pdf", "text/*")) }
    }

    private fun openPage(intent: Intent) {
        runCatching { startActivity(intent) }
            .onFailure { assistant.status = "ফোনের Settings থেকে অনুমতিটি দিন।" }
    }

    override fun allowOverlay() =
        openPage(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))

    override fun allowMessages() = openPage(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))

    override fun allowPhotos() {
        afterPermission = null
        permissions.launch(
            arrayOf(
                if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_IMAGES
                else Manifest.permission.READ_EXTERNAL_STORAGE
            )
        )
    }

    override fun voiceSettings() = openPage(Intent("com.android.settings.TTS_SETTINGS"))
}
