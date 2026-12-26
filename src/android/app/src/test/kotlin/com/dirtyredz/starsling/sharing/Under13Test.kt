package com.dirtyredz.starsling.sharing

import com.dirtyredz.starsling.players.PlayerName
import com.dirtyredz.starsling.players.PlayerPicture
import com.dirtyredz.starsling.players.allowedOn
import org.junit.Assert.*
import org.junit.Test

class Under13Test {
    private val child = Installation(false, Membership(4), true, age = DeviceAge.Under13)
    private fun name(value: String) = requireNotNull(PlayerName.parse(value))

    @Test fun onlyAnActiveAdultWithCurrentTermsCanAddPlayers() {
        for (board in listOf(0L, 4L)) {
            val adult = child.copy(age = DeviceAge.Adult, membership = Membership(board, termsVersion))
            assertTrue(adult.canAddPlayer)
            for (age in listOf(null, DeviceAge.Under13, DeviceAge.Teen)) {
                assertFalse(adult.copy(age = age).canAddPlayer)
            }
            assertFalse(adult.copy(enabled = false).canAddPlayer)
            assertFalse(adult.copy(family = false).canAddPlayer)
            assertFalse(adult.copy(provisional = true).canAddPlayer)
            assertFalse(adult.copy(membership = Membership(null, termsVersion)).canAddPlayer)
            assertFalse(adult.copy(membership = Membership(board)).canAddPlayer)
            assertFalse(adult.copy(membership = Membership(board, termsVersion, termsVersion + 1)).canAddPlayer)
        }
    }

    @Test fun familyNeverOpensTheDeviceDatabases() {
        for (legacy in listOf(false, true)) for (board in listOf(0L, 4L)) {
            val family = Installation(legacy, Membership(board), true, age = DeviceAge.Under13, originalFamily = true)
            assertEquals(board, family.active)
            assertEquals("board-$board.db", family.database)
            assertTrue(family.pickedNamesOnly)
        }
    }

    @Test fun onlyUnder13FamilyIsLimitedToPickedNames() {
        assertFalse(child.copy(family = false).pickedNamesOnly)
        assertFalse(child.copy(enabled = false).pickedNamesOnly)
        assertFalse(child.copy(provisional = true).pickedNamesOnly)
        assertFalse(child.copy(age = DeviceAge.Teen).pickedNamesOnly)
        assertFalse(child.copy(age = null).online)
    }

    @Test fun typedNamesAreRejectedAndPickedOrBoardNamesAccepted() {
        for (board in listOf(0L, 4L)) {
            assertFalse(name("Zyxsentinel").allowedOn(board, existing = false, pickedOnly = true))
            assertFalse(name("fox").allowedOn(board, existing = false, pickedOnly = true))
            assertTrue(name("Zyxsentinel").allowedOn(board, existing = true, pickedOnly = true))
            for (picture in PlayerPicture.entries) {
                assertTrue(picture.name, name(picture.sharedName).allowedOn(board, existing = false, pickedOnly = true))
                assertTrue(picture.name, name(picture.sharedName).allowedOn(board, existing = false))
            }
        }
    }
}
