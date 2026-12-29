package com.motaagent.mota

import org.junit.Assert.assertFalse
import org.junit.Test
import java.io.File

class ManifestTest {
    /** Play Protect blocks installing a downloaded APK that declares any of these. */
    @Test fun nothingThatStopsInstalling() {
        val declared = File("src/main/AndroidManifest.xml").readText().replace(Regex("(?s)<!--.*?-->"), "")
        listOf("BIND_ACCESSIBILITY_SERVICE", "BIND_NOTIFICATION_LISTENER_SERVICE", "RECEIVE_SMS", "READ_SMS")
            .forEach { assertFalse(it, declared.contains(it)) }
    }
}
