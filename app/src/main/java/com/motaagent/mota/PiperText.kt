package com.motaagent.mota

import java.text.Normalizer

/**
 * Prepares text for a Piper voice the way piper-phonemize (MIT) does: eSpeak phonemes,
 * the clause punctuation kept, and a pad after every symbol. Pure Kotlin, unit tested.
 */
object PiperText {
    private val PUNCTUATION = Regex("[,;:.?!।॥…—]")
    private val LANGUAGE_FLAG = Regex("\\([^)]*\\)")

    /** One sentence at a time, so speech starts quickly; very long ones are cut. */
    fun sentences(text: String): List<String> =
        text.replace(Regex("\\s+"), " ").trim().split(Regex("(?<=[.!?।…])\\s+")).flatMap { sentence ->
            val parts = mutableListOf<String>()
            var part = ""
            for (word in sentence.split(" ")) {
                part = if (part.isEmpty()) word else "$part $word"
                if (part.length > 160 || (part.length > 90 && word.endsWith(","))) {
                    parts += part
                    part = ""
                }
            }
            if (part.isNotEmpty()) parts += part
            parts
        }.filter { it.isNotBlank() }

    /** The phonemes of a sentence as one string, one code point per model symbol. */
    fun phonemes(sentence: String, espeak: (String) -> String): String {
        val out = StringBuilder()
        var start = 0
        fun clause(end: Int) {
            val piece = sentence.substring(start, end)
            if (piece.isBlank()) return
            val said = espeak(piece).replace(LANGUAGE_FLAG, "").replace("_", "")
                .replace(Regex("\\s+"), " ").trim()
            if (said.isEmpty()) return
            if (out.isNotEmpty() && out.last() != ' ') out.append(' ')
            out.append(said)
        }
        for (match in PUNCTUATION.findAll(sentence)) {
            val i = match.range.first
            // Times and decimals such as 5:30 and 2.5 stay whole.
            if (i > 0 && i + 1 < sentence.length && sentence[i - 1].isDigit() && sentence[i + 1].isDigit()) continue
            clause(i)
            start = i + 1
            if (out.isEmpty()) continue
            when (match.value) {
                ".", "।", "॥", "…" -> out.append('.')
                "?" -> out.append('?')
                "!" -> out.append('!')
                ",", "—" -> out.append(", ")
                else -> out.append(match.value).append(' ')
            }
        }
        clause(sentence.length)
        return Normalizer.normalize(out.toString().trim(), Normalizer.Form.NFD)
    }

    /** Null when there is nothing to say. Symbols the voice does not know are left out. */
    fun ids(phonemes: String, map: Map<String, List<Long>>): LongArray? {
        val pad = map.getValue("_")
        val ids = mutableListOf<Long>()
        ids += map.getValue("^")
        ids += pad
        var said = false
        var i = 0
        while (i < phonemes.length) {
            val size = Character.charCount(phonemes.codePointAt(i))
            val symbol = phonemes.substring(i, i + size)
            i += size
            val known = map[symbol] ?: continue
            if (symbol.any { it.isLetter() }) said = true
            ids += known
            ids += pad
        }
        ids += map.getValue("$")
        return if (said) ids.toLongArray() else null
    }
}
