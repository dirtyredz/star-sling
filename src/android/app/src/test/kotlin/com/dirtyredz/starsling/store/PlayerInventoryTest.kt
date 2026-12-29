package com.dirtyredz.starsling.store

import com.dirtyredz.starsling.gameplay.play.Scene
import com.dirtyredz.starsling.players.PlayerName
import com.dirtyredz.starsling.players.pictures.PlayerPicture
import com.dirtyredz.starsling.sharing.DeviceAge
import com.dirtyredz.starsling.sharing.Installation
import com.dirtyredz.starsling.sharing.Membership
import org.junit.Assert.*
import org.junit.Test

class PlayerInventoryTest {
    private val ava = requireNotNull(PlayerName.parse("Ava"))
    private val same = requireNotNull(PlayerName.parse(" AVA "))
    private val leo = requireNotNull(PlayerName.parse("Leo"))
    private val saved = mutableMapOf("ava" to "GlacierLake")
    private fun reopen() = PlayerInventory(saved::get, saved::putAll)

    @Test fun initialSeedOnlyFillsEmptySlotsAndKeepsLegacyOwnership() {
        val seed = Inventory(StoreCatalog.backgrounds.first(), StoreCatalog.launchers.last())
        reopen().merge(ava, seed.owned, seed)
        val first = reopen()[ava]
        assertEquals(Scene.GlacierLake, first.background.scene)
        assertSame(seed.launcher, first.launcher)
        assertTrue(first.owned.containsAll(seed.owned))
        reopen().merge(ava, setOf(StoreCatalog.balloons.last().id))
        assertEquals(first.selected, reopen()[ava].selected)
        assertTrue(reopen()[ava].owned.containsAll(first.owned))
    }

    @Test
    fun previousChoiceStaysOwnedAfterSwitchAndReopenForOnlyThatPlayer() {
        val lake = reopen()[ava].background
        assertEquals(Scene.GlacierLake, lake.scene)
        val bay = StoreCatalog.backgrounds.first()
        assertTrue(lake.id in reopen().use(ava, bay).owned)
        assertSame(bay, reopen()[same].background)
        assertTrue(bay.id in reopen().use(same, lake).owned)
        assertEquals("GlacierLake", saved["ava"])
        assertEquals(Inventory().owned, reopen()[leo].owned)
        reopen().use(leo, StoreCatalog.launchers.last())
        assertSame(StoreCatalog.sling, reopen()[ava].launcher)
        assertSame(lake, reopen()[same].background)
        assertSame(StoreCatalog.sunset, reopen()[leo].background)
    }

    @Test
    fun sameNameUsesSeparateDeviceAndFamilyFilesIncludingLegacyBoardZero() {
        val files = mutableMapOf("" to saved)
        fun open(state: Installation): PlayerInventory {
            val file = files.getOrPut(state.preferenceSuffix) { mutableMapOf() }
            return PlayerInventory(file::get, file::putAll)
        }
        val legacy = Installation(true, Membership(0L), true, provisional = true, age = DeviceAge.Adult)
        val verified = legacy.verified(Membership(0L))
        val device = verified.copy(enabled = false)
        assertEquals(Scene.GlacierLake, open(legacy)[ava].background.scene)
        assertEquals(Scene.GlacierLake, open(legacy.withoutAccess())[ava].background.scene)
        assertSame(StoreCatalog.sunset, open(verified.copy(age = DeviceAge.Under13))[ava].background)
        assertSame(StoreCatalog.sunset, open(device)[ava].background)
        open(device).use(ava, StoreCatalog.balloons.last())
        assertEquals(Scene.GlacierLake, open(verified)[same].background.scene)
        assertSame(StoreCatalog.smiles, open(verified)[same].balloons)
        val rejoined = verified.withoutAccess().verified(Membership(0L))
        open(rejoined).use(ava, StoreCatalog.launchers.last())
        assertSame(StoreCatalog.sunset, open(rejoined)[ava].background)
        assertEquals(Inventory().owned, open(rejoined.verified(Membership(8L)))[ava].owned)
        assertSame(StoreCatalog.balloons.last(), open(device)[same].balloons)
    }

    @Test
    fun originalNamesRoundTripWithoutWritingOnReadOrReselection() {
        val names = listOf("SunsetClouds", "GlacierLake", "PeachCanyon", "CrystalOrbit", "AuroraPines", "MidnightCity")
        val readOnly = PlayerInventory(saved::get) { error("Unexpected preference edit") }
        for (value in names) {
            saved["ava"] = value
            val item = readOnly[same].background
            assertEquals(Scene.valueOf(value), item.scene)
            readOnly.use(ava, item)
            reopen().use(ava, StoreCatalog.backgrounds.first())
            reopen().use(same, item)
            assertEquals(value, saved["ava"])
        }
        assertSame(StoreCatalog.sunset, readOnly[leo].background)
    }

    @Test
    fun companionKeysUseCanonicalNamesAndNeverOverwriteTheScene() {
        val name = requireNotNull(PlayerName.parse(" Éva-O'Neil "))
        val equivalent = requireNotNull(PlayerName.parse("E\u0301VA-O'NEIL"))
        val key = "éva-o'neil"
        saved[key] = "GlacierLake"
        reopen().use(name, StoreCatalog.launchers.last())
        reopen().use(equivalent, StoreCatalog.balloons.last())
        assertEquals(setOf("ava", key, "$key.launcher", "$key.balloons", "$key.owned"), saved.keys)
        assertEquals("GlacierLake", saved[key])
        assertSame(StoreCatalog.launchers.last(), reopen()[equivalent].launcher)
        assertSame(StoreCatalog.balloons.last(), reopen()[name].balloons)
        assertNull(PlayerName.parse("$key.owned"))
    }

    @Test fun picturesUsePermanentIdsAndKeepThePreviousChoiceOnlyForThisPlayer() {
        val pictures = StoreCatalog.pictures
        assertEquals((0..17).map { "picture.$it" }, pictures.map { it.id })
        assertEquals(PlayerPicture.entries.toList(), pictures.map { it.picture })
        assertTrue(pictures.all { it.price == 0 && it.title == it.picture.name })
        val rocket = StoreCatalog.picture(PlayerPicture.Rocket)
        val fox = StoreCatalog.picture(PlayerPicture.Fox)
        saved["ava.owned"] = "future"
        val before = reopen()[ava].withPicture(rocket.picture)
        assertTrue(before.isSelected(rocket))
        assertTrue(rocket.id in before.owned)
        assertFalse(fox.id in before.owned)
        assertEquals("future", saved["ava.owned"])
        assertFalse(before.canUse(Item.Picture(fox.picture, 1)))
        reopen().pictureSaved(ava, rocket.picture, fox.picture)
        val unlocked = reopen()[same].withPicture(fox.picture)
        assertEquals(before.owned + fox.id, unlocked.owned)
        assertTrue(unlocked.canUse(Item.Picture(fox.picture, 1)))
        reopen().pictureSaved(same, fox.picture, rocket.picture)
        assertEquals(unlocked.owned, reopen()[ava].owned)
        assertEquals(before.selected, reopen()[ava].selected)
        assertEquals(setOf("ava", "ava.owned"), saved.keys)
        assertEquals(Inventory().owned, reopen()[leo].owned)
    }

    @Test
    fun everyFreeGearItemCanBeEquippedWithoutDroppingOtherCategories() {
        val groups = StoreCatalog.gearCategories.map(StoreCatalog::items)
        assertEquals(listOf(10, 4, 4), groups.map { it.size })
        assertEquals(18, groups.flatten().map { it.id }.distinct().size)
        for (item in groups.flatten()) {
            assertEquals(0, item.price)
            val before = reopen()[ava]
            val after = reopen().use(ava, item)
            assertEquals(before.owned + item.id, after.owned)
            assertEquals(before.selected.map { if (it.category == item.category) item else it }, after.selected)
            assertEquals(after.owned, reopen().use(same, item).owned)
        }
        assertEquals(18, reopen()[ava].owned.size)
        for (scene in Scene.entries) {
            saved["ava"] = scene.name
            assertEquals(scene, reopen()[ava].background.scene)
        }
        saved["ava"] = "unknown"
        saved["ava.launcher"] = StoreCatalog.smiles.id
        saved["ava.balloons"] = "unknown"
        assertEquals(Inventory().selected, reopen()[ava].selected)
    }
}
