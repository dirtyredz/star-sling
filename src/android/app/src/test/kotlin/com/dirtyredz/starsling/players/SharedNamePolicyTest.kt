package com.dirtyredz.starsling.players

import org.junit.Assert.*
import org.junit.Test

class SharedNamePolicyTest {
    @Test fun setupUsesStrictNewNameLimitsEvenForExistingFamilyPlayers() {
        fun valid(input: String) = PlayerName.parse(input)?.allowedOn(1L, existing = false) == true
        assertTrue(valid("Jo"))
        assertTrue(valid("E\u0301va"))
        assertTrue(valid("abcdefghijkl"))
        for (invalid in listOf("A", "Pip Pop", "abcdefghijklm", "Admin", "O'Neil", "JaneSmith")) {
            assertFalse(invalid, valid(invalid))
        }
    }

    @Test fun privateNamesAndFamilyExceptions() {
        fun name(value: String) = requireNotNull(PlayerName.parse(value))
        assertTrue(name("Zoë").allowedOn(3, false))
        assertTrue(name("O’Neil").allowedOn(0, false))
        assertTrue(name("A").allowedOn(null, false))
        for (invalid in listOf("A", "O’Neil", "Admín", "TextMe", "Мaya", "WWWsite", "JaneSmith")) {
            assertFalse(invalid, name(invalid).allowedOn(3, false))
        }
        assertTrue(name("Shítt").allowedOn(0, false))
        assertFalse(name("Shítt").allowedOn(3, false))
        assertTrue(name("Shítt").allowedOn(0, true))
    }
}
