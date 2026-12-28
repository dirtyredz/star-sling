package com.dirtyredz.starsling.accounts

import com.dirtyredz.starsling.players.profiles.PersonalPlayer
import com.dirtyredz.starsling.players.profiles.SavedPlayer

/** One numbering for Home, recovery and deletion: profiles by ID, then players not yet attached. */
internal class AccountNumbers(remote: List<SavedPlayer>, local: List<PersonalPlayer>) {
    private val order = (remote.map { it.id } + local.mapNotNull { it.profile }).distinct().sorted() +
        local.filter { it.profile == null }.map { it.localId }.sorted()

    fun of(profile: String) = order.indexOf(profile) + 1

    fun of(player: PersonalPlayer) = of(player.profile ?: player.localId)

    fun deletion(profile: String, label: String, level: Int) =
        Change.Player(profile, "Account ${of(profile)} ($label, level $level)")
}
