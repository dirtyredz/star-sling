package com.dirtyredz.starsling.settings.update

import android.content.Context
import com.dirtyredz.starsling.BuildConfig
import java.io.File
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal fun ByteArray.hex() = joinToString("") { "%02x".format(it) }
fun sha256(bytes: ByteArray) = MessageDigest.getInstance("SHA-256").digest(bytes).hex()

fun verifyPackage(installed: PackageIdentity, archive: PackageIdentity, pin: String) {
    require(installed.packageName == "com.dirtyredz.starsling")
    require(archive.packageName == installed.packageName)
    require(archive.versionCode > installed.versionCode)
    require(installed.signers == setOf(pin) && archive.signers == installed.signers)
}

class ReleaseUpdater(private val context: Context) {
    suspend fun check(): String? = withContext(Dispatchers.IO) {
        if (BuildConfig.DEBUG) null else latestRelease()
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
