package com.dirtyredz.starsling.sharing

import android.content.Context
import com.dirtyredz.starsling.players.PlayerName
import com.dirtyredz.starsling.players.permittedNewName
import com.dirtyredz.starsling.players.pictures.PlayerPicture
import com.dirtyredz.starsling.scores.*
import com.dirtyredz.starsling.session.BoardStorage
import com.dirtyredz.starsling.session.files
import com.dirtyredz.starsling.store.Inventory

internal data class DevicePlayer(
    val name: PlayerName,
    val best: Best?,
    val picture: PlayerPicture?,
    val level: Int,
    private val inventory: Inventory,
    val mapped: PlayerName? = null
) {
    val gear = inventory.withPicture(picture ?: PlayerPicture.fallback(name))

    fun combine(other: DevicePlayer) = copy(
        best = listOfNotNull(best, other.best).maxByOrNull { it.score },
        picture = picture ?: other.picture,
        level = maxOf(level, other.level),
        inventory = Inventory(gear.background, gear.launcher, gear.balloons, gear.owned + other.gear.owned)
    )
}

internal fun Best.shareable(): Boolean {
    val duration = durationMs ?: return false
    if (startLevel !in 1..sharedLevelLimit || score > maxSharedScore) return false
    val played = score - 30 * (startLevel - 1)
    return played >= 0 && duration in (played / 30 * 2500L)..9007199254740991L
}

internal fun deviceNames(
    originalFamily: Boolean, flags: NameState, scores: List<Best>, other: List<PlayerName>
): List<PlayerName> {
    val names = if (originalFamily) scores.filter { it.recent }.map { it.player }
        else scores.map { it.player } + other
    return names.filter { flags.visible(it.key) }.distinctBy { it.key }
}

internal val Installation.importSources get() = buildList {
    val device = copy(enabled = false)
    if (device.database != database) add(device)
    if (originalFamily && database != "scores.db" && device.database != "scores.db") {
        add(device.copy(provisional = true))
    }
}

/** Only an explicit phone review reads Device storage while Family is active. */
internal class DeviceImport(private val context: Context, private val state: Installation) {
    private val board = requireNotNull(state.active)
    private val mappings = context.getSharedPreferences("family-imports", Context.MODE_PRIVATE)

    fun remember(source: DevicePlayer, destination: PlayerName) {
        mappings.edit().putString("$board/${source.name.key}", destination.display).apply()
    }

    fun read(): List<DevicePlayer> = state.importSources.flatMap { source ->
        val storage = BoardStorage(context, source.files)
        try {
            val original = source.originalFamily && source.database == "scores.db"
            val scores = storage.scores.read()
            val pictures = storage.pictures.read().associateBy { it.player.key }
            val other = if (original) emptyList() else storage.scores.remembered() +
                pictures.values.map { it.player } + storage.progressKeys.mapNotNull { key ->
                    PlayerName.parse(key.replaceFirstChar { it.titlecase() })?.takeIf { it.key == key }
                        ?: PlayerName.parse(key)
                }
            val byName = scores.associateBy { it.player.key }
            deviceNames(original, storage.names.read(), scores, other).map { name ->
                val best = byName[name.key]
                val mapped = mappings.getString("$board/${name.key}", null)?.let { PlayerName.parse(it) }
                DevicePlayer(name, best, pictures[name.key]?.picture,
                    storage.levels.highestStart(name, best?.score ?: 0), storage.inventory[name], mapped)
            }
        } finally {
            storage.close()
        }
    }.groupBy { it.name.key }.values.map { histories ->
        histories.reduce(DevicePlayer::combine)
    }
}

internal data class ImportChoice(
    val text: String? = null,
    val picture: PlayerPicture? = null,
    val boardKey: String? = null,
    val combine: Boolean = false
)

internal data class ImportRow(
    val source: DevicePlayer,
    val destination: PlayerName? = null,
    val match: Standing? = null,
    val skip: String? = null
) {
    val ready get() = destination != null && skip == null
}

internal class DeviceReview(
    val origin: BoardScope,
    val state: Installation,
    val players: List<DevicePlayer>,
    val family: Map<String, Standing>,
    private val flags: NameState
) {
    private fun row(source: DevicePlayer, choice: ImportChoice): ImportRow {
        val label = source.name.display
        fun skip(reason: String) = ImportRow(source, skip = "$reason $label’s picture and score stay here.")
        if (source.best?.shareable() == false) return skip("This score can’t be shared.")
        val child = state.pickedNamesOnly
        val previous = source.mapped.takeUnless { child || choice.text != null }
        val proposed = when {
            child -> choice.boardKey?.let { family[it]?.player }
                ?: choice.picture?.let { PlayerName.parse(it.sharedName) }
            choice.text != null -> PlayerName.parse(choice.text)
            previous != null -> previous
            source.name.key == "player" -> null
            else -> source.name
        } ?: return ImportRow(source)
        val match = family[proposed.key]
        if (choice.text != null && proposed.key == "player" && match == null) return ImportRow(source)
        if (!flags.visible(proposed.key)) return skip("This name isn’t available.")
        val legacyName = state.active == 0L && source.best != null && choice.text == null
        if (match == null && !proposed.permittedNewName(legacyName)) {
            if (choice.text != null) return ImportRow(source)
            return skip(if ('-' in label) "Family names can’t have a hyphen." else "This name can’t be shared.")
        }
        if (match == null && source.best == null && !state.canAddPlayer) {
            return skip("A grown-up must add this player first.")
        }
        if (match != null && !choice.combine && previous == null && !child) {
            return ImportRow(source, match = match)
        }
        return ImportRow(source, match?.player ?: proposed, match)
    }

    fun resolve(choices: Map<String, ImportChoice>): List<ImportRow> {
        val claimed = mutableSetOf<String>()
        var slots = 32 - family.size
        return players.map { source ->
            val row = row(source, choices[source.name.key] ?: ImportChoice())
            val target = row.destination ?: return@map row
            when {
                !claimed.add(target.key) -> row.copy(destination = null, skip = "Another player uses this name. ${source.name.display} stays here.")
                row.match == null && slots-- <= 0 -> row.copy(destination = null, skip = "The board is full. ${source.name.display} stays here.")
                else -> row
            }
        }
    }
}
