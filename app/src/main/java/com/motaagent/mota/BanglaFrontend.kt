package com.motaagent.mota

import java.text.Normalizer
import java.util.Locale

/**
 * Turns text into the phoneme numbers the Tiny-Swara model reads. A Kotlin port of
 * tiny_voca/text.py (Apache-2.0). [espeak] gets a piece of text and a voice name and
 * returns eSpeak's IPA output with "_" between phonemes. Pure Kotlin, unit tested.
 */
class BanglaFrontend(private val lexicon: Map<String, String>, private val espeak: (String, String) -> String) {
    class Tokens(val ids: LongArray, val stress: LongArray)

    private fun normalize(text: String): String {
        var t = Normalizer.normalize(text, Normalizer.Form.NFKC)
        t = t.map {
            when (it) {
                in "‘’‚‛`´" -> '\''
                in "“”„‟«»" -> '"'
                '–', '―' -> '—'
                '।', '॥' -> '.'
                '[', '{' -> '('
                ']', '}' -> ')'
                else -> it
            }
        }.joinToString("")
        t = t.replace(Regex("\\.{3,}"), "…").replace(Regex("-{2,}|\\s-\\s"), "—")
        return t.replace(Regex("\\s+"), " ").trim()
    }

    /** Splits into (is punctuation, piece); times and decimals stay whole. */
    private fun chunks(text: String): List<Pair<Boolean, String>> {
        val result = mutableListOf<Pair<Boolean, String>>()
        var start = 0
        fun piece(end: Int) {
            val part = text.substring(start, end).trim()
            if (part.isNotEmpty()) result += false to part
        }
        for (i in text.indices) {
            val c = text[i]
            if (c.toString() !in PUNCTUATION) continue
            val before = if (i > 0) text[i - 1] else ' '
            val after = if (i + 1 < text.length) text[i + 1] else ' '
            if (c == '\'' && before.isLetterOrDigit() && after.isLetterOrDigit()) continue
            if (c in ".,:" && before.isDigit() && after.isDigit()) continue
            if (c == '.') {
                val word = Regex("[A-Za-z]+$").find(text.substring(0, i))?.value?.lowercase(Locale.ROOT)
                if (word in ABBREVIATIONS) continue
                if (before.isLetter() && after.isLetter()) continue
            }
            piece(i)
            result += true to c.toString()
            start = i + 1
        }
        piece(text.length)
        return result
    }

    /** Known English words are said the Bengali way, other Latin words the English way. */
    private fun words(piece: String): List<List<Pair<String, Int>>> {
        val words = mutableListOf<List<Pair<String, Int>>>()
        fun say(text: String, voice: String) {
            if (text.isNotBlank()) words += parse(espeak(text, voice))
        }
        var position = 0
        for (match in Regex("[A-Za-z][A-Za-z']*").findAll(piece)) {
            say(piece.substring(position, match.range.first), "bn")
            val known = lexicon[match.value.lowercase(Locale.ROOT)]
            if (known != null) say(known, "bn") else say(match.value, "en-us")
            position = match.range.last + 1
        }
        say(piece.substring(position), "bn")
        return words
    }

    private fun parse(output: String): List<List<Pair<String, Int>>> =
        output.replace(LANGUAGE_TAG, "").split(Regex("\\s+")).map { word ->
            word.split("_").mapNotNull { raw ->
                var stress = 0
                var unit = raw
                for ((mark, level) in listOf('ˈ' to 1, 'ˌ' to 2)) {
                    if (mark in unit) {
                        if (stress == 0) stress = level
                        unit = unit.replace(mark.toString(), "")
                    }
                }
                unit = unit.filter { Character.getType(it) != Character.FORMAT.toInt() && it != '(' && it != ')' }
                if (unit.isEmpty()) null else unit to stress
            }
        }.filter { it.isNotEmpty() }

    /** The model's phonemes for one eSpeak phoneme; empty when there is none. */
    private fun canonical(phone: String): List<String> {
        if (phone in PHONES) return listOf(phone)
        FALLBACK[phone]?.let { return it }
        val bare = Normalizer.normalize(phone, Normalizer.Form.NFD)
            .filter { Character.getType(it) != Character.NON_SPACING_MARK.toInt() }
        for (candidate in listOf(bare, bare.replace("ː", ""), bare + "ː")) {
            if (candidate == phone) continue
            if (candidate in PHONES) return listOf(candidate)
            FALLBACK[candidate]?.let { return it }
        }
        return emptyList()
    }

    /** Null when the text has nothing that can be said. */
    fun tokens(text: String): Tokens? {
        val symbols = mutableListOf("<bos>")
        val stress = mutableListOf(0)
        fun add(symbol: String, level: Int = 0) {
            symbols += symbol
            stress += level
        }
        for ((punctuation, piece) in chunks(normalize(text))) {
            if (punctuation) {
                if (symbols.last() != piece) add(piece)
                continue
            }
            for (word in words(piece)) {
                if (symbols.last() in PHONES) add("<sp>")
                for ((phone, level) in word) {
                    val mapped = canonical(phone)
                    val carrier = mapped.indexOfFirst { it in VOWELS }.coerceAtLeast(0)
                    mapped.forEachIndexed { index, item -> add(item, if (index == carrier) level else 0) }
                }
            }
        }
        add("<eos>")
        if (symbols.none { it in PHONES }) return null
        return Tokens(
            LongArray(symbols.size) { SYMBOLS.indexOf(symbols[it]).toLong() },
            LongArray(stress.size) { stress[it].toLong() }
        )
    }

    companion object {
        private val SPECIALS = listOf("<pad>", "<bos>", "<eos>", "<sp>", "<unk>")
        private val PUNCTUATION = listOf(",", ".", "?", "!", ";", ":", "\"", "'", "(", ")", "—", "…")
        private val CONSONANTS =
            "ɾ n ʃ k t b m l p d h ʈ ɟ ɡ kʰ j tʃʰ tʃ ŋ dʒ bʰ tʰ dʰ r. ɖ s f r ʈʰ ɡʰ w ɟʰ dʰː ɖʰ tː ɟː dʒː kʰː tʰː ɡː cʰ bː dː c".split(" ")
        private val VOWELS = "ɔ a e i o u æ oː ã aː õ ũ ɔ̃ ə ɔː iː".split(" ")
        private val PHONES = (CONSONANTS + VOWELS).toSet()
        private val SYMBOLS = SPECIALS + PUNCTUATION + CONSONANTS + VOWELS
        private val FALLBACK: Map<String, List<String>> = (
            "ʈʈ=ʈ,kː=k,ĩ=i,ẽ=e,pː=p,ɡʰː=ɡː,p̃=p,l̩=l,ʈʰʈʰ=ʈ,ɖɖ=ɖ,æ=a,ɑ=a,ɛ=e,ɪ=i,ᵻ=i,ʊ=u,ʌ=ɔ,ə=ɔ,ɐ=ɔ,ɜ=ɔ," +
                "ɚ=ɔ ɾ,ɝ=ɔ ɾ,ɔː=ɔ,ɔːɹ=ɔ ɾ,ɹ=ɾ,θ=tʰ,ð=d,v=b,f=p,z=dʒ,ʒ=ʃ,w=o,aɪ=a i,aʊ=a u,eɪ=e i,oʊ=o u,ɔɪ=ɔ i"
            ).split(",").associate { it.substringBefore("=") to it.substringAfter("=").split(" ") }
        private val ABBREVIATIONS = setOf("mr", "mrs", "ms", "dr", "prof", "st", "jr", "sr", "vs", "etc")
        private val LANGUAGE_TAG = Regex("\\((?:_?[a-z0-9]_?){2,3}(?:-(?:_?[a-z0-9]_?)+)*\\)")

        /** One sentence at a time, so speech starts quickly; long ones are cut to fit the model. */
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
            }.filter { it.isNotBlank() }.map { if (it.last() in ".!?।…,") it else "$it." }
    }
}
