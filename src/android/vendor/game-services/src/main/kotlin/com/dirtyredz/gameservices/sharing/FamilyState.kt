package com.dirtyredz.gameservices.sharing

import com.dirtyredz.gameservices.players.*
import com.dirtyredz.gameservices.scores.*

class FamilyState internal constructor(
    val installation: Installation,
    val origin: BoardScope,
    val busy: Boolean,
    val status: Sharing,
    val invitation: Invitation?,
    val codeChecked: Boolean,
    private val names: NameState,
    rows: List<Best>,
    remembered: List<PlayerName>,
    roster: List<PlayerName>,
    pictures: Map<String, PlayerPicture>
) {
    val canUnhide = names.canUnhide
    val standings = names.present(rows).standings()
    val recents = names.recents(rows, remembered)
    val unscored = names.unscored(roster, rows)
    val pictures = pictures.filterKeys(names::visible)
    val familyPlayers = (standings.map { it.player } + unscored).filter { names.reportable(it.key) }
    val catalogue = PlayerPicture.entries.filter {
        allowed(requireNotNull(PlayerName.parse(it.sharedName)))
    }

    internal fun allowed(name: PlayerName) = names.visible(name.key) &&
        name.allowedOn(installation.active, name.key in names.confirmed, installation.pickedNamesOnly)

    fun canPlay(name: PlayerName) = !busy && origin.canSaveTo(origin) && allowed(name)

    fun typed(input: String) = if (installation.pickedNamesOnly) {
        null
    } else {
        PlayerName.parse(input)?.takeIf(::canPlay)
    }

    fun reportable(name: PlayerName) = installation.active != null && names.reportable(name.key)
}
