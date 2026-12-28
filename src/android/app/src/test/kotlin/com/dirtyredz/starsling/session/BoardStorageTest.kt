package com.dirtyredz.starsling.session

import com.dirtyredz.starsling.sharing.DeviceAge
import com.dirtyredz.starsling.sharing.Installation
import com.dirtyredz.starsling.sharing.Membership
import org.junit.Assert.*
import org.junit.Test

class BoardStorageTest {
    private val member = Installation(false, Membership(7), true, age = DeviceAge.Adult)
    private val original = Installation(true, Membership(0), true, age = DeviceAge.Adult)

    @Test fun leavingOrChangingBoardsRetiresOnlyThatBoardsFiles() {
        val cache = BoardFiles("board-7.db", "levels-board-7.db", "backgrounds-board-7.db")
        assertEquals(cache, member.filesRetiredBy(member.withoutAccess()))
        assertEquals(cache, member.filesRetiredBy(member.verified(Membership(8))))
    }

    @Test fun boardZeroRetiresOnlyItsSeparateCache() {
        assertNull(original.filesRetiredBy(original.withoutAccess()))
        val cache = BoardFiles("board-0.db", "levels-board-0.db", "backgrounds-board-0.db")
        val child = original.copy(age = DeviceAge.Under13)
        assertEquals(cache, child.filesRetiredBy(child.withoutAccess()))
        val rejoined = original.withoutAccess().verified(Membership(0))
        assertEquals(cache, rejoined.filesRetiredBy(rejoined.withoutAccess()))
    }

    @Test fun togglesAgeAnswersAndDevicePlayKeepEveryFile() {
        assertNull(member.filesRetiredBy(member.copy(enabled = false)))
        assertNull(member.filesRetiredBy(member.copy(age = null)))
        val off = member.copy(enabled = false)
        assertNull(off.filesRetiredBy(member))
        assertNull(off.filesRetiredBy(off.withoutAccess()))
        val provisional = original.copy(provisional = true)
        assertNull(provisional.filesRetiredBy(provisional.withoutAccess()))
        val device = member.withoutAccess()
        assertNull(device.filesRetiredBy(member))
        val detached = original.withoutAccess()
        assertEquals(BoardFiles("local.db", "levels-local.db", "backgrounds-local.db"), detached.files)
        assertNull(detached.filesRetiredBy(member))
    }
}
