package com.dirtyredz.starsling.scores

import android.content.Context
import com.dirtyredz.starsling.players.PlayerName
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

interface ScoreApi {
    fun submit(row: Best): Best
    fun standings(): List<Best>
}

class DeviceRevoked : IOException()
class ScoreRejected : IOException()

class UnknownToken : IOException()

interface TokenStore {
    var token: String?
}

class DeviceToken(context: Context) : TokenStore {
    private val prefs = context.getSharedPreferences("device", Context.MODE_PRIVATE)
    override var token: String?
        get() = prefs.getString("token", null)
        set(value) { prefs.edit().putString("token", value).apply() }
}

interface ScoreTransport {
    fun register(): String
    fun submit(token: String, row: Best): Best
    fun standings(token: String): List<Best>
}

class DeviceScores(private val worker: ScoreTransport, private val store: TokenStore) : ScoreApi {
    private fun register() = worker.register().also { store.token = it }

    private fun <T> authorized(call: (String) -> T): T {
        val token = store.token ?: register()
        return try {
            call(token)
        } catch (_: UnknownToken) {
            call(register())
        }
    }

    override fun submit(row: Best) = authorized { worker.submit(it, row) }
    override fun standings() = authorized(worker::standings)
}

class WorkerScores(private val base: String) : ScoreTransport {
    override fun register() = request(null, null).getString("token").also { require(it.isNotBlank()) }

    override fun submit(token: String, row: Best) = parse(request(token, JSONObject()
        .put("name", row.player.display).put("score", row.score)
        .put("timingVersion", 6).put("durationMs", requireNotNull(row.durationMs))
        .put("startLevel", row.startLevel)))

    override fun standings(token: String): List<Best> {
        val rows = request(token, null).getJSONArray("scores")
        return List(rows.length()) { parse(rows.getJSONObject(it)) }
    }

    private fun parse(row: JSONObject) = Best(
        requireNotNull(PlayerName.parse(row.get("name") as String)),
        (row.get("score") as Int).also { require(it in 0..maxSharedScore) }
    )

    private fun request(token: String?, body: JSONObject?): JSONObject {
        val endpoint = URL(if (token == null) "$base/v1/devices" else "$base/v2/scores?totals=1")
        val connection = endpoint.openConnection() as HttpURLConnection
        try {
            with(connection) {
                instanceFollowRedirects = false
                useCaches = false
                connectTimeout = 5000
                readTimeout = 5000
                if (token == null) requestMethod = "POST"
                else setRequestProperty("Authorization", "Bearer $token")
                if (body != null) {
                    requestMethod = "POST"
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json")
                    outputStream.use { it.write(body.toString().encodeToByteArray()) }
                }
                when (responseCode) {
                    200, 201 -> return JSONObject(inputStream.bufferedReader().use { it.readText() })
                    401 -> throw UnknownToken()
                    403 -> throw DeviceRevoked()
                    408, 429 -> throw IOException()
                    in 400..499 -> throw ScoreRejected()
                    else -> throw IOException()
                }
            }
        } finally {
            connection.disconnect()
        }
    }
}
