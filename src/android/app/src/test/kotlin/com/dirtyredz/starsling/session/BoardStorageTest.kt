package com.dirtyredz.starsling.session

import com.dirtyredz.starsling.players.PlayerName
import com.dirtyredz.starsling.players.profiles.PhonePlayerSettings
import com.dirtyredz.starsling.sharing.DeviceAge
import com.dirtyredz.starsling.sharing.Installation
import com.dirtyredz.starsling.sharing.Membership
import com.dirtyredz.starsling.sharing.importSources
import org.junit.Assert.*
import org.junit.Test

class BoardStorageTest {
    private val member = Installation(false, Membership(7), true, age = DeviceAge.Adult)
    private val original = Installation(true, Membership(0), true, age = DeviceAge.Adult)

    @Test fun reviewNeverCopiesActiveStorageIntoItself() {
        assertEquals(listOf("scores.db"), member.importSources.map { it.database })
        assertEquals(listOf("local.db"), original.importSources.map { it.database })
        val child = original.copy(age = DeviceAge.Under13)
        assertEquals(listOf("local.db", "scores.db"), child.importSources.map { it.database })
        val detached = original.withoutAccess().verified(Membership(8))
        assertEquals(listOf("local.db"), detached.importSources.map { it.database })
    }

    @Test fun leavingOrChangingBoardsRetiresOnlyThatBoardsFiles() {
        val cache = BoardFiles("board-7.db", "levels-board-7.db", "backgrounds-board-7.db")
        assertEquals(cache, member.filesRetiredBy(member.withoutAccess()))
        assertEquals(cache, member.filesRetiredBy(member.verified(Membership(8))))
    }

    @Test fun retiringABoardsFilesAlsoForgetsItsPrimaryPlayer() {
        val saved = mutableMapOf<String, String>()
        val settings = PhonePlayerSettings(saved::get) { key, value ->
            if (value == null) saved.remove(key) else saved[key] = value
        }
        settings.select(member.preferenceSuffix, requireNotNull(PlayerName.parse("Ava")))
        val deleted = mutableListOf<BoardFiles>()
        member.retireFor(member.copy(enabled = false), settings) { deleted += it }
        assertTrue(deleted.isEmpty())
        assertEquals(1, saved.size)
        member.retireFor(member.withoutAccess(), settings) { deleted += it }
        assertEquals(listOf(member.files), deleted)
        assertTrue(saved.isEmpty())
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
