package com.dirtyredz.gameservices.accounts

import java.io.IOException

private val itemId = Regex("[A-Za-z0-9_.:-]{1,64}")

class PlayerSave(
    val best: Int,
    val progress: Long? = null,
    val name: String? = null,
    val picture: Int? = null,
    val clearName: Boolean = false,
    val clearPicture: Boolean = false,
    val reachedLevel: Int? = null,
    val ownedIds: List<String>? = null,
    val background: String? = null,
    val launcher: String? = null,
    val balloons: String? = null
) {
    internal fun fields(game: String, child: Boolean): Fields {
        require(best >= 0 && (picture == null || picture in 0..17))
        require(!(clearName && name != null) && !(clearPicture && picture != null))
        val data = mutableMapOf<String, Any?>("rules" to 1)
        when (game) {
            "star-sling" -> {
                data["best"] = best.coerceAtMost(9999)
                if (reachedLevel != null) {
                    require(reachedLevel in 1..334)
                    data["reachedLevel"] = reachedLevel
                }
                if (ownedIds != null) {
                    val ids = ownedIds.toList()
                    require(ids.all(itemId::matches))
                    data["ownedIds"] = ids
                }
                for ((slot, id) in mapOf("background" to background, "launcher" to launcher, "balloons" to balloons)) {
                    if (id != null) {
                        require(itemId.matches(id))
                        data[slot] = id
                    }
                }
            }

            "math-hyperdrive" -> {
                require(reachedLevel == null && ownedIds == null)
                require(background == null && launcher == null && balloons == null)
                require(best <= 6 && progress != null && progress in 0L..9007199254740991L)
                data["best"] = best
                data["progress"] = progress
            }

            else -> throw AccountUnavailable()
        }
        if (!child && (name != null || clearName)) data["name"] = name
        if (picture != null || clearPicture) data["picture"] = picture
        return data
    }
}

class Profile internal constructor(
    val id: String,
    val name: String?,
    val picture: Int?,
    val revision: Long,
    val rules: Int,
    val best: Int,
    val progress: Long,
    val saved: Long,
    val reachedLevel: Int?,
    val ownedIds: List<String>,
    val background: String?,
    val launcher: String?,
    val balloons: String?
)
class Preview internal constructor(
    val current: Profile?,
    val best: Int,
    val progress: Long,
    val pictureConflict: Boolean
)
class Pending internal constructor(val localId: String, val operation: String, val profile: String?)
data class Receipt(val operation: String, val profile: String, val revision: Long, val saved: Long)
class SaveStatus internal constructor(val localId: String, val pending: Pending?, val receipt: Receipt?)

internal fun Fields.pending(localId: String) = Pending(localId, string("operation"), get("profile") as? String)
internal fun Fields.receipt() = Receipt(string("operation"), string("profile"), number("revision"), number("saved"))
internal fun Fields.profile() = Profile(
    string("id"),
    get("name") as? String,
    get("picture") as? Int,
    number("revision"),
    number("rules").toInt(),
    number("best").toInt(),
    number("progress"),
    number("saved"),
    if ("reachedLevel" in this) number("reachedLevel").toInt() else null,
    if ("ownedIds" in this) {
        val ids = get("ownedIds") as? List<*> ?: throw IOException("Invalid inventory")
        ids.map { it as? String ?: throw IOException("Invalid item ID") }
    } else {
        emptyList()
    },
    get("background") as? String,
    get("launcher") as? String,
    get("balloons") as? String
)
