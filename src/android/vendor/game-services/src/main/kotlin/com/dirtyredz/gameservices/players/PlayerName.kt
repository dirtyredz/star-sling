package com.dirtyredz.gameservices.players

import java.text.Normalizer

class PlayerName private constructor(val display: String) {
    val key = display.lowercase()

    companion object {
        private val valid = Regex("""\p{L}+(?:['’-]\p{L}+)*""")

        fun parse(input: String): PlayerName? {
            val name = Normalizer.normalize(
                input.trim { it.isSpaceCharForName() },
                Normalizer.Form.NFC
            )
            if (name.codePointCount(0, name.length) !in 1..24 || !valid.matches(name)) return null
            return PlayerName(name)
        }

        private fun Char.isSpaceCharForName() = Character.isSpaceChar(this) || this in '\t'..'\r' || this == '\u0085'
    }
}
