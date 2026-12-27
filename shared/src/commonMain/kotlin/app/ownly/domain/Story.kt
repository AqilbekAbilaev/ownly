package app.ownly.domain

/**
 * Everything that has happened to a thing, from the day it was added.
 */
interface History {
    fun <C : Card<C>> print(card: C): C
    fun <C : Card<C>> chapters(card: C): List<C>
    fun with(event: Event): History
    fun undone(): History
    fun over(): Boolean
    fun reviewed(): Long
    fun held(moment: Long): Boolean
    fun began(): Long
}

/**
 * One moment in a thing's life, such as being kept or sold.
 */
interface Event {
    fun <C : Card<C>> print(card: C): C
    fun final(): Boolean
    fun decisive(): Boolean
    fun reviewed(before: Long): Long
    fun held(moment: Long, before: Boolean): Boolean
    fun began(before: Long): Long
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
    override fun <C : Card<C>> chapters(card: C): List<C> = events.map { it.print(card) }
    override fun with(event: Event): History = Story(events + event)
    override fun undone(): History {
        check(events.any { it.decisive() }) { "Story has no decision to undo" }
        return Story(events.filterIndexed { index, _ -> index != events.indexOfLast { it.decisive() } })
    }
    override fun over(): Boolean = events.last().final()
    override fun reviewed(): Long = events.fold(Long.MIN_VALUE) { moment, event -> event.reviewed(moment) }
    override fun held(moment: Long): Boolean = events.fold(false) { owned, event -> event.held(moment, owned) }
    override fun began(): Long = events.fold(Long.MIN_VALUE) { moment, event -> event.began(moment) }
}

/**
 * The moment a thing joined the inventory.
 */
class Added(private val moment: Long) : Event {
    override fun <C : Card<C>> print(card: C): C = card.with("added", moment.toString()).with("status", "owned")
    override fun final(): Boolean = false
    override fun decisive(): Boolean = false
    override fun reviewed(before: Long): Long = before
    override fun held(moment: Long, before: Boolean): Boolean = this.moment <= moment
    override fun began(before: Long): Long = moment
}

/**
 * A review in which the owner chose to keep the thing.
 */
class Kept(private val moment: Long) : Event {
    override fun <C : Card<C>> print(card: C): C = card.with("reviewed", moment.toString())
    override fun final(): Boolean = false
    override fun decisive(): Boolean = true
    override fun reviewed(before: Long): Long = moment
    override fun held(moment: Long, before: Boolean): Boolean = before
    override fun began(before: Long): Long = before
}

/**
 * The moment the owner changed what is written about a thing.
 */
class Edited(private val moment: Long) : Event {
    override fun <C : Card<C>> print(card: C): C = card.with("edited", moment.toString())
    override fun final(): Boolean = false
    override fun decisive(): Boolean = false
    override fun reviewed(before: Long): Long = before
    override fun held(moment: Long, before: Boolean): Boolean = before
    override fun began(before: Long): Long = before
}

/**
 * The moment a thing left the inventory, and how it left.
 */
class Farewell(private val moment: Long, private val status: String) : Event {
    override fun <C : Card<C>> print(card: C): C = card
        .with("reviewed", moment.toString())
        .with("gone", moment.toString())
        .with("status", status)
    override fun final(): Boolean = true
    override fun decisive(): Boolean = true
    override fun reviewed(before: Long): Long = moment
    override fun held(moment: Long, before: Boolean): Boolean = before && this.moment > moment
    override fun began(before: Long): Long = before
}

/**
 * The moment a thing was given away.
 */
class Donated(moment: Long) : Event by Farewell(moment, "donated")

/**
 * The moment a thing was sold, with what it sold for.
 */
class Sold(private val moment: Long, private val price: Price) : Event {
    override fun <C : Card<C>> print(card: C): C = price.print(Farewell(moment, "sold").print(card))
    override fun final(): Boolean = true
    override fun decisive(): Boolean = true
    override fun reviewed(before: Long): Long = moment
    override fun held(moment: Long, before: Boolean): Boolean = Farewell(this.moment, "sold").held(moment, before)
    override fun began(before: Long): Long = before
}

/**
 * What a sale brought in, which the owner may leave unwritten.
 */
interface Price {
    fun <C : Card<C>> print(card: C): C
    fun checked(): Price
}

/**
 * An amount received in UZS.
 */
class Amount(private val value: Long) : Price {
    override fun <C : Card<C>> print(card: C): C = card.with("amount", value.toString())
    override fun checked(): Price {
        require(value >= 0) { "Sale cannot have a negative amount of $value" }
        return this
    }
}

/**
 * The absence of a price, for sales whose amount was not written down.
 */
class NoPrice : Price {
    override fun <C : Card<C>> print(card: C): C = card
    override fun checked(): Price = this
}

/**
 * The moment a thing was thrown away.
 */
class Trashed(moment: Long) : Event by Farewell(moment, "trashed")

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
 * The choice to sell a thing, with or without a known price.
 */
class Sell(private val price: Price) : Verdict {
    override fun event(moment: Long): Event = Sold(moment, price.checked())
}

/**
 * The choice to throw a thing away.
 */
class Trash : Verdict {
    override fun event(moment: Long): Event = Trashed(moment)
}
