package com.dirtyredz.starsling.scores

import android.content.Context
import com.dirtyredz.starsling.players.*
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/** A shared score row and the picture chosen for that name, if any. */
data class Standing(val best: Best, val picture: PlayerPicture? = null)

interface ScoreApi {
    fun putPicture(choice: PictureChoice)
    fun submit(row: Best): Best
    fun standings(): List<Standing>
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
    fun putPicture(token: String, choice: PictureChoice)
    fun register(): String
    fun submit(token: String, row: Best): Best
    fun standings(token: String): List<Standing>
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

    override fun putPicture(choice: PictureChoice) = authorized { worker.putPicture(it, choice) }
    override fun submit(row: Best) = authorized { worker.submit(it, row) }
    override fun standings() = authorized(worker::standings)
}

class WorkerScores(private val base: String) : ScoreTransport {
    override fun register() = request(null, null).getString("token").also { require(it.isNotBlank()) }

    override fun putPicture(token: String, choice: PictureChoice) {
        val body = JSONObject().put("name", choice.player.display).put("pictureId", choice.picture.id)
        val ack = request(token, body, picture = true)
        check(ack.get("name") == choice.player.display && ack.get("pictureId") == choice.picture.id)
    }

    override fun submit(token: String, row: Best) = parse(request(token, JSONObject()
        .put("name", row.player.display).put("score", row.score)
        .put("timingVersion", 6).put("durationMs", requireNotNull(row.durationMs))
        .put("startLevel", row.startLevel)))

    override fun standings(token: String): List<Standing> {
        val rows = request(token, null).getJSONArray("scores")
        return List(rows.length()) {
            val row = rows.getJSONObject(it)
            Standing(parse(row), PlayerPicture.fromId(row.opt("pictureId") as? Int))
        }
    }

    private fun parse(row: JSONObject) = Best(
        requireNotNull(PlayerName.parse(row.get("name") as String)),
        (row.get("score") as Int).also { require(it in 0..maxSharedScore) }
    )

    private fun request(token: String?, body: JSONObject?, picture: Boolean = false): JSONObject {
        val endpoint = URL(when {
            token == null -> "$base/v1/devices"
            picture -> "$base/v2/picture"
            else -> "$base/v2/scores?totals=1"
        })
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
                    requestMethod = if (picture) "PUT" else "POST"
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
