package com.dirtyredz.gameservices.world

import com.dirtyredz.gameservices.accounts.*
import java.io.IOException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

data class AliasChoice(val color: Int, val objectIndex: Int, val number: Int) {
    internal fun body(): Fields {
        require(color >= 0 && objectIndex >= 0 && number in 0..999)
        return mapOf("color" to color, "object" to objectIndex, "number" to number)
    }
}

data class AliasPreview(val colors: List<String>, val objects: List<String>, val choice: AliasChoice, val alias: String)
data class Enrollment(val alias: String, val picture: Int)
data class WorldStatus(val enrolled: Boolean, val alias: String?, val picture: Int?, val best: Int?, val maxStart: Int)
class RankedAttempt internal constructor(
    val id: String,
    val profile: String,
    val startLevel: Int,
    val rules: Int,
    val expires: Long
)
class CompletedAttempt internal constructor(val attempt: RankedAttempt, val score: Int, val durationMs: Long)
data class WorldReceipt(val attempt: String, val best: Int, val maxStart: Int)
data class RankedPlayer(val alias: String, val picture: Int, val best: Int, val rank: Long)
data class Standings(val top: List<RankedPlayer>, val own: RankedPlayer?)
enum class ReportReason { Alias, Score }

private fun valid(condition: Boolean) {
    if (!condition) throw IOException("Invalid World response")
}

private fun Fields.int(key: String, range: IntRange): Int {
    val value = number(key)
    valid(value >= range.first && value <= range.last)
    return value.toInt()
}

private fun Fields.words(key: String) = (get(key) as? List<*>)?.map {
    it as? String ?: throw IOException("Invalid word")
} ?: throw IOException("Missing words")

private fun Fields.maxStart(best: Int?): Int {
    val level = int("maxStart", 1..334)
    valid(level == (best ?: 0) / 30 + 1)
    return level
}

private fun Fields.player() = RankedPlayer(
    string("alias"),
    int("picture", 0..17),
    int("best", 0..9999),
    number("rank").also { valid(it > 0) }
)

private fun Fields.issued() = RankedAttempt(
    string("attempt"),
    string("profile"),
    int("startLevel", 1..334),
    int("rules", 1..1),
    number("expires")
)

private fun Fields.completed() = CompletedAttempt(issued(), number("score").toInt(), number("durationMs"))

class WorldClient internal constructor(private val client: AccountClient, private val session: String) {
    private suspend fun <T> use(block: AccountClient.Operation.() -> T) = client.useSession(session) {
        requireWorld()
        val now = seconds
        val current = attempts.filterValues { it.fields().number("expires") > now }
        if (current.size != attempts.size) updateAttempts(current)
        block().also { requireWorld() }
    }

    suspend fun preview(choice: AliasChoice? = null): AliasPreview = use {
        val result = call("world/preview", choice?.body() ?: emptyMap())
        val colors = result.words("colors")
        val objects = result.words("objects")
        val selected = result["choice"].fields()
        val actual = AliasChoice(
            selected.int("color", colors.indices),
            selected.int("object", objects.indices),
            selected.int("number", 0..999)
        )
        valid(choice == null || actual == choice)
        AliasPreview(colors, objects, actual, result.string("alias"))
    }

    suspend fun enroll(profile: String, choice: AliasChoice, picture: Int, optIn: Boolean): Enrollment = use {
        require(optIn && picture in 0..17)
        val result =
            call("world/enroll", choice.body() + mapOf("profile" to profile, "picture" to picture, "optIn" to true))
        valid(result.number("picture") == picture.toLong())
        Enrollment(result.string("alias"), picture)
    }

    private fun AccountClient.Operation.readStatus(profile: String): WorldStatus {
        val result = call("world/status", mapOf("profile" to profile))
        val enrolled = result["enrolled"] as? Boolean ?: throw IOException("Missing enrollment")
        val best = result["best"]?.let { result.int("best", 0..9999) }
        return WorldStatus(
            enrolled,
            if (enrolled) result.string("alias") else null,
            result["picture"]?.let { result.int("picture", 0..17) },
            best,
            result.maxStart(best)
        )
    }

    suspend fun status(profile: String): WorldStatus = use { readStatus(profile) }

    suspend fun issue(profile: String, startLevel: Int): RankedAttempt = use {
        val status = readStatus(profile)
        require(status.enrolled && startLevel in 1..status.maxStart)
        val result = call("world/attempt", mapOf("profile" to profile, "startLevel" to startLevel))
        val entry = mapOf(
            "profile" to profile,
            "attempt" to result.string("attempt"),
            "startLevel" to result.number("startLevel"),
            "rules" to result.number("rules"),
            "expires" to result.number("expires")
        )
        val attempt = entry.issued()
        valid(attempt.startLevel == startLevel && attempt.expires > seconds && attempt.id !in attempts)
        updateAttempts(attempts + (attempt.id to entry))
        attempt
    }

    suspend fun complete(attempt: RankedAttempt, score: Int, durationMs: Long): CompletedAttempt =
        withContext(NonCancellable) {
            use {
                val issued = attempts[attempt.id]?.fields() ?: error("Attempt unavailable")
                check(issued["profile"] == attempt.profile && "score" !in issued)
                val entry = issued + mapOf("score" to score, "durationMs" to durationMs)
                updateAttempts(attempts + (attempt.id to entry))
                entry.completed()
            }
        }

    suspend fun pending(): List<CompletedAttempt> = use {
        attempts.values.mapNotNull { raw -> raw.fields().takeIf { "score" in it }?.completed() }
    }

    suspend fun submit(turn: CompletedAttempt): WorldReceipt = use {
        val id = turn.attempt.id
        val entry = attempts[id]?.fields() ?: error("Attempt unavailable")
        check(entry["profile"] == turn.attempt.profile && "score" in entry)
        val result = call("world/submit", entry - "expires")
        val best = result.int("best", 0..9999)
        valid(result.string("attempt") == id && best >= entry.number("score"))
        val receipt = WorldReceipt(id, best, result.maxStart(best))
        updateAttempts(attempts - id)
        receipt
    }

    suspend fun standings(profile: String): Standings = use {
        val result = call("world/standings", mapOf("profile" to profile))
        val top = result.rows("top")
        valid(top.size <= 100 && "own" in result)
        Standings(top.map { it.player() }, result["own"]?.fields()?.player())
    }

    suspend fun report(profile: String, target: RankedPlayer, reason: ReportReason) = use {
        valid(
            call(
                "world/report",
                mapOf(
                    "profile" to profile,
                    "target" to target.alias,
                    "reason" to reason.name.lowercase()
                )
            )["reported"] == true
        )
    }

    suspend fun withdraw(profile: String) = use {
        valid(call("world/withdraw", mapOf("profile" to profile))["withdrawn"] == true)
        updateAttempts(attempts.filterValues { it.fields()["profile"] != profile })
    }
}
