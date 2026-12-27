package com.motaagent.mota

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Language and colour of the interface, loaded from Store when the app starts. */
object Ui {
    var english by mutableStateOf(false)
    var accent by mutableStateOf(0)
}

/** Picks the text for the chosen interface language. */
fun tr(bn: String, en: String) = if (Ui.english) en else bn
