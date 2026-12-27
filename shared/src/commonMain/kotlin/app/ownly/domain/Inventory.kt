package app.ownly.domain

/**
 * Everything I own and everything I have let go, with the rules for changing it.
 * Held in memory; storage comes in a later step.
 */
class Inventory(
    private val clock: Clock,
    private val ids: IdGenerator,
) {
    private val items = linkedMapOf<ItemId, Item>()

    /** The item as it was before each decision, newest last, for undo. */
    private val undoStack = ArrayDeque<Item>()

    fun add(
        name: String,
        category: Category,
        place: String? = null,
        notes: String? = null,
        photo: String? = null,
    ): Item {
        val cleanName = name.trim()
        require(cleanName.isNotEmpty()) { "An item needs a name" }
        val item = Item(
            id = ids.newId(),
            name = cleanName,
            category = category,
            place = place.cleaned(),
            notes = notes.cleaned(),
            photo = photo,
            addedAt = clock.now(),
        )
        items[item.id] = item
        return item
    }

    /** Owned items, newest first. */
    fun owned(): List<Item> = items.values.filter { it.status == Status.OWNED }.newestFirst()

    fun ownedCount(): Int = items.values.count { it.status == Status.OWNED }

    /** Items donated, sold or trashed, most recently let go first. */
    fun letGo(): List<Item> =
        items.values.filter { it.status != Status.OWNED }
            .sortedWith(compareByDescending<Item> { it.letGoAt }.thenByDescending { it.order() })

    fun decide(id: ItemId, decision: Decision, amountReceived: Long? = null): Item {
        val item = items[id] ?: throw NoSuchElementException("No item $id")
        check(item.status == Status.OWNED) { "${item.name} has already been let go" }
        require(amountReceived == null || decision == Decision.SELL) { "Only a sale has an amount" }
        require(amountReceived == null || amountReceived >= 0) { "An amount cannot be negative" }

        val now = clock.now()
        val updated = when (decision) {
            Decision.KEEP -> item.copy(lastReviewedAt = now)
            Decision.DONATE -> item.letGo(Status.DONATED, now)
            Decision.SELL -> item.letGo(Status.SOLD, now).copy(amountReceived = amountReceived)
            Decision.TRASH -> item.letGo(Status.TRASHED, now)
        }
        undoStack.addLast(item)
        items[id] = updated
        return updated
    }

    /** Puts back the item changed by the most recent decision. Null when there is nothing to undo. */
    fun undoLastDecision(): Item? {
        val previous = undoStack.removeLastOrNull() ?: return null
        items[previous.id] = previous
        return previous
    }

    fun countByCategory(): Map<Category, Int> =
        items.values.filter { it.status == Status.OWNED }.groupingBy { it.category }.eachCount()

    /** Owned items matching every filter given. The query looks in name, notes and place, ignoring case. */
    fun browse(query: String? = null, category: Category? = null, place: String? = null): List<Item> {
        val q = query?.trim()?.takeIf { it.isNotEmpty() }
        return owned().filter { item ->
            (category == null || item.category == category) &&
                (place == null || item.place == place) &&
                (q == null || listOfNotNull(item.name, item.notes, item.place).any { it.contains(q, ignoreCase = true) })
        }
    }

    /** Places already used by owned items, most used first, then A to Z. */
    fun placeSuggestions(): List<String> =
        items.values.filter { it.status == Status.OWNED }.mapNotNull { it.place }
            .groupingBy { it }.eachCount()
            .entries.sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
            .map { it.key }

    private fun Item.letGo(status: Status, now: Long) = copy(status = status, lastReviewedAt = now, letGoAt = now)

    /** Position in insertion order, to break ties between items added in the same millisecond. */
    private fun Item.order(): Int = items.keys.indexOf(id)

    private fun Collection<Item>.newestFirst() =
        sortedWith(compareByDescending<Item> { it.addedAt }.thenByDescending { it.order() })

    private fun String?.cleaned(): String? = this?.trim()?.takeIf { it.isNotEmpty() }
}
