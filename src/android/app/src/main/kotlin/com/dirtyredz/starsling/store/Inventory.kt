package com.dirtyredz.starsling.store

/** What one player has equipped and owns. Device and personal players share its rules. */
internal class Inventory(
    val background: Item.Background = StoreCatalog.sunset,
    val launcher: Item.Launcher = StoreCatalog.sling,
    val balloons: Item.Balloons = StoreCatalog.smiles,
    stored: Set<String> = emptySet()
) {
    val selected = listOf(background, launcher, balloons)
    val owned = stored + listOf(StoreCatalog.sunset.id, StoreCatalog.sling.id, StoreCatalog.smiles.id) +
        selected.map { it.id }

    fun equip(item: Item): Inventory {
        require(item.price == 0 || item.id in owned)
        // The replaced item stays owned, including a background chosen before the Store.
        val kept = owned + item.id
        return when (item) {
            is Item.Background -> Inventory(item, launcher, balloons, kept)
            is Item.Launcher -> Inventory(background, item, balloons, kept)
            is Item.Balloons -> Inventory(background, launcher, item, kept)
        }
    }
}
