package com.dirtyredz.starsling.settings.update

import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import org.json.JSONObject

private const val repo = "dirtyredz/star-sling"
internal const val apk = "star-sling.apk"
private const val checksums = "SHA256SUMS"
private const val latest = "https://api.github.com/repos/$repo/releases/latest"

fun releaseBase(tag: String): String {
    require(tag.matches(Regex("""v\d+\.\d+\.\d+""")))
    return "https://github.com/$repo/releases/download/$tag/"
}

fun newerRelease(tag: String, installed: String): Boolean {
    val remote = tag.removePrefix("v").split('.').map { it.toInt() }
    val local = installed.split('.').map { it.toInt() }
    val first = remote.indices.firstOrNull { remote[it] != local[it] } ?: return false
    return remote[first] > local[first]
}

fun trusted(url: URL) = url.protocol == "https" && url.userInfo == null &&
    (url.port == -1 || url.port == 443) && url.host in setOf(
        "api.github.com", "github.com", "release-assets.githubusercontent.com", "objects.githubusercontent.com"
    )

private class Unavailable : Exception()

private suspend fun <T> fetch(address: String, read: suspend (InputStream, Long?) -> T): T {
    var url = URL(address)
    repeat(6) {
        currentCoroutineContext().ensureActive()
        require(trusted(url))
        val connection = url.openConnection() as HttpURLConnection
        try {
            connection.instanceFollowRedirects = false
            connection.connectTimeout = 10000
            connection.readTimeout = 15000
            connection.setRequestProperty("User-Agent", "Star-Sling/Android")
            when (connection.responseCode) {
                200 -> return connection.inputStream.use {
                    val length = connection.contentLengthLong.takeIf { n ->
                        n > 0 && connection.contentEncoding == null
                    }
                    read(it, length)
                }
                301, 302, 303, 307, 308 -> url = URL(url, requireNotNull(connection.getHeaderField("Location")))
                403, 404 -> throw Unavailable()
                else -> error("Cannot read release")
            }
        } finally {
            connection.disconnect()
        }
    }
    error("Too many redirects")
}

suspend fun copyRelease(
    input: InputStream, output: OutputStream, limit: Long, total: Long? = null,
    written: suspend (Long) -> Unit = {}
): String {
    require(total == null || total in 1..limit)
    var lastStep = -1L
    var reported = 0L
    val digest = MessageDigest.getInstance("SHA-256")
    val buffer = ByteArray(32768)
    var size = 0L
    while (true) {
        currentCoroutineContext().ensureActive()
        val count = input.read(buffer)
        if (count < 0) break
        currentCoroutineContext().ensureActive()
        size += count
        require(size <= (total ?: limit))
        digest.update(buffer, 0, count)
        output.write(buffer, 0, count)
        val step = if (total == null) size / 262144 else size * 100 / total
        if (step != lastStep) {
            written(size)
            lastStep = step
            reported = size
        }
    }
    require(size > 0 && (total == null || size == total))
    if (reported != size) written(size)
    return digest.digest().hex()
}

private suspend fun smallText(address: String) = fetch(address) { input, _ ->
    val bytes = ByteArrayOutputStream()
    copyRelease(input, bytes, 65536)
    bytes.toString("UTF-8")
}

/** The latest release's tag, or null when GitHub has none to offer. */
internal suspend fun latestRelease(): String? {
    return try {
        val release = JSONObject(smallText(latest))
        val tag = release.getString("tag_name")
        val base = releaseBase(tag)
        val assets = release.getJSONArray("assets")
        val urls = List(assets.length()) { assets.getJSONObject(it).getString("browser_download_url") }
        require(base + apk in urls && base + checksums in urls)
        tag
    } catch (_: Unavailable) {
        null
    }
}

/** The published SHA256SUMS text of release [tag]. */
internal suspend fun releaseChecksums(tag: String) = smallText(releaseBase(tag) + checksums)

internal suspend fun <T> readReleaseApk(tag: String, read: suspend (InputStream, Long?) -> T) =
    fetch(releaseBase(tag) + apk, read)
