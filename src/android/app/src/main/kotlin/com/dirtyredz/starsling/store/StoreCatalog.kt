package com.dirtyredz.starsling.store

import com.dirtyredz.starsling.gameplay.play.*
import com.dirtyredz.starsling.players.pictures.PlayerPicture

internal enum class Category(val tab: String, val label: String) {
    Background("Backgrounds", "Background"),
    Launcher("Launchers", "Launcher"),
    Balloons("Balloons", "Balloons"),
    Picture("Pictures", "Picture")
}

internal sealed class Item(val id: String, val title: String, val category: Category, val price: Int = 0) {
    class Background(val scene: SkyScene, title: String) : Item(scene.id, title, Category.Background) {
        val preference = when (scene) {
            is Scene -> scene.name
            is StoreScene -> scene.id
        }
    }
    class Launcher(val style: LauncherStyle, title: String) : Item(style.id, title, Category.Launcher)
    class Balloons(val style: BalloonStyle, title: String) : Item(style.id, title, Category.Balloons)
    class Picture(val picture: PlayerPicture, price: Int = 0) :
        Item("picture.${picture.id}", picture.name, Category.Picture, price)
}

internal object StoreCatalog {
    val gearCategories = listOf(Category.Background, Category.Launcher, Category.Balloons)
    val pictures = PlayerPicture.entries.map { Item.Picture(it) }
    fun picture(value: PlayerPicture) = pictures.first { it.picture == value }

    val sunset = Item.Background(Scene.SunsetClouds, "Sunset Clouds")
    val sling = Item.Launcher(LauncherStyle.StarSling, "Star Sling")
    val smiles = Item.Balloons(BalloonStyle.Smiles, "Smiles")

    val backgrounds = listOf(
        Item.Background(StoreScene.BeaconBay, "Beacon Bay"),
        Item.Background(StoreScene.WindroseHill, "Windrose Hill"),
        Item.Background(StoreScene.TideGates, "Tide Gates"),
        Item.Background(StoreScene.CometRidge, "Comet Ridge"),
        sunset,
        Item.Background(Scene.GlacierLake, "Glacier Lake"),
        Item.Background(Scene.PeachCanyon, "Peach Canyon"),
        Item.Background(Scene.CrystalOrbit, "Crystal Orbit"),
        Item.Background(Scene.AuroraPines, "Aurora Pines"),
        Item.Background(Scene.MidnightCity, "Midnight City")
    )
    val launchers = listOf(sling, Item.Launcher(LauncherStyle.Sunstrike, "Sunstrike"),
        Item.Launcher(LauncherStyle.IceShard, "Ice Shard"), Item.Launcher(LauncherStyle.Moonbeam, "Moonbeam"))
    val balloons = listOf(smiles, Item.Balloons(BalloonStyle.Starburst, "Starburst"),
        Item.Balloons(BalloonStyle.Ripples, "Ripples"), Item.Balloons(BalloonStyle.Facets, "Facets"))

    fun items(category: Category): List<Item> = when (category) {
        Category.Background -> backgrounds
        Category.Launcher -> launchers
        Category.Balloons -> balloons
        Category.Picture -> pictures
    }
}
