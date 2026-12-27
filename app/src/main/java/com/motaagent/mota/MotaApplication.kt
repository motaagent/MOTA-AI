package com.motaagent.mota

import android.app.Application

/** One assistant shared by the screen and the background service. */
class MotaApplication : Application() {
    val assistant by lazy { Assistant(this) }
}
