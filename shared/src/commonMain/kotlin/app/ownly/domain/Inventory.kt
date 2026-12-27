package app.ownly.domain

/**
 * Everything the owner has and has let go, with every change returning a new inventory.
 */
interface Inventory {
    fun with(description: Description, spot: Spot): Inventory
    fun decided(tag: String, verdict: Verdict): Inventory
    fun revised(tag: String, description: Description, spot: Spot): Inventory
    fun recategorised(from: Kind, to: Kind): Inventory
    fun undone(): Inventory
    fun count(): Int
    fun count(kind: Kind): Int
    fun owned(query: Query): List<Thing>
    fun due(query: Query): List<Thing>
    fun gone(): List<Thing>
    fun places(): List<String>
    fun thing(tag: String): Thing
    fun latest(): Thing
    fun counts(moments: List<Long>): List<Int>
    fun began(): Long
}

/**
 * An inventory held in memory, with the order of decisions kept for undo.
 */
class Possessions(
    private val things: List<Thing>,
    private val journal: List<String>,
    private val clock: Clock,
    private val ids: Ids,
) : Inventory {
    constructor(clock: Clock, ids: Ids) : this(emptyList(), emptyList(), clock, ids)
    override fun with(description: Description, spot: Spot): Inventory {
        require(!description.blank()) { "Inventory cannot hold a thing without a name" }
        return Possessions(
            things + Belonging(ids.next(), description, spot, Story(Added(clock.now()))),
            journal,
            clock,
            ids,
        )
    }
    override fun decided(tag: String, verdict: Verdict): Inventory {
        val thing = thing(tag).decided(verdict.event(clock.now()))
        return Possessions(
            things.map { if (it.tagged(tag)) thing else it },
            journal + tag,
            clock,
            ids,
        )
    }
    override fun revised(tag: String, description: Description, spot: Spot): Inventory {
        require(!description.blank()) { "Inventory cannot rename $tag to a blank name" }
        val thing = thing(tag).revised(description, spot).decided(Edited(clock.now()))
        return Possessions(things.map { if (it.tagged(tag)) thing else it }, journal, clock, ids)
    }
    override fun recategorised(from: Kind, to: Kind): Inventory = Possessions(
        things.map { if (it.owned() && it.under(from)) it.moved(to) else it },
        journal,
        clock,
        ids,
    )
    override fun undone(): Inventory {
        check(journal.isNotEmpty()) { "Inventory has no decision to undo" }
        return Possessions(
            things.map { if (it.tagged(journal.last())) it.undone() else it },
            journal.dropLast(1),
            clock,
            ids,
        )
    }
    override fun count(): Int = things.count { it.owned() }
    override fun count(kind: Kind): Int = things.count { it.owned() && it.under(kind) }
    override fun owned(query: Query): List<Thing> = things.reversed().filter { it.owned() && query.admits(it) }
    override fun due(query: Query): List<Thing> = owned(query).sortedBy { it.reviewed() }
    override fun gone(): List<Thing> = journal.reversed().distinct()
        .map { tag -> things.first { it.tagged(tag) } }
        .filter { !it.owned() }
    override fun places(): List<String> = things.filter { it.owned() }
        .fold<Thing, Tally>(Places()) { tally, thing -> thing.lodged(tally) }
        .list()
    override fun thing(tag: String): Thing = things.firstOrNull { it.tagged(tag) }
        ?: throw NoSuchElementException("Inventory holds no thing tagged $tag")
    override fun latest(): Thing = things.lastOrNull() ?: throw NoSuchElementException("Inventory holds no things yet")
    override fun counts(moments: List<Long>): List<Int> = moments.map { moment -> things.count { it.held(moment) } }
    override fun began(): Long = things.minOfOrNull { it.began() }
        ?: throw NoSuchElementException("Inventory holds no things yet")
}
