package com.dirtyredz.gameservices.accounts

import java.io.IOException
import java.net.URI
import javax.net.ssl.HttpsURLConnection
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

class AccountRejected(val status: Int, val decision: String? = null) : IOException()
class AccountUnavailable : IllegalStateException()
class RecoveryRequired : IllegalStateException()

internal typealias Fields = Map<String, Any?>
internal fun Fields.string(key: String) = (get(key) as? String)?.takeIf { it.isNotBlank() }
    ?: throw IOException("Missing account field")
internal fun Fields.number(key: String) = when (val n = get(key)) {
    is Int -> n.toLong()
    is Long -> n
    else -> throw IOException("Invalid number")
}

@Suppress("UNCHECKED_CAST")
internal fun Any?.fields(): Fields = this as? Fields ?: throw IOException("Expected object")
internal fun Fields.rows(key: String) = (get(key) as? List<*>)?.map { it.fields() }
    ?: throw IOException("Expected list")

internal fun interface AccountApi {
    fun request(path: String, token: String?, access: String?, body: Fields?): Fields
}

private fun decode(value: Any?): Any? = when (value) {
    JSONObject.NULL -> null
    is JSONObject -> value.keys().asSequence().associateWith { decode(value.get(it)) }
    is JSONArray -> List(value.length()) { decode(value.get(it)) }
    else -> value
}

internal fun parse(text: String): Fields = try {
    decode(JSONObject(text)).fields()
} catch (_: JSONException) {
    throw IOException("Invalid account response")
}

internal fun Fields.requestBytes(): ByteArray {
    val bytes = JSONObject(this).toString().encodeToByteArray()
    require(bytes.size <= 8192)
    return bytes
}

internal class AccountHttp(base: String, private val game: String) : AccountApi {
    private val origin = URI(base.trimEnd('/')).also {
        require(
            it.scheme == "https" && it.host != null && it.userInfo == null &&
                it.path.isEmpty() && it.query == null && it.fragment == null
        )
    }

    override fun request(path: String, token: String?, access: String?, body: Fields?): Fields {
        val connection = origin.resolve(path).toURL().openConnection() as HttpsURLConnection
        try {
            with(connection) {
                instanceFollowRedirects = false
                useCaches = false
                connectTimeout = 5000
                readTimeout = 10000
                requestMethod = if (body == null && token != null) "GET" else "POST"
                setRequestProperty("X-Game-Id", game)
                if (token != null) setRequestProperty("Authorization", "Bearer $token")
                if (access != null) setRequestProperty("X-Access-Token", access)
                if (body != null) {
                    val bytes = body.requestBytes()
                    setRequestProperty("Content-Type", "application/json")
                    doOutput = true
                    setFixedLengthStreamingMode(bytes.size)
                    outputStream.use { it.write(bytes) }
                }
                val code = responseCode
                if (code != (if (token == null) 201 else 200)) {
                    val decision = if (code == 401 || code == 409) {
                        try {
                            errorStream?.bufferedReader()?.use { parse(it.readText())["error"] as? String }
                        } catch (_: IOException) {
                            null
                        }
                    } else {
                        null
                    }
                    throw AccountRejected(
                        code,
                        decision?.takeIf {
                            it == "switch_credential" || it == "enrollment_required"
                        }
                    )
                }
                return inputStream.bufferedReader().use { parse(it.readText()) }
            }
        } finally {
            connection.disconnect()
        }
    }
}
