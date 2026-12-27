package app.ownly.domain

/** A clock the test moves by hand, so times in assertions are exact. */
class FakeClock(var nowMillis: Long = 1_000L) : Clock {
    override fun now(): Long = nowMillis
    fun advance(millis: Long = 1_000L) { nowMillis += millis }
}

/** Hands out ids "item-1", "item-2", … in order. */
class SequentialIds : IdGenerator {
    private var next = 1
    override fun newId(): ItemId = ItemId("item-${next++}")
}

fun newInventory(clock: FakeClock = FakeClock()) = Inventory(clock = clock, ids = SequentialIds())

val Clothes = Category("Clothes")
val Electronics = Category("Electronics")
val Books = Category("Books")
