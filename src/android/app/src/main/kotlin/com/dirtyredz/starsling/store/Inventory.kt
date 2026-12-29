package com.dirtyredz.starsling.store

import com.dirtyredz.starsling.players.pictures.PlayerPicture

/** What one player has equipped and owns. Device and personal players share its rules. */
internal class Inventory(
    val background: Item.Background = StoreCatalog.sunset,
    val launcher: Item.Launcher = StoreCatalog.sling,
    val balloons: Item.Balloons = StoreCatalog.smiles,
    stored: Set<String> = emptySet(),
    val picture: Item.Picture? = null
) {
    val selected = listOf(background, launcher, balloons)
    val owned = stored + listOf(StoreCatalog.sunset.id, StoreCatalog.sling.id, StoreCatalog.smiles.id) +
        selected.map { it.id } + listOfNotNull(picture?.id)

    fun withPicture(value: PlayerPicture) =
        Inventory(background, launcher, balloons, owned, StoreCatalog.picture(value))

    fun isSelected(item: Item) = item in selected || item == picture
    fun canUse(item: Item) = item.price == 0 || item.id in owned

    fun equip(item: Item): Inventory {
        require(canUse(item))
        // The replaced item stays owned, including a background chosen before the Store.
        val kept = owned + item.id
        return when (item) {
            is Item.Background -> Inventory(item, launcher, balloons, kept, picture)
            is Item.Launcher -> Inventory(background, item, balloons, kept, picture)
            is Item.Balloons -> Inventory(background, launcher, item, kept, picture)
            is Item.Picture -> Inventory(background, launcher, balloons, kept, item)
        }
    }
}
