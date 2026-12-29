package com.dirtyredz.starsling.scores

import android.util.Log
import com.dirtyredz.starsling.BuildConfig
import com.dirtyredz.starsling.players.*
import com.dirtyredz.starsling.players.pictures.*
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

data class Standing(val player: PlayerName, val score: Int?, val picture: PlayerPicture? = null,
    val progress: SharedProgress? = null)

/** A finished run sent to the board. A best saved without a duration has nothing to submit. */
data class Submission(val player: PlayerName, val score: Int, val durationMs: Long, val startLevel: Int)

/** The board's maximum for the submitted player. */
data class Acknowledgement(val player: PlayerName, val score: Int)

interface ScoreApi {
    fun putPicture(choice: PictureChoice)
    fun submit(run: Submission): Acknowledgement
    fun standings(): List<Standing>
}

class DeviceRevoked : IOException()
class ScoreRejected(val status: Int = 400) : IOException() {
    val terminal get() = status in setOf(409, 410, 422)
}
class UnknownToken : IOException()

class WorkerScores(private val http: WorkerTransport, private val token: String) : ScoreApi {
    private val scores = "/v2/scores?totals=1"

    override fun putPicture(choice: PictureChoice) {
        val body = JSONObject().put("name", choice.player.display).put("pictureId", choice.picture.id)
        val ack = http.request("/v2/picture", token, "PUT", body)
        check(ack.get("name") == choice.player.display && ack.get("pictureId") == choice.picture.id)
    }

    override fun submit(run: Submission) = acknowledgement(http.request(scores, token, "POST", JSONObject()
        .put("name", run.player.display).put("score", run.score)
        .put("timingVersion", 6).put("durationMs", run.durationMs)
        .put("startLevel", run.startLevel)))

    override fun standings(): List<Standing> {
        val response = http.request("$scores&roster=1", token)
        fun players(field: String, scored: Boolean): List<Standing> {
            val rows = response.getJSONArray(field)
            return List(rows.length()) {
                val row = rows.getJSONObject(it)
                Standing(player(row), if (scored) score(row) else null,
                    PlayerPicture.fromId(row.opt("pictureId") as? Int), row.progress())
            }
        }
        return players("scores", true) + players("roster", false)
    }

    private fun player(row: JSONObject) = requireNotNull(PlayerName.parse(row.get("name") as String))
    private fun score(row: JSONObject) = (row.get("score") as Int).also { require(it in 0..maxSharedScore) }
    private fun acknowledgement(row: JSONObject) = Acknowledgement(player(row), score(row))

}

class WorkerTransport(private val base: String, private val enabled: () -> Boolean) {
    @Volatile private var active: HttpURLConnection? = null

    fun disconnect() { active?.disconnect() }

    fun register() = request("/v1/devices", null, "POST").getString("token").also { require(it.isNotBlank()) }

    fun request(path: String, token: String?, method: String = "GET", body: JSONObject? = null): JSONObject {
        if (!enabled()) throw IOException("Sharing disabled")
        val endpoint = URL(base + path)
        val trace = BuildConfig.BUILD_TYPE == "staging"
        if (trace) Log.i("SlingScores", "attempt $method ${endpoint.path}")
        val connection = endpoint.openConnection() as HttpURLConnection
        try {
            active = connection
            if (!enabled()) throw IOException("Sharing disabled")
            with(connection) {
                instanceFollowRedirects = false
                useCaches = false
                connectTimeout = 5000
                readTimeout = 5000
                requestMethod = method
                if (token != null) setRequestProperty("Authorization", "Bearer $token")
                if (body != null) {
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json")
                    outputStream.use { it.write(body.toString().encodeToByteArray()) }
                }
                if (!enabled()) throw IOException("Sharing disabled")
                val status = responseCode
                if (trace) Log.i("SlingScores", "response $method ${endpoint.path} $status")
                when (status) {
                    200, 201 -> return JSONObject(inputStream.bufferedReader().use { it.readText() })
                    401 -> throw UnknownToken()
                    403 -> throw DeviceRevoked()
                    429 -> throw ScoreRejected(429)
                    408 -> throw IOException()
                    in 400..499 -> throw ScoreRejected(status)
                    else -> throw IOException()
                }
            }
        } finally {
            active = null
            connection.disconnect()
        }
    }
}
