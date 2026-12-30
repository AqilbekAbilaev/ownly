package app.ownly.storage

import androidx.room3.ConstructedBy
import androidx.room3.Dao
import androidx.room3.Database
import androidx.room3.Entity
import androidx.room3.Insert
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import androidx.room3.Transaction
import app.ownly.domain.Added
import app.ownly.domain.Amount
import app.ownly.domain.Belonging
import app.ownly.domain.Card
import app.ownly.domain.Category
import app.ownly.domain.Clock
import app.ownly.domain.Donated
import app.ownly.domain.Edited
import app.ownly.domain.Event
import app.ownly.domain.Ids
import app.ownly.domain.Inventory
import app.ownly.domain.Kept
import app.ownly.domain.Label
import app.ownly.domain.Ledger
import app.ownly.domain.NoPrice
import app.ownly.domain.NoPhoto
import app.ownly.domain.Nowhere
import app.ownly.domain.Photos
import app.ownly.domain.Place
import app.ownly.domain.Possessions
import app.ownly.domain.Sold
import app.ownly.domain.Spot
import app.ownly.domain.Story
import app.ownly.domain.Thing
import app.ownly.domain.Trashed
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout

/**
 * A copy of every stored event as plain text, for moving the inventory to another phone.
 */
interface Backup {
    fun dump(): String
    fun restore(text: String)
}

/**
 * A ledger kept as one database row per event, replayed in order to rebuild the inventory.
 * An edit stored without a moment changes the thing but stays out of its history.
 */
class RoomLedger(private val vault: Vault) : Ledger, Backup {
    override fun admit(thing: Thing) {
        val sheet = thing.print(Sheet())
        wait {
            vault.events().insert(
                EventRow(
                    0,
                    sheet.text("tag"),
                    "added",
                    sheet.number("added"),
                    sheet.text("name"),
                    sheet.text("category"),
                    sheet.text("notes"),
                    sheet.text("place"),
                    null,
                    sheet.text("photos"),
                ),
            )
        }
    }
    override fun record(thing: Thing) {
        val sheet = thing.print(Sheet())
        val kind = if (sheet.text("status") == "owned") "kept" else sheet.text("status")
        wait {
            vault.events().insert(
                EventRow(
                    0,
                    sheet.text("tag"),
                    kind,
                    sheet.number(if (kind == "kept") "reviewed" else "gone"),
                    null,
                    null,
                    null,
                    null,
                    sheet.optional("amount"),
                    null,
                ),
            )
        }
    }
    override fun revise(thing: Thing) = rewrite(thing, thing.print(Sheet()).number("edited"))
    override fun move(thing: Thing) = rewrite(thing, 0)
    override fun erase() {
        wait { vault.events().dropLast() }
    }
    override fun dump(): String = Table(wait { vault.events().all() }.map { it.fields() }).text()
    override fun restore(text: String) {
        val rows = Table(text).rows().map { EventRow(it) }
        wait { vault.events().replace(rows) }
    }
    override fun inventory(clock: Clock, ids: Ids): Inventory = wait { vault.events().all() }
        .fold(Replay()) { replay, row -> replay.with(row) }
        .inventory(clock, ids)
    private fun rewrite(thing: Thing, moment: Long) {
        val sheet = thing.print(Sheet())
        wait {
            vault.events().insert(
                EventRow(
                    0,
                    sheet.text("tag"),
                    "edited",
                    moment,
                    sheet.text("name"),
                    sheet.text("category"),
                    sheet.text("notes"),
                    sheet.text("place"),
                    null,
                    sheet.text("photos"),
                ),
            )
        }
    }
    private fun <T> wait(block: suspend () -> T): T = runBlocking { withTimeout(5.seconds) { block() } }
}

/**
 * The things and the order of decisions rebuilt so far from the stored rows.
 */
private class Replay(private val things: List<Thing>, private val journal: List<String>) {
    constructor() : this(emptyList(), emptyList())
    fun with(row: EventRow): Replay = if (row.kind == "added") {
        Replay(things + row.thing(), journal)
    } else if (row.kind == "edited") {
        check(things.any { it.tagged(row.tag) }) { "Stored edit for ${row.tag} has no thing that was added" }
        Replay(things.map { if (it.tagged(row.tag)) row.revision(it) else it }, journal)
    } else {
        check(things.any { it.tagged(row.tag) }) { "Stored decision for ${row.tag} has no thing that was added" }
        Replay(things.map { if (it.tagged(row.tag)) it.decided(row.event()) else it }, journal + row.tag)
    }
    fun inventory(clock: Clock, ids: Ids): Inventory = Possessions(things, journal, clock, ids)
}

/**
 * A card that collects what a thing prints, so its values can be written to the database.
 */
private class Sheet(private val entries: Map<String, String>) : Card<Sheet> {
    constructor() : this(emptyMap())
    override fun with(key: String, value: String): Sheet = Sheet(entries + (key to value))
    fun text(key: String): String = entries.getOrElse(key) { "" }
    fun number(key: String): Long = entries.getValue(key).toLong()
    fun optional(key: String): Long? = entries[key]?.toLong()
}

/**
 * One stored event, as Room needs it: a row with nullable columns for the fields only some events have.
 * The photo column holds the path of every photo, one on each line.
 */
@Entity(tableName = "events")
class EventRow(
    @PrimaryKey(autoGenerate = true) val id: Long,
    val tag: String,
    val kind: String,
    val moment: Long,
    val name: String?,
    val category: String?,
    val notes: String?,
    val place: String?,
    val amount: Long?,
    val photo: String?,
) {
    constructor(fields: List<String>) : this(
        0,
        fields[0],
        fields[1],
        fields[2].toLong(),
        fields[3].ifEmpty { null },
        fields[4].ifEmpty { null },
        fields[5].ifEmpty { null },
        fields[6].ifEmpty { null },
        fields[7].ifEmpty { null }?.toLong(),
        fields[8].ifEmpty { null },
    )
    fun fields(): List<String> = listOf(
        tag,
        kind,
        moment.toString(),
        name.orEmpty(),
        category.orEmpty(),
        notes.orEmpty(),
        place.orEmpty(),
        amount?.toString().orEmpty(),
        photo.orEmpty(),
    )
    fun thing(): Thing = Belonging(tag, label(), spot(), Story(Added(moment)))
    fun revision(thing: Thing): Thing = thing.revised(label(), spot()).let { if (moment == 0L) it else it.decided(Edited(moment)) }
    private fun label(): Label = Label(
        name.orEmpty(),
        Category(category.orEmpty()),
        notes.orEmpty(),
        if (photo.isNullOrBlank()) NoPhoto() else Photos(photo),
    )
    private fun spot(): Spot = if (place.isNullOrBlank()) Nowhere() else Place(place)
    fun event(): Event = when (kind) {
        "kept" -> Kept(moment)
        "donated" -> Donated(moment)
        "sold" -> Sold(moment, amount?.let { Amount(it) } ?: NoPrice())
        "trashed" -> Trashed(moment)
        else -> error("Stored event for $tag has an unknown kind $kind")
    }
}

/**
 * The queries Room runs against the events table.
 */
@Dao
interface Events {
    @Insert
    suspend fun insert(row: EventRow)
    @Query("SELECT * FROM events ORDER BY id")
    suspend fun all(): List<EventRow>
    @Query("DELETE FROM events WHERE id = (SELECT MAX(id) FROM events WHERE kind NOT IN ('added', 'edited'))")
    suspend fun dropLast()
    @Query("DELETE FROM events")
    suspend fun clear()
    @Insert
    suspend fun insertAll(rows: List<EventRow>)
    @Transaction
    suspend fun replace(rows: List<EventRow>) {
        clear()
        insertAll(rows)
    }
}

/**
 * The Ownly database file, holding the events table.
 */
@Database(entities = [EventRow::class], version = 1)
@ConstructedBy(VaultConstructor::class)
abstract class Vault : RoomDatabase() {
    abstract fun events(): Events
}

/**
 * The constructor Room generates for each platform.
 */
expect object VaultConstructor : RoomDatabaseConstructor<Vault> {
    override fun initialize(): Vault
}
