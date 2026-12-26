package com.dirtyredz.starsling.store

import com.dirtyredz.starsling.play.Scene
import com.dirtyredz.starsling.players.PlayerName
import org.junit.Assert.*
import org.junit.Test

class PlayerInventoryTest {
    private val ava = requireNotNull(PlayerName.parse("Ava"))
    private val same = requireNotNull(PlayerName.parse(" AVA "))
    private val leo = requireNotNull(PlayerName.parse("Leo"))
    private val saved = mutableMapOf("ava" to "GlacierLake")
    private fun reopen() = PlayerInventory(saved::get, saved::putAll)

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
    fun everyFreeItemCanBeEquippedWithoutDroppingOtherCategories() {
        val groups = Category.entries.map(StoreCatalog::items)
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
