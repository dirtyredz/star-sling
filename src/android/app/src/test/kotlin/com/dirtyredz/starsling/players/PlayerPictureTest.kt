package com.dirtyredz.starsling.players

import org.junit.Assert.*
import org.junit.Test

class PlayerPictureTest {
    @Test fun permanentIdsAndCanonicalFallback() {
        val labels = "Fox Orbit DJ Shark Arcade Hawk Rocket Ninja Prism Viper Racer Storm".split(" ")
        labels.forEachIndexed { id, label -> assertEquals(label, PlayerPicture.fromId(id)?.name) }
        assertNull(PlayerPicture.fromId(-1))
        assertNull(PlayerPicture.fromId(12))
        assertNull(PlayerPicture.fromId(null))
        assertEquals(PlayerPicture.fallback(PlayerName.parse("Éva")!!),
            PlayerPicture.fallback(PlayerName.parse("e\u0301VA")!!))
        assertEquals(12, ('a'..'z').map { PlayerPicture.fallback(PlayerName.parse(it.toString())!!) }.distinct().size)
    }
}
