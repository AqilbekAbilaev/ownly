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

/**
 * A ledger that only notes which changes it was told about, in order.
 */
class FakeLedger(private val notes: MutableList<String>) : Ledger {
    constructor() : this(mutableListOf())
    override fun admit(thing: Thing) {
        notes.add("admit ${thing.print(FakeCard()).text("tag")}")
    }
    override fun record(thing: Thing) {
        notes.add("record ${thing.print(FakeCard()).text("tag")}")
    }
    override fun revise(thing: Thing) {
        notes.add("revise ${thing.print(FakeCard()).text("tag")}")
    }
    override fun move(thing: Thing) {
        notes.add("move ${thing.print(FakeCard()).text("tag")}")
    }
    override fun erase() {
        notes.add("erase")
    }
    override fun inventory(clock: Clock, ids: Ids): Inventory = Possessions(clock, ids)
    fun lines(): List<String> = notes.toList()
}
