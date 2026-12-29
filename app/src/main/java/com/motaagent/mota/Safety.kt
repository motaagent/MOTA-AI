package com.motaagent.mota

/** What MOTA must not touch, or only after a yes. Pure Kotlin. */
object Safety {
    /** Money and banking apps: MOTA never taps or types in these. */
    fun moneyApp(packageName: String?): Boolean {
        val name = packageName?.lowercase() ?: return false
        return listOf("bkash", "nagad", "bank", "dbbl", "upay", "wallet", "paypal", "rocket", "cellfin", "payoneer", "binance")
            .any { name.contains(it) }
    }

    /** Buttons that send, post, buy or erase need a yes first. */
    fun risky(label: String): Boolean {
        val words = CommandParser.normalize(label).split(" ")
        return listOf(
            "send", "pay", "buy", "purchase", "order", "delete", "remove", "uninstall", "post", "share", "confirm", "call", "install",
            "পাঠান", "পাঠাও", "পেমেন্ট", "কিনুন", "মুছুন", "ডিলিট", "আনইনস্টল", "পোস্ট", "শেয়ার", "অর্ডার", "কল", "ইনস্টল", "নিশ্চিত"
        ).any { CommandParser.normalize(it) in words }
    }

    /** Sentences that hold secrets are not kept in the long memory. */
    fun secret(text: String): Boolean {
        val words = CommandParser.normalize(text).split(" ")
        return listOf("পাসওয়ার্ড", "password", "পিন", "pin", "otp", "ওটিপি", "cvv")
            .any { key -> words.any { it.startsWith(CommandParser.normalize(key)) && it.length <= key.length + 2 } }
    }
}
