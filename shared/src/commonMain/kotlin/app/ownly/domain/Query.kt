package app.ownly.domain

/**
 * A question asked of each thing while browsing, such as "is it in this category?"
 */
interface Query {
    fun admits(thing: Thing): Boolean
}

/**
 * A query that every thing answers.
 */
class Everything : Query {
    override fun admits(thing: Thing): Boolean = true
}

/**
 * A query for things of one category.
 */
class InCategory(private val kind: Kind) : Query {
    override fun admits(thing: Thing): Boolean = thing.under(kind)
}

/**
 * A query for things kept at one place.
 */
class AtPlace(private val spot: Spot) : Query {
    override fun admits(thing: Thing): Boolean = thing.at(spot)
}

/**
 * A search for things whose name, notes or place contain some text, ignoring case.
 */
class Mentioning(private val text: String) : Query {
    override fun admits(thing: Thing): Boolean = thing.mentions(text.trim())
}

/**
 * A query that needs two other queries to agree.
 */
class Both(private val left: Query, private val right: Query) : Query {
    override fun admits(thing: Thing): Boolean = left.admits(thing) && right.admits(thing)
}
