package com.motaagent.mota

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Interface language and colours, loaded from Store when the app starts. */
object Ui {
    val defaults = listOf(0xFF070A1F.toInt(), 0xFF8B6CFF.toInt(), 0xFFFFFFFF.toInt(), 0xFFFFFFFF.toInt())

    var english by mutableStateOf(false)

    /** Background, buttons, icons and text, as ARGB numbers. */
    var colors by mutableStateOf(defaults)
}

/** Picks the text for the chosen interface language. */
fun tr(bn: String, en: String) = if (Ui.english) en else bn

/** The language MOTA listens and answers in; separate from the interface language. */
enum class Talk(val code: String, val label: String, val english: String) {
    BENGALI("bn-BD", "বাংলা", "Bengali"),
    ENGLISH("en-US", "English", "English"),
    HINDI("hi-IN", "हिन्दी", "Hindi"),
    URDU("ur-PK", "اردو", "Urdu");

    companion object {
        var current = BENGALI
    }
}

fun say4(bn: String, en: String, hi: String, ur: String) = when (Talk.current) {
    Talk.BENGALI -> bn
    Talk.ENGLISH -> en
    Talk.HINDI -> hi
    Talk.URDU -> ur
}
