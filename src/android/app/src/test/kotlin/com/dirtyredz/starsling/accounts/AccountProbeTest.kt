package com.dirtyredz.starsling.accounts

import java.io.File
import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class AccountProbeTest {
    private val base = "https://scores.example"

    @Test fun accountsAreOfferedOnlyWhenRecoveryHelpAnswers200() = runBlocking {
        val asked = mutableListOf<String>()
        assertTrue(AccountProbe(base) { asked.add(it); 200 }.available(true))
        assertEquals(listOf("$base/recovery-help"), asked)
        assertFalse(AccountProbe(base) { 404 }.available(true))
        assertFalse(AccountProbe(base) { throw IOException() }.available(true))
    }

    @Test fun aRetainedSessionDoesNotShowTheEntryOn404() = runBlocking {
        // Session state is not an input to the decision.
        assertFalse(showAccountEntry(boardMode = false, recoveryHelpOk = AccountProbe(base) { 404 }.available(true)))
        assertTrue(showAccountEntry(boardMode = false, recoveryHelpOk = true))
        assertFalse(showAccountEntry(boardMode = true, recoveryHelpOk = true))
    }

    // Screens have no headless UI test, so check that each one opening Account asks the shared gate.
    @Test fun everyScreenThatOpensAccountAsksTheGate() {
        val opens = Regex("""settings = [\w.]*SettingsRoute\.Account""")
        val screens = File("src/main/kotlin").walk().filter { it.isFile }
            .map { it.name to it.readText() }.filter { opens.containsMatchIn(it.second) }.toList()
        assertEquals(listOf("PlayerHubScreen.kt", "SettingsScreen.kt"), screens.map { it.first }.sorted())
        screens.forEach { (name, source) -> assertTrue(name, "rememberAccountEntry(" in source) }
    }

    @Test fun onlineAccessOffSendsNoRequest() = runBlocking {
        assertFalse(AccountProbe(base) { error("Unexpected request") }.available(false))
    }

    @Test fun aBlankOriginSendsNoRequest() = runBlocking {
        assertFalse(AccountProbe("") { error("Unexpected request") }.available(true))
    }
}
