package com.motaagent.mota

import android.Manifest
import android.widget.Toast
import androidx.activity.result.IntentSenderRequest
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.core.content.FileProvider
import java.io.File
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/** Things only the screen can do: permissions, pickers and system pages. */
interface Host {
    fun toggleMic()
    fun toggleBackground()
    fun pickFiles()
    fun allowOverlay()
    fun allowPhotos()
    fun voiceSettings()
    fun takePhoto()
    fun allowControl()
    fun allowContacts()
    fun google(save: Boolean)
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

    private val photo get() = File(cacheDir, "camera.jpg")
    private val photoUri get() = FileProvider.getUriForFile(this, "$packageName.files", photo)

    private val camera = registerForActivityResult(ActivityResultContracts.TakePicture()) { taken ->
        if (taken) assistant.look(photoUri)
    }

    override fun takePhoto() {
        runCatching { camera.launch(photoUri) }
            .onFailure { assistant.status = tr("ক্যামেরা খোলা গেল না।", "Could not open the camera.") }
    }

    override fun onResume() {
        super.onResume()
        if (assistant.store.autoBackground && !assistant.background && granted(Manifest.permission.RECORD_AUDIO)) {
            AssistantService.start(this)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        saving = savedInstanceState?.getBoolean("saving", true) ?: true
        assistant.onCamera = ::takePhoto
        val app = application as MotaApplication
        setContent {
            var splash by remember { mutableStateOf(!app.splashShown) }
            Box {
                MotaScreen(assistant, this@MainActivity)
                if (splash) Splash {
                    app.splashShown = true
                    splash = false
                }
            }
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

    private fun granted(permission: String) =
        checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED

    private fun withMicrophone(action: () -> Unit) {
        if (granted(Manifest.permission.RECORD_AUDIO)) {
            action()
            return
        }
        afterPermission = {
            if (granted(Manifest.permission.RECORD_AUDIO)) action()
            else assistant.status = tr("মাইকের অনুমতি ছাড়া কথা শোনা যাবে না।", "I cannot hear you without microphone permission.")
        }
        val wanted = mutableListOf(Manifest.permission.RECORD_AUDIO)
        if (Build.VERSION.SDK_INT >= 33) wanted += Manifest.permission.POST_NOTIFICATIONS
        permissions.launch(wanted.toTypedArray())
    }

    override fun toggleMic() = withMicrophone { assistant.switchHandsFree(!assistant.handsFree) }

    override fun toggleBackground() {
        if (assistant.background) {
            assistant.store.autoBackground = false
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
            .onFailure { assistant.status = tr("ফোনের সেটিংস থেকে অনুমতিটি দিন।", "Give the permission from phone settings.") }
    }

    override fun allowOverlay() =
        openPage(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))

    override fun allowPhotos() {
        afterPermission = null
        permissions.launch(
            arrayOf(
                if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_IMAGES
                else Manifest.permission.READ_EXTERNAL_STORAGE
            )
        )
    }

    override fun allowControl() = openPage(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))

    override fun allowContacts() {
        afterPermission = null
        permissions.launch(arrayOf(Manifest.permission.READ_CONTACTS))
    }

    /** True to save this phone's data to Google, false to bring the saved data here. */
    private var saving = true

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean("saving", saving)
    }
    private val googleScreen = registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) {
        runCatching { Identity.getAuthorizationClient(this).getAuthorizationResultFromIntent(it.data).accessToken }
            .onSuccess { token -> sync(token) }
            .onFailure { error ->
                assistant.status = googleFailed(error.message)
                Toast.makeText(this, assistant.status, Toast.LENGTH_LONG).show()
            }
    }

    private fun googleFailed(why: String?) =
        tr("গুগল লগইন হলো না: ", "Google sign-in failed: ") + why.orEmpty()

    override fun google(save: Boolean) {
        saving = save
        assistant.status = tr("গুগলে যুক্ত হচ্ছে...", "Connecting to Google...")
        val request = AuthorizationRequest.builder().setRequestedScopes(listOf(Scope(DriveSync.SCOPE))).build()
        Identity.getAuthorizationClient(this).authorize(request)
            .addOnSuccessListener { result ->
                val screen = result.pendingIntent
                if (result.hasResolution() && screen != null) googleScreen.launch(IntentSenderRequest.Builder(screen.intentSender).build())
                else sync(result.accessToken)
            }
            .addOnFailureListener {
                assistant.status = googleFailed(it.message)
                Toast.makeText(this, assistant.status, Toast.LENGTH_LONG).show()
            }
    }

    private fun sync(token: String?) {
        if (token == null) {
            assistant.status = googleFailed(null)
            return
        }
        val save = saving
        val here = assistant.backup()
        Thread {
            val result = runCatching {
                val saved = DriveSync.download(token)?.takeIf { it.isNotBlank() }?.let { Backup.read(it) }
                // Saving also keeps what an earlier phone stored there.
                if (save) DriveSync.upload(token, (saved?.merge(here) ?: here).toJson())
                saved
            }
            runOnUiThread {
                result.onSuccess { saved ->
                    if (!save && saved != null) assistant.restore(saved)
                    val text = if (save) tr("গুগলে সেভ হয়েছে।", "Saved to Google.")
                    else if (saved == null) tr("গুগলে আগের কোনো ডেটা নেই।", "Nothing saved on Google yet.")
                    else tr("গুগল থেকে ডেটা আনা হয়েছে।", "Data brought from Google.")
                    assistant.status = text
                    Toast.makeText(this, text, Toast.LENGTH_LONG).show()
                }.onFailure {
                    assistant.status = googleFailed(it.message)
                    Toast.makeText(this, assistant.status, Toast.LENGTH_LONG).show()
                }
            }
        }.start()
    }

    override fun voiceSettings() = openPage(Intent("com.android.settings.TTS_SETTINGS"))
}
