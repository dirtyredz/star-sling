package com.dirtyredz.gameservices.sharing

import android.content.Context
import com.dirtyredz.gameservices.accounts.CredentialStore
import com.dirtyredz.gameservices.players.*
import com.dirtyredz.gameservices.scores.*

class BoardScope internal constructor(private val enabled: Boolean) {
    @Volatile private var closed = false
    val canRequest get() = enabled && !closed
    fun canSaveTo(current: BoardScope) = !closed && this === current
    internal fun close() {
        closed = true
    }
}

enum class DeviceAge(val label: String) {
    Under13("Under 13"),
    Teen("13 to 17"),
    Adult("18 or older")
}

data class Installation(
    val legacy: Boolean,
    val membership: Membership,
    val enabled: Boolean,
    val provisional: Boolean = false,
    val age: DeviceAge? = null,
    val family: Boolean = true,
    val originalFamily: Boolean = legacy
) {
    fun verified(member: Membership) = copy(membership = member, provisional = false, family = true)

    /** A refused upgrade check stays provisional, so it can be retried. */
    fun withoutAccess() = copy(membership = Membership(null), originalFamily = holdsHistory)

    /** The upgraded device's old scores, until it is confirmed on and then leaves the original family. */
    private val holdsHistory get() = originalFamily && (provisional || membership.board != 0L)
    val online get() = enabled && age != null
    val active get() = membership.board.takeIf { online && !provisional && family }

    /** An under-13 device shares only picked names, never a typed one. */
    val pickedNamesOnly get() = active != null && age == DeviceAge.Under13
    val canAddPlayer get() = active != null && age == DeviceAge.Adult && membership.accepted
    val database get() = when (val board = active) {
        null -> if (legacy && !holdsHistory) "local.db" else "scores.db"
        0L -> if (originalFamily && age != DeviceAge.Under13) "scores.db" else "board-0.db"
        else -> "board-$board.db"
    }
    val preferenceSuffix get() = if (database == "scores.db") "" else "-$database"
}

interface FamilyStorage : InstallationStorage {
    fun load(configured: Boolean): Installation
    fun save(state: Installation)
    fun open(database: String): BoardData
    fun deleteFamily(database: String, preferenceSuffix: String)
}

interface BoardData : AutoCloseable {
    val scores: ScoreCache
    val pictures: PictureCache
    val names: BoardFlags
    fun remembered(): List<PlayerName>
}

class AndroidFamilyStorage(context: Context) : FamilyStorage {
    private val app = context.applicationContext
    private val prefs = context.getSharedPreferences("device", Context.MODE_PRIVATE)
    private val credentials = CredentialStore(app, "star-sling")
    override val token get() = credentials.token

    override fun open(database: String): BoardData = object : BoardData {
        private val store = ScoreStore(app, database)
        override val scores: ScoreCache = store
        override val pictures: PictureCache = PictureStore(store)
        override val names: BoardFlags = BoardNames(store)
        override fun remembered() = store.remembered()
        override fun close() = store.close()
    }

    override fun deleteFamily(database: String, preferenceSuffix: String) {
        require(database.startsWith("board-") && preferenceSuffix == "-$database")
        check(app.deleteDatabase(database) || !app.getDatabasePath(database).exists())
        for (key in listOf("levels", "backgrounds")) {
            app.getSharedPreferences(key + preferenceSuffix, 0).edit().clear().apply()
        }
    }

    override fun load(configured: Boolean): Installation {
        val legacy = prefs.getBoolean("legacy", token != null)
        val id = prefs.getLong("board", if (legacy) 0 else -1).takeIf { it >= 0 }
        val member = Membership(
            id,
            prefs.getInt("terms", 0),
            prefs.getInt("required", termsVersion)
        )
        return Installation(
            legacy,
            member,
            configured && prefs.getBoolean("enabled", true),
            prefs.getBoolean("provisional", legacy && !prefs.contains("board")),
            DeviceAge.entries.find { it.name == prefs.getString("age", null) },
            prefs.getBoolean("family", true),
            prefs.getBoolean("originalFamily", legacy)
        )
    }

    override fun register(value: String) = credentials.register(value)

    override fun save(state: Installation) {
        val member = state.membership
        check(
            prefs.edit().putBoolean("provisional", state.provisional)
                .putBoolean("legacy", state.legacy).putBoolean("enabled", state.enabled)
                .putLong("board", member.board ?: -1L)
                .putString("age", state.age?.name).putBoolean("family", state.family)
                .putBoolean("originalFamily", state.originalFamily)
                .putInt("terms", member.terms).putInt("required", member.required).commit()
        )
    }
}
