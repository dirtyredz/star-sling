package com.dirtyredz.starsling.players

import com.dirtyredz.starsling.players.pictures.PlayerPicture
import java.text.Normalizer

private val latinName = Regex("""\p{IsLatin}{2,12}""")
private val abuse = Regex("fuck|shit|bitch|cunt|ashole|dick|pusy|niger|niga|fagot|slut|whore|porn|sex|rape|kil(yourself|urself)|^kys$")
private val contact = Regex("admin|moderator|oficial|suport|starsling|developer|gmail|email|comcast|hotmail|yaho|dotcom|http|snapchat|tiktok|instagram|discord|whatsap|phone|calme|textme|^dme|^adme|^(john|jane)(doe|smith)$|^mynameis")

fun PlayerName.allowedOn(board: Long?, existing: Boolean, pickedOnly: Boolean = false): Boolean {
    // The picture names are the only new names an under-13 device may share.
    if (pickedOnly && !existing) return PlayerPicture.entries.any { it.sharedName == display }
    if (board == null || board == 0L || existing) return true
    return permittedNewName(false)
}

internal fun PlayerName.permittedNewName(originalBoard: Boolean): Boolean {
    if (!originalBoard && !latinName.matches(display)) return false
    val letters = Normalizer.normalize(display, Normalizer.Form.NFKD).lowercase()
        .replace("ł", "l").replace("ø", "o").replace("ı", "i").replace("ß", "ss")
        .replace(Regex("[^a-z]"), "")
    val folded = letters.replace(Regex("""(.)\1+"""), "$1")
    if (abuse.containsMatchIn(folded)) return false
    if (originalBoard) return true
    return !letters.startsWith("www") && !contact.containsMatchIn(folded)
}
