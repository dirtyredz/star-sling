package com.dirtyredz.starsling.accounts

import com.dirtyredz.starsling.players.profiles.*
import com.dirtyredz.starsling.players.*
import org.junit.Assert.*
import org.junit.Test

class AccountNumbersTest {
    private val data = Progress("Zavi", null, 134, 5, emptySet(), null, null, null)
    private val remote = listOf(SavedPlayer("a", 1, 1, data), SavedPlayer("b", 1, 1, data))
    private val combined = PersonalPlayer("account", "local", "b", 1, 1, data)

    @Test fun homeRecoveryAndDeletionNumberTheSameProfileAlike() {
        val numbers = AccountNumbers(remote, listOf(combined))
        assertEquals(2, numbers.of(combined))
        assertEquals(2, numbers.of("b"))
        assertEquals(1, numbers.of("a"))
        assertEquals(Change.Player("b", "Account 2 (Zavi, level 5)"), numbers.deletion("b", "Zavi", 5))
    }

    @Test fun unattachedPlayersFollowEveryProfile() {
        val waiting = combined.copy(localId = "0-waiting", profile = null)
        assertEquals(3, AccountNumbers(remote, listOf(combined, waiting)).of(waiting))
    }
}
