package com.dirtyredz.starsling.settings.update

import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import java.io.File

data class PackageIdentity(val packageName: String, val versionCode: Long, val signers: Set<String>)

class PackageInspector(
    private val packageManager: PackageManager,
    private val installedPackage: String
) {
    private val flags: Int
        @Suppress("DEPRECATION")
        get() = if (Build.VERSION.SDK_INT >= 28) {
            PackageManager.GET_SIGNING_CERTIFICATES or PackageManager.GET_SIGNATURES
        } else {
            PackageManager.GET_SIGNATURES
        }

    @Suppress("DEPRECATION")
    fun installed(): PackageIdentity = identity(
        packageManager.getPackageInfo(installedPackage, flags)
    )

    fun archive(file: File): PackageIdentity = identity(
        packageManager.getPackageArchiveInfo(file.path, flags) ?: error("Invalid APK")
    )

    @Suppress("DEPRECATION")
    private fun identity(info: PackageInfo): PackageIdentity {
        val version = if (Build.VERSION.SDK_INT >= 28) {
            info.longVersionCode
        } else {
            info.versionCode.toLong()
        }
        val current = if (Build.VERSION.SDK_INT >= 28) {
            info.signingInfo?.apkContentsSigners
        } else {
            null
        }
        return PackageIdentity(
            info.packageName,
            version,
            selectSigners(current, info.signatures).map { sha256(it.toByteArray()) }.toSet()
        )
    }
}

// Android 9 and 10 leave signingInfo empty for archive APKs, so the legacy signatures fill in.
internal fun <T> selectSigners(current: Array<T>?, legacy: Array<T>?): List<T> =
    (current?.takeIf { it.isNotEmpty() } ?: legacy)?.toList().orEmpty()
