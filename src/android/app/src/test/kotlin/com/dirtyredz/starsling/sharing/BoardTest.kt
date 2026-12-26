package com.dirtyredz.starsling.sharing

import com.dirtyredz.starsling.scores.DeviceRevoked
import com.dirtyredz.starsling.scores.ScoreRejected
import com.dirtyredz.starsling.scores.WorkerTransport
import org.junit.Assert.*
import org.junit.Test
import java.io.IOException

class BoardTest {
    @Test fun independentCachesAndLegacyFamilyUpgrade() {
        val local = Installation(false, Membership(null), true, age = DeviceAge.Adult)
        assertNull(local.active)
        assertEquals("scores.db", local.database)
        val family = Installation(true, Membership(0), true, age = DeviceAge.Teen)
        assertEquals("scores.db", family.database)
        assertNull(family.copy(enabled = false).active)
        assertNotEquals(family.database, family.copy(enabled = false).database)
        val joined = local.copy(membership = Membership(9))
        assertNotEquals(local.database, joined.database)
        assertNotEquals(joined.database, joined.copy(membership = Membership(10)).database)
        assertEquals(local.database, joined.copy(enabled = false).database)
        assertNotEquals(local.database, local.copy(membership = Membership(0)).database)
    }

    private val upgrade = Installation(true, Membership(0), true, provisional = true)

    @Test fun upgradedDeviceShowsItsOldScoresBeforeAnyAnswerIsConfirmed() {
        for (age in listOf(null) + DeviceAge.entries) for (enabled in listOf(true, false)) {
            val device = upgrade.copy(age = age, enabled = enabled)
            assertNull(device.active)
            assertEquals("scores.db", device.database)
            assertEquals("", device.preferenceSuffix)
        }
    }

    @Test fun refusedCheckKeepsHistoryAndCanBeRetried() {
        val refused = upgrade.copy(age = DeviceAge.Adult).withoutAccess()
        assertTrue(refused.provisional)
        assertNull(refused.membership.board)
        assertEquals("scores.db", refused.database)
        assertEquals("scores.db", refused.withoutAccess().database)
        assertEquals("scores.db", refused.verified(Membership(0)).database)
        assertEquals("board-0.db", refused.copy(age = DeviceAge.Under13).verified(Membership(0)).database)
        val elsewhere = refused.verified(Membership(9))
        assertEquals("board-9.db", elsewhere.database)
        assertEquals("scores.db", elsewhere.copy(family = false).database)
        assertEquals("scores.db", elsewhere.withoutAccess().database)
    }

    @Test fun confirmedDepartureDoesNotReturnOldHistory() {
        val verified = upgrade.copy(age = DeviceAge.Adult).verified(Membership(0))
        assertEquals("scores.db", verified.database)
        assertEquals("", verified.preferenceSuffix)
        assertEquals("local.db", verified.copy(family = false).database)
        assertTrue(verified.copy(family = false).online)
        assertNotEquals("", verified.copy(family = false).preferenceSuffix)
        assertEquals("local.db", verified.withoutAccess().database)
        assertEquals("board-0.db", verified.withoutAccess().verified(Membership(0)).database)
    }

    @Test fun under13MistapIsRecoverableAfterTheCheck() {
        val child = upgrade.copy(age = DeviceAge.Under13).verified(Membership(0))
        assertEquals("board-0.db", child.database)
        assertEquals("scores.db", child.copy(age = DeviceAge.Adult).database)
    }

    @Test fun ageAndParentSwitchGateEveryFamilySelection() {
        val device = Installation(false, Membership(4), true)
        for (local in listOf(device, device.copy(age = DeviceAge.Teen, enabled = false))) {
            assertFalse(local.online)
            assertNull(local.active)
        }
        assertEquals(4L, device.copy(age = DeviceAge.Teen).active)
    }

    @Test fun inviteRefusalChecksMembershipEvenWhenSharingClosed() {
        assertThrows(DeviceRevoked::class.java) {
            gated<Unit>(5, { Membership(null) }) { throw DeviceRevoked() }
        }
    }

    @Test fun switchingOffInvalidatesBothLaunchesAndInFlightRuns() {
        val phone = BoardScope(true)
        val familyHq = phone
        val http = WorkerTransport("") { familyHq.canRequest }
        val run = familyHq
        phone.close()
        assertFalse(familyHq.canRequest)
        assertEquals("Sharing disabled", assertThrows(IOException::class.java) { http.register() }.message)
        assertEquals("Sharing disabled", assertThrows(IOException::class.java) {
            http.request("/v2/board", "token")
        }.message)
        val local = BoardScope(false)
        assertFalse(local.canRequest)
        assertFalse(run.canSaveTo(local))
        assertFalse(run.canSaveTo(phone))
        assertTrue(local.canSaveTo(local))
        assertFalse(run.canSaveTo(BoardScope(true)))
    }

    @Test fun timeoutChecksMembershipBeforeAnotherSubmission() {
        val member = Membership(5, 1)
        var current = Membership(null, sharingEnabled = true)
        var posts = 0
        fun enter() = admit({ current }) {
            posts++
            current = member
            throw IOException()
        }
        assertEquals(member, enter())
        assertEquals(member, enter())
        assertEquals(1, posts)
        assertTrue(member.accepted)
        assertFalse(member.copy(required = 2).accepted)
    }

    @Test fun sharingOffNeverPostsCreateOrJoin() {
        assertThrows(SharingClosed::class.java) {
            admit({ Membership(null) }) { error("Posted") }
        }
    }

    @Test fun refusalWhileSharingIsOffIsNotRevocation() {
        fun refused(current: () -> Membership) = gated<Unit>(5, current) { throw DeviceRevoked() }
        assertThrows(SharingClosed::class.java) { refused { Membership(5, 1) } }
        assertThrows(ScoreRejected::class.java) { refused { Membership(5, 1, sharingEnabled = true) } }
        assertThrows(DeviceRevoked::class.java) {
            gated<Unit>(5, { Membership(9) }, false) { throw DeviceRevoked() }
        }
        assertThrows(DeviceRevoked::class.java) { refused { throw DeviceRevoked() } }
    }
}
