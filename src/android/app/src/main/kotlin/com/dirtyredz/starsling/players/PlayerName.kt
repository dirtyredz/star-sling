package com.dirtyredz.starsling.players

import java.text.Normalizer

class PlayerName private constructor(val display: String) {
    val key = display.lowercase()

    companion object {
        private val valid = Regex("""\p{L}+(?:['’-]\p{L}+)*""")

        fun parse(input: String): PlayerName? {
            val name = Normalizer.normalize(input.trim { it.isWhitespace() || it == '\u0085' }, Normalizer.Form.NFC)
            if (name.codePointCount(0, name.length) !in 1..24 || !valid.matches(name)) return null
            return PlayerName(name)
        }
    }
}
