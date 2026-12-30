package com.motaagent.mota

import android.app.Application

/** One assistant shared by the screen and the background service. */
class MotaApplication : Application() {
    /** The opening animation plays once each time the app's process starts. */
    var splashShown = false

    val assistant by lazy { Assistant(this).also { it.loadTools() } }
}
