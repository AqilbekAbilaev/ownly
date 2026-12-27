package app.ownly.domain

import kotlin.jvm.JvmInline

@JvmInline
value class ItemId(val value: String)

/** A category such as "Clothes". Categories are editable, so this is a name, not an enum. */
data class Category(val name: String)

enum class Status { OWNED, DONATED, SOLD, TRASHED }

/** The four choices in review mode. */
enum class Decision { KEEP, DONATE, SELL, TRASH }

data class Item(
    val id: ItemId,
    val name: String,
    val category: Category,
    val place: String? = null,
    val notes: String? = null,
    /** Path of the item's photo file, if it has one. */
    val photo: String? = null,
    val status: Status = Status.OWNED,
    /** Amount received in UZS, only for sold items. */
    val amountReceived: Long? = null,
    /** Times are milliseconds since the epoch. */
    val addedAt: Long,
    val lastReviewedAt: Long? = null,
    val letGoAt: Long? = null,
)

fun interface Clock { fun now(): Long }

fun interface IdGenerator { fun newId(): ItemId }
