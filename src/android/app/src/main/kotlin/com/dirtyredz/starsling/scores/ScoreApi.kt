package com.dirtyredz.starsling.scores

import com.dirtyredz.starsling.players.PlayerName
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

interface ScoreApi {
    fun submit(row: Best): Best
    fun standings(): List<Best>
}

class ScoreRejected : IOException()

class WorkerScores(base: String, private val key: String) : ScoreApi {
    private val endpoint = URL("$base/v1/scores")

    override fun submit(row: Best) = parse(request(JSONObject()
        .put("name", row.player.display).put("score", row.score)))

    override fun standings(): List<Best> {
        val rows = request(null).getJSONArray("scores")
        return List(rows.length()) { parse(rows.getJSONObject(it)) }
    }

    private fun parse(row: JSONObject) = Best(
        requireNotNull(PlayerName.parse(row.get("name") as String)), row.get("score") as Int
    )

    private fun request(body: JSONObject?): JSONObject {
        val connection = endpoint.openConnection() as HttpURLConnection
        try {
            with(connection) {
                instanceFollowRedirects = false
                useCaches = false
                connectTimeout = 5000
                readTimeout = 5000
                setRequestProperty("Authorization", "Bearer $key")
                if (body != null) {
                    requestMethod = "POST"
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json")
                    outputStream.use { it.write(body.toString().encodeToByteArray()) }
                }
                when (responseCode) {
                    200 -> return JSONObject(inputStream.bufferedReader().use { it.readText() })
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
