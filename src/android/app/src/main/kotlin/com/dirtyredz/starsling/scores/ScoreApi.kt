package com.dirtyredz.starsling.scores

import android.util.Log
import com.dirtyredz.starsling.BuildConfig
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

    override fun submit(row: Best) = parse(http.request(scores, token, "POST", JSONObject()
        .put("name", row.player.display).put("score", row.score)
        .put("timingVersion", 6).put("durationMs", requireNotNull(row.durationMs))
        .put("startLevel", row.startLevel)))

    override fun standings(): List<Standing> {
        val rows = http.request(scores, token).getJSONArray("scores")
        return List(rows.length()) {
            val row = rows.getJSONObject(it)
            Standing(parse(row), PlayerPicture.fromId(row.opt("pictureId") as? Int))
        }
    }

    private fun parse(row: JSONObject) = Best(
        requireNotNull(PlayerName.parse(row.get("name") as String)),
        (row.get("score") as Int).also { require(it in 0..maxSharedScore) }
    )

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
