package com.dirtyredz.starsling.settings

import android.content.Context
import com.dirtyredz.starsling.BuildConfig
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import kotlinx.coroutines.*
import org.json.JSONObject

private const val repo = "dirtyredz/star-sling"
private const val apk = "star-sling.apk"
private const val latest = "https://api.github.com/repos/$repo/releases/latest"

private fun ByteArray.hex() = joinToString("") { "%02x".format(it) }
fun sha256(bytes: ByteArray) = MessageDigest.getInstance("SHA-256").digest(bytes).hex()

fun verifyPackage(installed: PackageIdentity, archive: PackageIdentity, pin: String) {
    require(installed.packageName == "com.dirtyredz.starsling")
    require(archive.packageName == installed.packageName)
    require(archive.versionCode > installed.versionCode)
    require(installed.signers == setOf(pin) && archive.signers == installed.signers)
}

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

private suspend fun <T> fetch(address: String, read: suspend (InputStream) -> T): T {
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
                200 -> return connection.inputStream.use { read(it) }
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

suspend fun copyRelease(input: InputStream, output: OutputStream, limit: Long): String {
    val digest = MessageDigest.getInstance("SHA-256")
    val buffer = ByteArray(32768)
    var size = 0L
    while (true) {
        currentCoroutineContext().ensureActive()
        val count = input.read(buffer)
        if (count < 0) break
        size += count
        require(size <= limit)
        digest.update(buffer, 0, count)
        output.write(buffer, 0, count)
    }
    require(size > 0)
    return digest.digest().hex()
}

private suspend fun smallText(address: String) = fetch(address) { input ->
    val bytes = ByteArrayOutputStream()
    copyRelease(input, bytes, 65536)
    bytes.toString("UTF-8")
}

class ReleaseUpdater(private val context: Context) {
    suspend fun check(): String? = withContext(Dispatchers.IO) {
        if (BuildConfig.DEBUG) return@withContext null
        try {
            val release = JSONObject(smallText(latest))
            val tag = release.getString("tag_name")
            val base = releaseBase(tag)
            val assets = release.getJSONArray("assets")
            val urls = List(assets.length()) { assets.getJSONObject(it).getString("browser_download_url") }
            require(base + apk in urls && base + "SHA256SUMS" in urls)
            tag
        } catch (_: Unavailable) {
            null
        }
    }

    suspend fun download(tag: String): File = withContext(Dispatchers.IO) {
        check(!BuildConfig.DEBUG)
        val base = releaseBase(tag)
        val sums = smallText(base + "SHA256SUMS").trimEnd()
        val directory = File(context.cacheDir, "updates")
        directory.mkdirs()
        directory.listFiles()?.filter { it.lastModified() < System.currentTimeMillis() - 86_400_000L }
            ?.forEach { it.delete() }
        val file = File.createTempFile("release-", ".apk", directory)
        try {
            val digest = fetch(base + apk) { input ->
                file.outputStream().use { copyRelease(input, it, 150_000_000) }
            }
            require(sums == "$digest  $apk")
            val inspector = PackageInspector(context.packageManager, context.packageName)
            verifyPackage(inspector.installed(), inspector.archive(file), BuildConfig.SIGNER_SHA256)
            file
        } catch (error: Exception) {
            file.delete()
            throw error
        }
    }
}
