package com.dirtyredz.gameservices.players

/** [sharedName] is the player name an under-13 device shares; it keys stored history, so never change one. */
enum class PlayerPicture(val id: Int, val sharedName: String) {
    Fox(0, "Fox"),
    Orbit(1, "Orbit"),
    DJ(2, "DJ"),
    Shark(3, "Shark"),
    Arcade(4, "Arcade"),
    Hawk(5, "Hawk"),
    Rocket(6, "Rocket"),
    Ninja(7, "Ninja"),
    Prism(8, "Prism"),
    Viper(9, "Viper"),
    Racer(10, "Racer"),
    Storm(11, "Storm"),
    Heart(12, "Heart"),
    Bunny(13, "Bunny"),
    Bloom(14, "Bloom"),
    Kitten(15, "Kitten"),
    Berry(16, "Berry"),
    Bee(17, "Bee");

    companion object {
        fun fromId(id: Int?) = entries.find { it.id == id }
        fun fallback(player: PlayerName) = entries[Math.floorMod(player.key.hashCode(), 12)]
    }
}

data class PictureChoice(
    val player: PlayerName,
    val picture: PlayerPicture,
    val pending: Boolean,
    val localOnly: Boolean = false
)
