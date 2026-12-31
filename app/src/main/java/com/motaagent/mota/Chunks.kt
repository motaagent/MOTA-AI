package com.motaagent.mota

/** Cuts an answer into pieces so that speaking can start before all of it is made. Pure Kotlin. */
object Chunks {
    fun split(text: String): List<String> {
        val sentences = text.split(Regex("(?<=[।!?\\n])|(?<=\\.)\\s")).map { it.trim() }.filter { it.any(Char::isLetterOrDigit) }
        if (sentences.isEmpty()) return emptyList()
        // Only the very first piece is also cut at a comma, to start sooner without sounding chopped.
        val first = sentences.first()
        val comma = first.indices.firstOrNull { it >= 8 && it < first.length - 8 && first[it] in ",;—" }
        val head = if (comma == null) listOf(first) else listOf(first.substring(0, comma + 1).trim(), first.substring(comma + 1).trim())
        return head + sentences.drop(1)
    }
}
