package com.dirtyredz.starsling.players

enum class PlayerPicture(val id: Int) {
    Fox(0), Orbit(1), DJ(2), Shark(3), Arcade(4), Hawk(5),
    Rocket(6), Ninja(7), Prism(8), Viper(9), Racer(10), Storm(11);

    companion object {
        fun fromId(id: Int?) = entries.find { it.id == id }
        fun fallback(player: PlayerName) = entries[Math.floorMod(player.key.hashCode(), entries.size)]
    }
}

data class PictureChoice(val player: PlayerName, val picture: PlayerPicture, val pending: Boolean)
