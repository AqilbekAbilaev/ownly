package app.ownly.domain

/**
 * A lasting record of every change to the inventory, from which the inventory can be rebuilt.
 */
interface Ledger {
    fun admit(thing: Thing)
    fun record(thing: Thing)
    fun revise(thing: Thing)
    fun move(thing: Thing)
    fun erase()
    fun inventory(clock: Clock, ids: Ids): Inventory
}

/**
 * An inventory that tells its ledger about every change before handing back the changed inventory.
 */
class Stored(private val origin: Inventory, private val ledger: Ledger) : Inventory {
    override fun with(description: Description, spot: Spot): Inventory {
        val next = origin.with(description, spot)
        ledger.admit(next.latest())
        return Stored(next, ledger)
    }
    override fun decided(tag: String, verdict: Verdict): Inventory {
        val next = origin.decided(tag, verdict)
        ledger.record(next.thing(tag))
        return Stored(next, ledger)
    }
    override fun revised(tag: String, description: Description, spot: Spot): Inventory {
        val next = origin.revised(tag, description, spot)
        ledger.revise(next.thing(tag))
        return Stored(next, ledger)
    }
    override fun recategorised(from: Kind, to: Kind): Inventory {
        origin.owned(InCategory(from)).reversed().forEach { ledger.move(it.moved(to)) }
        return Stored(origin.recategorised(from, to), ledger)
    }
    override fun undone(): Inventory {
        val next = origin.undone()
        ledger.erase()
        return Stored(next, ledger)
    }
    override fun count(): Int = origin.count()
    override fun count(kind: Kind): Int = origin.count(kind)
    override fun owned(query: Query): List<Thing> = origin.owned(query)
    override fun due(query: Query): List<Thing> = origin.due(query)
    override fun gone(): List<Thing> = origin.gone()
    override fun places(): List<String> = origin.places()
    override fun thing(tag: String): Thing = origin.thing(tag)
    override fun latest(): Thing = origin.latest()
    override fun counts(moments: List<Long>): List<Int> = origin.counts(moments)
    override fun began(): Long = origin.began()
}
