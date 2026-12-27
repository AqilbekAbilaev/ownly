package app.ownly.domain

/**
 * Everything that has happened to a thing, from the day it was added.
 */
interface History {
    fun <C : Card<C>> print(card: C): C
    fun with(event: Event): History
    fun undone(): History
    fun over(): Boolean
}

/**
 * One moment in a thing's life, such as being kept or sold.
 */
interface Event {
    fun <C : Card<C>> print(card: C): C
    fun final(): Boolean
}

/**
 * A choice made in review, turned into an event at the moment it is made.
 */
interface Verdict {
    fun event(moment: Long): Event
}

/**
 * The events of one thing in the order they happened.
 */
class Story(private val events: List<Event>) : History {
    constructor(first: Event) : this(listOf(first))
    override fun <C : Card<C>> print(card: C): C = events.fold(card) { sheet, event -> event.print(sheet) }
    override fun with(event: Event): History = Story(events + event)
    override fun undone(): History {
        check(events.size > 1) { "Story cannot undo the moment its thing was added" }
        return Story(events.dropLast(1))
    }
    override fun over(): Boolean = events.last().final()
}

/**
 * The moment a thing joined the inventory.
 */
class Added(private val moment: Long) : Event {
    override fun <C : Card<C>> print(card: C): C = card.with("added", moment.toString()).with("status", "owned")
    override fun final(): Boolean = false
}

/**
 * A review in which the owner chose to keep the thing.
 */
class Kept(private val moment: Long) : Event {
    override fun <C : Card<C>> print(card: C): C = card.with("reviewed", moment.toString())
    override fun final(): Boolean = false
}

/**
 * The moment a thing was given away.
 */
class Donated(private val moment: Long) : Event {
    override fun <C : Card<C>> print(card: C): C = card.with("reviewed", moment.toString()).with("gone", moment.toString()).with("status", "donated")
    override fun final(): Boolean = true
}

/**
 * The moment a thing was sold, with the amount received in UZS.
 */
class Sold(private val moment: Long, private val amount: Long) : Event {
    override fun <C : Card<C>> print(card: C): C = card.with("reviewed", moment.toString()).with("gone", moment.toString()).with("status", "sold").with("amount", amount.toString())
    override fun final(): Boolean = true
}

/**
 * The moment a thing was thrown away.
 */
class Trashed(private val moment: Long) : Event {
    override fun <C : Card<C>> print(card: C): C = card.with("reviewed", moment.toString()).with("gone", moment.toString()).with("status", "trashed")
    override fun final(): Boolean = true
}

/**
 * The choice to keep a thing.
 */
class Keep : Verdict {
    override fun event(moment: Long): Event = Kept(moment)
}

/**
 * The choice to give a thing away.
 */
class Donate : Verdict {
    override fun event(moment: Long): Event = Donated(moment)
}

/**
 * The choice to sell a thing for a known amount in UZS.
 */
class Sell(private val amount: Long) : Verdict {
    override fun event(moment: Long): Event {
        require(amount >= 0) { "Sale cannot have a negative amount of $amount" }
        return Sold(moment, amount)
    }
}

/**
 * The choice to throw a thing away.
 */
class Trash : Verdict {
    override fun event(moment: Long): Event = Trashed(moment)
}
