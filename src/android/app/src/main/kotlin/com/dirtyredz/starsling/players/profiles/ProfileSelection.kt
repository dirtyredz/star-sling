package com.dirtyredz.starsling.players.profiles

import android.annotation.SuppressLint
import android.content.Context
import com.dirtyredz.starsling.players.pictures.PlayerPicture
import org.json.JSONArray
import org.json.JSONObject

@SuppressLint("ApplySharedPref")
internal fun openProtectedPlayers(context: Context, levels: MutableMap<String, Int>): ProtectedPlayers {
    val prefs = context.getSharedPreferences("personal-players", Context.MODE_PRIVATE)
    val initial = prefs.all.map { (id, raw) ->
        val row = JSONObject(raw as String)
        val owned = row.getJSONArray("owned")
        val data = Progress(row.getString("label"), PlayerPicture.fromId(row.optInt("picture", -1)),
            row.getInt("best"), row.getInt("level"), List(owned.length()) { owned.getString(it) }.toSet(),
            row.slot("background"), row.slot("launcher"), row.slot("balloons"))
        PersonalPlayer(row.getString("account"), id, row.slot("profile"), row.getLong("revision"),
            row.getLong("saved"), data, row.getLong("version"), row.getLong("queued"), row.getBoolean("review"))
    }
    return ProtectedPlayers(initial, { ids ->
        val editor = prefs.edit()
        ids.forEach { editor.remove(it) }
        check(editor.commit())
        ids.forEach { levels.remove(it) }
    }) { player ->
        val data = player.data
        val row = JSONObject().put("account", player.account).put("profile", player.profile)
            .put("revision", player.revision).put("saved", player.saved)
            .put("version", player.version).put("queued", player.queued).put("review", player.review)
            .put("label", data.label).put("picture", data.picture?.id)
            .put("best", data.best).put("level", data.reached).put("owned", JSONArray(data.owned))
            .put("background", data.background).put("launcher", data.launcher).put("balloons", data.balloons)
        check(prefs.edit().putString(player.localId, row.toString()).commit())
    }
}

private fun JSONObject.slot(key: String) = if (has(key)) getString(key) else null
