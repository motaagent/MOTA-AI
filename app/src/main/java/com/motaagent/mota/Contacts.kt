package com.motaagent.mota

import android.content.Context
import android.content.pm.PackageManager
import android.provider.ContactsContract.CommonDataKinds.Phone

data class Contact(val name: String, val number: String)

/** Looks a person up by the name that was said. Contacts never leave the phone. */
object Contacts {
    fun allowed(context: Context) =
        context.checkSelfPermission(android.Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED

    fun find(context: Context, spoken: String): List<Contact> = runCatching {
        val all = ArrayList<Contact>()
        context.contentResolver.query(Phone.CONTENT_URI, arrayOf(Phone.DISPLAY_NAME, Phone.NUMBER), null, null, null)?.use {
            while (it.moveToNext()) {
                val name = it.getString(0) ?: continue
                val number = it.getString(1) ?: continue
                all.add(Contact(name, number.filter { c -> c.isDigit() || c == '+' }))
            }
        }
        match(all, spoken)
    }.getOrDefault(emptyList())

    /** One entry per matching name; an exact name wins over names that only start with it. */
    fun match(all: List<Contact>, spoken: String): List<Contact> {
        fun key(text: String) = CommandParser.normalize(text).replace(" ", "")
        val wanted = key(spoken)
        val sound = CommandParser.soundKey(spoken)
        val found = all.filter { key(it.name) == wanted }.ifEmpty { all.filter { key(it.name).startsWith(wanted) } }
            .ifEmpty { if (sound.length >= 2) all.filter { CommandParser.soundKey(it.name) == sound } else emptyList() }
        return found.distinctBy { key(it.name) }
    }

    /** WhatsApp wants the country code; a number starting with 0 is taken to be Bangladeshi. */
    fun international(number: String): String {
        val digits = number.filter { it.isDigit() }
        return when {
            number.startsWith("+") -> digits
            digits.startsWith("00") -> digits.drop(2)
            digits.startsWith("0") -> "88$digits"
            else -> digits
        }
    }
}
