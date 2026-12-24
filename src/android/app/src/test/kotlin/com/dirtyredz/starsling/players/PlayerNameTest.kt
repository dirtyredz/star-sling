package com.dirtyredz.starsling.players

import org.junit.Assert.*
import org.junit.Test

class PlayerNameTest {
    @Test fun firstNames() {
        val name = PlayerName.parse("  E\u0301va-Rose  ")!!
        assertEquals("Éva-Rose", name.display)
        assertEquals(PlayerName.parse("éVA-rose")!!.key, name.key)
        assertEquals("ava", PlayerName.parse("\u0085Ava\u00a0")!!.key)
        assertNull(PlayerName.parse("\u001cAva"))
        for (value in listOf("李", "O'Neil", "D’Arcy", "a".repeat(24))) assertNotNull(PlayerName.parse(value))
        for (value in listOf("", "a b", "-a", "a'", "a--b", "1", "a".repeat(25))) assertNull(PlayerName.parse(value))
    }
}
