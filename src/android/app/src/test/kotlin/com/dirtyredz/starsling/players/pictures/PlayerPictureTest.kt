package com.dirtyredz.starsling.players.pictures

import com.dirtyredz.starsling.players.PlayerName
import org.junit.Assert.*
import org.junit.Test

class PlayerPictureTest {
    @Test fun permanentIdsAndCanonicalFallback() {
        val labels = "Fox Orbit DJ Shark Arcade Hawk Rocket Ninja Prism Viper Racer Storm Heart Bunny Bloom Kitten Berry Bee".split(" ")
        labels.forEachIndexed { id, label -> assertEquals(label, PlayerPicture.fromId(id)?.name) }
        // Shared names key stored player history; they stay fixed even if a constant is renamed.
        labels.forEachIndexed { id, label -> assertEquals(label, PlayerPicture.fromId(id)?.sharedName) }
        assertEquals(18, PlayerPicture.entries.size)
        assertNull(PlayerPicture.fromId(-1))
        assertNull(PlayerPicture.fromId(18))
        assertNull(PlayerPicture.fromId(null))
        assertEquals(PlayerPicture.fallback(PlayerName.parse("Éva")!!),
            PlayerPicture.fallback(PlayerName.parse("e\u0301VA")!!))
        for (name in listOf("Ava", "Éva", "e\u0301VA", "Samantha", "Kim")) {
            val player = PlayerName.parse(name)!!
            assertEquals(Math.floorMod(player.key.hashCode(), 12), PlayerPicture.fallback(player).id)
        }
        assertEquals(12, ('a'..'z').map { PlayerPicture.fallback(PlayerName.parse(it.toString())!!) }.distinct().size)
    }
}
