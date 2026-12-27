package com.dirtyredz.gameservices.accounts

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import com.dirtyredz.gameservices.sharing.InstallationStorage
import java.io.File
import java.io.FileNotFoundException
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import org.json.JSONObject

internal interface AccountStorage : InstallationStorage {
    fun read(): Fields
    fun write(state: Fields)
}

internal class ProtectedFile(context: Context, private val alias: String) {
    private val file = AtomicFile(File(context.noBackupFilesDir, alias))

    private fun key(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val existing = store.getKey(alias, null)
        if (existing != null) return existing as SecretKey
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(
            KeyGenParameterSpec.Builder(
                alias,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .build()
        )
        return generator.generateKey()
    }

    fun read(): String? = synchronized(lock) {
        val bytes = try {
            file.openRead().use { it.readBytes() }
        } catch (_: FileNotFoundException) {
            return@synchronized null
        }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, bytes, 0, 12))
        cipher.doFinal(bytes, 12, bytes.size - 12).decodeToString()
    }

    fun write(text: String) = synchronized(lock) {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key())
        val encrypted = cipher.iv + cipher.doFinal(text.encodeToByteArray())
        check(cipher.iv.size == 12)
        val stream = file.startWrite()
        try {
            stream.write(encrypted)
            file.finishWrite(stream)
        } catch (failure: Throwable) {
            file.failWrite(stream)
            throw failure
        }
        check(encrypted.contentEquals(file.readFully()))
    }

    private companion object {
        val lock = Any()
    }
}

internal class CredentialStore(context: Context, game: String) : AccountStorage {
    private val sessions = ProtectedFile(context, "game-services-$game-accounts")
    private val installation = ProtectedFile(context, "game-services-$game-device")
    private val legacy = if (game == "star-sling") context.getSharedPreferences("device", 0) else null

    override val token: String? get() = synchronized(deviceLock) {
        val stored = installation.read()
        val old = legacy?.getString("token", null) ?: return@synchronized stored
        if (stored == null) installation.write(old)
        check(requireNotNull(legacy).edit().remove("token").commit())
        stored ?: old
    }

    override fun register(value: String) = synchronized(deviceLock) {
        installation.write(value)
        legacy?.let {
            check(
                it.edit().putBoolean("legacy", it.getBoolean("legacy", false))
                    .putLong("board", -1).remove("token").commit()
            )
        }
        Unit
    }

    override fun read(): Fields = sessions.read()?.let(::parse) ?: emptyMap()
    override fun write(state: Fields) = sessions.write(JSONObject(state).toString())

    private companion object {
        val deviceLock = Any()
    }
}
