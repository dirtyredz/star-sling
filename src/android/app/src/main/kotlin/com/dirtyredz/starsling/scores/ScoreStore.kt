package com.dirtyredz.starsling.scores

import android.util.AtomicFile
import com.dirtyredz.starsling.players.PlayerName
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class Best(val player: PlayerName, val score: Int)

fun List<Best>.record(player: PlayerName, score: Int): List<Best> {
    val previous = find { it.player.key == player.key }
    return listOf(Best(player, maxOf(previous?.score ?: 0, score))) + filterNot { it.player.key == player.key }
}

fun List<Best>.standings() = sortedWith(compareByDescending<Best> { it.score }.thenBy { it.player.key })
fun List<Best>.rank(best: Int) = count { it.score > best } + 1

class ScoreStore(directory: File) {
    private val file = AtomicFile(File(directory, "bests.json"))

    fun read(): List<Best> {
        if (!file.baseFile.exists()) return emptyList()
        val rows = JSONArray(file.readFully().decodeToString())
        return List(rows.length()) {
            val row = rows.getJSONObject(it)
            Best(requireNotNull(PlayerName.parse(row.getString("name"))), row.getInt("score"))
        }
    }

    fun save(scores: List<Best>) {
        val rows = JSONArray()
        scores.forEach { rows.put(JSONObject().put("name", it.player.display).put("score", it.score)) }
        val stream = file.startWrite()
        try {
            stream.write(rows.toString().encodeToByteArray())
            file.finishWrite(stream)
        } catch (failure: Exception) {
            file.failWrite(stream)
            throw failure
        }
    }
}

