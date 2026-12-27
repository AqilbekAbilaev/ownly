package app.ownly.domain

/**
 * A card that remembers what was printed on it, so tests can read it back.
 */
class FakeCard(private val entries: Map<String, String>) : Card<FakeCard> {
    constructor() : this(emptyMap())
    override fun with(key: String, value: String): FakeCard = FakeCard(entries + (key to value))
    fun text(key: String): String = entries.getOrElse(key) { "" }
}

/**
 * A clock that always shows the moment it was given.
 */
class FakeClock(private val moment: Long) : Clock {
    override fun now(): Long = moment
}

/**
 * A source of tags that hands out the given tags in order.
 */
class FakeIds(private val tags: Iterator<String>) : Ids {
    constructor(vararg tag: String) : this(tag.iterator())
    override fun next(): String = tags.next()
}
