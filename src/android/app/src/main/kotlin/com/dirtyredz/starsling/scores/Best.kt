package com.dirtyredz.starsling.scores

import com.dirtyredz.starsling.players.PlayerName

internal const val maxSharedScore = 9999

data class Best(val player: PlayerName, val score: Int, val pending: Boolean = false, val recent: Boolean = false,
    val durationMs: Long? = null, val startLevel: Int = 1) {
    val pendingLabel get() = "Waiting to share"
    init { require(score >= 0) }
}

fun List<Best>.record(player: PlayerName, score: Int, durationMs: Long, startLevel: Int = 1): List<Best> {
    val previous = find { it.player.key == player.key }
    val row = if (previous == null || score > previous.score) {
        Best(player, score, pending = score <= maxSharedScore, recent = true,
            durationMs = durationMs, startLevel = startLevel)
    } else previous.copy(player = player, recent = true)
    return listOf(row) + filterNot { it.player.key == player.key }
}

fun List<Best>.standings() = sortedWith(compareByDescending<Best> { it.score }.thenBy { it.player.key })
fun List<Best>.rank(best: Int) = count { it.score > best } + 1
